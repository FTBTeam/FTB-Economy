package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServerShopImpl extends AbstractShop implements ServerShop {
    public static final String SERVER_PATH = "server";

    private final List<RestockRule> restockRules;
    private final Object2LongMap<TradeResourceKey> lastRestock = new Object2LongOpenHashMap<>();

    public static final Codec<ServerShopImpl> CODEC = RecordCodecBuilder.create(
            builder -> baseShopFields(builder).and(builder.group(
                    RestockRule.CODEC.listOf().fieldOf("restock_rules").forGetter(s -> s.restockRules),
                    Codec.STRING.fieldOf("display_name").forGetter(AbstractShop::getDisplayName)
            )).apply(builder, ServerShopImpl::new)
    );

    public ServerShopImpl(UUID ownerId) {
        super(ownerId);

        this.restockRules = new ArrayList<>();
    }

    private ServerShopImpl(UUID ownerId, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long,TradeOfferImpl> offers, List<RestockRule> restockRules, String displayName) {
        super(ownerId, stock, paymentReceived, playerPending, reserved, offers);

        this.restockRules = new ArrayList<>(restockRules);
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public void setDisplayName(String displayName) {
        ShopManagerImpl.INSTANCE.updateServerShopName(this, this.displayName, displayName);
        this.displayName = displayName;
    }

    @Override
    public boolean isServerShop() {
        return true;
    }

    @Override
    protected String getSaveSubPath() {
        return SERVER_PATH;
    }

    @Override
    public void tryDeliverPendingResources(MinecraftServer server) {
        // Server shops don't have a player to deliver to, so anything which turns up in player-pending
        // (which doesn't normally happen) just gets moved into payment-received for extraction
        ResourceStore pending = getPlayerPendingStore();
        ResourceStore received = getPaymentReceivedStore();
        pending.getAllStored().forEach((key, amount) ->
                pending.moveResources(received, key.createShipment(amount))
        );
    }

    public void runRestockRules() {
        ResourceStore stock = getStock();
        long now = Util.getEpochMillis();

        restockRules.forEach(rule -> {
            TradeResourceKey key = rule.key();
            long stored = stock.getStoredAmount(key);
            if (stored < rule.maxAmount() && lastRestock.getLong(key) < now - rule.interval()) {
                stock.adjustStock(key, Math.min(rule.amount(), rule.maxAmount() - stored));
                lastRestock.put(key, now);
            }
        });
    }

    public static ServerShopImpl fromNBT(CompoundTag tag, HolderLookup.Provider registryAccess) {
        return CODEC.parse(registryAccess.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
//        ServerShopImpl shop = AbstractShop.fromNBT(tag, ServerShopImpl::new);
//
//        if (shop != null) {
//            tag.getList("restock_rules", Tag.TAG_COMPOUND).forEach(el -> {
//                if (el instanceof CompoundTag c) {
//                    RestockRule.fromNBT(c).ifPresentOrElse(rule -> {
//                        shop.restockRules.add(rule);
//                        shop.lastRestock.put(rule.key(), c.getLong("last_restock"));
//                    }, () -> FTBEconomy.LOGGER.error("failed to deserialize restock rule for server shop {}", shop.getOwnerId()));
//                }
//            });
//            shop.setDisplayName(tag.getString("display_name"));
//        }
//
//        return shop;
    }

    public Tag toNBT(HolderLookup.Provider registryAccess) {
        return CODEC.encodeStart(registryAccess.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow();

//        CompoundTag tag = super.toNBT();
//
//        tag.put("restock_rules", Util.make(new ListTag(), list ->
//                restockRules.forEach(rule ->
//                        list.add(Util.make(rule.toNBT(), t -> {
//                            if (lastRestock.containsKey(rule.key())) {
//                                t.putLong("last_restock", lastRestock.getLong(rule.key()));
//                            }
//                        }))
//                )
//        ));
//        tag.putString("display_name", displayName);
//
//        return tag;
    }

    public void onDeleted() {
        try {
            Files.delete(getSavePath());
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't delete server shop file {}: {}", getSavePath(), e.getMessage());
        }
    }
}
