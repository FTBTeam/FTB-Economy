package dev.ftb.mods.ftbeconomy.resource.transfer;

import com.google.common.math.IntMath;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResourceKey;
import dev.ftb.mods.ftbeconomy.util.ExperienceUtil;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public enum PlayerXPTransferHandler implements PlayerTransferHandler<PlayerXPResourceKey> {
    INSTANCE;

    @Override
    public TransferContext deliver(Shipment<PlayerXPResourceKey> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null || shipment.amount() > Integer.MAX_VALUE) {
            return TransferContext.FAILURE;
        }
        return Integer.MAX_VALUE - ExperienceUtil.getPlayerXP(player) >= (int)shipment.amount() ?
                new PlayerXPTransferContext(true, shipment.amount(), player, false) :
                TransferContext.FAILURE;
    }

    @Override
    public TransferContext extract(Shipment<PlayerXPResourceKey> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null || shipment.amount() > ExperienceUtil.getPlayerXP(player)) {
            return TransferContext.FAILURE;
        }
        return new PlayerXPTransferContext(true, shipment.amount(), player, true);
    }

    private record PlayerXPTransferContext(boolean successful, long transferred, ServerPlayer player, boolean takingXP)
            implements TransferContext {
        @Override
        public void apply() {
            if (!successful) {
                throw new IllegalStateException("can't apply a failed item transfer context!");
            }
            int currentXp = ExperienceUtil.getPlayerXP(player);
            try {
                int toTransfer = Math.toIntExact(transferred);
                if (takingXP) {
                    if (transferred > currentXp) {
                        throw new IllegalStateException("player has not enough xp to transfer!");
                    }
                    ExperienceUtil.addPlayerXP(player, -toTransfer);
                } else {
                    IntMath.checkedAdd(currentXp, toTransfer); // verify no overflow
                    ExperienceUtil.addPlayerXP(player, toTransfer);
                }
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
