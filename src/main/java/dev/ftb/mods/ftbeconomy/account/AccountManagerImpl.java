package dev.ftb.mods.ftbeconomy.account;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.account.ServerAccount;
import dev.ftb.mods.ftbeconomy.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import java.nio.file.Path;
import java.util.*;

public enum AccountManagerImpl implements AccountManager {
    INSTANCE;

    private final Map<UUID, PlayerAccountImpl> playerAccounts = new Object2ObjectOpenHashMap<>();
    private final Map<UUID, ServerAccountImpl> serverAccounts = new Object2ObjectOpenHashMap<>();

    public static <T extends AbstractAccount> T deserialize(Tag tag, Codec<T> codec) {
        return codec.parse(NbtOps.INSTANCE, tag).getOrThrow();
    }

    @Override
    public PlayerAccount getOrCreatePlayerAccount(UUID playerId) {
        return playerAccounts.computeIfAbsent(playerId, k -> new PlayerAccountImpl(playerId, "?"));
    }

    @Override
    public PlayerAccount getOrCreatePlayerAccount(GameProfile profile) {
        return playerAccounts.computeIfAbsent(profile.getId(), k -> new PlayerAccountImpl(profile.getId(), profile.getName()));
    }

    @Override
    public Collection<? extends PlayerAccount> allPlayerAccounts() {
        return Collections.unmodifiableSet((Set<? extends PlayerAccount>) playerAccounts.values());
    }

    @Override
    public Optional<ServerAccount> getServerAccount(UUID accountId) {
        return Optional.ofNullable(serverAccounts.get(accountId));
    }

    @Override
    public ServerAccount createServerAccount(String shortName) {
        ServerAccountImpl account = new ServerAccountImpl(UUID.randomUUID(), shortName);
        serverAccounts.put(account.getAccountId(), account);
        return account;
    }

    @Override
    public boolean deleteServerAccount(UUID accountId) {
        ServerAccountImpl prev = serverAccounts.remove(accountId);
        if (prev != null) {
            prev.onDeleted();
            return true;
        }
        return false;
    }

    @Override
    public Collection<ServerAccount> allServerAccounts() {
        return Collections.unmodifiableSet((Set<? extends ServerAccount>) serverAccounts.values());
    }

    Path getPath() {
        //noinspection resource
        return FTBEconomyAPIImpl.INSTANCE.getServer().orElseThrow()
                .getWorldPath(FTBEconomy.ECONOMY_DIR).resolve("accounts");
    }

    public void loadAccounts() {
        Path playerDir = getPath().resolve(PlayerAccountImpl.PLAYER_PATH);
        FileLoader.loadSNBTFiles(playerDir, playerAccounts, tag -> deserialize(tag, PlayerAccountImpl.CODEC));

        Path serverDir = getPath().resolve(ServerAccountImpl.SERVER_PATH);
        FileLoader.loadSNBTFiles(serverDir, serverAccounts, tag -> deserialize(tag, ServerAccountImpl.CODEC));
    }

    public void saveAccounts() {
        playerAccounts.values().forEach(a -> a.saveIfNeeded(a, PlayerAccountImpl.CODEC));
        serverAccounts.values().forEach(a -> a.saveIfNeeded(a, ServerAccountImpl.CODEC));
    }
}
