package dev.ftb.mods.ftbeconomy.shop;

import dev.architectury.event.EventResult;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.event.TradeOfferEvent;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.resource.ResourceSyncTracker;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractShop implements Shop, FileLoader.Identifiable<UUID> {
    private final UUID ownerId;
    private final ResourceStoreImpl stock;
    private final ResourceStoreImpl paymentReceived;
    private final ResourceStoreImpl playerPending;
    private final Map<UUID, ResourceStoreImpl> reserved;
    private final Long2ObjectMap<TradeOfferImpl> tradeOffers;

    private Map<TradeResourceKey<?>, Set<TradeOffer>> offeringIndex;
    private Map<TradeResourceKey<?>, Set<TradeOffer>> askingIndex;
    private final Map<StoreType, Set<ServerPlayer>> observingPlayers = new EnumMap<>(StoreType.class);
    private boolean needSave;

    public AbstractShop(UUID ownerId) {
        this(ownerId,
                new ResourceStoreImpl(StoreType.STOCK),
                new ResourceStoreImpl(StoreType.PAYMENT_RECEIVED),
                new ResourceStoreImpl(StoreType.PLAYER_PENDING),
                new Object2ObjectOpenHashMap<>()
        );
    }

    protected AbstractShop(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID, ResourceStoreImpl> reserved) {
        this.ownerId = ownerId;
        this.stock = stock.onChanged(this::onResourceChanged);
        this.paymentReceived = paymentReceived.onChanged(this::onResourceChanged);
        this.playerPending = playerPending.onChanged(this::onResourceChanged);
        this.reserved = reserved;
        reserved.values().forEach(store -> store.onChanged(this::onResourceChanged));
        this.tradeOffers = new Long2ObjectOpenHashMap<>();
    }

    public static <T extends AbstractShop> T fromNBT(CompoundTag tag, ShopFactory<T> factory) {
        if (!tag.contains("owner")) {
            return null;
        }
        UUID id = UUID.fromString(tag.getString("owner"));
        ResourceStoreImpl stock = ResourceStoreImpl.fromNBT(StoreType.STOCK, tag.getCompound("stock"));
        ResourceStoreImpl paymentReceived = ResourceStoreImpl.fromNBT(StoreType.PAYMENT_RECEIVED, tag.getCompound("payment_received"));
        ResourceStoreImpl playerPending = ResourceStoreImpl.fromNBT(StoreType.PLAYER_PENDING, tag.getCompound("player_pending"));
        Map<UUID, ResourceStoreImpl> reserved = new Object2ObjectOpenHashMap<>();
        CompoundTag reservedTag = tag.getCompound("reserved");
        for (String key : reservedTag.getAllKeys()) {
            reserved.put(UUID.fromString(key), ResourceStoreImpl.fromNBT(StoreType.RESERVED, reservedTag.getCompound(key)));
        }

        T shop = factory.createShop(id, stock, paymentReceived, playerPending, reserved);

        ListTag offersTag = tag.getList("offers", Tag.TAG_COMPOUND);
        for (Tag key : offersTag) {
            if (key instanceof CompoundTag c) {
                TradeOfferImpl offer = TradeOfferImpl.Serializer.fromNBT(shop, c);
                shop.addExistingOffer(offer);
            }
        }

        return shop;
    }

    final void addExistingOffer(TradeOfferImpl offer) {
        // for adding offers deserialized from NBT/network
        tradeOffers.put(offer.getOfferId(), offer);
    }

    public CompoundTag toNBT() {
        return Util.make(new CompoundTag(), tag -> {
            tag.putString("owner", ownerId.toString());
            tag.put("stock", stock.toNBT());
            tag.put("payment_received", paymentReceived.toNBT());
            tag.put("player_pending", playerPending.toNBT());
            tag.put("reserved", Util.make(new CompoundTag(), t ->
                    reserved.forEach((id, store) -> {
                        if (!store.getAllStored().isEmpty()) {
                            t.put(id.toString(), store.toNBT());
                        }
                    }))
            );
            tag.put("offers", Util.make(new ListTag(), t ->
                    tradeOffers.forEach((id, offer) -> t.add(TradeOfferImpl.Serializer.toNBT(offer))))
            );
        });
    }

    @Override
    public UUID getLoaderId() {
        return ownerId;
    }

    @Override
    public UUID getOwnerId() {
        return ownerId;
    }

    @Override
    public boolean isServerShop() {
        return false;
    }

    @Override
    public Collection<? extends TradeOffer> allOffers() {
        return Collections.unmodifiableCollection(tradeOffers.values());
    }

    @Override
    public Optional<? extends TradeOffer> getOfferById(long offerId) {
        return Optional.ofNullable(tradeOffers.get(offerId));
    }

    @Override
    public boolean withdrawOffer(TradeOffer offer, boolean ejectUnusedStock) {
        if (tradeOffers.containsKey(offer.getOfferId())) {
            tradeOffers.remove(offer.getOfferId());
            invalidateIndexes();
            needSave();

            // fire this before stock is ejected so any basket-reserved resources get moved back before ejection
            TradeOfferEvent.TRADE_OFFER_WITHDRAWN.invoker().after(offer);

            if (ejectUnusedStock) {
                ejectStockIfNotOffered(offer.offering().getResources().stream()
                        .map(Shipment::key)
                        .collect(Collectors.toList())
                );
            }

            return true;
        }
        return false;
    }

    @Override
    public Set<TradeOffer> getTradesOffering(TradeResourceKey<?> resource) {
        if (offeringIndex == null) {
            buildIndexes();
        }

        Set<TradeOffer> offers = offeringIndex.get(resource);
        return offers == null ? Set.of() : Collections.unmodifiableSet(offers);
    }

    @Override
    public Collection<TradeOffer> getTradesAsking(TradeResourceKey<?> resource) {
        if (askingIndex == null) {
            buildIndexes();
        }

        Set<TradeOffer> offers = askingIndex.get(resource);
        return offers == null ? Set.of() : Collections.unmodifiableSet(offers);
    }

    @Override
    public Optional<TradeOffer> addOffer(TradeResourceBundle offering, TradeResourceBundle asking) {
        if (tradeOffers.size() < FTBEconomyServerConfig.getMaxTradeOffers(ownerId)) {
            TradeOfferImpl offer = TradeOfferImpl.create(this, offering, asking);
            EventResult result = TradeOfferEvent.TRADE_OFFER_ADDED_PRE.invoker().before(offer);
            if (result.isFalse()) {
                return Optional.empty();
            }
            tradeOffers.put(offer.getOfferId(), offer);
            invalidateIndexes();
            needSave();
            TradeOfferEvent.TRADE_OFFER_ADDED_POST.invoker().after(offer);
            return Optional.of(offer);
        }

        return Optional.empty();
    }

    @Override
    public ResourceStore getStock() {
        return stock;
    }

    @Override
    public ResourceStore getPaymentReceivedStore() {
        return paymentReceived;
    }

    @Override
    public ResourceStore getPlayerPendingStore() {
        return playerPending;
    }

    @Override
    public ResourceStore getReservedStore(UUID playerId) {
        return reserved.computeIfAbsent(playerId, k -> new ResourceStoreImpl(StoreType.RESERVED));
    }

    @Override
    public boolean ejectUnusedStock() {
        return ejectStockIfNotOffered(stock.getAllStored().keySet());
    }

    private boolean ejectStockIfNotOffered(Collection<TradeResourceKey<?>> resources) {
        boolean didWork = false;
        for (TradeResourceKey<?> resource : resources) {
            if (getTradesOffering(resource).isEmpty()) {
                // this trade resource is not offered by any trade,
                //   so move any stock for it to the payment-received store
                long amount = stock.getStoredAmount(resource);
                if (paymentReceived.adjustStock(resource, amount)) {
                    stock.adjustStock(resource, -amount);
                    didWork = true;
                }
            }
        }
        return didWork;
    }

    private void buildIndexes() {
        offeringIndex = new Object2ObjectOpenHashMap<>();
        askingIndex = new Object2ObjectOpenHashMap<>();

        for (TradeOffer to : tradeOffers.values()) {
            for (Shipment<?> s : to.offering().getResources()) {
                offeringIndex.computeIfAbsent(s.key(), k -> new HashSet<>()).add(to);
            }
            for (Shipment<?> s : to.asking().getResources()) {
                askingIndex.computeIfAbsent(s.key(), k -> new HashSet<>()).add(to);
            }
        }
    }

    private void invalidateIndexes() {
        offeringIndex = null;
        askingIndex = null;
    }

    protected Path getSavePath() {
        Path root = ShopManagerImpl.INSTANCE.getPath();
        Path subDir = Path.of(getSaveSubPath(), getLoaderId().toString() + ".snbt");

        return root.resolve(subDir);
    }

    protected abstract String getSaveSubPath();

    protected final void onResourceChanged(ResourceStoreImpl store, @Nullable TradeResourceKey<?> key, long newAmount) {
        if (observingPlayers.containsKey(store.getStoreType())) {
            // sync changes to any players currently observing this resource store
            observingPlayers.get(store.getStoreType()).forEach(player ->
                    ResourceSyncTracker.INSTANCE.addPendingUpdate(player, store.getStoreType(), key, newAmount));
        }

        needSave();
    }

    protected final void needSave() {
        needSave = true;
    }

    void saveIfNeeded() {
        if (needSave) {
            try {
                SNBT.tryWrite(getSavePath(), toNBT());
            } catch (IOException e) {
                FTBEconomy.LOGGER.error("can't write shop file {}: {}", getSavePath(), e.getMessage());
            }
            needSave = false;
        }
    }

    public void clearAll() {
        // reset the shop's contents completely; intended for test environment setup
        getStock().clear();
        getPaymentReceivedStore().clear();
        getPlayerPendingStore().clear();
        reserved.values().forEach(ResourceStoreImpl::clear);
        reserved.clear();
        tradeOffers.clear();
    }

    @Override
    public void addObservingPlayer(ServerPlayer player, StoreType type) {
        observingPlayers.computeIfAbsent(type, k -> new HashSet<>()).add(player);
    }

    @Override
    public void removeObservingPlayer(ServerPlayer player, StoreType type) {
        if (observingPlayers.containsKey(type)) {
            observingPlayers.get(type).remove(player);
        }
    }

    @FunctionalInterface
    public interface ShopFactory<T extends AbstractShop> {
        T createShop(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID, ResourceStoreImpl> reserved);
    }

}
