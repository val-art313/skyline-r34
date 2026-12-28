package taladro;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** El modo de poner bloques: que bloques del piso cambia y con cuales se puede. Servidor y cliente usan lo mismo: lo marcado es lo que se cambia. */
public final class Pista {
    /** Ancho de la franja, y desde y hasta donde (adelante de la maquina) se van cambiando los bloques. */ public static final int ANCHO = 10;
    public static final double DESDE = 6, HASTA = 7.5, VISTA = 15;
    /** Bloques que valen recursos: de estos se gasta uno por cada uno que se pone; si no, con un diamante se harian infinitos. */
    public static final TagKey<Block> VALIOSOS = TagKey.create(Registries.BLOCK, Taladros.id("valiosos"));
    private Pista() { }

    /** El bloque de esa pila, o null si no es un bloque. */
    public static BlockState deMano(ItemStack s) { if (!(s.getItem() instanceof BlockItem b)) return null; BlockState e = b.getBlock().defaultBlockState(); return e.hasProperty(BlockStateProperties.PERSISTENT) ? e.setValue(BlockStateProperties.PERSISTENT, true) : e; }
    /** Solo bloques enteros y sin nada adentro: ni cofres, ni puertas, ni antorchas. */
    public static boolean sirve(BlockState e) { return !e.isAir() && !e.hasBlockEntity() && e.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 0 && entero(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, e); }
    private static boolean entero(net.minecraft.world.level.BlockGetter l, BlockPos p, BlockState e) { return e.isCollisionShapeFullBlock(l, p) || e.is(Blocks.DIRT_PATH) || e.is(Blocks.FARMLAND) || e.is(Blocks.SOUL_SAND) || e.is(Blocks.MUD); }

    /** Se puede cambiar: no es irrompible ni tiene cosas adentro. En el tunel tambien tapa los huecos del piso. */
    public static boolean cambia(Level l, BlockPos p, BlockState e) { return !l.isOutsideBuildHeight(p) && l.isLoaded(p) && !e.hasBlockEntity() && !e.is(Blocks.MOVING_PISTON) && (e.isAir() || !e.getFluidState().isEmpty() || e.getDestroySpeed(l, p) >= 0); }

    /** Los bloques del piso en la franja, entre dos distancias medidas desde el centro de la maquina. */
    public static List<BlockPos> piso(Level l, Vec3 o, float yaw, double desde, double hasta) {
        double r = Math.toRadians(yaw), s = Math.sin(r), c = Math.cos(r), m = ANCHO / 2.0, x0 = 1e9, x1 = -1e9, z0 = 1e9, z1 = -1e9; for (double a : new double[]{-m, m}) for (double b : new double[]{desde, hasta}) { double x = -s * b + c * a, z = c * b + s * a; x0 = Math.min(x0, x); x1 = Math.max(x1, x); z0 = Math.min(z0, z); z1 = Math.max(z1, z); }
        List<BlockPos> f = new ArrayList<>(); for (int x = Mth.floor(o.x + x0) - 1; x <= Mth.floor(o.x + x1) + 1; x++) for (int z = Mth.floor(o.z + z0) - 1; z <= Mth.floor(o.z + z1) + 1; z++) { double dx = x + .5 - o.x, dz = z + .5 - o.z, a = c * dx + s * dz, b = -s * dx + c * dz; if (a < -m || a >= m || b < desde || b >= hasta) continue; BlockPos p = columna(l, x, Mth.floor(o.y + .1), z); if (p != null) f.add(p); } return f;
    }
    /** El bloque de arriba de todo en esa columna, cerca de la altura de la maquina; null si ahi no hay que tocar (agua, paredes, arboles, cofres, irrompibles). */
    private static BlockPos columna(Level l, int x, int y, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y + 3, z); if (!l.isLoaded(p)) return null;
        for (int k = y + 3; k >= y - 5; k--) { p.set(x, k, z); BlockState e = l.getBlockState(p); if (e.isAir() || e.is(BlockTags.LEAVES)) continue; if (!e.getFluidState().isEmpty()) return null; if (e.is(Blocks.SNOW) || e.getCollisionShape(l, p).isEmpty()) continue;
            if (k == y + 3 || e.is(BlockTags.LOGS) && l.getBlockState(p.above()).is(BlockTags.LOGS) || e.hasBlockEntity() || e.getDestroySpeed(l, p) < 0 || !entero(l, p, e)) return null; return p.immutable(); } return null;
    }
}
