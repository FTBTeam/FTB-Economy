package dev.ftb.mods.ftbeconomy.resource.transfer;

import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public enum PlayerCoinTransferHandler implements PlayerTransferHandler<FTBCoinResourceKey> {
    INSTANCE;

    @Override
    public TransferContext deliver(Shipment<FTBCoinResourceKey> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        PlayerAccount account = PlayerAccount.forPlayer(playerId);
        if (account.hasSpaceFor(shipment.amount())) {
            return insert(shipment.amount(), playerId);
        } else if (!requireExact) {
            return insert(account.getAvailableSpace(), playerId);
        } else {
            return TransferContext.FAILURE;
        }
    }

    @Override
    public TransferContext extract(Shipment<FTBCoinResourceKey> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        PlayerAccount account = PlayerAccount.forPlayer(playerId);
        if (account.getBalance() >= shipment.amount()) {
            return extract(shipment.amount(), playerId);
        } else if (!requireExact) {
            return extract(account.getBalance(), playerId);
        } else {
            return TransferContext.FAILURE;
        }
    }

    private static CoinTransferContext extract(long amount, UUID playerId) {
        return new CoinTransferContext(true, amount, playerId, true);
    }

    private static CoinTransferContext insert(long amount, UUID playerId) {
        return new CoinTransferContext(true, amount, playerId, false);
    }

    private record CoinTransferContext(boolean successful, long transferred, UUID playerId, boolean withdrawing)
            implements TransferContext {
        @Override
        public void apply() {
            if (!successful) {
                throw new IllegalStateException("can't apply a failed item transfer context!");
            }
            boolean ok = withdrawing ?
                    PlayerAccount.forPlayer(playerId).withdrawFunds(transferred) :
                    PlayerAccount.forPlayer(playerId).depositFunds(transferred);
            if (!ok) {
                throw new IllegalStateException(String.format("account operation failed: cannot transfer %d to %s", transferred, playerId));
            }
        }
    }
}
