package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncBasketMessage;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.net.SyncServerShopTradesMessage;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu.Source;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ShopBlockEntity extends AbstractEconomyBlockEntity {
    public ShopBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.SHOP.get(), blockPos, blockState);
    }

    @Override
    public void containerChanged(Container container) {
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ftbeconomy.shop");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return getConnectedShop().map(shop -> new ShopMenu(i, inventory, Source.blockEntity(getBlockPos()), shop)).orElse(null);
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> syncToClient(serverPlayer, shop));
    }

    public static void syncToClient(ServerPlayer serverPlayer, Shop shop) {
        shop.addObservingPlayer(serverPlayer, Shop.StoreType.STOCK);

        if (shop.isServerShop()) {
            // client already knows all the server trades, just send the shop id over
            PacketDistributor.sendToPlayer(serverPlayer, new SyncServerShopTradesMessage(shop.getOwnerId()));
        } else {
            PacketDistributor.sendToPlayer(serverPlayer, new SyncTradeOffersMessage(List.copyOf(shop.allOffers()), SyncTradeOffersMessage.SyncOp.REPLACE_ALL, false));
        }
        PacketDistributor.sendToPlayer(serverPlayer, SyncResourcesMessage.create(shop.getStock(), List.of()));
        SyncBasketMessage.syncTo(serverPlayer);
    }

    @Override
    public boolean hasPermissionToUse(ServerPlayer serverPlayer) {
        return true;
    }
}
