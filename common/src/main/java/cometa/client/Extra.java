package cometa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import cometa.core.Giro;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;

/** La pose de un jugador en este cuadro. Se calcula una sola vez y despues no cambia. */
public final class Extra {
    /** Arriba de la tabla: todas las piezas. */ public float[] piezas;
    /** A pie, con la tabla en la mano: el brazo y el lugar de la tabla. */ public float[] brazo, lugar; public Giro giro; public boolean izquierda;

    /** Lleva el dibujo a la espalda: lo usan la elytra y los loros del hombro, que el juego dibuja como si el cuerpo estuviera siempre derecho. */
    public void alCuerpo(PoseStack p) { if (piezas == null) return; p.translate(piezas[6] / 16, piezas[7] / 16, piezas[8] / 16); p.mulPose(new Matrix4f().rotationZYX(piezas[11], piezas[10], piezas[9])); }

    public void aplicar(HumanoidModel<?> m) {
        if (piezas != null) { ModelPart[] p = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg}; for (int k = 0; k < 6; k++) { ModelPart q = p[k]; int i = k * 6; q.x = piezas[i]; q.y = piezas[i + 1]; q.z = piezas[i + 2]; q.xRot = piezas[i + 3]; q.yRot = piezas[i + 4]; q.zRot = piezas[i + 5]; } }
        else if (brazo != null) { ModelPart q = izquierda ? m.leftArm : m.rightArm; float s = izquierda ? -1 : 1; q.xRot = brazo[0] + m.body.xRot * .8F; q.yRot = brazo[1] * s; q.zRot = brazo[2] * s; }
    }
}
