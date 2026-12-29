package cometa.client;

import com.mojang.blaze3d.platform.InputConstants;
import cometa.Cometa;
import cometa.Orden;
import cometa.Tabla;
import cometa.core.Animo;
import cometa.core.Mano;
import cometa.core.Vuelo;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

/** Lado del jugador: teclas, camara y las poses de todos. */
public final class CometaClient {
    public static KeyMapping truco, sentarse, llamar, bajar; private static final Map<Player, Mano> MANOS = new WeakHashMap<>(); private static Tabla mia; private static CameraType camara; private static int vuelta, mandada = -1; private static boolean sentado; private static float vista, vistaO; private static int ayuda = 999;
    private CometaClient() { }
    /** Crea las teclas. Cada modloader las registra a su manera. */
    public static KeyMapping[] teclas(KeyMapping.Category c) { truco = new KeyMapping("key.tabla_cometa.truco", InputConstants.KEY_G, c); sentarse = new KeyMapping("key.tabla_cometa.sentarse", InputConstants.KEY_V, c); llamar = new KeyMapping("key.tabla_cometa.llamar", InputConstants.KEY_J, c); bajar = new KeyMapping("key.tabla_cometa.bajar", InputConstants.KEY_LALT, c); return new KeyMapping[]{truco, sentarse, llamar, bajar}; }
    public static void init() { Tabla.enCliente = t -> dibujo(t).tick(); Tabla.mando = CometaClient::leer; }
    public static Dibujo dibujo(Tabla t) { if (!(t.dibujo instanceof Dibujo)) t.dibujo = new Dibujo(t); return (Dibujo) t.dibujo; }
    public static Tabla manejando() { LocalPlayer p = Minecraft.getInstance().player; return p != null && p.getVehicle() instanceof Tabla t && t.getFirstPassenger() == p ? t : null; }
    public static boolean sentado() { return sentado; }

