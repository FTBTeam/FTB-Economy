package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.Validate;

/**
 * A specific quantity of some resource.
 *
 * @param key the type of resource
 * @param amount the amount of the resource
 */
public record Shipment<T extends TradeResourceKey<T>>(T key, long amount) {
    public static <T extends TradeResourceKey<T>> Shipment<T> of(T key, long amount) {
        Validate.isTrue(amount > 0L, "amount must be > 0 !");
        return new Shipment<>(key, amount);
    }

    public static Shipment<?> fromNBT(CompoundTag c) {
        return TradeResourceKey.fromNBT(c.getCompound("key")).map(key -> Shipment.untyped(key, c.getLong("amount"))).orElse(null);
    }

    private static Shipment<?> untyped(TradeResourceKey<?> key, long amount) {
        //noinspection rawtypes,unchecked
        return new Shipment(key, amount);
    }

    public CompoundTag toNBT() {
        return Util.make(MiscUtil.singleLineSNBT(), tag -> {
            tag.put("key", TradeResourceKey.toNBT(key));
            tag.putLong("amount", amount);
        });
    }

    public Component getDisplayString() {
        return key.getDescription(amount);
    }
}
