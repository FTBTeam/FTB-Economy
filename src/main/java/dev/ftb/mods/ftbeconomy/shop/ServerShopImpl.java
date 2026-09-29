package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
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
    private final Object2LongMap<TradeResource> lastRestock = new Object2LongOpenHashMap<>();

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
            TradeResource key = rule.key();
            long stored = stock.getStoredAmount(key);
            if (stored < rule.maxAmount() && lastRestock.getLong(key) < now - rule.interval()) {
                stock.adjustStock(key, Math.min(rule.amount(), rule.maxAmount() - stored));
                lastRestock.put(key, now);
            }
        });
    }

    public static ServerShopImpl fromNBT(CompoundTag tag, HolderLookup.Provider registryAccess) {
        return CODEC.parse(registryAccess.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
    }

    public void onDeleted() {
        try {
            Files.delete(getSavePath());
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't delete server shop file {}: {}", getSavePath(), e.getMessage());
        }
    }
}
