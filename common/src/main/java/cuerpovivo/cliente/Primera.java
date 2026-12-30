package cuerpovivo.cliente;

import cuerpovivo.nucleo.Animador;
import cuerpovivo.nucleo.Giro;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;

/** El cuerpo propio visto desde los ojos: torso y piernas, sin cabeza y sin brazos (la mano ya la dibuja el juego). */
public final class Primera {
    private static boolean ahora; private static double ojos;
    /** Veces que se dibujo (lo mira la prueba). */
    public static int veces;
    private Primera() { }

    /** Se esta preparando el cuerpo para verlo en primera persona. */
    static boolean dibujando() { return ahora; }
    public static void empieza(Camera c) { ahora = true; ojos = c.position().y; veces++; }
    public static void termina() { ahora = false; }

    public static boolean toca(Camera c) {
        if (!Config.cuerpo || c.isDetached() || !(c.entity() instanceof LocalPlayer p) || p != Minecraft.getInstance().player) return false;
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isFallFlying() && !p.isAutoSpinAttack() && !p.isScoping() && !p.isInvisible() && !p.isVisuallySwimming() && p.getSwimAmount(1) < .2F;
    }

    /** Corre el cuerpo para que el cuello quede justo detras y debajo de los ojos, haga lo que haga. */
    static void acomodar(Avatar a, AvatarRenderState s, Cliente.Ficha f, float vista) {
        Pose p = f.pose; p.oculta[Pose.CABEZA] = p.oculta[Pose.BRAZO_D] = p.oculta[Pose.BRAZO_I] = true;
        float k = s.scale / Animador.PX, atras = (.13F + .13F * Giro.suave(s.xRot, 45, 95)) * s.scale; double b = Math.toRadians(s.bodyRot), v = Math.toRadians(vista); float[] n = p.lugar[Pose.TORSO];
        if (!s.chestEquipment.isEmpty()) atras += .04F * s.scale;
        double der = Math.cos(b) * n[0] * k + Math.sin(b) * n[2] * k, fre = Math.sin(b) * n[0] * k - Math.cos(b) * n[2] * k; // lo que se corrio el cuello, en el mundo
        s.x += -der + Math.sin(v) * atras; s.z += -fre - Math.cos(v) * atras;
        float cuello = (24 - n[1]) * k - (s.isCrouching ? .125F * s.scale : 0), tope = (float) (ojos - s.y) - .19F * s.scale; if (cuello > tope) s.y -= cuello - tope;
        // lo que va en la cabeza y en las manos no se ve desde los ojos
        s.headEquipment = ItemStack.EMPTY; s.headItem.clear(); s.wornHeadType = null; s.wornHeadProfile = null; s.heldOnHead.clear(); s.rightHandItemState.clear(); s.leftHandItemState.clear();
        s.showExtraEars = false; s.parrotOnLeftShoulder = null; s.parrotOnRightShoulder = null; s.arrowCount = 0; s.stingerCount = 0; s.nameTag = null; s.scoreText = null; s.displayFireAnimation = false;
    }
}
