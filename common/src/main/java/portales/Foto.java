package portales;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import net.minecraft.world.phys.Vec3;

/**
 * Foto en 3D de los bloques que rodean a un portal. Se manda al cliente para que el otro portal muestre ese lugar aunque
 * este a miles de bloques. Se saca de a tajadas para no trabar el servidor.
 */
public final class Foto {
    public static final int SX = 96, SY = 64, SZ = 96, N = SX * SY * SZ, BX = SX / 4, BZ = SZ / 4;
    private static final int STEP = 12;
    private final ServerLevel level; private final int ox, oy, oz, cy; private BlockState[] cells = new BlockState[N]; private final byte[] light = new byte[N]; private final boolean[] solid = new boolean[N], hidden = new boolean[N]; private final int[] biomes = new int[BX * BZ];
    private int x, pass; private CompletableFuture<byte[]> job; private boolean failed;

    Foto(ServerLevel level, Vec3 c, Vec3 n) { this.level = level; ox = (int) Math.floor(c.x) - SX / 2; oy = (int) Math.floor(c.y) - (cy = middle(n)); oz = (int) Math.floor(c.z) - SZ / 2; }
    /** Si el portal mira para abajo se guarda mas de lo que hay abajo, y al reves. */ private static int middle(Vec3 n) { return (int) Math.round(28 - 23 * n.y); }
    static int at(int x, int y, int z) { return (x * SZ + z) * SY + y; }
    boolean failed() { return failed; }

