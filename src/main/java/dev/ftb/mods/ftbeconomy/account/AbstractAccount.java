package dev.ftb.mods.ftbeconomy.account;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.apache.commons.lang3.Validate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public abstract class AbstractAccount implements Account, FileLoader.Identifiable<UUID> {
    protected final UUID accountId;
    protected long balance;
    private final String accountName;
    private boolean needSave = false;

    protected static <T extends AbstractAccount> Products.P3<RecordCodecBuilder.Mu<T>, UUID, String, Long> baseAccountFields(RecordCodecBuilder.Instance<T> pInstance) {
        return pInstance.group(
                UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(AbstractAccount::getAccountId),
                Codec.STRING.fieldOf("short_name").forGetter(AbstractAccount::getAccountName),
                Codec.LONG.fieldOf("balance").forGetter(AbstractAccount::getBalance)
        );
    }

    protected AbstractAccount(UUID accountId, String accountName, long balance) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.balance = balance;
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
        syncToClientIfNeeded();
    }

    protected void syncToClientIfNeeded() {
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

    <T extends AbstractAccount> void saveIfNeeded(T account, Codec<T> codec) {
        if (needSave) {
            try {
                Tag tag = codec.encodeStart(NbtOps.INSTANCE, account).getOrThrow();
                if (tag instanceof CompoundTag c) {
                    SNBT.tryWrite(getSavePath(), c);
                }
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
