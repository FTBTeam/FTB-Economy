package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.net.SyncBasketMessage;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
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
        return new ShopMenu(i, inventory, getBlockPos(), shopIdOrNil());
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> {
                    shop.addObservingPlayer(serverPlayer, Shop.StoreType.STOCK);
                    PacketDistributor.sendToPlayer(serverPlayer, new SyncTradeOffersMessage(List.copyOf(shop.allOffers()), SyncTradeOffersMessage.SyncOp.REPLACE));
                    PacketDistributor.sendToPlayer(serverPlayer, SyncResourcesMessage.create(shop.getStock(), List.of()));
                    SyncBasketMessage.syncTo(serverPlayer);
                }
        );
    }
}
