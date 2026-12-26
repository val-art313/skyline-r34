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
    private String name(int x, int y, int z) { pos.set(x, y, z); BlockState s = level.getBlockState(pos); return s.isAir() ? "" : BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); }
    private boolean isSnow(int x, int y, int z) { return name(x, y, z).equals("snow"); }
    /** Que ensucia en ese punto del piso: 0 nada, 1 nieve, 2 arena, 3 arena roja. */
    int dirt(double x, double y, double z) {
        int bx = (int) Math.floor(x), by = (int) Math.floor(y + .3), bz = (int) Math.floor(z);
        for (int k = 0; k < 2; k++) { String n = name(bx, by - k, bz); if (n.isEmpty()) continue; if (n.contains("snow")) return 1; if (n.contains("sand") && !n.contains("stone") && !n.contains("soul")) return n.contains("red_") ? 3 : 2; if (k > 0) return 0; }
        return 0;
    }
    @Override public double grip(int x, int y, int z) {
        pos.set(x, y, z); String n = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath();
        double g = 1; if (isSnow(x, y + 1, z)) return .56;
        if (n.contains("ice")) g = .22; else if (n.contains("snow")) g = .56; else if (n.contains("slime") || n.contains("honey")) g = .5; else if (n.contains("mud") && !n.contains("brick")) g = .45;
        else if (n.contains("sand") && !n.contains("stone") || n.contains("soul_s")) g = .70; else if (n.contains("grass") || n.contains("dirt") || n.contains("podzol") || n.contains("mycelium") || n.contains("moss") || n.contains("farmland") || n.contains("clay") && !n.contains("terracotta")) g = .82; else if (n.contains("gravel")) g = .82; else if (n.contains("leaves")) g = .55;
        return g;
    }
}
