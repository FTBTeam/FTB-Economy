package dev.ftb.mods.ftbeconomy.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.math.BigInteger;
import java.util.function.Function;

public class CodecUtil {
    public static <T> Codec<T> stringable(Function<String, T> f) {
        return Codec.STRING.comapFlatMap(str -> {
            try {
                return DataResult.success(f.apply(str));
            } catch (NumberFormatException e) {
                return DataResult.error(() -> String.format("invalid value: '%s': %s", str, e.getMessage()));
            }
        }, String::valueOf);
    }

    public static Codec<BigInteger> BIG_INTEGER_CODEC = Codec.STRING.comapFlatMap(s -> {
        try {
            return DataResult.success(new BigInteger(s, 36));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "invalid encoded BigInteger: " + s);
        }
    }, bigInteger -> bigInteger.toString(36));
}
