package dev.ftb.mods.ftbeconomy.datagen;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FTBEconomyAPI.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {

    }
}
