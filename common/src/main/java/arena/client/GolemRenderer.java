package arena.client;

import static arena.client.Dibujo.*;
import arena.Golem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class GolemRenderer extends Base<Golem> {
    public GolemRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 2.4F; }
    /** Curva del golpe: levanta, baja de golpe en el tick 10 y vuelve. {hombro, codo, torso} en grados. */
    private static float[] curva(float t) { float carga = tramo(t, 0, 7), pega = tramo(t, 7, 10), vuelve = tramo(t, 12, 20); float h = -10 - 155 * carga + 105 * pega, c = -30 - 60 * carga + 82 * pega, x = 14 * carga * -1 + 42 * pega; return new float[]{h + (-10 - h) * vuelve, c + (-30 - c) * vuelve, x * (1 - vuelve)}; }
    @Override void dibujar(Golem g, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = g.duenio(); float hay = g.hay(pt), rem = tramo(hay, .15F, .5F), cue = tramo(hay, .35F, .85F), bra = tramo(hay, .6F, 1); if (j != null && hay < .999F) { float v = tramo(hay, 0, .25F), s = tramo(hay, .8F, 1); for (int k = 0; k < 3; k++) { double w = k * 2.1 + edad * .12; chorro(p, out, cero, punta(j, pt), cero.add(Math.cos(w) * 2, .3, Math.sin(w) * 2), 2, .07F, .5F, s, v, edad, luz, .7F); } }
        if (rem < .02F) return; float e = Golem.ESCALA, yaw = net.minecraft.util.Mth.rotLerp(pt, g.giroO, g.giro), t = g.tira < 0 ? -1 : g.tira + pt, res = (float) Math.sin(edad * .06F); float[] q = t < 0 ? new float[]{-10, -30, 0} : curva(t); int mano = g.mano();
        p.pushPose(); p.scale(e, e, e); p.pushPose(); p.mulPose(new Matrix4f().rotateY(-edad * .14F)); p.scale(rem, rem, rem); Malla.de("remolino").dibujar(p, out, arena(), luz); p.popPose(); if (cue < .02F) { p.popPose(); return; }
        p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-yaw) + (1 - cue) * 2.5F)); p.translate(0, 1.75F * rem + (cue - 1) * 1.2F + res * .06F, 0); float lado = t < 0 || mano == 2 ? 0 : (mano == 0 ? 1 : -1) * q[2] * .5F; p.mulPose(giro(q[2] * .55F, lado, 0)); p.scale(.3F + .7F * cue, cue, .3F + .7F * cue); Malla.de("torso").dibujar(p, out, arena(), luz);
        p.pushPose(); p.translate(0, 3.55F, .3F); p.mulPose(giro(6 - q[2] * .3F + res * 3, (float) Math.sin(edad * .031F) * 9, 0)); p.scale(1.05F, 1.05F, 1.05F); Malla.de("cabeza").dibujar(p, out, arena(), luz); p.popPose();
        if (bra > .02F) for (int s = 1; s >= -1; s -= 2) { // el modelo mira a +z: su derecha es -x
            boolean pega = t >= 0 && (mano == 2 || mano == 0 && s < 0 || mano == 1 && s > 0); float h = pega ? q[0] : -10 + res * 4 * s, c = pega ? q[1] : -30 - res * 5; p.pushPose(); p.translate(s * 2.05F, 2.7F, 0); p.mulPose(giro(h, 0, s * (pega ? 10 : 20))); p.scale(bra, bra, bra); Malla.de("brazo").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, s < 0, null); p.translate(0, -1.85F, 0); p.mulPose(giro(c, 0, -s * 8)); Malla.de("antebrazo").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, s < 0, null); p.translate(0, -2, 0); Malla.de(pega ? mano == 2 ? "palma" : "punio" : "palma").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, s < 0, null); p.popPose(); }
        p.popPose();
    }
}
