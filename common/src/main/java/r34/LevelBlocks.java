package r34;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import r34.core.BlockGround;

/** Bloques del mundo para la fisica. */
final class LevelBlocks implements BlockGround.Blocks {
    private static final double[] NONE = new double[0], FULL = {0, 0, 0, 1, 1, 1};
    private final Level level; private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    LevelBlocks(Level level) { this.level = level; }

    @Override public double[] boxes(int x, int y, int z) {
        pos.set(x, y, z); BlockState s = level.getBlockState(pos); if (s.isAir()) return NONE;
        VoxelShape shape = s.getCollisionShape(level, pos); if (shape.isEmpty()) return NONE;
        List<AABB> l = shape.toAabbs(); if (l.size() == 1) { AABB b = l.get(0); if (b.minX <= 0 && b.minY <= 0 && b.minZ <= 0 && b.maxX >= 1 && b.maxY == 1 && b.maxZ >= 1) return FULL; }
        double[] o = new double[l.size() * 6]; int k = 0; for (AABB b : l) { o[k++] = b.minX; o[k++] = b.minY; o[k++] = b.minZ; o[k++] = b.maxX; o[k++] = b.maxY; o[k++] = b.maxZ; } return o;
    }
    @Override public double grip(int x, int y, int z) {
        pos.set(x, y, z); String n = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath();
        double g = 1;
        if (n.contains("ice")) g = .13; else if (n.contains("snow")) g = .34; else if (n.contains("slime") || n.contains("honey")) g = .5; else if (n.contains("mud") && !n.contains("brick")) g = .45;
        else if (n.contains("sand") && !n.contains("stone") || n.contains("soul_s")) g = .48; else if (n.contains("grass") || n.contains("dirt") || n.contains("podzol") || n.contains("mycelium") || n.contains("moss") || n.contains("farmland") || n.contains("clay") && !n.contains("terracotta")) g = .62; else if (n.contains("gravel")) g = .68; else if (n.contains("leaves")) g = .55;
        return g;
    }
}
