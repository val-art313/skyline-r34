package cuerpovivo.cliente;

import cuerpovivo.nucleo.Animador;
import cuerpovivo.nucleo.Giro;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * El cuerpo propio visto desde los ojos: torso, piernas y, al mirar para abajo, los brazos pegados al cuerpo con lo que llevan.
 * Mirando al frente se ve la mano de siempre; al bajar la vista esa mano se guarda y quedan solamente los brazos del cuerpo.
 */
public final class Primera {
    /** Desde que inclinacion de la vista se pasa a los brazos del cuerpo, y desde cual se vuelve. */
    private static final float BAJA = 38, SUBE = 33;
    private static boolean ahora, mirando; private static double ojos; private static int ultimo = -99;
    /** 0: la mano en pantalla. 1: los brazos en el cuerpo. */
    private static float paso;
    /** Veces que se dibujo (lo mira la prueba). */
    public static int veces;
    private Primera() { }

    /** Se esta preparando el cuerpo para verlo en primera persona. */
    static boolean dibujando() { return ahora; }
    public static void empieza(Camera c) { ahora = true; ojos = c.position().y; veces++; ultimo = Minecraft.getInstance().player.tickCount; }
    public static void termina() { ahora = false; }

    public static boolean toca(Camera c) { if (puede(c)) return true; ultimo = -99; return false; }
    /** Otro mod lo tapo: vuelve la mano de siempre. */
    public static void tapado() { ultimo = -99; }
    private static boolean puede(Camera c) {
        if (!Config.cuerpo || c.isDetached() || !(c.entity() instanceof LocalPlayer p) || p != Minecraft.getInstance().player) return false;
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isFallFlying() && !p.isAutoSpinAttack() && !p.isScoping() && !p.isInvisible() && !p.isVisuallySwimming() && p.getSwimAmount(1) < .2F;
    }

    /** La mano solo se guarda si el cuerpo de verdad se esta dibujando. Con un mapa no: hay que poder leerlo. */
    static void mirar(Avatar a, float baja, float dt) {
        boolean hay = Math.abs(a.tickCount - ultimo) < 12, cuerpo = hay && !a.getMainHandItem().is(Items.FILLED_MAP) && !a.getOffhandItem().is(Items.FILLED_MAP);
        mirando = cuerpo && baja > (mirando ? SUBE : BAJA); paso = Giro.limitar(paso + (mirando ? dt : -dt) / 5, 0, 1); if (!hay) paso = 0;
    }
    /** Cuanto baja la mano de la pantalla, 0 a 1. */
    public static float guardada() { return Giro.suave(paso * 2); }
    /** Cuantos grados puede quedar girado el cuerpo respecto de la vista: mirando para abajo casi nada, asi ningun hombro tapa la pantalla. */
    static float gira() { return Giro.mezcla(22, 4, Giro.suave(paso)); }
    public static float mirandose() { return Giro.suave(paso); }
    /** Los brazos se ven en el cuerpo, y no hay ninguna mano en la pantalla. */
    public static boolean brazos() { return paso > .5F; }

    /** Corre el cuerpo para que el cuello quede justo detras y debajo de los ojos, haga lo que haga. */
    public static void acomodar(EntityRenderState e) {
        if (!(e instanceof AvatarRenderState s) || !(e instanceof Llevado lleva)) return; Pose p = lleva.vivo$pose(); boolean con = brazos();
        p.oculta[Pose.CABEZA] = true; p.oculta[Pose.BRAZO_D] = p.oculta[Pose.BRAZO_I] = !con;
        if (con) { // entran desde atras, y quedan apenas adelante para que se vean
            Giro g = new Giro(), h = new Giro(); float k = Giro.suave(paso * 2 - 1);
            for (int i = Pose.BRAZO_D; i <= Pose.BRAZO_I; i++) p.giro[i].poner(h.por(g.grados(Giro.mezcla(45, Pose.brazosAdelante(s.xRot), k), 0, 0), p.giro[i]));
        }
        float[] n = p.lugar[Pose.TORSO], t = Convive.piezas(s); float nx = n[0], ny = n[1], nz = n[2], w = p.peso; if (t != null) { nx = t[6]; ny = t[7]; nz = t[8]; } else { nx *= w; ny *= w; nz *= w; }
        float k = s.scale / Animador.PX, vista = Minecraft.getInstance().player.getYRot(), atras = (Pose.atras(s.xRot) + (s.chestEquipment.isEmpty() ? 0 : .09F) + (t == null ? 0 : .24F)) * s.scale; double b = Math.toRadians(s.bodyRot), v = Math.toRadians(vista);
        double der = Math.cos(b) * nx * k + Math.sin(b) * nz * k, fre = Math.sin(b) * nx * k - Math.cos(b) * nz * k; // lo que se corrio el cuello, en el mundo
        s.x += -der + Math.sin(v) * atras; s.z += -fre - Math.cos(v) * atras;
        float cuello = (24 - ny) * k - (s.isCrouching ? .125F * s.scale : 0), tope = (float) (ojos - s.y) - .19F * s.scale; if (cuello > tope) s.y -= cuello - tope;
        // lo que va en la cabeza no se ve desde los ojos
        s.headEquipment = ItemStack.EMPTY; s.headItem.clear(); s.wornHeadType = null; s.wornHeadProfile = null; s.heldOnHead.clear(); if (!con) { s.rightHandItemState.clear(); s.leftHandItemState.clear(); }
        s.showExtraEars = false; s.parrotOnLeftShoulder = null; s.parrotOnRightShoulder = null; s.arrowCount = 0; s.stingerCount = 0; s.nameTag = null; s.scoreText = null; s.displayFireAnimation = false;
    }
}
