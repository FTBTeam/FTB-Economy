package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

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

        this.serverShopFields = new ServerShopFields(new HashMap<>(), shortName);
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

        serverShopFields.restockRules.values().forEach(rule -> {
            if (!rule.isEmpty()) {
                TradeResource resource = rule.resource();
                long stored = stock.getStoredAmount(resource);
                long intervalMs = rule.interval() * 50;
                if (lastRestock.getLong(resource) < now - intervalMs) {
                    if (stored < rule.targetAmount()) {
                        stock.adjustStock(resource, Math.min(rule.adjustment(), rule.targetAmount() - stored));
                        lastRestock.put(resource, now);
                    } else if (stored > rule.targetAmount() && rule.allowAdjustDown()) {
                        stock.adjustStock(resource, Math.max(-rule.adjustment(), rule.targetAmount() - stored));
                        lastRestock.put(resource, now);
                    }
                }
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

    @Override
    public Collection<RestockRule> getRestockRules() {
        return serverShopFields.restockRules.values();
    }

    @Override
    public boolean addOrUpdateRestockRule(RestockRule rule) {
        var prev = serverShopFields.restockRules.put(rule.resource(), rule);
        if (prev == null || !prev.equals(rule)) {
            needSave();
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteRestockRule(TradeResource key) {
        if (serverShopFields.restockRules.remove(key) != null) {
            needSave();
            return true;
        }
        return false;
    }

    private record ServerShopFields(Map<TradeResource, RestockRule> restockRules, String shortName) {
        public static final Codec<ServerShopFields> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                RestockRule.CODEC.listOf().fieldOf("restock_rules").forGetter(ServerShopFields::rulesList),
                Codec.STRING.fieldOf("short_name").forGetter(ServerShopFields::shortName)
        ).apply(builder, ServerShopFields::create));

        public static ServerShopFields create(List<RestockRule> rules, String shortName) {
            Map<TradeResource, RestockRule> map = new HashMap<>();
            rules.forEach(rule -> map.put(rule.resource(), rule));
            return new ServerShopFields(map, shortName);
        }

        private List<RestockRule> rulesList() {
            return new ArrayList<>(restockRules.values());
        }

        public ServerShopFields deepCopy() {
            return new ServerShopFields(new HashMap<>(restockRules), shortName);
        }
    }
}
