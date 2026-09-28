package dev.ftb.mods.ftbeconomy.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class CodecUtil {
    // A codec suitable for encoding/decoding maps with non-stringable keys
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