    private static void leer(Tabla t, Vuelo.Teclas k) {
        var o = Minecraft.getInstance().options; k.adelante = o.keyUp.isDown(); k.atras = o.keyDown.isDown(); k.izquierda = o.keyLeft.isDown(); k.derecha = o.keyRight.isDown(); k.sube = o.keyJump.isDown(); k.baja = bajar.isDown(); k.turbo = o.keySprint.isDown() && k.adelante;
        if (k.adelante || k.atras || k.sube || k.baja) sentado = false; int m = (k.turbo ? Tabla.TURBO : 0) | (k.atras && t.vuelo().vel > .15 ? Tabla.FRENO : 0) | (sentado ? Tabla.SENTADO : 0) | (k.adelante ? Tabla.ACELERA : 0); t.marcha(m); if (m != mandada) { mandada = m; Cometa.alServidor.accept(new Orden(Orden.MARCHA, m)); }
    }
    public static void tick(Minecraft m) {
        boolean kt = false, ks = false, kl = false; while (truco.consumeClick()) kt = true; while (sentarse.consumeClick()) ks = true; while (llamar.consumeClick()) kl = true; Tabla t = manejando(); LocalPlayer p = m.player;
        if (t != mia) { // se subio o se bajo: de afuera se ven las animaciones, asi que la camara pasa a tercera persona y despues vuelve
            if (t != null && mia == null) { mandada = -1; sentado = false; vuelta = 0; if (m.options.getCameraType().isFirstPerson()) { camara = m.options.getCameraType(); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); } ayuda = 0; }
            else if (t == null) { if (camara != null && m.options.getCameraType() == CameraType.THIRD_PERSON_BACK) m.options.setCameraType(camara); camara = null; sentado = false; } mia = t; }
        vistaO = vista; if (p == null || m.level == null) { vista = vistaO = 0; return; } if (m.isPaused()) return;
        if (t != null && ayuda < 200) { if (ayuda == 0) p.sendOverlayMessage(Component.translatable("tabla_cometa.teclas1", m.options.keySprint.getTranslatedKeyMessage())); else if (ayuda == 65) p.sendOverlayMessage(Component.translatable("tabla_cometa.teclas2", m.options.keyJump.getTranslatedKeyMessage(), bajar.getTranslatedKeyMessage())); else if (ayuda == 130) p.sendOverlayMessage(Component.translatable("tabla_cometa.teclas3", truco.getTranslatedKeyMessage(), sentarse.getTranslatedKeyMessage(), m.options.keyShift.getTranslatedKeyMessage())); ayuda++; }
        if (t != null) { float gv = t.giraVista(); if (gv != 0) p.setYRot(p.getYRot() + gv); }
        if (t != null) { Dibujo d = dibujo(t); vista += (d.animo.fuerza() - vista) * .15F; if (ks && t.vuelo().vel < .3) sentado = !sentado;
            if (kt && d.trucoActual() == 0) { sentado = false; int q = m.options.keyLeft.isDown() ? Animo.TONEL_IZQ : m.options.keyRight.isDown() ? Animo.TONEL_DER : new int[]{Animo.VOLTERETA, Animo.REMOLINO, Animo.PINO}[vuelta++ % 3]; Cometa.alServidor.accept(new Orden(Orden.TRUCO, q)); } }
        else { vista += -vista * .25F; if (kl && !p.isPassenger()) Cometa.alServidor.accept(new Orden(Orden.LLAMAR, 0)); }
        for (Player j : m.level.players()) { Mano a = MANOS.get(j); if (lleva(j) == null) { if (a != null) MANOS.remove(j); continue; } if (a == null) { MANOS.put(j, a = new Mano()); a.agarrar(); } double x = j.getX() - j.xo, z = j.getZ() - j.zo, v = Math.sqrt(x * x + z * z); a.tick(v > .02 || !j.onGround(), j.getPose() == Pose.CROUCHING, (float) v); }
    }
    /** El brazo que lleva la tabla, o null. */
    private static HumanoidArm lleva(Player p) { if (p.isPassenger() || p.isSpectator() || p.isFallFlying() || p.isVisuallySwimming() || p.isSleeping()) return null; if (p.getMainHandItem().is(Cometa.item.get())) return p.getMainArm(); return p.getOffhandItem().is(Cometa.item.get()) ? p.getMainArm().getOpposite() : null; }
    /** A mas velocidad, la vista se abre un poco. */
    public static float vista(float f, float pt) { return f * (1 + .16F * (vistaO + (vista - vistaO) * pt)); }

    /** Cada vez que se dibuja un jugador: prepara su pose. */
    public static void extraer(Avatar a, AvatarRenderState s, float pt) {
        EstadoCometa e = (EstadoCometa) s; e.cometa$extra(null); if (!(a instanceof Player p)) return;
        if (p.getVehicle() instanceof Tabla t) {
            Dibujo d = dibujo(t); Animo.Cuadro q = new Animo.Cuadro(); d.animo.cuadro(pt, q); float g = Mth.rotLerp(pt, t.yRotO, t.getYRot()), mira = Mth.wrapDegrees(s.bodyRot + s.yRot - g); Extra x = new Extra(); x.piezas = new float[36]; q.figura(mira, s.xRot, x.piezas); s.bodyRot = g; s.isPassenger = false; s.isCrouching = false; float f = d.animo.fuerza(pt); s.elytraRotX = Animo.alas(q, x.piezas, f * .035F * (1 + (float) Math.sin(s.ageInTicks * .9F))); s.elytraRotY = 0; s.elytraRotZ = -.10F; e.cometa$extra(x); return;
        }
        Mano m = MANOS.get(p); HumanoidArm b = m == null ? null : lleva(p); if (b == null) return; Extra x = new Extra(); float ciclo = s.walkAnimationPos * .6662F; x.izquierda = b == HumanoidArm.LEFT; m.brazo(pt, ciclo, x.brazo = new float[3]); x.giro = m.lugar(pt, ciclo, x.lugar = new float[3]); e.cometa$extra(x);
    }
}
