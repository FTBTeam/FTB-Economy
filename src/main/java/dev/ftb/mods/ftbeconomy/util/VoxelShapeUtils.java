package dev.ftb.mods.ftbeconomy.util;

import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;

/**
 * With thanks to JTK222 | Lukas for this
 */
public class VoxelShapeUtils {
    public static VoxelShape combine(BooleanOp func, VoxelShape... shapes) {
        return Arrays.stream(shapes).reduce((v1, v2) -> Shapes.joinUnoptimized(v1, v2, func)).orElseThrow().optimize();
    }

    public static VoxelShape or(VoxelShape... shapes) {
        return combine(BooleanOp.OR, shapes);
    }
}
