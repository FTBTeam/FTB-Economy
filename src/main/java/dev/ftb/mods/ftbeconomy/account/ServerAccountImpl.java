package dev.ftb.mods.ftbeconomy.account;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.account.ServerAccount;
import dev.ftb.mods.ftbeconomy.util.CodecUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

import java.util.UUID;

public class ServerAccountImpl extends AbstractAccount implements ServerAccount {
    static final String SERVER_PATH = "server";

    public static final Codec<ServerAccountImpl> CODEC = RecordCodecBuilder.create(builder ->
            baseAccountFields(builder).and(
                    Codec.BOOL.fieldOf("infinite").forGetter(ServerAccountImpl::isInfinitelyFunded)
            ).apply(builder, ServerAccountImpl::new));


    private boolean infinite = false;

    public ServerAccountImpl(UUID accountId, String shortName, long balance, boolean infinite) {
        super(accountId, shortName, balance);

        this.infinite = infinite;
    }

    public ServerAccountImpl(UUID accountId, String shortName) {
        super(accountId, shortName, 0L);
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
