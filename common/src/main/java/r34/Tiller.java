package r34;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import r34.core.CarModel;

/**
 * Lo que hace el apero del tractor. La fila de adelante es una pala (pasto o tierra a camino) y la de atras una azada (camino a tierra de cultivo).
 * Usa las mismas listas de bloques que las herramientas del juego, asi tambien anda con bloques de otros mods.
 */
final class Tiller {
    private final R34Entity car; private double[] shovel, hoe;
    Tiller(R34Entity car) { this.car = car; }
    void reset() { shovel = hoe = null; }

    void tick(ServerLevel level, ServerPlayer player, float speed) {
        double[] s = edge(car.spec.shovelZ), h = edge(car.spec.hoeZ);
        if (speed > .15f && player.getAbilities().mayBuild) {
            int a = sweep(level, player, shovel, s, false), b = sweep(level, player, hoe, h, true); // un sonido por fila, no diez encimados
            if (a > 0) level.playSound(null, s[4], car.getY(), s[5], SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, .55F, .85F + level.getRandom().nextFloat() * .2F);
            if (b > 0) level.playSound(null, h[4], car.getY(), h[5], SoundEvents.HOE_TILL, SoundSource.BLOCKS, .7F, .85F + level.getRandom().nextFloat() * .2F);
        }
        shovel = s; hoe = h;
    }
    /** Extremos izquierdo y derecho de una fila (x z x z) y su centro. El corrimiento minimo hace que entren siempre diez bloques, nunca nueve ni once. */
    private double[] edge(double z) {
        double yaw = -Math.toRadians(car.getYRot()), s = Math.sin(yaw), c = Math.cos(yaw), w = car.spec.toolHalf, e = .003, d = z * CarModel.SCALE * Math.cos(Math.toRadians(car.getXRot())), x = car.getX() + d * s, y = car.getZ() + d * c;
        return new double[]{x + (w + e) * c, y - (w + e) * s, x - (w - e) * c, y + (w - e) * s, x, y};
    }
    /** Trabaja los bloques cuyo centro barrio la fila desde el tick anterior: no deja huecos ni a mayor velocidad ni en curva. */
    private int sweep(ServerLevel level, ServerPlayer player, double[] a, double[] b, boolean till) {
        if (a == null || Math.hypot(a[4] - b[4], a[5] - b[5]) > 8) return 0; int n = 0;
        int x0 = (int) Math.floor(Math.min(Math.min(a[0], a[2]), Math.min(b[0], b[2]))), x1 = (int) Math.floor(Math.max(Math.max(a[0], a[2]), Math.max(b[0], b[2]))), z0 = (int) Math.floor(Math.min(Math.min(a[1], a[3]), Math.min(b[1], b[3]))), z1 = (int) Math.floor(Math.max(Math.max(a[1], a[3]), Math.max(b[1], b[3])));
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { double px = x + .5, pz = z + .5;
            if (!in(px, pz, a[0], a[1], a[2], a[3], b[2], b[3]) && !in(px, pz, a[0], a[1], b[2], b[3], b[0], b[1])) continue;
            double back = (till ? car.spec.hoeZ : car.spec.shovelZ) * CarModel.SCALE * -Math.sin(Math.toRadians(car.getXRot())); BlockPos g = ground(level, px, car.getY(), car.getY() + back, pz); if (g != null && work(level, player, g, till)) n++; }
        return n;
    }
    private static boolean in(double x, double y, double ax, double ay, double bx, double by, double cx, double cy) {
        double p = (bx - ax) * (y - ay) - (by - ay) * (x - ax), q = (cx - bx) * (y - by) - (cy - by) * (x - bx), r = (ax - cx) * (y - cy) - (ay - cy) * (x - cx), e = 1e-9; return p >= -e && q >= -e && r >= -e || p <= e && q <= e && r <= e;
    }
    /** El piso a la vista en esa columna, hasta un escalon por encima o por debajo; pasto alto, flores y cultivos no cuentan. */
    static BlockPos ground(Level level, double x, double y0, double y1, double z) {
        int bx = (int) Math.floor(x), top = (int) Math.floor(Math.max(y0, y1) + .3) + 1, end = (int) Math.floor(Math.min(y0, y1) + .3) - 2, bz = (int) Math.floor(z); boolean open = free(level.getBlockState(new BlockPos(bx, top + 1, bz)));
        for (int k = top; k >= end; k--) { BlockPos p = new BlockPos(bx, k, bz); boolean f = free(level.getBlockState(p)); if (!f && open) return p; open = f; } return null;
    }
    private static boolean free(BlockState s) { return s.isAir() || plant(s); }
    private static boolean plant(BlockState s) { return s.getFluidState().isEmpty() && (s.canBeReplaced() || s.is(BlockTags.FLOWERS) || s.is(BlockTags.CROPS)); }
    static boolean soft(BlockState s) { return s.is(BlockTags.TURNS_INTO_DIRT_PATH) || s.is(BlockTags.TURNS_INTO_FARMLAND) || s.is(Blocks.FARMLAND); }

    private static boolean work(ServerLevel level, ServerPlayer player, BlockPos p, boolean till) {
        BlockState s = level.getBlockState(p); if (!s.is(BlockTags.TURNS_INTO_DIRT_PATH) && !(till && s.is(BlockTags.TURNS_INTO_FARMLAND)) || !level.mayInteract(player, p)) return false;
        BlockPos up = p.above(); BlockState a = level.getBlockState(up);
        if (!a.isAir()) { if (a.is(BlockTags.CROPS) || !plant(a)) return false; level.destroyBlock(up, true, player, 512); if (!level.getBlockState(up).isAir()) return false; } // corta la hierba y suelta lo que da
        if (s.is(BlockTags.TURNS_INTO_DIRT_PATH)) level.setBlock(p, s = Blocks.DIRT_PATH.defaultBlockState(), 11); // 1.o la pala
        if (till && s.is(BlockTags.TURNS_INTO_FARMLAND)) level.setBlock(p, Blocks.FARMLAND.defaultBlockState(), 11); // 2.o la azada
        return true;
    }
}
