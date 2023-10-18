package dev.ftb.mods.ftbeconomy.account;

import com.mojang.authlib.GameProfile;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.FTBEconomyEventHandler;
import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.account.ServerAccount;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

public enum AccountManagerImpl implements AccountManager {
    INSTANCE;

    private MinecraftServer server;

    private final Map<UUID, PlayerAccountImpl> playerAccounts = new HashMap<>();
    private final Map<UUID, ServerAccountImpl> serverAccounts = new HashMap<>();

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

    public MinecraftServer getServer() {
        return server;
    }

    public void setServer(MinecraftServer server) {
        if (server != null && this.server != null) {
            throw new IllegalStateException("server already initialised!");
        }
        this.server = server;
    }

    public Path getPath() {
        return server.getWorldPath(FTBEconomy.ECONOMY_DIR).resolve("accounts");
    }

    public void load() {
        Path playerDir = getPath().resolve("player");
        loadFiles(playerDir, playerAccounts, PlayerAccountImpl::fromNBT);

        Path serverDir = getPath().resolve("server");
        loadFiles(serverDir, serverAccounts, ServerAccountImpl::fromNBT);
    }

    private static <T extends AbstractAccount> void loadFiles(Path dir, Map<UUID, T> accounts, Function<CompoundTag, T> creator) {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't read create account dir {}!, {}", dir, e.getMessage());
        }

        try (Stream<Path> s = Files.list(dir)) {
            s.filter(path -> path.toString().endsWith(".snbt")).forEach(path -> {
                try {
                    T account = creator.apply(SNBT.tryRead(path));
                    accounts.put(account.getAccountId(), account);
                } catch (IOException e) {
                    FTBEconomy.LOGGER.error("can't read account file {}: {}", path, e.getMessage());
                }
            });
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't read account files from {}!, {}", dir, e.getMessage());
        }
    }

    public void save() {
        playerAccounts.values().forEach(AbstractAccount::saveIfNeeded);
        serverAccounts.values().forEach(AbstractAccount::saveIfNeeded);
    }
}
