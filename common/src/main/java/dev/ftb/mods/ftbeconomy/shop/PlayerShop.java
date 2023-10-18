package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerShop implements Shop {
    private final UUID ownerId;
    private final ResourceStoreImpl stock;
    private final ResourceStoreImpl paymentReceived;
    private final ResourceStoreImpl playerPending;
    private final Map<UUID, ResourceStoreImpl> reserved;
    private final Map<UUID, TradeOfferImpl> tradeOffers;

    private Map<TradeResourceKey<?>, Set<TradeOffer>> offeringIndex;
    private Map<TradeResourceKey<?>, Set<TradeOffer>> askingIndex;

    public PlayerShop(UUID ownerId) {
        this.ownerId = ownerId;

        stock = new ResourceStoreImpl();
        paymentReceived = new ResourceStoreImpl();
        playerPending = new ResourceStoreImpl();
        reserved = new HashMap<>();
        tradeOffers = new HashMap<>();
    }

    private PlayerShop(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID,TradeOfferImpl> tradeOffers, Map<UUID, ResourceStoreImpl> reserved) {
        this.ownerId = ownerId;
        this.stock = stock;
        this.paymentReceived = paymentReceived;
        this.playerPending = playerPending;
        this.reserved = reserved;
        this.tradeOffers = tradeOffers;
    }

    public static PlayerShop fromNBT(CompoundTag tag) {
        if (!tag.hasUUID("owner")) {
            return null;
        }
        UUID id = tag.getUUID("owner");
        ResourceStoreImpl stock = ResourceStoreImpl.fromNBT(tag.getCompound("stock"));
        ResourceStoreImpl paymentReceived = ResourceStoreImpl.fromNBT(tag.getCompound("payment_received"));
        ResourceStoreImpl playerPending = ResourceStoreImpl.fromNBT(tag.getCompound("player_pending"));
        Map<UUID, TradeOfferImpl> tradeOffers = new HashMap<>();
        CompoundTag offersTag = tag.getCompound("offers");
        for (String key : offersTag.getAllKeys()) {
            tradeOffers.put(UUID.fromString(key), TradeOfferImpl.Serializer.fromNBT(offersTag.getCompound(key)));
        }
        Map<UUID, ResourceStoreImpl> reserved = new HashMap<>();
        CompoundTag reservedTag = tag.getCompound("reserved");
        for (String key : reservedTag.getAllKeys()) {
            reserved.put(UUID.fromString(key), ResourceStoreImpl.fromNBT(reservedTag.getCompound(key)));
        }

        return new PlayerShop(id, stock, paymentReceived, playerPending, tradeOffers, reserved);
    }

    public CompoundTag toNBT() {
        return Util.make(new CompoundTag(), tag -> {
            tag.putUUID("owner", ownerId);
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
            tag.put("offers", Util.make(new CompoundTag(), t ->
                    tradeOffers.forEach((id, offer) -> t.put(id.toString(), TradeOfferImpl.Serializer.toNBT(offer))))
            );
        });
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
        return Collections.unmodifiableSet((Set<? extends TradeOffer>) tradeOffers.values());
    }

    @Override
    public boolean withdrawOffer(TradeOffer offer, boolean ejectUnused) {
        if (tradeOffers.containsKey(offer.getOfferId())) {
            tradeOffers.remove(offer.getOfferId());
            invalidateIndexes();

            if (ejectUnused) {
                ejectIfNotOffered(offer.offering().getResources().stream()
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
    public TradeOffer addOffer(TradeResourceBundle offering, TradeResourceBundle asking) {
        if (tradeOffers.size() < FTBEconomyServerConfig.getMaxTradeOffers(ownerId)) {
            TradeOfferImpl offer = TradeOfferImpl.create(offering, asking);
            tradeOffers.put(offer.getOfferId(), offer);
            invalidateIndexes();
            return offer;
        }

        return null;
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
        return reserved.computeIfAbsent(playerId, k -> new ResourceStoreImpl());
    }

    @Override
    public boolean ejectUnusedStock() {
        return ejectIfNotOffered(stock.getAllStored().keySet());
    }

    private boolean ejectIfNotOffered(Collection<TradeResourceKey<?>> resources) {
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
        offeringIndex = new HashMap<>();
        askingIndex = new HashMap<>();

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
}
