package arena.client;

import static arena.client.Dibujo.*;
import arena.Golem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.joml.Matrix4f;

public class GolemRenderer extends Base<Golem> {
    public GolemRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 2.4F; }
    /** Curva del golpe: levanta el brazo, pega en el tick 10 y vuelve. {adelante, arriba, cuerpo} en grados. */
    private static float[] curva(float t) { float c = tramo(t, 0, 7), g = tramo(t, 7, 10), v = 1 - tramo(t, 12, 20); return new float[]{(-25 * c + 112 * g) * v, (58 * c - 88 * g) * v, (-12 * c + 34 * g) * v}; }
    private static final float HX = 1.12F, HY = 2.0F, HZ = .15F;
    @Override void dibujar(Golem g, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = g.duenio(); float hay = g.hay(pt), cue = tramo(hay, .2F, .95F); if (j != null && hay < .999F) { float v = tramo(hay, 0, .25F), s = tramo(hay, .8F, 1); for (int k = 0; k < 3; k++) { double w = k * 2.1 + edad * .12; chorro(p, out, cero, punta(j, pt), cero.add(Math.cos(w) * 2, .3, Math.sin(w) * 2), 2, .07F, .5F, s, v, edad, luz, .7F); } }
        if (cue < .02F) return; float yaw = net.minecraft.util.Mth.rotLerp(pt, g.giroO, g.giro), t = g.tira < 0 ? -1 : g.tira + pt, e = 1.7F * Golem.ESCALA; float[] q = t < 0 ? new float[]{0, 0, 0} : curva(t); int mano = g.mano();
        p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-yaw) + (1 - cue) * 3)); p.scale(e * (.35F + .65F * cue), e * cue, e * (.35F + .65F * cue));
        Malla.de("bestia").dibujar(p, out, RenderTypes.entityCutoutCull(BESTIA), luz, 0xFFFFFF, 1, false, (k, v) -> {
            // los brazos salen hacia los costados: se doblan desde el hombro, de a poco para que la piel no se corte
            float s = Math.signum(v[0]), w = suave((Math.abs(v[0]) - 1.0F) / .55F) * suave((v[1] - .95F) / .35F);
            if (w > 0) { boolean pega = t >= 0 && (mano == 2 || mano == 0 && s < 0 || mano == 1 && s > 0); float quieto = (float) Math.sin(edad * .07F + s) * 5, ad = (float) Math.toRadians((pega ? q[0] : 22 + quieto) * w), ar = (float) Math.toRadians((pega ? q[1] : -14 + quieto) * w), x = Math.abs(v[0]) - HX, y = v[1] - HY, z = v[2] - HZ; float c = (float) Math.cos(ar), n = (float) Math.sin(ar), x1 = x * c - y * n, y1 = x * n + y * c; c = (float) Math.cos(ad); n = (float) Math.sin(ad); v[0] = s * (HX + x1 * c - z * n); v[1] = HY + y1; v[2] = HZ + x1 * n + z * c; }
            float h = suave(v[1] / 4), a = (float) Math.toRadians((q[2] + Math.sin(edad * .05F) * 2) * h), c = (float) Math.cos(a), n = (float) Math.sin(a), y = v[1], z = v[2]; v[1] = y * c - z * n; v[2] = y * n + z * c; v[0] += (float) Math.sin(edad * .06F + v[1]) * .035F * h; return true;
        }); p.popPose();
    }
}
