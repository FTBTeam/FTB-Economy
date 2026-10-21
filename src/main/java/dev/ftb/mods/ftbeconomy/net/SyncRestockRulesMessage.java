package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Sent by server when a player with shop admin rights opens a shop GUI
 *
 * @param rules the restock rules for the shop
 */
public record SyncRestockRulesMessage(Collection<RestockRule> rules) implements CustomPacketPayload {
    public static final Type<SyncRestockRulesMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_restock_rules"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncRestockRulesMessage> STREAM_CODEC = StreamCodec.composite(
            RestockRule.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), SyncRestockRulesMessage::rules,
            SyncRestockRulesMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncRestockRulesMessage message, IPayloadContext ignored) {
        SyncedResources.syncRules(message.rules);
    }
}
