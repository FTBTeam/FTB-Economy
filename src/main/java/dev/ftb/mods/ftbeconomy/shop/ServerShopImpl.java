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
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServerShopImpl extends AbstractShop implements ServerShop {
    public static final String SERVER_PATH = "server";

    public static final Codec<ServerShopImpl> CODEC = RecordCodecBuilder.create(
            builder -> baseShopFields(builder).and(
                    ServerShopFields.CODEC.fieldOf("server").forGetter(s -> s.serverShopFields)
            ).apply(builder, ServerShopImpl::new)
    );

    private final ServerShopFields serverShopFields;
    private final Object2LongMap<TradeResource> lastRestock = new Object2LongOpenHashMap<>();

    ServerShopImpl(UUID ownerId, String shortName, Component displayName) {
        super(ownerId, displayName);

        this.serverShopFields = new ServerShopFields(new ArrayList<>(), shortName);
    }

    private ServerShopImpl(UUID ownerId, Component displayName, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long,TradeOfferImpl> offers, ServerShopFields serverShopFields) {
        super(ownerId, displayName, stock, paymentReceived, playerPending, reserved, offers);

        this.serverShopFields = serverShopFields.deepCopy();
    }

    @Override
    public Component getDisplayName() {
        return displayName;
    }

    @Override
    public String getShortName() {
        return serverShopFields.shortName();
    }

    @Override
    public void setDisplayName(Component displayName) {
        this.displayName = displayName;
        needSave();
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

        serverShopFields.restockRules.forEach(rule -> {
            TradeResource key = rule.key();
            long stored = stock.getStoredAmount(key);
            if (stored < rule.maxAmount() && lastRestock.getLong(key) < now - rule.interval()) {
                stock.adjustStock(key, Math.min(rule.amount(), rule.maxAmount() - stored));
                lastRestock.put(key, now);
            }
        });
    }

    public void onDeleted() {
        try {
            Files.delete(getSavePath());
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't delete server shop file {}: {}", getSavePath(), e.getMessage());
        }
    }

    private record ServerShopFields(List<RestockRule> restockRules, String shortName) {
        public static final Codec<ServerShopFields> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                RestockRule.CODEC.listOf().fieldOf("restock_rules").forGetter(ServerShopFields::restockRules),
                Codec.STRING.fieldOf("short_name").forGetter(ServerShopFields::shortName)
        ).apply(builder, ServerShopFields::new));
        public ServerShopFields deepCopy() {
            return new ServerShopFields(new ArrayList<>(restockRules), shortName);
        }

    }
}
