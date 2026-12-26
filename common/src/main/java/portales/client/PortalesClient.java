package portales.client;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import portales.Mensajes;
import portales.PortalEntity;
import portales.Portales;

/** Lado del jugador: botones del viaje astral, vistas de los portales, particulas y sonidos. */
public final class PortalesClient {
    /** Mientras el jugador cruza, el portal se sigue viendo desde el lado de antes. */ static final class Paso { int side = 1, left; double z = Double.NaN; }
    private static final Map<Integer, Lado> SIDES = new HashMap<>(); private static final WeakHashMap<PortalEntity, Paso> STEPS = new WeakHashMap<>(); private static final RandomSource RANDOM = RandomSource.create(); private static ClientLevel level;
    public static Mensajes.Estado state = new Mensajes.Estado(false, 0, 0, 0, 0, false); public static int hurt, astral; private static PortalEntity trail; /** Para la prueba. */ public static int trails;

    private PortalesClient() { }
    public static void init() { PortalEntity.client = PortalesClient::portal; }
    static Lado lado(int id, boolean make) { Lado l = SIDES.get(id); if (l == null && make) SIDES.put(id, l = new Lado()); if (l != null) l.unused = 0; return l; }
    static Paso paso(PortalEntity p) { return STEPS.computeIfAbsent(p, k -> new Paso()); }
    /** Caras y seres que se ven por el portal; para la prueba. */ public static boolean ready(int id) { Lado l = SIDES.get(id); return l != null && l.mesh != null; }
    public static int faces(int id) { Lado l = SIDES.get(id); return l == null || l.mesh == null ? 0 : l.mesh.n; }

    // ---------------------------------------------------------------- mensajes
    public static void on(Mensajes.Estado s) { if (s.active() && !state.active()) astral = 0; if (s.hit()) hurt = 14; state = s; }
    public static void on(Mensajes.Cruce c) {
        ClientLevel l = Minecraft.getInstance().level; Lado s = SIDES.get(c.portal()); if (l == null || s == null || s.mesh == null) return; endTrail(); trail = new PortalEntity(Portales.portal.get(), l); trail.setId(-770077);
        // arriba del limite del mundo: ahi el juego dibuja las entidades aunque la zona no haya cargado
        trail.snapTo(s.view.x(), l.getMinY() + l.getHeight() + 12, s.view.z(), 0, 0); trail.setOldPosAndRot(); trail.trail = new Estela(s); l.addEntity(trail); trails++;
    }
    private static void endTrail() { if (trail != null) { trail.discard(); trail = null; } }
    public static void on(Mensajes.Vista v) { lado(v.portal(), true).accept(v); }
    public static void on(Mensajes.Seres s) { ClientLevel l = Minecraft.getInstance().level; if (l != null) lado(s.portal(), true).accept(s, l); }

    // ---------------------------------------------------------------- por tick
    /** Antes del tick del juego: durante el viaje los clics son del mod. */
    public static void before(Minecraft mc) {
        if (mc.level != level) { level = mc.level; SIDES.clear(); STEPS.clear(); trail = null; if (level == null) state = new Mensajes.Estado(false, 0, 0, 0, 0, false); }
        if (!state.active() || mc.player == null) return; boolean put = false, back = false; while (mc.options.keyUse.consumeClick()) put = true; while (mc.options.keyAttack.consumeClick()) back = true; while (mc.options.keyPickItem.consumeClick()) { } for (KeyMapping k : mc.options.keyHotbarSlots) while (k.consumeClick()) { }
        if (back) Portales.toServer.accept(new Mensajes.Accion(1)); else if (put) Portales.toServer.accept(new Mensajes.Accion(0));
    }
    public static void after(Minecraft mc) {
        if (mc.level == null || mc.isPaused()) return; if (trail != null) { Estela e = (Estela) trail.trail; if (e.done || ++e.age > 120) endTrail(); } if (hurt > 0) hurt--; astral++;
        for (var it = SIDES.entrySet().iterator(); it.hasNext(); ) { var e = it.next(); e.getValue().tick(mc.level); if (e.getKey() >= 0 && mc.level.getEntity(e.getKey()) == null && ++e.getValue().unused > 6000) it.remove(); }
    }
    private static void portal(PortalEntity p) {
        Minecraft mc = Minecraft.getInstance(); if (mc.player == null || p.trail != null) return; Paso s = paso(p);
        if (mc.player.isSpectator()) { s.left = 0; s.z = Double.NaN; } else { Vec3 a = p.local(mc.player.getEyePosition()); if (s.left > 0) { s.left--; if (a.z * s.side > .02 || a.lengthSqr() > 16) s.left = 0; } if (!Double.isNaN(s.z) && p.linked() && s.z > 0 != a.z > 0 && Math.abs(s.z - a.z) < 3 && a.x * a.x + a.y * a.y < PortalEntity.RADIUS * PortalEntity.RADIUS) { s.side = s.z > 0 ? 1 : -1; s.left = 12; } s.z = a.z; }
        if (mc.player.distanceToSqr(p) > 48 * 48) return; Vec3 c = p.center(); float r = (float) PortalEntity.RADIUS * p.ring; if (r < .05F) return;
        int n = p.open < 20 ? 6 : 1; for (int i = 0; i < n; i++) { double a = RANDOM.nextDouble() * Math.PI * 2, k = Math.cos(a), h = Math.sin(a), v = .08 + RANDOM.nextDouble() * .16; Vec3 at = p.frame().worldDir(new Vec3(k * r, h * r, (RANDOM.nextDouble() - .5) * .2)).add(c), go = p.frame().worldDir(new Vec3((k + h) * v, (h - k) * v, (RANDOM.nextDouble() - .5) * v));
            p.level().addParticle(new DustParticleOptions(RANDOM.nextBoolean() ? 0xA544FF : 0xD9A8FF, .42F), at.x, at.y, at.z, go.x, go.y, go.z); }
        if (p.age > 70 && p.age % 38 == 3 && !p.closing()) p.level().playLocalSound(c.x, c.y, c.z, Portales.sound("chispas"), SoundSource.AMBIENT, .5F, .95F + RANDOM.nextFloat() * .1F, false);
    }
}
