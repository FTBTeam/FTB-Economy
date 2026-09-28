package dev.ftb.mods.ftbeconomy.net;

import com.mojang.authlib.GameProfile;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.menu.MenuRegistry;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;
import java.util.UUID;

/**
 * Sent by client when a new shop is selected via the Shop Selection GUI, to inform server that the shop in the
 * relevant block entity or held item is to be changed.
 */
public record ChangeShopMessage(String name, boolean serverShop, Optional<BlockPos> pos) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, ChangeShopMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ChangeShopMessage::name,
            ByteBufCodecs.BOOL, ChangeShopMessage::serverShop,
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), ChangeShopMessage::pos,
            ChangeShopMessage::new
    );
    public static final Type<ChangeShopMessage> TYPE = new Type<>(FTBEconomyAPI.id("change_shop"));

    public static void handle(ChangeShopMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer serverPlayer && serverPlayer.hasPermissions(Commands.LEVEL_GAMEMASTERS)) {
            message.pos.ifPresentOrElse(
                    pos -> {
                        if (serverPlayer.level().getBlockEntity(pos) instanceof AbstractEconomyBlockEntity be) {
                            message.getShopId(serverPlayer.getServer()).ifPresentOrElse(id -> {
                                be.setOwnerId(id);
                                be.onOpenGuiServerSide(serverPlayer);
                                serverPlayer.openMenu(be, be::writeMenuData);
                            }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown shop " + message.name).withStyle(ChatFormatting.RED), false));
                        }
                    },
                    () -> {
                        // TODO handle item case
                    }
            );
        }
    }

    private Optional<UUID> getShopId(MinecraftServer server) {
        if (serverShop) {
            return FTBEconomyAPI.api().getShopManager().getServerShopByName(name).map(Shop::getOwnerId);
        } else {
            return server.getProfileCache().get(name).map(GameProfile::getId);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
