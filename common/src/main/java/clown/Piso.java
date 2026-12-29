package clown;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

final class Piso {
    private Piso() { }
    /** Altura del piso debajo de un punto, o NaN si no hay ninguno cerca. */
    static double bajo(Level l, double x, double y, double z, int baja) {
        BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); int bx = Mth.floor(x), bz = Mth.floor(z), y0 = Mth.floor(y + .01);
        for (int k = y0; k >= y0 - baja; k--) { var s = l.getBlockState(b.set(bx, k, bz)); var f = s.getCollisionShape(l, b); if (!f.isEmpty()) { double t = k + f.max(Direction.Axis.Y); if (t <= y + .6) return t; } if (!s.getFluidState().isEmpty()) return k + .9; } return Double.NaN;
    }
}
