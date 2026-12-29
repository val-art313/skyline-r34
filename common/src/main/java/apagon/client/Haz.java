package apagon.client;

import apagon.Linterna;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La luz de las linternas: bloques de luz que solo existen en el juego del que mira, nunca en el mundo guardado. */
public final class Haz {
    private static final int BANDERAS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE; private static final Map<BlockPos, Integer> PUESTAS = new HashMap<>(); private static ClientLevel nivel;
    private Haz() { }
    public static int puestas() { return PUESTAS.size(); }
    static void tick(Minecraft m) {
        if (m.level != nivel) { PUESTAS.clear(); nivel = m.level; } if (nivel == null || m.player == null) return; Map<BlockPos, Integer> q = new HashMap<>(); Vec3 c = m.gameRenderer.mainCamera().position();
        for (Player p : nivel.players()) if (!p.isSpectator() && p.position().distanceToSqr(c) < 48 * 48 && Linterna.alumbra(p)) alumbrar(p, q);
        for (Iterator<Map.Entry<BlockPos, Integer>> i = PUESTAS.entrySet().iterator(); i.hasNext(); ) { var e = i.next(); BlockState s = nivel.getBlockState(e.getKey()); boolean mia = s.is(Blocks.LIGHT); if (!mia) { i.remove(); continue; } if (!q.containsKey(e.getKey())) { nivel.setBlock(e.getKey(), Blocks.AIR.defaultBlockState(), BANDERAS, 0); i.remove(); } }
        q.forEach((p, v) -> { Integer y = PUESTAS.get(p); if (y != null && Math.abs(y - v) < 2) return; if (y == null && !nivel.getBlockState(p).is(Blocks.AIR)) return; nivel.setBlock(p, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, v), BANDERAS, 0); PUESTAS.put(p, v); });
    }
    private static void alumbrar(Player p, Map<BlockPos, Integer> q) {
        Vec3 o = p.getEyePosition(), v = p.getLookAngle(); BlockHitResult h = nivel.clip(new ClipContext(o, o.add(v.scale(Linterna.ALCANCE)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)); double d = h.getType() == HitResult.Type.MISS ? Linterna.ALCANCE : h.getLocation().distanceTo(o); Vec3 f = o.add(v.scale(Math.max(0, d - .55)));
        if (h.getType() != HitResult.Type.MISS) f = f.add(Vec3.atLowerCornerOf(h.getDirection().getUnitVec3i()).scale(.2)); poner(q, f, (int) Math.round(15 - d * .22)); if (d > 5) poner(q, o.add(v.scale(d * .55)), (int) Math.round(11 - d * .15)); poner(q, o.add(v.scale(Math.min(.8, d * .4))), 5);
    }
    private static void poner(Map<BlockPos, Integer> q, Vec3 v, int n) {
        BlockPos p = BlockPos.containing(v); if (!nivel.isLoaded(p)) return; if (!libre(p)) { BlockPos m = null; double k = 9; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) { BlockPos a = p.relative(d); double z = a.distToCenterSqr(v); if (libre(a) && z < k) { k = z; m = a; } } if (m == null) return; p = m; } q.merge(p.immutable(), Math.clamp(n, 1, 15), Math::max);
    }
    private static boolean libre(BlockPos p) { return nivel.getBlockState(p).is(Blocks.AIR) || PUESTAS.containsKey(p); }
}
