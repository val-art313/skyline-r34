package apagon;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Decide cuando se corta la luz y a quien le toca. */
public final class Director {
    private static final String MARCA = "apagon.nivel.";
    /** Un corte en marcha: primero parpadea, despues se apaga y mas tarde aparece El Inquilino. */
    private static final class Corte { BlockPos generador; int t, espera; boolean tormenta; }
    private static final Map<UUID, Corte> CORTES = new HashMap<>(); private static final Map<UUID, Integer> FALTA = new HashMap<>();
    private Director() { }
    public static void limpiar() { CORTES.clear(); FALTA.clear(); CableItem.limpiar(); Red.limpiar(); Cuarto.limpiar(); }

    public static int nivel(ServerPlayer j) { for (String s : j.entityTags()) if (s.startsWith(MARCA)) try { return Integer.parseInt(s.substring(MARCA.length())); } catch (NumberFormatException e) { return 0; } return 0; }
    public static void nivel(ServerPlayer j, int n) { for (String s : List.copyOf(j.entityTags())) if (s.startsWith(MARCA)) j.removeTag(s); j.addTag(MARCA + n); }
    /** Se termino un apagon (como sea): el que viene es peor. */ static void paso(ServerPlayer j) { if (!j.level().dimension().equals(Apagon.CUARTO)) FALTA.put(j.getUUID(), 20 * (240 + j.getRandom().nextInt(240))); }

    public static void tick(MinecraftServer s) {
        Cuarto.tick(s); for (ServerPlayer j : List.copyOf(s.getPlayerList().getPlayers())) { Corte c = CORTES.get(j.getUUID()); if (c != null) { if (avanzar(j, c)) CORTES.remove(j.getUUID()); } else if (s.getTickCount() % 20 == 0) esperar(j); }
    }
    /** Mientras es de noche o hay tormenta, y hay un generador andando cerca, corre el reloj. */
    private static void esperar(ServerPlayer j) {
        ServerLevel n = j.level(); if (j.isCreative() || j.isSpectator() || !j.isAlive() || n.getDifficulty() == Difficulty.PEACEFUL || !n.dimension().equals(Level.OVERWORLD)) return; boolean tormenta = n.isThundering(); if (!tormenta && !n.isDarkOutside()) return;
        NodoBE g = Red.cercano(n, j.blockPosition(), 48, true); if (g == null || !Red.anda(n, g.getBlockPos()) || Inquilino.de(j) != null) return; int f = FALTA.computeIfAbsent(j.getUUID(), k -> 20 * (100 + j.getRandom().nextInt(120))) - (tormenta ? 40 : 20); FALTA.put(j.getUUID(), f); if (f <= 0) cortar(j, g.getBlockPos());
    }
    /** Empieza un apagon ya. */
    public static void cortar(ServerPlayer j, BlockPos g) { Corte c = new Corte(); c.generador = g.immutable(); c.tormenta = j.level().isThundering(); c.espera = 60 + j.getRandom().nextInt(100); CORTES.put(j.getUUID(), c); FALTA.remove(j.getUUID()); }
    public static boolean enCorte(ServerPlayer j) { return CORTES.containsKey(j.getUUID()); }

