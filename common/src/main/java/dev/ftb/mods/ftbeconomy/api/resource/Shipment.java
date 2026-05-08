package dev.ftb.mods.ftbeconomy.api.resource;

import com.google.common.math.LongMath;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler.TransferContext;
import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;
import java.util.UUID;

/**
 * A specific quantity of some resource.
 *
 * @param key the type of resource
 * @param amount the amount of the resource
 */
public record Shipment<T extends TradeResourceKey<T>>(T key, long amount) {
    public static final StreamCodec<FriendlyByteBuf, Shipment<?>> STREAM_CODEC = StreamCodec.of(
            (buf, shipment) -> shipment.toNetwork(buf),
            buf -> Shipment.fromNetwork(buf).orElseThrow()
    );

    /**
     * Create a shipment from the given trade resource key and amount.
     *
     * @param key the trade resource key
     * @param amount the amount in the shipment
     * @return the new shipment
     * @param <T> the resource type
     */
    public static <T extends TradeResourceKey<T>> Shipment<T> of(T key, long amount) {
        Validate.isTrue(amount > 0L, "amount must be > 0 !");
        return new Shipment<>(key, amount);
    }

    /**
     * Get a human-readable description of this shipment for messaging and GUI purposes.
     *
     * @return a description
     */
    public Component getDisplayString() {
        return key.getDescription(amount);
    }

    /**
     * Check if this shipment can be extracted directly from the given online player, without doing any actual
     * extraction.
     * <p>
     * <strong>Important: do not cache the returned transfer context!</strong> It becomes invalid as soon as any
     * changes are made to the underlying storage.
     *
     * @param player the player to check
     * @return the transfer context, which can be used to get the extractable amount
     */
    public TransferContext extractFromPlayer(ServerPlayer player, UUID playerId) {
        TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();
        return reg.getTransferHandler(key())
                .filter(PlayerTransferHandler::allowsExtraction)
                .map(handler -> handler.extract(this, player, playerId, false))
                .orElse(TransferContext.FAILURE);
    }

    /**
     * Attempt to deliver this shipment to the given player, assuming a registered {@link PlayerTransferHandler} for the
     * trade resource key. This doesn't immediately deliver the shipment, but returns a transfer context, which can be
     * used to apply the transfer.
     * <p>
     * <strong>Important: do not cache the returned transfer context!</strong> It becomes invalid as soon as any
     * changes are made to the underlying storage.
     *
     * @param player the player to delivery to
     * @param requireExact if true, the entire shipment must be deliverable (if not, nothing is delivered);
     *                     if false, as much as possible will be delivered
     * @return a transfer context indicating the success or failure of the operation
     * @apiNote use this in preference to {@link PlayerTransferHandler#deliver(Shipment, ServerPlayer, UUID, boolean)}
     * when the shipment type isn't known, i.e. you have a {@code Shipment<?>} object.
     */
    public TransferContext deliverToPlayer(ServerPlayer player, boolean requireExact) {
        return FTBEconomyAPI.api().getTradeResourceTypeRegistry().getTransferHandler(key)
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
    public Shipment<T> multipleOf(int units) {
        Validate.isTrue(units > 0, "units must be > 0");
        return units == 1 ? this : new Shipment<>(key, LongMath.checkedMultiply(amount, units));
    }

    @ApiStatus.Internal
    public CompoundTag toNBT() {
        SNBTCompoundTag nbt = new SNBTCompoundTag();
        nbt.singleLine();
        return Util.make(nbt, tag -> {
            tag.put("key", TradeResourceKey.toNBT(key));
            tag.putLong("amount", amount);
        });
    }

    @ApiStatus.Internal
    public static Optional<Shipment<?>> fromNBT(CompoundTag c) {
        return TradeResourceKey.fromNBT(c.getCompound("key"))
                .map(key -> key.createShipment(c.getLong("amount")));
    }

    private void toNetwork(FriendlyByteBuf buf) {
        TradeResourceKey.toNetwork(buf, key);
        buf.writeLong(amount);
    }

    private static Optional<Shipment<?>> fromNetwork(FriendlyByteBuf buf) {
        return TradeResourceKey.fromNetwork(buf)
                .map(key -> key.createShipment(buf.readLong()));
    }
}
