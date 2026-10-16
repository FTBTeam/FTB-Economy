package dev.ftb.mods.ftbeconomy.account;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.net.SyncPlayerBalanceMessage;
import dev.ftb.mods.ftbeconomy.util.CodecUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.commons.lang3.Validate;

import java.math.BigInteger;
import java.util.UUID;

public class PlayerAccountImpl extends AbstractAccount implements PlayerAccount {
    static final String PLAYER_PATH = "player";

    public static final Codec<PlayerAccountImpl> CODEC = RecordCodecBuilder.create(builder ->
            baseAccountFields(builder).and(
                    CodecUtil.BIG_INTEGER_CODEC.optionalFieldOf("savings", BigInteger.ZERO).forGetter(PlayerAccountImpl::getSavingsBalance)
            ).apply(builder, PlayerAccountImpl::new));

    private BigInteger savingsBalance;

    public PlayerAccountImpl(UUID id, String shortName, long balance, BigInteger savingsBalance) {
        super(id, shortName, balance);

        this.savingsBalance = savingsBalance;
    }

    public PlayerAccountImpl(UUID id, String shortName) {
        super(id, shortName, 0L);

        savingsBalance = BigInteger.ZERO;
    }

    @Override
    public BigInteger getSavingsBalance() {
        return savingsBalance;
    }

    @Override
    public boolean transferMainToSavings(long amount) {
        Validate.isTrue(amount > 0, "amount must be positive");
        if (balance >= amount) {
            adjustBy(-amount);
            savingsBalance = savingsBalance.add(BigInteger.valueOf(amount));
            return true;
        }
        return false;
    }

    @Override
    public boolean transferSavingsToMain(long amount) {
        Validate.isTrue(amount > 0, "amount must be positive");
        BigInteger val = BigInteger.valueOf(amount);
        if (savingsBalance.compareTo(val) >= 0 && hasSpaceFor(amount)) {
            savingsBalance = savingsBalance.subtract(val);
            adjustBy(amount);
            return true;
        }
        return false;
    }

//    @Override
//    public CompoundTag toNBT() {
//        CompoundTag tag = super.toNBT();
//
//        if (savingsBalance.compareTo(BigInteger.ZERO) > 0) {
//            tag.putString("savings", savingsBalance.toString());
//        }
//
//        return tag;
//    }

    @Override
    protected String getSaveSubPath() {
        return PLAYER_PATH;
    }

    @Override
    protected void syncToClientIfNeeded() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            var player = server.getPlayerList().getPlayer(accountId);
            if (player != null) {
                PacketDistributor.sendToPlayer(player, new SyncPlayerBalanceMessage(balance));
            }
        }
    }
}
