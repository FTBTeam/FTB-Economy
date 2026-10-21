package dev.ftb.mods.ftbeconomy.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    public static <K, V> Codec<Map<K, V>> mapAsPairListCodec(Codec<K> keyCodec, Codec<V> valueCodec) {
        return Codec.pair(keyCodec, valueCodec).listOf().xmap(
                list -> list.stream().collect(Collectors.toMap(
                        Pair::getFirst, Pair::getSecond, (a, b) -> b, LinkedHashMap::new)),
                map -> map.entrySet().stream()
                        .map(e -> Pair.of(e.getKey(), e.getValue()))
                        .toList()
        );
    }
}
