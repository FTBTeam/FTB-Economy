package dev.ftb.mods.ftbeconomy.account;

import dev.ftb.mods.ftbeconomy.api.account.ServerAccount;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public class ServerAccountImpl extends AbstractAccount implements ServerAccount {
    static final String SERVER_PATH = "server";

    private boolean infinite;

    public ServerAccountImpl(UUID accountId, String shortName) {
        super(accountId, shortName);
    }

    public static ServerAccountImpl fromNBT(CompoundTag tag) {
        ServerAccountImpl account = AbstractAccount.fromNBT(tag, ServerAccountImpl::new);

        account.infinite = tag.getBoolean("infinite");

        return account;
    }

    @Override
    public CompoundTag toNBT() {
        CompoundTag tag = super.toNBT();

        if (infinite) tag.putBoolean("infinite", true);

        return tag;
    }

    @Override
    public boolean isInfinitelyFunded() {
        return infinite;
    }

    @Override
    public ServerAccount setInfinitelyFunded(boolean infinite) {
        this.infinite = infinite;
        needSave();
        return this;
    }

    @Override
    public long getBalance() {
        return infinite ? Long.MAX_VALUE : super.getBalance();
    }

    @Override
    public boolean hasSpaceFor(long amount) {
        return infinite || super.hasSpaceFor(amount);
    }

    @Override
    protected void adjustBy(long amount) {
        if (!infinite) {
            super.adjustBy(amount);
        }
    }

    @Override
    protected String getSaveSubPath() {
        return SERVER_PATH;
    }
}
