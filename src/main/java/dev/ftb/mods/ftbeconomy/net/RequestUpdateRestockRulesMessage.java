package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Sent by client after restock rules have been edited by GUI
 *
 * @param updated rules to update or add
 * @param deleted rules to delete (keyed by trade resource)
 */
public record RequestUpdateRestockRulesMessage(Collection<RestockRule> updated, Collection<TradeResource> deleted) implements CustomPacketPayload {
    public static final Type<RequestUpdateRestockRulesMessage> TYPE = new Type<>(FTBEconomyAPI.id("request_update_restock_rules"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestUpdateRestockRulesMessage> STREAM_CODEC = StreamCodec.composite(
            RestockRule.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), RequestUpdateRestockRulesMessage::updated,
            TradeResource.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), RequestUpdateRestockRulesMessage::deleted,
            RequestUpdateRestockRulesMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RequestUpdateRestockRulesMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sp && FTBEconomyAPI.playerHasShopAdminRights(sp) && sp.containerMenu instanceof StockManagerMenu menu) {
            menu.getConnectedShop().ifPresent(shop -> {
                if (shop instanceof ServerShop serverShop) {
                    message.updated.forEach(serverShop::addOrUpdateRestockRule);
                    message.deleted.forEach(serverShop::deleteRestockRule);

                    syncToPlayersViewing(sp.getServer(), new SyncRestockRulesMessage(serverShop.getRestockRules()), serverShop);
                }
            });
        }
    }

    private static void syncToPlayersViewing(MinecraftServer server, SyncRestockRulesMessage message, ServerShop thisShop) {
        server.getPlayerList().getPlayers().forEach(p -> {
            if (p.containerMenu instanceof StockManagerMenu menu) {
                menu.getConnectedShop().ifPresent(shop -> {
                    if (shop.getOwnerId().equals(thisShop.getOwnerId())) {
                        PacketDistributor.sendToPlayer(p, message);
                    }
                });
            }
        });
    }
}
