package dev.ftb.mods.ftbeconomy.registry.block.neoforge;

import dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge.NeoForgeReceivingStationBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@SuppressWarnings("unused")
public class ReceivingStationBlockImpl {
    public static BlockEntityType.BlockEntitySupplier<NeoForgeReceivingStationBlockEntity> blockEntityProvider() {
        return NeoForgeReceivingStationBlockEntity::new;
    }
}
