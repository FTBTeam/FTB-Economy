package dev.ftb.mods.ftbeconomy.forge.datagen;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FTBEconomyAPI.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {

    }
}
