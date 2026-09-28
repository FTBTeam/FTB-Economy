package dev.ftb.mods.ftbeconomy.account;

import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import net.minecraft.nbt.CompoundTag;
import org.apache.commons.lang3.Validate;

import java.math.BigInteger;
import java.util.UUID;

public class PlayerAccountImpl extends AbstractAccount implements PlayerAccount {
    static final String PLAYER_PATH = "player";

    private BigInteger savingsBalance;

    public PlayerAccountImpl(UUID id, String shortName) {
        super(id, shortName);

        savingsBalance = BigInteger.ZERO;
    }

    public static PlayerAccountImpl fromNBT(CompoundTag tag) {
        PlayerAccountImpl account = AbstractAccount.fromNBT(tag, PlayerAccountImpl::new);

        if (tag.contains("savings")) {
            account.savingsBalance = new BigInteger(tag.getString("savings"));
        }

        return account;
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

    @Override
    public CompoundTag toNBT() {
        CompoundTag tag = super.toNBT();

        if (savingsBalance.compareTo(BigInteger.ZERO) > 0) {
            tag.putString("savings", savingsBalance.toString());
        }

        return tag;
    }

    @Override
    protected String getSaveSubPath() {
        return PLAYER_PATH;
    }
}
