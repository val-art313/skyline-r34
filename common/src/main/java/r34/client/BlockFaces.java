package r34.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3fc;
import r34.core.HeadlightMap;

/** Entrega las caras reales de los bloques (con su textura) al haz de los faros. */
final class BlockFaces implements HeadlightMap.World {
    private static final Direction[] DIRS = Direction.values();
    private final Level level; private final BlockStateModelSet models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(), next = new BlockPos.MutableBlockPos(); private final RandomSource random = RandomSource.create(0); private final List<BlockStateModelPart> parts = new ArrayList<>(); private final HeadlightMap.Face face = new HeadlightMap.Face();
    BlockFaces(Level level) { this.level = level; }

    /** Si ese pedazo de mundo todavia no aparecio en pantalla, la luz quedaria flotando en el aire. */
    private final java.util.HashMap<Long, Boolean> shown = new java.util.HashMap<>();
    private boolean shown(int x, int y, int z) { return shown.computeIfAbsent(BlockPos.asLong(x >> 4, y >> 4, z >> 4), k -> { Minecraft m = Minecraft.getInstance(); return m.levelRenderer.isSectionCompiledAndVisible(pos, (long) (m.options.chunkSectionFadeInTime().get() * 1000)); }); }

    @Override public boolean solid(double x, double y, double z) { next.set((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); return level.getBlockState(next).isSolidRender(); }
    @Override public void faces(int x, int y, int z, HeadlightMap.FaceSink out) {
        pos.set(x, y, z); BlockState s = level.getBlockState(pos); if (s.isAir() || !shown(x, y, z)) return; boolean any = false, solid = s.isSolidRender(); int open = 0;
        for (Direction d : DIRS) { if (d == Direction.DOWN) continue; next.set(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()); if (!level.getBlockState(next).isSolidRender()) { open |= 1 << d.ordinal(); any = true; } }
        if (!any) return; if (!solid && s.getCollisionShape(level, pos).isEmpty()) return; // plantas: llevan desplazamiento propio
        parts.clear(); random.setSeed(s.getSeed(pos)); models.get(s).collectParts(random, parts); int tint = -1;
        for (BlockStateModelPart p : parts) for (int i = 0; i <= DIRS.length; i++) { Direction d = i < DIRS.length ? DIRS[i] : null; if (d != null && (open >> d.ordinal() & 1) == 0) continue;
            for (BakedQuad q : p.getQuads(d)) { Direction n = q.direction(); if (n == Direction.DOWN) continue; boolean t = q.materialInfo().tintIndex() >= 0; if (t && tint == -1) tint = tint(s); face.tint = t ? tint & 0xFFFFFF : 0xFFFFFF; put(q, n); out.face(face); } }
    }
    private void put(BakedQuad q, Direction n) { face.nx = n.getStepX(); face.ny = n.getStepY(); face.nz = n.getStepZ(); v(0, q.position0(), q.packedUV0()); v(1, q.position1(), q.packedUV1()); v(2, q.position2(), q.packedUV2()); v(3, q.position3(), q.packedUV3()); }
    private void v(int i, Vector3fc p, long uv) { face.pos[i * 3] = p.x(); face.pos[i * 3 + 1] = p.y(); face.pos[i * 3 + 2] = p.z(); face.uv[i * 2] = UVPair.unpackU(uv); face.uv[i * 2 + 1] = UVPair.unpackV(uv); }
    private int tint(BlockState s) { String n = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); if (!(level instanceof ClientLevel c)) return 0xFFFFFF; return c.getBlockTint(pos, n.contains("leaves") || n.contains("vine") ? BiomeColors.FOLIAGE_COLOR_RESOLVER : BiomeColors.GRASS_COLOR_RESOLVER); }
}
