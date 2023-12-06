package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler.TransferContext;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class PurchasingAgentImpl implements PurchasingAgent {
    private final UUID buyerID;
    private Component lastProblem = Component.empty();

    private final Map<TradeOffer, BasketEntry> shoppingBasket = new Object2ObjectOpenHashMap<>();

    public UUID getBuyerID() {
        return buyerID;
    }

    public PurchasingAgentImpl(UUID buyerID) {
        this.buyerID = buyerID;
    }

    @Override
    public Map<? extends TradeOffer, PurchasingAgent.BasketEntry> getShoppingBasket() {
        return Collections.unmodifiableMap(shoppingBasket);
    }

    @Override
    public boolean addToBasket(TradeOffer offer, int units) {
        if (units == 0) {
            return failed("ftbeconomy.message.basket.basket.zero_units");
        }

        Shop sellerShop = offer.getShop();

        long now = System.currentTimeMillis();
        BasketEntry existing = shoppingBasket.getOrDefault(offer, new BasketEntry(now, 0));

        int actualUnits = Math.min(units, Integer.MAX_VALUE - existing.units());
        if (actualUnits == 0) {
            return failed("ftbeconomy.message.basket.basket_full");
        }

        ServerPlayer buyer = getBuyingPlayer();

        // Verify the buyer can afford to pay, either directly from their person, or from their stock
        // Note: we don't take resources from the buyer yet; not until they actually try to buy the offer
        // But this prevents them reserving possibly large amounts of stock that they can't afford to buy
        TradeResourceBundle asking = offer.asking().multipleOf(actualUnits + existing.units());
        Map<TradeResourceKey<?>,Long> toCheck = asking.getResourcesAsMap();

        // first see what we can extract directly from the player
        Map<TradeResourceKey<?>,TransferContext> fromPlayer = toTakeFromPlayer(buyer, asking);
        fromPlayer.forEach((key, ctx) ->
                toCheck.put(key, Math.max(0, toCheck.getOrDefault(key, 0L) - ctx.transferred()))
        );
        toCheck.values().removeIf(v -> v == 0L);

        if (!toCheck.values().stream().allMatch(v -> v == 0L)) {
            // player offline or couldn't supply everything; see if we can get what we need from their stock
            ResourceStore stock = FTBEconomyAPI.api().getOrCreatePlayerShop(buyerID).getStock();
            toCheck.replaceAll((key, amount) -> Math.max(0L, amount - stock.getStoredAmount(key)));
        }

        if (!toCheck.values().stream().allMatch(v -> v == 0L)) {
            // buyer can't cover it, oh well
            return failed("ftbeconomy.message.basket.buyer_not_enough");
        }

        // attempt to move items from seller's stock to seller's reserved-for-player
        if (!sellerShop.getStock().moveResources(sellerShop.getReservedStore(buyerID), offer.offering().multipleOf(actualUnits))) {
            return failed("ftbeconomy.message.basket.seller_not_enough");
        }

        // all good; update the basket
        shoppingBasket.put(offer, existing.add(now, actualUnits));

        return true;
    }

    @Override
    public boolean removeFromBasket(TradeOffer offer, int units) {
        BasketEntry entry = shoppingBasket.get(offer);

        if (entry == null) {
            return failed("ftbeconomy.message.basket.not_in_basket");
        }

        int toRemove = Math.min(units, entry.units());
        ResourceStore stock = offer.getShop().getStock();
        ResourceStore reserved = offer.getShop().getReservedStore(buyerID);
        if (!reserved.moveResources(stock, offer.offering(), toRemove)) {
            // TODO better failure handling here
            return failed("ftbeconomy.message.basket.cannot_move_resources");
        }
        if (toRemove == entry.units()) {
            shoppingBasket.remove(offer);
        } else {
            shoppingBasket.put(offer, new BasketEntry(System.currentTimeMillis(), entry.units() - toRemove));
        }

        return true;
    }

    @Override
    public Component getLastProblem() {
        return lastProblem;
    }

    @Override
    public void clearBasket() {
        Set<TradeOffer> toRemove = new HashSet<>();

        shoppingBasket.forEach((offer, entry) -> {
            ResourceStore stock = offer.getShop().getStock();
            ResourceStore reserved = offer.getShop().getReservedStore(buyerID);

            // TODO it's possible for this fail: stock could be too full, or reserved was somehow interfered with
            //      decide how to handle cases where the reserved can't be moved back to stock successfully
            if (reserved.moveResources(stock, offer.offering(), entry.units())) {
                toRemove.add(offer);
            }
        });

        toRemove.forEach(shoppingBasket::remove);
    }

    @Override
    public int completePurchase() {
        ServerPlayer buyer = getBuyingPlayer();
        SourcesAndSinks sourcesAndSinks = FTBEconomyAPI.api().sourcesAndSinks();

        MutableInt successCount = new MutableInt(0);

        Set<TradeOffer> toRemove = new HashSet<>();

        shoppingBasket.forEach((offer, entry) -> {
            TradeResourceBundle asking = offer.asking().multipleOf(entry.units());
            Map<TradeResourceKey<?>,Long> resourcesNeeded = asking.getResourcesAsMap();

            // figure out what we can take from the player directly (assuming they're online)
            // don't extract it just yet, though (see below)
            Map<TradeResourceKey<?>,TransferContext> fromPlayer = toTakeFromPlayer(buyer, asking);
            fromPlayer.forEach((key, ctx) ->
                    resourcesNeeded.put(key, Math.max(0, resourcesNeeded.getOrDefault(key, 0L) - ctx.transferred()))
            );
            resourcesNeeded.values().removeIf(v -> v == 0L);
            // what's left in resourcesNeeded now has to be found from the buyer's stock

            UUID sellerId = offer.getShop().getOwnerId();

            ResourceSource buyerStock = Transactable.start(sourcesAndSinks.shopStockSource(buyerID));
            ResourceSource sellerReserved = Transactable.start(sourcesAndSinks.shopReservedSource(sellerId, buyerID));
            ResourceSink sellerReceived = Transactable.start(sourcesAndSinks.shopPaymentReceivedSink(sellerId));
            ResourceSink buyerPending = Transactable.start(sourcesAndSinks.shopPlayerPendingSink(buyerID));

            TradeResourceBundle extractBundle = new TradeResourceBundleImpl(
                    resourcesNeeded.entrySet().stream()
                    .map(e -> e.getKey().createShipment(e.getValue()))
                    .collect(Collectors.toList())
            );
            TradeResourceBundle insertBundle = offer.offering().multipleOf(entry.units());

            boolean success = buyerStock.extractResources(extractBundle)
                && sellerReceived.insertResources(extractBundle)
                && sellerReserved.extractResources(insertBundle)
                && buyerPending.insertResources(insertBundle);

            if (success) {
                // extract any resources from the player that we checked for earlier
                fromPlayer.values().forEach(TransferContext::apply);

                toRemove.add(offer);
                successCount.increment();
            }

            List.of(buyerStock, buyerPending, sellerReceived, sellerReserved)
                    .forEach(t -> t.endTransaction(success));
        });

        toRemove.forEach(shoppingBasket::remove);

        return successCount.intValue();
    }

    @Nullable
    private ServerPlayer getBuyingPlayer() {
        return FTBEconomyAPIImpl.INSTANCE.getServer()
                .map(s -> s.getPlayerList().getPlayer(buyerID))
                .orElse(null);
    }

    private Map<TradeResourceKey<?>,TransferContext> toTakeFromPlayer(@Nullable ServerPlayer buyer, TradeResourceBundle bundle) {
        Map<TradeResourceKey<?>,TransferContext> toTake = new Object2ObjectOpenHashMap<>();
        for (Shipment<?> shipment : bundle.getResources()) {
            TransferContext ctx = shipment.extractFromPlayer(buyer, buyerID);
            if (ctx.successful() && ctx.transferred() > 0) {
                toTake.put(shipment.key(), ctx);
            }
        }
        return toTake;
    }

    public static void writeBasket(FriendlyByteBuf buf, Map<? extends TradeOffer, BasketEntry> basket) {
        buf.writeMap(basket, TradeOfferImpl.Serializer::toNetwork, (b, e) -> e.toNetwork(b));
    }

    public static Map<? extends TradeOffer, BasketEntry> readBasket(FriendlyByteBuf buf) {
        return buf.readMap(TradeOfferImpl.Serializer::fromNetwork, BasketEntry::fromNetwork);
    }

    private boolean failed(String key, Object... args) {
        lastProblem = Component.translatable(key, args);
        return false;
    }

}
