package dev.ftb.mods.ftbeconomy.net;

import com.mojang.authlib.GameProfile;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.architectury.registry.menu.MenuRegistry;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;

/**
 * Sent by client when a new shop is selected via the Shop Selection GUI, to inform server that the shop in the
 * relevant block entity or held item is to be changed.
 */
public class ChangeShopMessage extends BaseC2SMessage {
    private final String name;
    private final boolean serverShop;
    private final BlockPos pos;

    public ChangeShopMessage(String name, boolean serverShop, BlockPos pos) {
        this.name = name;
        this.serverShop = serverShop;
        this.pos = pos;
    }

    public ChangeShopMessage(FriendlyByteBuf buf) {
        name = buf.readUtf();
        serverShop = buf.readBoolean();
        pos = buf.readNullable(FriendlyByteBuf::readBlockPos);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.CHANGE_SHOP;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(name);
        buf.writeBoolean(serverShop);
        buf.writeNullable(pos, FriendlyByteBuf::writeBlockPos);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer serverPlayer && serverPlayer.hasPermissions(2)) {
            if (pos != null) {
                if (serverPlayer.level().getBlockEntity(pos) instanceof AbstractEconomyBlockEntity be) {
                    getShopId(serverPlayer.getServer()).ifPresentOrElse(id -> {
                        be.setOwnerId(id);
                        be.onOpenGuiServerSide(serverPlayer);
                        MenuRegistry.openExtendedMenu(serverPlayer, be);
                    }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown shop " + name).withStyle(ChatFormatting.RED), false));
                }
            } else {
                // TODO handle item case
            }
        }
    }

    private Optional<UUID> getShopId(MinecraftServer server) {
        if (serverShop) {
            return FTBEconomyAPI.api().getShopManager().getServerShopByName(name).map(Shop::getOwnerId);
        } else {
            return server.getProfileCache().get(name).map(GameProfile::getId);
        }
    }
}
