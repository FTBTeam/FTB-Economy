package dev.ftb.mods.ftbeconomy.util;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

public class FileLoader {
    public static <I, T extends Identifiable<I>> void loadSNBTFiles(Path dir, Map<I, T> map, Function<CompoundTag, T> creator) {
        loadSNBTFiles(dir, map, (compoundTag, provider) -> creator.apply(compoundTag), null);
    }

    public static <I, T extends Identifiable<I>> void loadSNBTFiles(Path dir, Map<I, T> map, BiFunction<CompoundTag, HolderLookup.Provider, T> creator, HolderLookup.Provider registryAccess) {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't create dir {}!, {}", dir, e.getMessage());
        }

        try (Stream<Path> s = Files.list(dir).filter(s1 -> s1.toString().endsWith(".snbt"))) {
            s.forEach(path -> {
                try {
                    T object = creator.apply(SNBT.tryRead(path), registryAccess);
                    if (object == null) {
                        throw new IOException("invalid save NBT data");
                    }
                    map.put(object.getLoaderId(), object);
                } catch (IOException e) {
                    FTBEconomy.LOGGER.error("can't read file {}: {}", path, e.getMessage());
                }
            });
            FTBEconomy.LOGGER.info("Loaded {} files from {}", map.size(), dir);
        } catch (IOException e) {
            FTBEconomy.LOGGER.error("can't read files from {}!, {}", dir, e.getMessage());
        }
    }

    public interface Identifiable<T> {
        /**
         * Get the unique ID of this object for the purposes of loading and storing into a map
         * @return the unique ID
         */
        T getLoaderId();
    }
}
