package dev.ftb.mods.ftbeconomy.shop;

import net.minecraft.nbt.CompoundTag;

import java.util.Map;
import java.util.UUID;

public class ServerShop extends AbstractShop {
    public static final String SERVER_PATH = "server";

    public ServerShop(UUID ownerId) {
        super(ownerId);
    }

    @Override
    public boolean isServerShop() {
        return true;
    }

    @Override
    protected String getSaveSubPath() {
        return SERVER_PATH;
    }

    private ServerShop(UUID ownerId, ResourceStoreImpl stock, ResourceStoreImpl paymentReceived, ResourceStoreImpl playerPending, Map<UUID,TradeOfferImpl> tradeOffers, Map<UUID, ResourceStoreImpl> reserved) {
        super(ownerId, stock, paymentReceived, playerPending, tradeOffers, reserved);
    }

    public static ServerShop fromNBT(CompoundTag tag) {
        ServerShop shop = AbstractShop.fromNBT(tag, ServerShop::new);

        // TODO server shop specific fields

        return shop;
    }

    public CompoundTag toNBT() {
        CompoundTag tag = super.toNBT();

        // TODO server shop specific fields

        return tag;
    }

    // TODO support for extra server shop features: periodic refreshing etc.
}