    /** Avanza unas tajadas. Devuelve la foto comprimida cuando esta lista. */
    byte[] work(int speed) {
        if (job != null) { if (!job.isDone()) return null; try { return job.join(); } catch (RuntimeException e) { failed = true; return null; } }
        for (int i = 0; i < STEP * speed && pass < 2; i++) { if (pass == 0) read(x); else lights(x); if (++x == SX) { x = 0; pass++; } }
        if (pass == 2) { pass = 3; job = CompletableFuture.supplyAsync(this::pack, Util.backgroundExecutor()); } return null;
    }
    private void read(int x) {
        BlockState air = Blocks.AIR.defaultBlockState(); int wx = ox + x; var ids = level.registryAccess().lookupOrThrow(Registries.BIOME); BlockState lastState = null; boolean lastSolid = false;
        for (int z = 0; z < SZ; z++) { int wz = oz + z; LevelChunk c = level.getChunkSource().getChunkNow(wx >> 4, wz >> 4); LevelChunkSection[] sec = c == null ? null : c.getSections(); int base = at(x, 0, z), min = level.getMinY();
            for (int y = 0; y < SY; y++) { int wy = oy + y, s = wy - min >> 4; BlockState b = air; if (sec != null && wy >= min && s < sec.length && !sec[s].hasOnlyAir()) b = sec[s].getBlockState(wx & 15, wy & 15, wz & 15);
                cells[base + y] = b; if (b != lastState) { lastState = b; lastSolid = b.isSolidRender(); } solid[base + y] = lastSolid; }
            if (x % 4 == 2 && z % 4 == 2) biomes[x / 4 * BZ + z / 4] = sec == null ? 0 : ids.getId(level.getBiome(new BlockPos(wx, Math.max(min, oy + cy), wz)).value()); }
    }
    /** Pegado al portal se guardan todos los bloques, aunque esten tapados: el circulo los puede cortar al medio. */
    public static boolean core(int x, int y, int z, int cy) { return Math.abs(x - SX / 2) < 4 && Math.abs(y - cy) < 4 && Math.abs(z - SZ / 2) < 4; }
    private boolean solid(int x, int y, int z) { return x < 0 || y < 0 || z < 0 || x >= SX || y >= SY || z >= SZ || solid[at(x, y, z)]; }
    private boolean open(int x, int y, int z) { return x < 0 || y < 0 || z < 0 || x >= SX || y >= SY || z >= SZ || cells[at(x, y, z)].isAir(); }
    private void lights(int x) {
        LayerLightEventListener sky = level.getLightEngine().getLayerListener(LightLayer.SKY), block = level.getLightEngine().getLayerListener(LightLayer.BLOCK); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int z = 0; z < SZ; z++) for (int y = 0; y < SY; y++) { int i = at(x, y, z);
            if (solid[i]) { hidden[i] = !core(x, y, z, cy) && solid(x - 1, y, z) && solid(x + 1, y, z) && solid(x, y - 1, z) && solid(x, y + 1, z) && solid(x, y, z - 1) && solid(x, y, z + 1); continue; }
            if (cells[i].isAir() && open(x - 1, y, z) && open(x + 1, y, z) && open(x, y - 1, z) && open(x, y + 1, z) && open(x, y, z - 1) && open(x, y, z + 1)) continue;
            p.set(ox + x, oy + y, oz + z); light[i] = (byte) (sky.getLightValue(p) << 4 | block.getLightValue(p)); }
    }
    private byte[] pack() {
        Map<BlockState, Integer> pal = new HashMap<>(); List<Integer> ids = new ArrayList<>(); byte[] lo = new byte[N], hi = new byte[N];
        for (int i = 0; i < N; i++) { int k = 0; if (!hidden[i]) { BlockState b = cells[i]; Integer q = pal.get(b); if (q == null) { ids.add(Block.getId(b)); pal.put(b, q = ids.size()); } k = q; } lo[i] = (byte) k; hi[i] = (byte) (k >> 8); }
        cells = null; ByteArrayOutputStream out = new ByteArrayOutputStream(); num(out, ox); num(out, oy); num(out, oz); num(out, cy); num(out, ids.size()); for (int i : ids) num(out, i); for (int b : biomes) num(out, b);
        out.writeBytes(lo); out.writeBytes(hi); out.writeBytes(light); byte[] raw = out.toByteArray(); Deflater d = new Deflater(4); d.setInput(raw); d.finish(); ByteArrayOutputStream z = new ByteArrayOutputStream(); num(z, raw.length); byte[] buf = new byte[8192]; while (!d.finished()) z.write(buf, 0, d.deflate(buf)); d.end(); return z.toByteArray();
    }
    private static void num(ByteArrayOutputStream o, int v) { o.write(v >> 24); o.write(v >> 16); o.write(v >> 8); o.write(v); }

    /** La foto ya abierta, del lado del cliente. */
    public static final class Abierta {
        public final int ox, oy, oz, cy; public final BlockState[] palette; public final int[] biomes = new int[BX * BZ]; private final byte[] raw; private final int lo, hi, li;
        public Abierta(byte[] z) {
            int n = num(z, 0); if (n < N * 3 || n > N * 3 + (1 << 22)) throw new IllegalArgumentException("foto rota"); raw = new byte[n]; Inflater f = new Inflater(); f.setInput(z, 4, z.length - 4); try { int k = 0; while (k < n) { int r = f.inflate(raw, k, n - k); if (r <= 0) throw new IllegalArgumentException("foto incompleta"); k += r; } } catch (DataFormatException e) { throw new IllegalArgumentException(e); } finally { f.end(); }
            ox = num(raw, 0); oy = num(raw, 4); oz = num(raw, 8); int c = num(raw, 16), p = 20; cy = num(raw, 12); palette = new BlockState[c + 1]; for (int i = 1; i <= c; i++, p += 4) palette[i] = Block.stateById(num(raw, p)); palette[0] = Blocks.STONE.defaultBlockState(); for (int i = 0; i < biomes.length; i++, p += 4) biomes[i] = num(raw, p); lo = p; hi = p + N; li = hi + N;
        }
        private static int num(byte[] b, int i) { return (b[i] & 255) << 24 | (b[i + 1] & 255) << 16 | (b[i + 2] & 255) << 8 | b[i + 3] & 255; }
        public static boolean inside(int x, int y, int z) { return x >= 0 && y >= 0 && z >= 0 && x < SX && y < SY && z < SZ; }
        /** 0: bloque macizo que no se ve. */ public int index(int x, int y, int z) { int i = at(x, y, z); return raw[lo + i] & 255 | (raw[hi + i] & 255) << 8; }
        public BlockState state(int x, int y, int z) { return inside(x, y, z) ? palette[index(x, y, z)] : Blocks.AIR.defaultBlockState(); }
        public int sky(int x, int y, int z) { return inside(x, y, z) ? (raw[li + at(x, y, z)] & 255) >> 4 : 15; }
        public int block(int x, int y, int z) { return inside(x, y, z) ? raw[li + at(x, y, z)] & 15 : 0; }
        /** Luz para algo que esta en el aire: baja hasta la primera celda cerca de un bloque, que es donde se midio. */
        public int light(int x, int y, int z) { int s = 0, b = 0, k = 0; for (; k < 24 && y - k >= 0; k++) { s = sky(x, y - k, z); b = block(x, y - k, z); if (s + b > 0 || inside(x, y - k, z) && !palette[index(x, y - k, z)].isAir()) break; } return net.minecraft.util.LightCoordsUtil.pack(Math.max(0, b - k), s + b == 0 && k >= 24 ? 15 : s); }
        public Biome biome(net.minecraft.core.Registry<Biome> r, int x, int z) { return r.byId(biomes[Math.clamp(x / 4, 0, BX - 1) * BZ + Math.clamp(z / 4, 0, BZ - 1)]); }
    }
}
