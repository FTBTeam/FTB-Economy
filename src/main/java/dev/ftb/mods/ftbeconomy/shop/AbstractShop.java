package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractShop implements Shop, FileLoader.Identifiable<UUID> {
    private final UUID ownerId;
    private final ResourceStore stock;
    private final ResourceStore paymentReceived;
    private final ResourceStore playerPending;
    private final Map<UUID, ResourceStore> reserved;
    private final Map<Long, TradeOfferImpl> tradeOffers;
    private final TradeOfferIndex index;
    private final Map<StoreType, Set<ServerPlayer>> observingPlayers = new EnumMap<>(StoreType.class);
    private boolean needSave;

    protected String displayName;

    protected static <T extends AbstractShop> Products.P6<RecordCodecBuilder.Mu<T>, UUID, ResourceStore, ResourceStore, ResourceStore, Map<UUID,ResourceStore>, Map<Long,TradeOfferImpl>> baseShopFields(RecordCodecBuilder.Instance<T> pInstance) {
        return pInstance.group(
                UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(AbstractShop::getOwnerId),
                ResourceStoreImpl.CODEC.fieldOf("stock").forGetter(AbstractShop::getStock),
                ResourceStoreImpl.CODEC.fieldOf("payment_received").forGetter(AbstractShop::getPaymentReceivedStore),
                ResourceStoreImpl.CODEC.fieldOf("player_pending").forGetter(AbstractShop::getPlayerPendingStore),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, ResourceStoreImpl.CODEC).fieldOf("reserved").forGetter(AbstractShop::getReservedStore),
                Codec.unboundedMap(Codec.LONG, TradeOfferImpl.CODEC).fieldOf("offers").forGetter(AbstractShop::getTradeOffers)
        );
    }

    public AbstractShop(UUID ownerId) {
        this(ownerId,
                new ResourceStoreImpl(StoreType.STOCK),
                new ResourceStoreImpl(StoreType.PAYMENT_RECEIVED),
                new ResourceStoreImpl(StoreType.PLAYER_PENDING),
                new Object2ObjectOpenHashMap<>(),
                new HashMap<>()
        );
    }

    protected Map<Long, TradeOfferImpl> getTradeOffers() {
        return tradeOffers;
    }

    protected AbstractShop(UUID ownerId, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long,TradeOfferImpl> offers) {
        this.ownerId = ownerId;
        this.stock = stock.onChanged(this::onResourceChanged);
        this.paymentReceived = paymentReceived.onChanged(this::onResourceChanged);
        this.playerPending = playerPending.onChanged(this::onResourceChanged);
        this.reserved = reserved;
        reserved.values().forEach(store -> store.onChanged(this::onResourceChanged));
        this.tradeOffers = offers;

        index = new TradeOfferIndex(() -> tradeOffers);
    }

//    public static <T extends AbstractShop> T fromNBT(CompoundTag tag, ShopFactory<T> factory) {
//        if (!tag.contains("owner")) {
//            return null;
//        }
//        UUID id = UUID.fromString(tag.getString("owner"));
//        ResourceStoreImpl stock = ResourceStoreImpl.fromNBT(StoreType.STOCK, tag.getCompound("stock"));
//        ResourceStoreImpl paymentReceived = ResourceStoreImpl.fromNBT(StoreType.PAYMENT_RECEIVED, tag.getCompound("payment_received"));
//        ResourceStoreImpl playerPending = ResourceStoreImpl.fromNBT(StoreType.PLAYER_PENDING, tag.getCompound("player_pending"));
//        Map<UUID, ResourceStoreImpl> reserved = new Object2ObjectOpenHashMap<>();
//        CompoundTag reservedTag = tag.getCompound("reserved");
//        for (String key : reservedTag.getAllKeys()) {
//            reserved.put(UUID.fromString(key), ResourceStoreImpl.fromNBT(StoreType.RESERVED, reservedTag.getCompound(key)));
//        }
//
//        T shop = factory.createShop(id, stock, paymentReceived, playerPending, reserved);
//
//        ListTag offersTag = tag.getList("offers", Tag.TAG_COMPOUND);
//        for (Tag key : offersTag) {
//            if (key instanceof CompoundTag c) {
//                TradeOfferImpl offer = TradeOfferImpl.Serializer.fromNBT(shop, c);
//                shop.addExistingOffer(offer);
//            }
//        }
//
//        return shop;
//    }

