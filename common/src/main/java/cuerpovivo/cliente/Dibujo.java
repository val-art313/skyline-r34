package cuerpovivo.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import cuerpovivo.nucleo.Giro;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.joml.Quaternionf;

/** Pone la pose en el modelo. Sirve igual para la piel, la ropa y la armadura. */
public final class Dibujo {
    /** Cuantas veces se puso (lo mira la prueba). */
    public static int veces;
    private Dibujo() { }

    /** Donde el mod no manda del todo (arco, ballesta, elytra) mezcla con lo que hace el juego. */
    public static void posar(HumanoidModel<?> m, Pose s, HumanoidRenderState e0) {
        float deja = Convive.lugar(e0); int tomado = Convive.brazoTomado(e0);
        veces++; ModelPart[] v = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg}; Giro a = new Giro(), b = new Giro(); float[] e = new float[3];
        for (int i = 0; i < 6; i++) {
            ModelPart p = v[i]; float w = s.peso * deja, g = i == Pose.BRAZO_D + tomado && tomado >= 0 ? 0 : i == Pose.BRAZO_D ? w * s.brazo[0] : i == Pose.BRAZO_I ? w * s.brazo[1] : w; float[] l = s.lugar[i];
            p.x += (l[0] - p.x) * w; p.y += (l[1] - p.y) * w; p.z += (l[2] - p.z) * w;
            if (g > .001F) { if (g > .999F) s.giro[i].angulos(e); else { a.euler(p.xRot, p.yRot, p.zRot); b.entre(a, s.giro[i], g).angulos(e); } p.xRot = e[0]; p.yRot = e[1]; p.zRot = e[2]; }
            if (i == Pose.TORSO) { p.yScale *= 1 + (s.torso - 1) * w; p.xScale *= 1 + (s.ancho() - 1) * w; p.zScale *= 1 + (s.ancho() - 1) * w; }
            if (s.oculta[i]) { p.xScale = p.yScale = p.zScale = 1e-4F; } // se achica hasta no verse; el juego la vuelve a su tamano en el cuadro siguiente
        }
    }
    /** Lleva el dibujo a la espalda: la elytra y los loros del hombro siguen al torso. */
    public static void espalda(PoseStack p, Pose s, HumanoidRenderState e) {
        float w = s.peso * Convive.lugar(e); if (w < .001F) return; float[] l = s.lugar[Pose.TORSO]; Giro g = new Giro().entre(new Giro(), s.giro[Pose.TORSO], w);
        p.translate(l[0] * w / 16, (l[1] - (e.isCrouching ? 3.2F : 0)) * w / 16, l[2] * w / 16); p.rotate(new Quaternionf(g.x, g.y, g.z, g.w));
    }
    /** Gira en la mano lo que se lleva. */
    public static void muneca(PoseStack s, float grados) { if (grados == 0) return; s.translate(0, 9.5F / 16, 0); s.rotate(new Quaternionf().rotationX(grados * Giro.RAD)); s.translate(0, -9.5F / 16, 0); }
}
