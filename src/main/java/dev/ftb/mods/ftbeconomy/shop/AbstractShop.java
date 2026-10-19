package dev.ftb.mods.ftbeconomy.shop;

import com.google.common.base.Preconditions;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.event.TradeOfferEvent;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.resource.ResourceSyncTracker;
import dev.ftb.mods.ftbeconomy.util.CodecUtil;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractShop implements Shop, FileLoader.Identifiable<UUID> {
    public static final Component UNKNOWN_NAME = Component.literal("<unknown>").withStyle(ChatFormatting.ITALIC);

    private final UUID ownerId;
    private final ResourceStore stock;
    private final ResourceStore paymentReceived;
    private final ResourceStore playerPending;
    private final Map<UUID, ResourceStore> reserved;
    private final Map<Long, TradeOfferImpl> tradeOffers;
    private final TradeOfferIndex index;
    private final Map<StoreType, Set<ServerPlayer>> observingPlayers = new EnumMap<>(StoreType.class);
    private boolean needSave;

    protected Component displayName;

    private static final Codec<Map<UUID, ResourceStore>> RESERVED_MAP_CODEC
            = Codec.unboundedMap(UUIDUtil.STRING_CODEC, ResourceStoreImpl.CODEC).xmap(HashMap::new, Function.identity());
    private static final Codec<Map<Long, TradeOfferImpl>> OFFERS_CODEC
            = Codec.unboundedMap(CodecUtil.stringable(Long::parseLong), TradeOfferImpl.CODEC).xmap(HashMap::new, Function.identity());

    protected static <T extends AbstractShop> Products.P7<RecordCodecBuilder.Mu<T>, UUID, Component, ResourceStore, ResourceStore, ResourceStore, Map<UUID,ResourceStore>, Map<Long,TradeOfferImpl>> baseShopFields(RecordCodecBuilder.Instance<T> pInstance) {
        return pInstance.group(
                UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(AbstractShop::getOwnerId),
                ComponentSerialization.CODEC.fieldOf("display_name").forGetter(AbstractShop::getDisplayName),
                ResourceStoreImpl.CODEC.fieldOf("stock").forGetter(AbstractShop::getStock),
                ResourceStoreImpl.CODEC.fieldOf("payment_received").forGetter(AbstractShop::getPaymentReceivedStore),
                ResourceStoreImpl.CODEC.fieldOf("player_pending").forGetter(AbstractShop::getPlayerPendingStore),
                RESERVED_MAP_CODEC.fieldOf("reserved").forGetter(AbstractShop::getReservedStore),
                OFFERS_CODEC.fieldOf("offers").forGetter(AbstractShop::getTradeOffers)
        );
    }

    protected AbstractShop(UUID ownerId, Component displayName) {
        this(ownerId,
                displayName,
                new ResourceStoreImpl(StoreType.STOCK),
                new ResourceStoreImpl(StoreType.PAYMENT_RECEIVED),
                new ResourceStoreImpl(StoreType.PLAYER_PENDING),
                new Object2ObjectOpenHashMap<>(),
                new HashMap<>()
        );
    }

    protected AbstractShop(UUID ownerId, Component displayName, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long,TradeOfferImpl> offers) {
        this.ownerId = ownerId;
        this.stock = stock.onChanged(this::onResourceChanged);
        this.paymentReceived = paymentReceived.onChanged(this::onResourceChanged);
        this.playerPending = playerPending.onChanged(this::onResourceChanged);
        this.reserved = reserved;
        reserved.values().forEach(store -> store.onChanged(this::onResourceChanged));
        this.tradeOffers = new HashMap<>(offers);
        this.displayName = displayName;

        index = new TradeOfferIndex(() -> tradeOffers);
        tradeOffers.values().forEach(offer -> offer.setShopId(ownerId));
    }

    protected Map<Long, TradeOfferImpl> getTradeOffers() {
        return tradeOffers;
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
    public Component getDisplayName() {
        return displayName;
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
                ejectStockIfNotOffered(offer.offering().shipments().stream()
                        .map(Shipment::resource)
                        .collect(Collectors.toList())
                );
            }

            return true;
        }
        return false;
    }

    @Override
    public Set<TradeOffer> getTradesOffering(TradeResource resource) {
        return index.getTradesOffering(resource);
    }

    @Override
    public Collection<TradeOffer> getTradesAsking(TradeResource resource) {
        return index.getTradesAsking(resource);
    }

    @Override
    public Optional<TradeOffer> addOffer(TradeResourceBundle offering, TradeResourceBundle asking, boolean infiniteOfferedResources) {
        Preconditions.checkState(!infiniteOfferedResources || this.isServerShop(),
                "infinite offers can only be added to server shops!");

        if (tradeOffers.size() < FTBEconomyServerConfig.getMaxTradeOffers(ownerId)) {
            TradeOfferImpl offer = TradeOfferImpl.createForShop(this, offering, asking, infiniteOfferedResources);
            TradeOfferEvent.BeforeAdd event = new TradeOfferEvent.BeforeAdd(offer);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                return Optional.empty();
            }
            tradeOffers.put(offer.getOfferId(), offer);
            needSave();
            NeoForge.EVENT_BUS.post(new TradeOfferEvent.AfterAdd(offer));
            return Optional.of(offer);
        }

        return Optional.empty();
    }

    @Override
    public boolean updateOffer(TradeOffer offer) {
        if (tradeOffers.containsKey(offer.getOfferId())) {
            tradeOffers.put(offer.getOfferId(), TradeOfferImpl.copyOf(offer));
            needSave();
            NeoForge.EVENT_BUS.post(new TradeOfferEvent.AfterUpdate(offer));
            return true;
        }
        return false;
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

    private boolean ejectStockIfNotOffered(Collection<TradeResource> resources) {
        boolean didWork = false;
        for (TradeResource resource : resources) {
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

    protected final void onResourceChanged(ResourceStoreImpl store, @Nullable TradeResource key, long newAmount) {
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

    @Override
    public void clearAll() {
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
}
