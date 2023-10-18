package dev.ftb.mods.ftbeconomy.account;

import dev.ftb.mods.ftbeconomy.api.account.Funds;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

public class FundsImpl implements Funds {
    private final long value;
    private final UUID accountId;
    private boolean used = false;

    public FundsImpl(long value, UUID accountId) {
        this.value = value;
        this.accountId = accountId;
    }

    @Override
    public long getValue() {
        return value;
    }

    @Override
    public Optional<UUID> getOriginatingAccount() {
        return Optional.ofNullable(accountId);
    }

    @Override
    public boolean hasBeenUsed() {
        return used;
    }

    @Override
    public void markUsed() {
        used = true;
    }

    @Override
    public ItemStack makePayable() throws IllegalStateException {
        // TODO stub
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack makePayableToPlayer(UUID playerId) throws IllegalStateException {
        // TODO stub
        return ItemStack.EMPTY;
    }
}
