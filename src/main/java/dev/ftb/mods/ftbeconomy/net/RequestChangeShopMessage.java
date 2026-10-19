package dev.ftb.mods.ftbeconomy.net;

import com.mojang.authlib.GameProfile;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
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
 * relevant block entity, entity, or held item is to be changed.
 */
public record RequestChangeShopMessage(UUID shopId, boolean serverShop) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, RequestChangeShopMessage> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, RequestChangeShopMessage::shopId,
            ByteBufCodecs.BOOL, RequestChangeShopMessage::serverShop,
            RequestChangeShopMessage::new
    );
    public static final Type<RequestChangeShopMessage> TYPE = new Type<>(FTBEconomyAPI.id("change_shop"));

    public static void handle(RequestChangeShopMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer serverPlayer && serverPlayer.hasPermissions(Commands.LEVEL_GAMEMASTERS)) {
            if (serverPlayer.containerMenu instanceof AbstractEconomyMenu<?> menu) {
                switch (menu.getSource().type()) {
                    case BLOCK -> {
                        if (serverPlayer.level().getBlockEntity(menu.getSource().pos()) instanceof AbstractEconomyBlockEntity be) {
                            message.getShopId(serverPlayer.getServer()).ifPresentOrElse(id -> {
                                be.setOwnerId(id);
                                be.onOpenGuiServerSide(serverPlayer);
                                serverPlayer.openMenu(be, be::writeMenuData);
                            }, () -> FTBEconomy.LOGGER.warn("Unknown shop ID {}", message.shopId));
                        }
                    }
                    case ITEM -> {
                        // TODO: shop items
                    }
                    case ENTITY -> {
                        // TODO: shop entities
                    }
                }
            }
        }
    }

    private Optional<UUID> getShopId(MinecraftServer server) {
        if (serverShop) {
            return FTBEconomyAPI.api().getShopManager().getServerShop(shopId).map(Shop::getOwnerId);
        } else if (server.getProfileCache() != null) {
            return server.getProfileCache().get(shopId).map(GameProfile::getId);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
