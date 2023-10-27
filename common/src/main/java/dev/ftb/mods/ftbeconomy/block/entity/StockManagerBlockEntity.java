package dev.ftb.mods.ftbeconomy.block.entity;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.UUID;

public class StockManagerBlockEntity extends BlockEntity {
    private UUID ownerId;
    private Shop shop;

    public StockManagerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.STOCK_MANAGER.get(), blockPos, blockState);
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
        this.shop = ownerId == null ? null : FTBEconomyAPI.api().getOrCreatePlayerShop(ownerId);
    }

    public void setOwner(ServerPlayer player) {
        this.ownerId = player.getUUID();
        this.shop = FTBEconomyAPI.api().getOrCreatePlayerShop(player);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putString("ownerId", ownerId.toString());
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        ownerId = UUID.fromString(compoundTag.getString("ownerId"));
    }

    protected ItemStack _insertItem(int slot, ItemStack stack, boolean simulate) {
        if (shop == null) {
            return stack;
        }

        ItemTradeResourceKey key = new ItemTradeResourceKey(stack);
        ResourceStore stock = shop.getStock();

        // we only accept items for which there's already a trade added
//        if (shop.getTradesOffering(key).isEmpty() || stock.usedSlots() >= stock.maxSlots()) {
//            return stack;
//        }

        int toStore = (int) Math.min(stack.getCount(), stock.maxSlotSize() - stock.getStoredAmount(key));

        if (simulate || stock.adjustStock(key, toStore)) {
            return toStore == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - toStore);
        } else {
            return stack;
        }
    }

    public Optional<Shop> getShop() {
        return Optional.ofNullable(shop);
    }
}
