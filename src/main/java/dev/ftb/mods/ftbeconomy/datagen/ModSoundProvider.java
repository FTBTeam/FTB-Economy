package dev.ftb.mods.ftbeconomy.datagen;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.ModSounds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class ModSoundProvider extends SoundDefinitionsProvider {
    protected ModSoundProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, FTBEconomyAPI.MOD_ID, helper);
    }

    @Override
    public void registerSounds() {
        add(ModSounds.COINS, SoundDefinition.definition()
                .with(sound(FTBEconomyAPI.id("coins")))
                .subtitle("ftbeconomy.subtitle.coins_clink"));
    }
}
