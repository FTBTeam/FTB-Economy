package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, FTBEconomyAPI.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> COINS = register("coins");

    private static DeferredHolder<SoundEvent,SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(FTBEconomyAPI.id(name)));
    }
}
