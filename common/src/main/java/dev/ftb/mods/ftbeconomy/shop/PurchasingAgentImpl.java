package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;

import java.util.UUID;

public class PurchasingAgentImpl implements PurchasingAgent {
    private final UUID playerId;

    public PurchasingAgentImpl(UUID playerId) {
        this.playerId = playerId;
    }
}
