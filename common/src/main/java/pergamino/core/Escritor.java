package pergamino.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Guarda un pedazo del mundo como .litematic, para usarlo aca o en Litematica. */
public final class Escritor {
    private Escritor() { }
    private static CompoundTag punto(int x, int y, int z) { CompoundTag t = new CompoundTag(); t.putInt("x", x); t.putInt("y", y); t.putInt("z", z); return t; }
    /** Con las claves de ahora y las de antes de la 26.4, para que lo abra cualquier programa. */
    private static CompoundTag bloque(BlockState s) {
        CompoundTag t = NbtUtils.writeBlockState(s); t.putString("Name", BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString()); CompoundTag p = new CompoundTag(); for (Property<?> q : s.getProperties()) p.putString(q.getName(), valor(s, q)); if (!p.isEmpty()) t.put("Properties", p); return t;
    }
    private static <T extends Comparable<T>> String valor(BlockState s, Property<T> p) { return p.getName(s.getValue(p)); }
    /** Devuelve cuantos bloques guardo. */
    public static int guardar(BlockGetter mundo, BlockPos a, BlockPos b, String nombre, String autor, Path archivo) throws IOException {
        int x0 = Math.min(a.getX(), b.getX()), y0 = Math.min(a.getY(), b.getY()), z0 = Math.min(a.getZ(), b.getZ()), ax = Math.abs(a.getX() - b.getX()) + 1, ay = Math.abs(a.getY() - b.getY()) + 1, az = Math.abs(a.getZ() - b.getZ()) + 1; int[] d = new int[ax * ay * az]; Map<BlockState, Integer> m = new HashMap<>(); ListTag pal = new ListTag(); int n = 0, i = 0; BlockState aire = Blocks.AIR.defaultBlockState(); m.put(aire, 0); pal.add(bloque(aire)); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = 0; y < ay; y++) for (int z = 0; z < az; z++) for (int x = 0; x < ax; x++, i++) { BlockState s = mundo.getBlockState(p.set(x0 + x, y0 + y, z0 + z)); if (s.isAir()) continue; Integer k = m.get(s); if (k == null) { k = m.size(); m.put(s, k); pal.add(bloque(s)); } d[i] = k; n++; }
        int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(m.size() - 1)); long[] w = new long[(int) (((long) d.length * bits + 63) / 64)];
        for (i = 0; i < d.length; i++) { long o = (long) i * bits; int q = (int) (o >> 6), f = (int) (o & 63); w[q] |= (long) d[i] << f; if (f + bits > 64) w[q + 1] |= (long) d[i] >>> 64 - f; }
        long ya = System.currentTimeMillis(); CompoundTag t = new CompoundTag(), meta = new CompoundTag(), r = new CompoundTag(), rs = new CompoundTag(); t.putInt("Version", 6); t.putInt("SubVersion", 1); t.putInt("MinecraftDataVersion", SharedConstants.getCurrentVersion().dataVersion().version());
        meta.putString("Name", nombre); meta.putString("Author", autor); meta.putString("Description", ""); meta.putInt("RegionCount", 1); meta.putInt("TotalVolume", d.length); meta.putInt("TotalBlocks", n); meta.putLong("TimeCreated", ya); meta.putLong("TimeModified", ya); meta.put("EnclosingSize", punto(ax, ay, az)); t.put("Metadata", meta);
        r.put("Position", punto(0, 0, 0)); r.put("Size", punto(ax, ay, az)); r.put("BlockStatePalette", pal); r.putLongArray("BlockStates", w); for (String k : new String[]{"TileEntities", "Entities", "PendingBlockTicks", "PendingFluidTicks"}) r.put(k, new ListTag()); rs.put(nombre, r); t.put("Regions", rs);
        Files.createDirectories(archivo.getParent()); NbtIo.writeCompressed(t, archivo); return n;
    }
}
