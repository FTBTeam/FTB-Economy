package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler.TransferContext;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.net.SyncBasketMessage;
import dev.ftb.mods.ftbeconomy.resource.InfiniteResourceStore;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class PurchasingAgentImpl implements PurchasingAgent, FileLoader.Identifiable<UUID> {
    public static final String AGENT_PATH = "baskets";

    private final UUID buyerID;
    private Component lastProblem = Component.empty();

    private final Map<TradeOffer, BasketEntry> shoppingBasket = new Object2ObjectOpenHashMap<>();
    private boolean needSave;

    public PurchasingAgentImpl(UUID buyerID) {
        this.buyerID = buyerID;
    }

    @Override
    public UUID getBuyerID() {
        return buyerID;
    }

    @Override
    public Map<TradeOffer, PurchasingAgent.BasketEntry> getShoppingBasket() {
        return Collections.unmodifiableMap(shoppingBasket);
    }

    @Override
    public Map<TradeOffer, BasketEntry> getShoppingBasket(UUID shopId) {
        return shoppingBasket.entrySet().stream()
                .filter(e -> e.getKey().getShopId().equals(shopId))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public boolean addToBasket(TradeOffer offer, int units) {
        if (units == 0) {
            return failed("ftbeconomy.message.basket.basket.zero_units");
        }

        Shop sellerShop = offer.getShop();
        PlayerShop buyerShop = FTBEconomyAPI.api().getPlayerShop(buyerID);

        long now = Util.getEpochMillis();
        BasketEntry existing = shoppingBasket.getOrDefault(offer, new BasketEntry(now, 0));

        int actualUnits = Math.min(units, Integer.MAX_VALUE - existing.units());
        if (actualUnits == 0) {
            return failed("ftbeconomy.message.basket.basket_full");
        }

        ServerPlayer buyer = getBuyingPlayer();  // might be null if player is offline

        // Verify the buyer can afford to pay, either directly from their person, or from their stock
        // Note: we don't take resources from the buyer yet; not until they actually try to buy the offer
        // But this prevents them reserving possibly large amounts of stock that they can't afford to buy
        TradeResourceBundle asking = offer.asking().multipleOf(actualUnits + existing.units());
        Map<TradeResource,Long> toCheck = asking.getResourcesAsMap();

        // first see what we can extract directly from the player
        Map<TradeResource,TransferContext> fromPlayer = toTakeFromPlayer(buyer, asking);
        fromPlayer.forEach((key, ctx) ->
                toCheck.put(key, Math.max(0, toCheck.getOrDefault(key, 0L) - ctx.transferred()))
        );
        toCheck.values().removeIf(v -> v == 0L);

        if (!toCheck.values().stream().allMatch(v -> v == 0L)) {
            // player offline or couldn't supply everything; see if we can get what we need from their stock
            ResourceStore stock = buyerShop.getStock();
            toCheck.replaceAll((key, amount) -> Math.max(0L, amount - stock.getStoredAmount(key)));
        }

        if (!toCheck.values().stream().allMatch(v -> v == 0L)) {
            // buyer can't cover it, oh well
            return failed("ftbeconomy.message.basket.buyer_not_enough");
        }

        ResourceStore sourceStore = offer.areOfferedResourcesInfinite() ? InfiniteResourceStore.INSTANCE : sellerShop.getStock();
        if (!sourceStore.moveResources(sellerShop.getReservedStore(buyerID), offer.offering().multipleOf(actualUnits))) {
            // attempt to move items from seller's stock to seller's reserved-for-player
            return failed("ftbeconomy.message.basket.seller_not_enough");
        }

        // all good; update the basket
        shoppingBasket.put(offer, existing.add(now, actualUnits));

        needSave = true;

        return true;
    }

    @Override
    public boolean removeFromBasket(TradeOffer offer, int units) {
        BasketEntry entry = shoppingBasket.get(offer);

        if (entry == null) {
            return failed("ftbeconomy.message.basket.not_in_basket");
        }

        int toRemove = Math.min(units, entry.units());
        ResourceStore stock = offer.areOfferedResourcesInfinite() ? InfiniteResourceStore.INSTANCE : offer.getShop().getStock();
        ResourceStore reserved = offer.getShop().getReservedStore(buyerID);
        if (!reserved.moveResources(stock, offer.offering(), toRemove)) {
            // TODO better failure handling here
            return failed("ftbeconomy.message.basket.cannot_move_resources");
        }
        if (toRemove == entry.units()) {
            shoppingBasket.remove(offer);
        } else {
            shoppingBasket.put(offer, new BasketEntry(Util.getEpochMillis(), entry.units() - toRemove));
        }

        needSave = true;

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
            ResourceStore stock = offer.areOfferedResourcesInfinite() ? InfiniteResourceStore.INSTANCE : offer.getShop().getStock();
            ResourceStore reserved = offer.getShop().getReservedStore(buyerID);

            // TODO it's possible for this to fail: stock could be too full, or reserved was somehow interfered with
            //      decide how to handle cases where the reserved can't be moved back to stock successfully
            if (reserved.moveResources(stock, offer.offering(), entry.units())) {
                toRemove.add(offer);
            }
        });

        if (!toRemove.isEmpty()) {
            toRemove.forEach(shoppingBasket::remove);
            needSave = true;
        }
    }

    @Override
    public PurchaseResult completePurchase(UUID shopId, boolean directToPlayer) {
        ServerPlayer buyer = getBuyingPlayer();
        PlayerShop buyerShop = FTBEconomyAPI.api().getPlayerShop(buyerID);
        SourcesAndSinks sourcesAndSinks = FTBEconomyAPI.api().sourcesAndSinks();

        MutableInt triedCount = new MutableInt(0);
        MutableInt successCount = new MutableInt(0);

        Set<TradeOffer> toRemove = new HashSet<>();

        shoppingBasket.forEach((offer, entry) -> {
            if (offer.getShopId().equals(shopId)) {
                triedCount.increment();

                TradeResourceBundle asking = offer.asking().multipleOf(entry.units());
                Map<TradeResource,Long> resourcesNeeded = asking.getResourcesAsMap();

                // figure out what we can take from the buying player directly (assuming they're online)
                // don't extract it just yet, though (see below)
                Map<TradeResource, TransferContext> fromPlayer = toTakeFromPlayer(buyer, asking);
                fromPlayer.forEach((key, ctx) ->
                        resourcesNeeded.put(key, Math.max(0, resourcesNeeded.getOrDefault(key, 0L) - ctx.transferred()))
                );
                resourcesNeeded.values().removeIf(v -> v == 0L);
                // what's left in resourcesNeeded now has to be found from the buyer's stock

                Shop sellerShop = offer.getShop();
                ResourceSource buyerStock = Transactable.start(sourcesAndSinks.shopStockSource(buyerShop));
                ResourceSource sellerReserved = Transactable.start(sourcesAndSinks.shopReservedSource(sellerShop, buyerID));
                ResourceSink sellerReceived = Transactable.start(sellerShop.isServerShop() ?
                        sourcesAndSinks.shopStockSink(sellerShop) :
                        sourcesAndSinks.shopPaymentReceivedSink(sellerShop)
                );
                ResourceSink buyerPending = Transactable.start(directToPlayer ?
                        sourcesAndSinks.shopPlayerPendingSink(buyerShop) :
                        sourcesAndSinks.shopPaymentReceivedSink(buyerShop)
                );

                TradeResourceBundle extractBundle = new TradeResourceBundleImpl(
                        resourcesNeeded.entrySet().stream()
                                .map(e -> e.getKey().createShipment(e.getValue()))
                                .collect(Collectors.toList())
                );
                TradeResourceBundle insertBundle = offer.offering().multipleOf(entry.units());

                boolean isOK = buyerStock.extractResources(extractBundle)
                        && sellerReceived.insertResources(asking)
                        && sellerReserved.extractResources(insertBundle)
                        && buyerPending.insertResources(insertBundle);

                if (isOK) {
                    // extract any resources from the player that we checked for earlier
                    fromPlayer.values().forEach(TransferContext::apply);

                    toRemove.add(offer);
                    successCount.increment();
                }

                List.of(buyerStock, buyerPending, sellerReceived, sellerReserved)
                        .forEach(t -> t.endTransaction(isOK));
            }
        });

        if (!toRemove.isEmpty()) {
            toRemove.forEach(shoppingBasket::remove);
            needSave = true;
        }

        return new PurchaseResult(triedCount.intValue(), successCount.intValue());
    }

    @Override
    public void expireShoppingBasket(long now) {
        if (FTBEconomyServerConfig.getBasketTimeout() > 0) {
            Set<TradeOffer> toRemove = new HashSet<>();
            shoppingBasket.forEach((offer, entry) -> {
                if (now - entry.timeAdded() > FTBEconomyServerConfig.getBasketTimeout()) {
                    toRemove.add(offer);
                }
            });
            boolean changed = false;
            for (TradeOffer offer : toRemove) {
                if (removeFromBasket(offer)) {
                    changed = true;
                }
            }
            if (changed) {
                ServerPlayer player = getBuyingPlayer();
                if (player != null) {
                    SyncBasketMessage.syncTo(player, Component.translatable("ftbeconomy.message.basket.expired"));
                }
            }
        }
    }

    @Nullable
    private ServerPlayer getBuyingPlayer() {
        return FTBEconomyAPIImpl.INSTANCE.getServer()
                .map(s -> s.getPlayerList().getPlayer(buyerID))
                .orElse(null);
    }

    private Map<TradeResource,TransferContext> toTakeFromPlayer(@Nullable ServerPlayer buyer, TradeResourceBundle bundle) {
        Map<TradeResource,TransferContext> toTake = new Object2ObjectOpenHashMap<>();
        for (Shipment shipment : bundle.shipments()) {
            TransferContext ctx = shipment.extractFromPlayer(buyer, buyerID);
            if (ctx.successful() && ctx.transferred() > 0) {
                toTake.put(shipment.resource(), ctx);
            }
        }
        return toTake;
    }

    private boolean failed(String key, Object... args) {
        lastProblem = Component.translatable(key, args);
        return false;
    }

    public void saveIfNeeded() {
        if (needSave) {
            Path root = ShopManagerImpl.INSTANCE.getPath();
            Path subDir = Path.of(AGENT_PATH, getLoaderId().toString() + ".snbt");
            Path savePath = root.resolve(subDir);

            if (shoppingBasket.isEmpty()) {
                try {
                    FileUtils.delete(savePath.toFile());
                } catch (IOException e) {
                    FTBEconomy.LOGGER.error("can't delete shopping basket file {}: {}", savePath, e.getMessage());
                }
            } else {
                try {
                    SNBT.tryWrite(savePath, toNBT());
                } catch (IOException e) {
                    FTBEconomy.LOGGER.error("can't write shopping basket file {}: {}", savePath, e.getMessage());
                }
            }
            needSave = false;
        }
    }

    private CompoundTag toNBT() {
        return Util.make(new CompoundTag(), tag -> {
            tag.putString("owner_id", buyerID.toString());
            ListTag list = new ListTag();
            shoppingBasket.forEach((offer, entry) -> {
                CompoundTag el = new CompoundTag();
                el.putLong("offer_id", offer.getOfferId());
                el.putInt("units", entry.units());
                el.putLong("added", entry.timeAdded());
                list.add(el);
            });
            tag.put("basket", list);
        });
    }

    public static PurchasingAgentImpl fromNBT(CompoundTag tag, HolderLookup.Provider registryAccess) {
        UUID ownerId = UUID.fromString(tag.getString("owner_id"));
        PurchasingAgentImpl agent = new PurchasingAgentImpl(ownerId);

        FTBEconomyAPI.api().getShopManager().getPlayerShop(ownerId).ifPresent(shop -> {
            tag.getList("basket", Tag.TAG_COMPOUND).forEach(el -> {
                if (el instanceof CompoundTag c) {
                    long offerId = c.getLong("offer_id");
                    ShopManagerImpl.INSTANCE.getOfferById(offerId).ifPresentOrElse(offer -> {
                        BasketEntry entry = new BasketEntry(c.getLong("added"), c.getInt("units"));
                        agent.shoppingBasket.put(offer, entry);
                    }, () -> FTBEconomy.LOGGER.error("unknown offer ID {} in shopping basket file {}: ", offerId, ownerId));
                }
            });
        });

        return agent;
    }

    @Override
    public UUID getLoaderId() {
        return buyerID;
    }
}
