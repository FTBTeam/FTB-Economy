package dev.ftb.mods.ftbeconomy.account;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import org.apache.commons.lang3.Validate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.BiFunction;

public abstract class AbstractAccount implements Account, FileLoader.Identifiable<UUID> {
    protected final UUID accountId;
    protected long balance;
    private final String accountName;
    private boolean needSave = false;

    public AbstractAccount(UUID accountId, String accountName) {
        this.accountId = accountId;
        this.accountName = accountName;

        balance = 0L;
    }

    public static <T extends AbstractAccount> T fromNBT(CompoundTag tag, BiFunction<UUID,String,T> creator) {
        UUID id = UUID.fromString(tag.getString("id"));
        String shortName = tag.getString("short_name");
        long balance = tag.getLong("balance");

        T account = creator.apply(id, shortName);
        account.balance = balance;
        return account;
    }

    public CompoundTag toNBT() {
        return Util.make(new CompoundTag(), tag -> {
            tag.putString("id", accountId.toString());
            tag.putString("short_name", accountName);
            tag.putLong("balance", balance);
        });
    }

    @Override
    public UUID getLoaderId() {
        return accountId;
    }

    @Override
    public UUID getAccountId() {
        return accountId;
    }

    @Override
    public String getAccountName() {
        return accountName;
    }

    @Override
    public long getBalance() {
        return balance;
    }

    @Override
    public boolean depositFunds(long amount) {
        Validate.isTrue(amount > 0, "amount must be positive");
        if (hasSpaceFor(amount)) {
            adjustBy(amount);
            return true;
        }
        return false;
    }

    @Override
    public boolean withdrawFunds(long amount) {
        Validate.isTrue(amount > 0, "amount must be positive");
        if (getBalance() >= amount) {
            adjustBy(-amount);
            return true;
        }
        return false;
    }

    @Override
    public boolean transferFunds(Account recipient, long amount) {
        Validate.isTrue(amount > 0, "amount must be positive");
        if (getBalance() >= amount && recipient.hasSpaceFor(amount)) {
            adjustBy(-amount);
            recipient.depositFunds(amount);
            return true;
        }
        return false;
    }

    @Override
    public boolean hasSpaceFor(long amount) {
        return Long.MAX_VALUE - getBalance() >= amount;
    }

    protected void adjustBy(long amount) {
        balance += amount;
        needSave();
    }

    protected void needSave() {
        needSave = true;
    }

    abstract protected String getSaveSubPath();

    private Path getSavePath() {
        Path root = AccountManagerImpl.INSTANCE.getPath();
        Path subDir = Path.of(getSaveSubPath(), getAccountId().toString() + ".snbt");

        return root.resolve(subDir);
    }

    void saveIfNeeded() {
        if (needSave) {
            try {
                SNBT.tryWrite(getSavePath(), toNBT());
            } catch (IOException e) {
                FTBEconomy.LOGGER.error("can't write account file {}: {}", getSavePath(), e.getMessage());
            }
            needSave = false;
        }
    }

    void onDeleted() {
        try {
            Files.delete(getSavePath());
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't delete {}: {}", getSavePath(), e.getMessage());
        }
    }
}