    private static boolean avanzar(ServerPlayer j, Corte c) {
        ServerLevel n = j.level(); if (!j.isAlive() || !n.isLoaded(c.generador) || !(n.getBlockEntity(c.generador) instanceof NodoBE g)) return true; int t = c.t++; long h = n.getGameTime();
        if (t == 0) { int k = 0; List<BlockPos> f = Red.recorrer(n, c.generador, false); for (int i = f.size() - 1; i >= 0; i--) if (n.getBlockEntity(f.get(i)) instanceof NodoBE b) if (b.tipo() == Aparato.Tipo.CAMARA) b.negro(h + 14L * k++, h + 1200); // las camaras se van una por una, de la mas lejana a la mas cercana
            c.t = 1; c.espera += Math.min(120, 14 * k); for (BlockPos p : f) if (n.getBlockEntity(p) instanceof NodoBE b) b.titilar(h + 60 + Math.min(120, 14 * k)); n.playSound(null, j.getX(), j.getY(), j.getZ(), Apagon.sonido("zumbido"), SoundSource.AMBIENT, 1, .8F); return false; }
        int corte = 60; for (BlockPos p : List.of(c.generador)) if (t < corte && t % 15 == 0) n.playSound(null, j.getX(), j.getY(), j.getZ(), Apagon.sonido("zumbido"), SoundSource.AMBIENT, .7F, .7F + j.getRandom().nextFloat() * .4F);
        if (t == corte) { int v = nivel(j) + 1; nivel(j, v); romper(n, c, g, v); n.playSound(null, j.getX(), j.getY(), j.getZ(), Apagon.sonido("ambiente"), SoundSource.AMBIENT, 1, 1); j.sendOverlayMessage(Component.translatable("apagon.corte")); return false; }
        if (t < corte + c.espera) return false; if (Red.anda(n, c.generador)) return true; // lo arreglo a tiempo
        int v = nivel(j); Vec3 p = v >= 4 && j.getRandom().nextBoolean() ? junto(n, c.generador) : null; if (p == null) p = lugar(n, j, 7, 16, false); if (p == null) p = lugar(n, j, 4, 24, false); if (p == null) return t > corte + c.espera + 200;
        Inquilino.traer(j, p, (float) Math.toDegrees(Math.atan2(p.x - j.getX(), j.getZ() - p.z)), v, c.generador); return true;
    }
    /** Que se rompio: en la tormenta, un rayo al transformador; si no, salta la termica, o se rompe el motor cuando ya van varios. */
    private static void romper(ServerLevel n, Corte c, NodoBE g, int nivel) {
        List<BlockPos> f = Red.recorrer(n, c.generador, false); BlockPos tr = null; for (BlockPos p : f) { BlockState s = n.getBlockState(p); if (s.getBlock() instanceof Aparato a && a.tipo == Aparato.Tipo.TRANSFORMADOR && s.getValue(Aparato.ACTIVO)) tr = p; }
        if (tr != null && (c.tormenta || nivel > 2)) {
            n.setBlock(tr, n.getBlockState(tr).setValue(Aparato.ACTIVO, false), Block.UPDATE_ALL); Efectos.chispas(n, tr, 40); Efectos.sonar(n, tr, "chispa", 2, .6F);
            if (c.tormenta && n.canSeeSky(tr.above())) { var r = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_bolt")).create(n, EntitySpawnReason.TRIGGERED); if (r != null) { r.snapTo(Vec3.atBottomCenterOf(tr)); ((net.minecraft.world.entity.LightningBolt) r).setVisualOnly(true); n.addFreshEntity(r); } }
        } else if (nivel < 4 && Red.saltar(n, f)) return; else if (tr == null) { if (nivel > 2) { g.roto = true; Efectos.chispas(n, c.generador, 30); } g.apagar("ahogo"); }
        // por si quedo otro camino con corriente
        if (Red.anda(n, c.generador)) g.apagar("ahogo");
    }
    private static Vec3 junto(ServerLevel n, BlockPos g) { for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos p = g.relative(d); if (entra(n, p)) return Vec3.atBottomCenterOf(p); } return null; }
    static boolean entra(ServerLevel n, BlockPos p) { return n.getBlockState(p.below()).isFaceSturdy(n, p.below(), Direction.UP) && n.getFluidState(p).isEmpty() && n.noCollision(new AABB(p.getX() + .15, p.getY() + .01, p.getZ() + .15, p.getX() + .85, p.getY() + 2.4, p.getZ() + .85)); }
    /** Un rincon oscuro cerca. escondido: solo donde el jugador no llega a ver. */
    static Vec3 lugar(ServerLevel n, ServerPlayer j, int cerca, int lejos, boolean escondido) {
        RandomSource r = j.getRandom(); BlockPos o = j.blockPosition(), m = null; double mejor = 1e9; boolean techo = !n.canSeeSky(o.above()); Vec3 ojos = j.getEyePosition(), mira = j.getLookAngle();
        for (int k = 0; k < 220; k++) {
            double a = r.nextDouble() * Math.PI * 2, d = cerca + r.nextDouble() * (lejos - cerca); BlockPos q = o.offset((int) Math.round(Math.cos(a) * d), 0, (int) Math.round(Math.sin(a) * d)); if (!n.isLoaded(q)) continue; BlockPos p = null; for (int y = 0; y < 5 && p == null; y++) { if (entra(n, q.below(y))) p = q.below(y); else if (y > 0 && entra(n, q.above(y))) p = q.above(y); } if (p == null) continue;
            Vec3 c = Vec3.atBottomCenterOf(p).add(0, 1.2, 0); boolean ve = c.subtract(ojos).normalize().dot(mira) > .3 && n.clip(new ClipContext(ojos, c, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, j)).getType() == HitResult.Type.MISS; if (ve && escondido) continue; int paredes = 0; for (Direction x : Direction.Plane.HORIZONTAL) if (n.getBlockState(p.relative(x)).isFaceSturdy(n, p.relative(x), x.getOpposite())) paredes++;
            double z = n.getBrightness(LightLayer.BLOCK, p) * 3 + (ve ? 30 : 0) - paredes * 6 + Math.abs(p.getY() - o.getY()) * 3 + (techo == n.canSeeSky(p.above()) ? 12 : 0) + r.nextDouble() * 4; if (z < mejor) { mejor = z; m = p.immutable(); }
        } return m == null ? null : Vec3.atBottomCenterOf(m);
    }
}
