package dev.ftb.mods.ftbeconomy.registry.block.forge;

import dev.ftb.mods.ftbeconomy.registry.block.entity.forge.ForgeReceivingStationBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@SuppressWarnings("unused")
public class ReceivingStationBlockImpl {
    public static BlockEntityType.BlockEntitySupplier<ForgeReceivingStationBlockEntity> blockEntityProvider() {
        return ForgeReceivingStationBlockEntity::new;
    }
}
