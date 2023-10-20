package dev.ftb.mods.ftbeconomy.shop;

import net.minecraft.nbt.CompoundTag;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public class PlayerShop extends AbstractShop {
    public static final String PLAYER_PATH = "player";

    public PlayerShop(UUID ownerId) {
        super(ownerId);
    }

    private PlayerShop(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID,TradeOfferImpl> tradeOffers, Map<UUID, ResourceStoreImpl> reserved) {
        super(ownerId, stock, paymentReceived, playerPending, tradeOffers, reserved);
    }

    public static PlayerShop fromNBT(CompoundTag tag) {
        PlayerShop shop = AbstractShop.fromNBT(tag, PlayerShop::new);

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
