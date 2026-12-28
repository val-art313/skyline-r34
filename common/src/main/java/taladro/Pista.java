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
    /** Cuantos bloques rellena para abajo el modo de 1 de ancho. */ public static final int HONDO = 20;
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
    public static List<BlockPos> piso(Level l, Vec3 o, float yaw, double desde, double hasta, Modo modo) {
        double r = Math.toRadians(yaw), s = Math.sin(r), c = Math.cos(r), m = modo.ancho() / 2.0, x0 = 1e9, x1 = -1e9, z0 = 1e9, z1 = -1e9; for (double a : new double[]{-m, m}) for (double b : new double[]{desde, hasta}) { double x = -s * b + c * a, z = c * b + s * a; x0 = Math.min(x0, x); x1 = Math.max(x1, x); z0 = Math.min(z0, z); z1 = Math.max(z1, z); }
        List<BlockPos> f = new ArrayList<>(); for (int x = Mth.floor(o.x + x0) - 1; x <= Mth.floor(o.x + x1) + 1; x++) for (int z = Mth.floor(o.z + z0) - 1; z <= Mth.floor(o.z + z1) + 1; z++) { double dx = x + .5 - o.x, dz = z + .5 - o.z, a = c * dx + s * dz, b = -s * dx + c * dz; if (a < -m || a >= m || b < desde || b >= hasta) continue; BlockPos p = modo.hondo() ? tapa(l, x, Mth.floor(o.y + .1), z) : columna(l, x, Mth.floor(o.y + .1), z); if (p != null) f.add(p); } return f;
    }
    /** Desde donde se rellena para abajo: el piso o, si hay un pozo, un barranco o agua, a la altura del piso de la maquina (asi queda un camino). */
    private static BlockPos tapa(Level l, int x, int y, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y + 3, z); if (!l.isLoaded(p)) return null;
        for (int k = y + 3; k >= y - 3; k--) { p.set(x, k, z); BlockState e = l.getBlockState(p); if (e.isAir() || e.is(BlockTags.LEAVES)) continue; if (!e.getFluidState().isEmpty()) { if (k >= y) return null; break; } if (e.is(Blocks.SNOW) || e.getCollisionShape(l, p).isEmpty()) continue; return columna(l, x, y, z); } return new BlockPos(x, y - 1, z);
    }
    /** La columna entera, de abajo para arriba (asi la arena tiene donde apoyarse). */
    public static List<BlockPos> columna(BlockPos tapa) { List<BlockPos> f = new ArrayList<>(HONDO); for (int k = HONDO - 1; k >= 0; k--) f.add(tapa.below(k)); return f; }
    /** Que va en cada lugar: con cesped, arriba cesped y abajo tierra, porque el cesped enterrado se seca solo. */
    public static BlockState en(BlockState m, boolean arriba) { return !arriba && m.is(Blocks.GRASS_BLOCK) ? Blocks.DIRT.defaultBlockState() : m; }
    public static boolean hecha(Level l, BlockPos tapa, BlockState m) { for (int k = 0; k < HONDO; k++) { BlockPos p = tapa.below(k); BlockState e = l.getBlockState(p); if (!e.is(en(m, k == 0).getBlock()) && cambia(l, p, e)) return false; } return true; }

    /** El bloque de arriba de todo en esa columna, cerca de la altura de la maquina; null si ahi no hay que tocar (agua, paredes, arboles, cofres, irrompibles). */
    private static BlockPos columna(Level l, int x, int y, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y + 3, z); if (!l.isLoaded(p)) return null;
        for (int k = y + 3; k >= y - 5; k--) { p.set(x, k, z); BlockState e = l.getBlockState(p); if (e.isAir() || e.is(BlockTags.LEAVES)) continue; if (!e.getFluidState().isEmpty()) return null; if (e.is(Blocks.SNOW) || e.getCollisionShape(l, p).isEmpty()) continue;
            if (k == y + 3 || e.is(BlockTags.LOGS) && l.getBlockState(p.above()).is(BlockTags.LOGS) || e.hasBlockEntity() || e.getDestroySpeed(l, p) < 0 || !entero(l, p, e)) return null; return p.immutable(); } return null;
    }
}
