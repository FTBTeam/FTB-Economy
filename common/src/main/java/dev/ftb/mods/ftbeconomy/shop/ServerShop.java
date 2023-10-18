package dev.ftb.mods.ftbeconomy.shop;

import java.util.UUID;

public class ServerShop extends PlayerShop {
    public ServerShop(UUID ownerId) {
        super(ownerId);
    }

    @Override
    public boolean isServerShop() {
        return true;
    }

    // TODO support for extra server shop features: periodic refreshing etc.
}
