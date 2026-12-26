package portales.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import portales.Foto;
import portales.Mensajes;

/** Las caras de los bloques del otro lado, ya giradas a los ejes del portal por el que se mira. */
final class Malla {
    private static final Direction[] DIRS = Direction.values(); private static final int MAX = 140000;
    /** Por cara: 4 vertices de x, y, z, u, v, tono. */ float[] v = new float[4096 * 24]; int[] color = new int[4096], light = new int[4096]; /** centro x, y, z, radio, normal x, y, z */ float[] c = new float[4096 * 7]; boolean[] clear = new boolean[4096]; int n;
    private final Foto.Abierta f; private final Mundo world; final portales.Marco frame; private final double bx, by, bz; private final float[] p = new float[12], uv = new float[8], tone = new float[4];

    private Malla(Foto.Abierta f, Mensajes.Vista m, ClientLevel level) { this.f = f; world = new Mundo(f, level); bx = m.x() - f.ox; by = m.y() - f.oy; bz = m.z() - f.oz; frame = m.frame(); }

    static Malla build(Foto.Abierta f, Mensajes.Vista m, ClientLevel level) {
        Malla r = new Malla(f, m, level); Minecraft mc = Minecraft.getInstance(); BlockStateModelSet models = mc.getModelManager().getBlockStateModelSet(); RandomSource random = RandomSource.create(0); List<BlockStateModelPart> parts = new ArrayList<>(); BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < Foto.SX; x++) for (int z = 0; z < Foto.SZ; z++) for (int y = 0; y < Foto.SY && r.n < MAX; y++) { int k = f.index(x, y, z); if (k == 0) continue; BlockState s = f.palette[k]; if (s.isAir()) continue; r.fluid(x, y, z, s, mc); if (s.getBlock() instanceof net.minecraft.world.level.block.EntityBlock && r.chests.size() < 200) { r.chests.add(new BlockPos(f.ox + x, f.oy + y, f.oz + z)); r.chestStates.add(s); } if (s.getRenderShape() != RenderShape.MODEL) continue;
            int open = 0; boolean leaves = s.getBlock() instanceof LeavesBlock; for (Direction d : DIRS) { int a = x + d.getStepX(), b = y + d.getStepY(), g = z + d.getStepZ(); if (!Foto.Abierta.inside(a, b, g)) continue; if (r.solid(a, b, g) && !Foto.core(x, y, z, f.cy)) continue; BlockState o = f.state(a, b, g); if (o == s && (leaves || glass(s))) continue; open |= 1 << d.ordinal(); }
            pos.set(f.ox + x, f.oy + y, f.oz + z); parts.clear(); random.setSeed(s.getSeed(pos)); models.get(s).collectParts(random, parts); Vec3 off = s.getOffset(pos); int[] tints = {-2, -2, -2, -2};
            for (BlockStateModelPart part : parts) for (int i = 0; i <= DIRS.length; i++) { Direction d = i < DIRS.length ? DIRS[i] : null; if (d != null && (open >> d.ordinal() & 1) == 0) continue;
                for (BakedQuad q : part.getQuads(d)) r.block(q, d, x, y, z, s, pos, off, tints, mc); } }
        return r;
    }
    private final List<BlockPos> chests = new ArrayList<>(); private final List<BlockState> chestStates = new ArrayList<>();
    List<BlockEntity> boxes(ClientLevel level) { List<BlockEntity> r = new ArrayList<>(); for (int i = 0; i < chests.size(); i++) try { BlockEntity e = ((net.minecraft.world.level.block.EntityBlock) chestStates.get(i).getBlock()).newBlockEntity(chests.get(i), chestStates.get(i)); if (e != null) { e.setLevel(level); r.add(e); } } catch (RuntimeException ignored) { } return r; }
    private static boolean glass(BlockState s) { String n = s.getBlock().getClass().getSimpleName(); return n.contains("Glass") || n.contains("Transparent"); }
    private boolean solid(int x, int y, int z) { if (!Foto.Abierta.inside(x, y, z)) return false; int k = f.index(x, y, z); return k == 0 || f.palette[k].isSolidRender(); }

    private void block(BakedQuad q, Direction face, int x, int y, int z, BlockState s, BlockPos pos, Vec3 off, int[] tints, Minecraft mc) {
        for (int i = 0; i < 4; i++) { Vector3fc a = q.position(i); long t = q.packedUV(i); p[i * 3] = a.x(); p[i * 3 + 1] = a.y(); p[i * 3 + 2] = a.z(); uv[i * 2] = UVPair.unpackU(t); uv[i * 2 + 1] = UVPair.unpackV(t); }
        Direction n = q.direction(); boolean full = face != null; int lx = x, ly = y, lz = z; if (full) { lx += face.getStepX(); ly += face.getStepY(); lz += face.getStepZ(); }
        float shade = q.materialInfo().shadeDirectionOverride() == null ? shade(n) : shade(q.materialInfo().shadeDirectionOverride()); for (int i = 0; i < 4; i++) tone[i] = full ? shade * ao(lx, ly, lz, face, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]) : shade;
        int sky = f.sky(lx, ly, lz), block = f.block(lx, ly, lz); if (solid(x, y, z) && !full && sky == 0) for (Direction d : DIRS) sky = Math.max(sky, f.sky(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ())); block = Math.max(block, Math.max(s.getLightEmission(), q.materialInfo().lightEmission()));
        int col = -1, t = q.materialInfo().tintIndex(); if (t >= 0) { if (t < 4 && tints[t] != -2) col = tints[t]; else { BlockTintSource src = mc.getBlockColors().getTintSource(s, t); if (src != null) col = src.colorInWorld(s, world, pos) | 0xFF000000; if (t < 4) tints[t] = col; } }
        put(x + off.x, y + off.y, z + off.z, col, LightCoordsUtil.pack(block, sky), q.materialInfo().layer() == ChunkSectionLayer.TRANSLUCENT);
    }
    private static float shade(Direction d) { return switch (d) { case UP -> 1; case DOWN -> .5F; case NORTH, SOUTH -> .8F; default -> .6F; }; }
    /** Sombra suave en las esquinas, como la del juego. */
    private float ao(int x, int y, int z, Direction d, float px, float py, float pz) {
        int a = px > .5F ? 1 : -1, b = py > .5F ? 1 : -1, c = pz > .5F ? 1 : -1; boolean s, t, k;
        switch (d.getAxis()) { case X -> { s = solid(x, y + b, z); t = solid(x, y, z + c); k = solid(x, y + b, z + c); } case Y -> { s = solid(x + a, y, z); t = solid(x, y, z + c); k = solid(x + a, y, z + c); } default -> { s = solid(x + a, y, z); t = solid(x, y + b, z); k = solid(x + a, y + b, z); } }
        return 1 - .2F * ((s ? 1 : 0) + (t ? 1 : 0) + (k || s && t ? 1 : 0));
    }
    private void fluid(int x, int y, int z, BlockState s, Minecraft mc) {
        FluidState w = s.getFluidState(); if (w.isEmpty()) return; TextureAtlasSprite t = mc.getModelManager().getFluidStateModelSet().get(w).stillMaterial().sprite(); boolean water = w.is(FluidTags.WATER); int col = water ? world.getBlockTint(new BlockPos(f.ox + x, f.oy + y, f.oz + z), (b, a, c) -> b.getWaterColor()) | 0xFF000000 : -1;
        boolean up = same(f.state(x, y + 1, z).getFluidState(), w); float h = up ? 1 : Math.max(.12F, w.getOwnHeight()), e = .001F;
        for (Direction d : DIRS) { int a = x + d.getStepX(), b = y + d.getStepY(), c = z + d.getStepZ(); if (!Foto.Abierta.inside(a, b, c) || same(f.state(a, b, c).getFluidState(), w) || d != Direction.UP && solid(a, b, c)) continue;
            float o = 1 - e; float[] g = switch (d) { case UP -> new float[]{0, h, 0, 0, h, 1, 1, h, 1, 1, h, 0}; case DOWN -> new float[]{0, e, 1, 0, e, 0, 1, e, 0, 1, e, 1}; case NORTH -> new float[]{1, h, e, 1, 0, e, 0, 0, e, 0, h, e}; case SOUTH -> new float[]{0, h, o, 0, 0, o, 1, 0, o, 1, h, o}; case WEST -> new float[]{e, h, 0, e, 0, 0, e, 0, 1, e, h, 1}; case EAST -> new float[]{o, h, 1, o, 0, 1, o, 0, 0, o, h, 0}; };
            System.arraycopy(g, 0, p, 0, 12); float u0 = t.getU0(), u1 = t.getU1(), v0 = t.getV0(), v1 = t.getV1(); uv[0] = u0; uv[1] = v0; uv[2] = u0; uv[3] = v1; uv[4] = u1; uv[5] = v1; uv[6] = u1; uv[7] = v0; Arrays.fill(tone, shade(d));
            put(x, y, z, col, LightCoordsUtil.pack(Math.max(f.block(x, y, z), s.getLightEmission()), Math.max(f.sky(x, y, z), f.sky(a, b, c))), water); if (d == Direction.UP) { flip(); put(x, y, z, col, light[n - 1], water); } }
    }
    private static boolean same(FluidState a, FluidState b) { return a.is(FluidTags.WATER) && b.is(FluidTags.WATER) || a.is(FluidTags.LAVA) && b.is(FluidTags.LAVA) || !a.isEmpty() && a.getType() == b.getType(); }
    private void flip() { for (int k = 0; k < 3; k++) { float t = p[3 + k]; p[3 + k] = p[9 + k]; p[9 + k] = t; } for (int k = 0; k < 2; k++) { float t = uv[2 + k]; uv[2 + k] = uv[6 + k]; uv[6 + k] = t; } }

    private void put(double ox, double oy, double oz, int col, int lt, boolean trans) {
        if ((n + 1) * 24 > v.length) { int m = color.length * 2; v = Arrays.copyOf(v, m * 24); color = Arrays.copyOf(color, m); light = Arrays.copyOf(light, m); c = Arrays.copyOf(c, m * 7); clear = Arrays.copyOf(clear, m); }
        int o = n * 24; float cx = 0, cy = 0, cz = 0;
        for (int i = 0; i < 4; i++) { double x = ox + p[i * 3] - bx, y = oy + p[i * 3 + 1] - by, z = oz + p[i * 3 + 2] - bz; int k = o + i * 6; // ejes del portal de salida, y media vuelta
            v[k] = (float) -(x * frame.r.x + y * frame.r.y + z * frame.r.z); v[k + 1] = (float) (x * frame.u.x + y * frame.u.y + z * frame.u.z); v[k + 2] = (float) -(x * frame.n.x + y * frame.n.y + z * frame.n.z); v[k + 3] = uv[i * 2]; v[k + 4] = uv[i * 2 + 1]; v[k + 5] = tone[i]; cx += v[k] / 4; cy += v[k + 1] / 4; cz += v[k + 2] / 4; }
        float r = 0; for (int i = 0; i < 4; i++) { float a = v[o + i * 6] - cx, b = v[o + i * 6 + 1] - cy, d = v[o + i * 6 + 2] - cz; r = Math.max(r, a * a + b * b + d * d); }
        float ax = v[o + 12] - v[o], ay = v[o + 13] - v[o + 1], az = v[o + 14] - v[o + 2], ex = v[o + 18] - v[o + 6], ey = v[o + 19] - v[o + 7], ez = v[o + 20] - v[o + 8]; int k = n * 7;
        c[k] = cx; c[k + 1] = cy; c[k + 2] = cz; c[k + 3] = (float) Math.sqrt(r); c[k + 4] = ay * ez - az * ey; c[k + 5] = az * ex - ax * ez; c[k + 6] = ax * ey - ay * ex; color[n] = col; light[n] = lt; clear[n] = trans; n++;
    }

    /** Lo minimo de un mundo para que el juego pueda elegir el verde del pasto y de las hojas. */
    private static final class Mundo implements BlockAndTintGetter {
        private final Foto.Abierta f; private final ClientLevel level; private final Registry<Biome> biomes;
        Mundo(Foto.Abierta f, ClientLevel level) { this.f = f; this.level = level; biomes = level.registryAccess().lookupOrThrow(Registries.BIOME); }
        @Override public CardinalLighting cardinalLighting() { return CardinalLighting.DEFAULT; }
        @Override public int getBlockTint(BlockPos p, ColorResolver r) { int s = 0, a = 0, g = 0, b = 0; for (int i = -4; i <= 4; i += 4) for (int j = -4; j <= 4; j += 4) { Biome o = f.biome(biomes, p.getX() - f.ox + i, p.getZ() - f.oz + j); if (o == null) continue; int c = r.getColor(o, p.getX() + i, p.getZ() + j); a += c >> 16 & 255; g += c >> 8 & 255; b += c & 255; s++; } return s == 0 ? 0xFF7FB238 : 0xFF000000 | a / s << 16 | g / s << 8 | b / s; }
        @Override public LevelLightEngine getLightEngine() { return level.getLightEngine(); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return null; }
        @Override public BlockState getBlockState(BlockPos p) { return f.state(p.getX() - f.ox, p.getY() - f.oy, p.getZ() - f.oz); }
        @Override public FluidState getFluidState(BlockPos p) { return getBlockState(p).getFluidState(); }
        @Override public int getHeight() { return level.getHeight(); }
        @Override public int getMinY() { return level.getMinY(); }
    }
}
