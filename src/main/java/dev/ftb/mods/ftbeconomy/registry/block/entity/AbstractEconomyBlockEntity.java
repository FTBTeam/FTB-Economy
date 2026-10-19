package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public abstract class AbstractEconomyBlockEntity extends BlockEntity implements MenuProvider, ContainerListener {
    protected UUID ownerId;
    protected Shop shop;

    public AbstractEconomyBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public boolean isGuiUseableByPlayer(Player player) {
        return level != null && level.getBlockEntity(getBlockPos()) == this
                && player.distanceToSqr(Vec3.atCenterOf(getBlockPos())) <= 64.0D;
    }

    public Optional<Shop> getConnectedShop() {
        if (shop == null) {
            shop = FTBEconomyAPI.api().getShopManager().getServerShop(ownerId).orElse(null);
            if (shop == null) {
                shop = FTBEconomyAPI.api().getPlayerShop(ownerId);
                // TODO shop shouldn't be null at this point, break the block maybe?
            }
        }
        return Optional.ofNullable(shop);
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
        shop = null;
        setChanged();
    }

    public void setOwner(ServerPlayer player) {
        setOwnerId(player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);

        if (ownerId != null) {
            tag.putString("ownerId", ownerId.toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);

        ownerId = UUID.fromString(compoundTag.getString("ownerId"));
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        ShopMenu.writeMenuData(buf, AbstractEconomyMenu.Source.blockEntity(getBlockPos()), getConnectedShop());
        // see AbstractEconomyMenu ctor for corresponding read
//        buf.writeOptional(Optional.of(getBlockPos()), (b, pos) -> b.writeBlockPos(pos));
//        buf.writeUUID(getConnectedShop().map(Shop::getOwnerId).orElse(Util.NIL_UUID));
//        buf.writeBoolean(getConnectedShop().map(Shop::isServerShop).orElse(false));
//        ComponentSerialization.STREAM_CODEC.encode(buf, getConnectedShop().map(Shop::getDisplayName).orElse(AbstractShop.UNKNOWN_NAME));
    }

    protected UUID shopIdOrNil() {
        return getConnectedShop().map(Shop::getOwnerId).orElse(Util.NIL_UUID);
    }

    public abstract void onOpenGuiServerSide(ServerPlayer serverPlayer);

    public void clientTick() {
    }

    public void serverTick() {
    }

    public boolean hasPermissionToUse(ServerPlayer serverPlayer) {
        return serverPlayer.hasPermissions(Commands.LEVEL_GAMEMASTERS) && serverPlayer.isCreative()
                || getConnectedShop().map(s -> s.getOwnerId().equals(serverPlayer.getUUID())).orElse(false);
    }
}
