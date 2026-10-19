package dev.ftb.mods.ftbeconomy.api.resource;

import com.google.common.math.LongMath;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler.TransferContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.lang3.Validate;

import java.util.Comparator;
import java.util.UUID;

/**
 * A specific quantity of some trade resource.
 *
 * @param resource the type of resource
 * @param amount the amount of the resource
 */
public record Shipment(TradeResource resource, long amount) {
    public static final Codec<Shipment> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            TradeResource.CODEC.fieldOf("resource").forGetter(Shipment::resource),
            Codec.LONG.fieldOf("amount").forGetter(Shipment::amount)
    ).apply(builder, Shipment::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Shipment> STREAM_CODEC = StreamCodec.composite(
            TradeResource.STREAM_CODEC, Shipment::resource,
            ByteBufCodecs.VAR_LONG, Shipment::amount,
            Shipment::new
    );

    public static final Comparator<Shipment> COMPARE_BY_DESC
            = Comparator.comparing(o -> o.resource().getDescription().getString());

    /**
     * Create a shipment from the given trade resource key and amount.
     *
     * @param resource the trade resource key
     * @param amount the amount in the shipment
     * @return the new shipment
     */
    public static Shipment of(TradeResource resource, long amount) {
        Validate.isTrue(amount > 0L, "amount must be > 0 !");
        return new Shipment(resource, amount);
    }

    /**
     * Get a human-readable description of this shipment for messaging and GUI purposes.
     *
     * @return a description
     */
    public Component getDisplayString() {
        return resource.getDescription(amount);
    }

    /**
     * Prepare to extract this shipment from given online player, assuming a registered {@link PlayerTransferHandler} for the
     * trade resource key. This doesn't immediately extract the shipment, but returns a transfer context, which can be
     *  used to apply the operation.
     * <p>
     * <strong>Important: do not cache the returned transfer context!</strong> It becomes invalid as soon as any
     * changes are made to the underlying storage.
     *
     * @param player the player to check
     * @return the transfer context, which can be used to get the extractable amount
     */
    public TransferContext extractFromPlayer(ServerPlayer player, UUID playerId) {
        return resource.getPlayerTransferHandler()
                .filter(PlayerTransferHandler::allowsExtraction)
                .map(handler -> handler.extract(this, player, playerId, false))
                .orElse(TransferContext.FAILURE);
    }

    /**
     * Prepare to deliver this shipment to the given player, assuming a registered {@link PlayerTransferHandler} for the
     * trade resource key. This doesn't immediately deliver the shipment, but returns a transfer context, which can be
     * used to apply the operation.
     * <p>
     * <strong>Important: do not cache the returned transfer context!</strong> It becomes invalid as soon as any
     * changes are made to the underlying storage.
     *
     * @param player the player to delivery to
     * @param requireExact if true, the entire shipment must be deliverable (if not, nothing is delivered);
     *                     if false, as much as possible will be delivered
     * @return a transfer context indicating the success or failure of the operation
     */
    public TransferContext deliverToPlayer(ServerPlayer player, boolean requireExact) {
        return resource.getPlayerTransferHandler()
                .filter(PlayerTransferHandler::allowsDelivery)
                .map(h -> h.deliver(this, player, player.getUUID(), requireExact))
                .orElse(TransferContext.FAILURE);
    }

    /**
     * Get a new shipment which is a multiple of this one.
     * @param units the number of units to multiply by
     * @return the new larger shipment
     * @throws ArithmeticException if the new shipment size would overflow a long
     * @throws IllegalArgumentException if the units are <= 0
     */
    public Shipment multipleOf(int units) {
        Validate.isTrue(units > 0, "units must be > 0");
        return units == 1 ? this : new Shipment(resource, LongMath.checkedMultiply(amount, units));
    }
}
