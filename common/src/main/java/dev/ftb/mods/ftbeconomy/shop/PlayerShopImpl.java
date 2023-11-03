package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import net.minecraft.nbt.CompoundTag;

import java.util.Map;
import java.util.UUID;

public class PlayerShopImpl extends AbstractShop implements PlayerShop {
    public static final String PLAYER_PATH = "player";

    public PlayerShopImpl(UUID ownerId) {
        super(ownerId);
    }

    private PlayerShopImpl(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID, ResourceStoreImpl> reserved) {
        super(ownerId, stock, paymentReceived, playerPending, reserved);
    }

    public static PlayerShopImpl fromNBT(CompoundTag tag) {
        PlayerShopImpl shop = AbstractShop.fromNBT(tag, PlayerShopImpl::new);

        // TODO player shop specific fields

        return shop;
    }

    public CompoundTag toNBT() {
        CompoundTag tag = super.toNBT();

        // TODO player shop specific fields

        return tag;
    }

    @Override
    protected String getSaveSubPath() {
        return PLAYER_PATH;
    }
}
