package arena.client;

import static arena.client.Dibujo.*;
import arena.Golem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class GolemRenderer extends Base<Golem> {
    public GolemRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 2.4F; }
    private static void pieza(String n, PoseStack p, SubmitNodeCollector out, int luz, boolean esp) { Malla.de(n).dibujar(p, out, arena(), luz, 0xFFFFFF, 1, esp, null); }
    /** Golpes: {hombro, codo, hacia adentro, torso que gira, torso que se inclina} en grados. */
    private static float[] brazo(int m, float t) {
        float c = tramo(t, 0, 6), g = tramo(t, 6, 9.5F), v = 1 - tramo(t, 11, 18); if (m == 0) return new float[]{(-70 * c - 10 * g) * v, (-35 * c + 25 * g) * v, (-55 * c + 110 * g) * v, (-38 * c + 80 * g) * v, 10 * g * v};
        if (m == 1) return new float[]{(20 * c - 105 * g) * v, (-85 * c + 80 * g) * v, 8 * g * v, (30 * c - 65 * g) * v, 12 * g * v}; return new float[]{(-165 * c + 115 * g) * v, (-30 * c + 20 * g) * v, 22 * c * v, 0, (-10 * c + 38 * g) * v};
    }
    @Override void dibujar(Golem g, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = g.duenio(); float hay = g.hay(pt), pie = tramo(hay, .1F, .5F), tor = tramo(hay, .25F, .7F), bra = tramo(hay, .5F, .9F), cas = tramo(hay, .65F, 1), sab = tramo(hay, .75F, 1);
        if (j != null && hay < .999F) for (int k = 0; k < 4; k++) { double w = k * Math.PI / 2 + edad * .16, r = 1.7 - hay * .5; chorro(p, out, cero, punta(j, pt), cero.add(Math.cos(w) * r, .2 + hay * 5, Math.sin(w) * r), .8F, .07F, .32F, tramo(hay, .85F, 1), tramo(hay, 0, .2F), edad, luz, .5F); }
        if (pie < .02F) return; float e = Golem.ESCALA, yaw = Mth.rotLerp(pt, g.giroO, g.giro), an = Mth.lerp(pt, g.andaO, g.anda), ai = Mth.lerp(pt, g.saltaO, g.salta), fa = Mth.lerp(pt, g.pasoO, g.paso), s0 = (float) Math.sin(fa), res = (float) Math.sin(edad * .06F); int m = g.mano(); float t = g.tira < 0 ? -1 : g.tira + pt; float[] q = t < 0 ? new float[5] : brazo(m, t);
        float baja = -.10F * an * (float) Math.abs(Math.cos(fa)) - (m == 2 && t >= 0 ? q[4] * .012F : 0); p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-yaw))); p.scale(e, e, e); p.translate(0, baja, 0);
        for (int s = 1; s >= -1; s -= 2) { float f = (float) Math.sin(fa + (s > 0 ? 0 : Math.PI)), doblo = Math.max(0, (float) Math.cos(fa + (s > 0 ? 0 : Math.PI))) * 48 * an + ai * (s > 0 ? 55 : 30), mu = -f * 34 * an - ai * (s > 0 ? 45 : 12) + baja * 60; p.pushPose(); p.translate(s * .6F, 3.15F * pie, 0); p.scale(pie, pie, pie); p.mulPose(giro(mu, 0, s * 4)); pieza("s_muslo", p, out, luz, s < 0); p.translate(0, -1.45F, 0); p.mulPose(giro(doblo - baja * 120, 0, -s * 4)); pieza("s_pierna", p, out, luz, s < 0); p.popPose(); }
        if (tor > .02F) { p.translate(0, 3.2F - (1 - tor) * 1.2F, 0); p.mulPose(giro(q[4] + 5 * an + res * .6F, q[3] + s0 * 6 * an, 0)); p.pushPose(); p.scale(.4F + .6F * tor, tor, .4F + .6F * tor); pieza("s_torso", p, out, luz, false); p.popPose();
            if (cas > .02F) { p.pushPose(); p.translate(0, 2.52F + (1 - cas) * .8F, .08F); float mira = j == null ? 0 : j.getViewXRot(pt); p.mulPose(giro(Math.clamp(mira, -35, 35) * .5F - q[4] * .4F, -q[3] * .7F + (1 - cas) * 200, 0)); p.scale(cas, cas, cas); pieza("s_casco", p, out, luz, false); p.popPose(); }
            if (bra > .02F) for (int s = 1; s >= -1; s -= 2) { boolean der = s < 0, usa = t >= 0 && (m == 2 || m == 0 && der || m == 1 && !der); float ho = usa ? q[0] : 0, co = usa ? q[1] : 0, ad = usa ? q[2] : 0; p.pushPose(); p.translate(s * 1.42F, 1.85F, 0); p.scale(bra, bra, bra); p.mulPose(giro((der ? -22 : 4) + ho + s0 * s * 26 * an - ai * 25 + res * 2, -s * ad, s * (14 + ai * 25))); pieza("s_brazo", p, out, luz, der); p.translate(0, -1.35F, 0); p.mulPose(giro((der ? -58 : -26) + co - 12 * an, 0, 0)); pieza("s_ante", p, out, luz, der); p.translate(0, -1.45F, 0); pieza("s_mano", p, out, luz, der);
                if (der && sab > .02F) { p.translate(0, -.5F, .28F); p.mulPose(giro(usa ? 30 * Math.min(1, Math.abs(q[0]) / 60) : -8, 0, 0)); p.scale(1, 1, sab); pieza("s_sable", p, out, luz, false); } p.popPose(); } }
        p.popPose();
    }
}