//    final void addExistingOffer(TradeOfferImpl offer) {
//        // for adding offers deserialized from NBT
//        tradeOffers.put(offer.getOfferId(), offer);
//    }
//
//    public CompoundTag toNBT(Codec<? extends AbstractShop> codec, HolderLookup.Provider registryAccess) {
//        codec.encodeStart(registryAccess.createSerializationContext(NbtOps.INSTANCE), this);
//
//        return Util.make(new CompoundTag(), tag -> {
//            tag.putString("owner", ownerId.toString());
//            tag.put("stock", stock.toNBT());
//            tag.put("payment_received", paymentReceived.toNBT());
//            tag.put("player_pending", playerPending.toNBT());
//            tag.put("reserved", Util.make(new CompoundTag(), t ->
//                    reserved.forEach((id, store) -> {
//                        if (!store.getAllStored().isEmpty()) {
//                            t.put(id.toString(), store.toNBT());
//                        }
//                    }))
//            );
//            tag.put("offers", Util.make(new ListTag(), t ->
//                    tradeOffers.forEach((id, offer) -> t.add(TradeOfferImpl.Serializer.toNBT(offer))))
//            );
//        });
//    }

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
            needSave();

            // fire this before stock is ejected so any basket-reserved resources get moved back before ejection
            NeoForge.EVENT_BUS.post(new TradeOfferEvent.Withdrawn(offer));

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
    public Set<TradeOffer> getTradesOffering(TradeResourceKey resource) {
        return index.getTradesOffering(resource);
    }

    @Override
    public Collection<TradeOffer> getTradesAsking(TradeResourceKey resource) {
        return index.getTradesAsking(resource);
    }

    @Override
    public Optional<TradeOffer> addOffer(TradeResourceBundle offering, TradeResourceBundle asking) {
        if (tradeOffers.size() < FTBEconomyServerConfig.getMaxTradeOffers(ownerId)) {
            TradeOfferImpl offer = TradeOfferImpl.createForShop(this, offering, asking);
            TradeOfferEvent.Pre event = new TradeOfferEvent.Pre(offer);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                return Optional.empty();
            }
            tradeOffers.put(offer.getOfferId(), offer);
            needSave();
            NeoForge.EVENT_BUS.post(new TradeOfferEvent.Post(offer));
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
    public Map<UUID, ResourceStore> getReservedStore() {
        return Collections.unmodifiableMap(reserved);
    }

    @Override
    public boolean ejectUnusedStock() {
        return ejectStockIfNotOffered(stock.getAllStored().keySet());
    }

    private boolean ejectStockIfNotOffered(Collection<TradeResourceKey> resources) {
        boolean didWork = false;
        for (TradeResourceKey resource : resources) {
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

    protected Path getSavePath() {
        Path root = ShopManagerImpl.INSTANCE.getPath();
        Path subDir = Path.of(getSaveSubPath(), getLoaderId().toString() + ".snbt");

        return root.resolve(subDir);
    }

    protected abstract String getSaveSubPath();

    public abstract void tryDeliverPendingResources(MinecraftServer server);

    protected final void onResourceChanged(ResourceStoreImpl store, @Nullable TradeResourceKey key, long newAmount) {
        if (observingPlayers.containsKey(store.getStoreType())) {
            // sync changes to any players currently observing this resource store
            observingPlayers.get(store.getStoreType()).forEach(player ->
                    ResourceSyncTracker.INSTANCE.addPendingUpdate(player, store.getStoreType(), key, newAmount));
        }

        needSave();
    }

    protected final void needSave() {
        index.invalidate();
        needSave = true;
    }

    <T extends AbstractShop> void saveIfNeeded(T shop, Codec<T> codec, HolderLookup.Provider registryAccess) {
        if (needSave) {
            try {
                Tag tag = codec.encodeStart(registryAccess.createSerializationContext(NbtOps.INSTANCE), shop).getOrThrow();
                if (tag instanceof CompoundTag c) {
                    SNBT.tryWrite(getSavePath(), c);
                }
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
        reserved.values().forEach(ResourceStore::clear);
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
        T createShop(UUID ownerId, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved);
    }

}
