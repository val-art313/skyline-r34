package arena.client;

import static arena.client.Dibujo.*;
import arena.Golem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class GolemRenderer extends Base<Golem> {
    public GolemRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 2.4F; }
    /** La sombra crece con el samurai. */ @Override protected float getShadowRadius(Estado<Golem> s) { return s.e == null ? 0 : 2.4F * suave(s.e.hay(s.pt)); }
    private static final float K = 3.5F, CODO = -.29F * K, RODILLA = -.47F * K;
    private static void pieza(String n, PoseStack p, SubmitNodeCollector out, int luz, boolean dos, float hay, Malla.Cambio f) { Malla.de(n).dibujar(p, out, dos ? RenderTypes.entityCutout(SAMURAI) : RenderTypes.entityCutoutCull(SAMURAI), luz, 0xFFFFFF, 1, false, arma(n, hay, f)); }
    /** Altura de cada parte sobre el piso, en partes del modelo. */
    private static float base(String n) { return n.startsWith("s_pierna") ? .99F : n.equals("s_torso") ? 1.17F : n.equals("s_cabeza") ? 1.66F : n.startsWith("s_brazo") ? 1.5F : n.startsWith("s_katana") ? .96F : 1.1F; }
    /** Mientras se arma, cada grano sube en remolino y se queda en su lugar, de los pies a la cabeza. Nunca salta ni gira entero. */
    private static Malla.Cambio arma(String n, float hay, Malla.Cambio f) {
        if (hay >= .999F) return f; float piso = base(n) * K; return new Malla.Cambio() {
            int ult = -1; float s, cx, cy, cz;
            @Override public boolean hacer(int k, float[] v) {
                if (k != ult) { ult = k; cx = v[0]; cy = v[1]; cz = v[2]; float azar = (k * 2654435761L >>> 7 & 1023) / 1023F, orden = .1F + Math.clamp((piso + cy) / (2.12F * K), 0, 1) * .52F + azar * .12F; s = tramo(hay, orden, orden + .24F); } if (s < .03F) return false;
                if (s < .999F) { float h = .3F + .7F * s, u = 1 - s; v[0] = cx + (v[0] - cx) * h; v[1] = cy + (v[1] - cy) * h; v[2] = cz + (v[2] - cz) * h; if (f != null && !f.hacer(k, v)) return false; v[0] += (float) Math.sin(cy * 2 + u * 3) * .7F * u; v[1] -= 1.3F * u; v[2] += (float) Math.cos(cy * 2 + u * 3) * .7F * u; return true; }
                return f == null || f.hacer(k, v);
            }
        };
    }

    /** Dobla la pieza por el codo o la rodilla, de a poco para que no se corte. */
    private static Malla.Cambio dobla(float y0, float grados) { if (Math.abs(grados) < .1F) return null; return (k, v) -> { float w = suave((y0 + .22F - v[1]) / .44F); if (w > 0) { float a = (float) Math.toRadians(grados * w), c = (float) Math.cos(a), s = (float) Math.sin(a), y = v[1] - y0, z = v[2]; v[1] = y0 + y * c - z * s; v[2] = y * s + z * c; } return true; }; }
    /** Golpes: {hombro, codo, hacia adentro, torso que gira, torso que se inclina} en grados. */
    private static float[] brazo(int m, float t) {
        float c = tramo(t, 0, 6), g = tramo(t, 6, 9.5F), v = 1 - tramo(t, 11, 18); if (m == 0) return new float[]{(-70 * c - 10 * g) * v, (-35 * c + 25 * g) * v, (-55 * c + 110 * g) * v, (-38 * c + 80 * g) * v, 10 * g * v};
        if (m == 1) return new float[]{(20 * c - 105 * g) * v, (-85 * c + 80 * g) * v, 8 * g * v, (30 * c - 65 * g) * v, 12 * g * v}; return new float[]{(-165 * c + 115 * g) * v, (-30 * c + 20 * g) * v, 22 * c * v, 0, (-10 * c + 38 * g) * v};
    }
    @Override void dibujar(Golem g, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = g.duenio(); float hay = g.hay(pt), sale = tramo(hay, 0, .2F), va = tramo(hay, .8F, 1);
        if (j != null && hay < .999F) for (int k = 0; k < 4; k++) { double w = k * Math.PI / 2 + edad * .16, r = 1.7 - hay * .5; chorro(p, out, cero, punta(j, pt), cero.add(Math.cos(w) * r, .2 + hay * 5, Math.sin(w) * r), .8F, .07F, .32F, va, sale, edad, luz, .5F); }
        if (hay < .1F) return; float e = Golem.ESCALA, yaw = Mth.rotLerp(pt, g.giroO, g.giro), an = Mth.lerp(pt, g.andaO, g.anda), ai = Mth.lerp(pt, g.saltaO, g.salta), fa = Mth.lerp(pt, g.pasoO, g.paso), s0 = (float) Math.sin(fa), res = (float) Math.sin(edad * .06F); int m = g.mano(); float t = g.tira < 0 ? -1 : g.tira + pt; float[] q = t < 0 ? new float[5] : brazo(m, t);
        float baja = -.10F * an * (float) Math.abs(Math.cos(fa)) - (m == 2 && t >= 0 ? q[4] * .012F : 0), cor = an * 30 + ai * 25; p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-yaw))); p.scale(e, e, e); p.translate(0, 1.1F * K + baja, 0);
        for (int s = 1; s >= -1; s -= 2) { float f = (float) Math.sin(fa + (s > 0 ? 0 : Math.PI)), doblo = Math.max(0, (float) Math.cos(fa + (s > 0 ? 0 : Math.PI))) * 46 * an + ai * (s > 0 ? 55 : 30) - baja * 110, mu = -f * 30 * an - ai * (s > 0 ? 40 : 10) + baja * 55; p.pushPose(); p.translate(s * .095F * K, -.11F * K, 0); p.mulPose(giro(mu, 0, 0)); pieza(s < 0 ? "s_pierna_der" : "s_pierna_izq", p, out, luz, false, hay, dobla(RODILLA, doblo)); p.popPose(); }
        {
            float gi = q[3] + s0 * 6 * an; p.mulPose(giro(0, gi * .35F, 0)); p.pushPose(); pieza("s_cintura", p, out, luz, false, hay, null);
            // faldones y capa: cuelgan, ondean con el viento y se van para atras al correr
            pieza("s_faldones", p, out, luz, true, hay, (k, v) -> { float h = Math.max(0, -v[1]) / 1.4F; v[2] += ((float) Math.sin(edad * .09F + v[0] * 2) * .05F + (v[2] > 0 ? Math.abs(s0) * an * .55F : 0)) * h; return true; });
            p.translate(0, 0, -.05F * K); pieza("s_capa", p, out, luz, true, hay, (k, v) -> { float h = Math.max(0, -v[1]) / 2.9F; h *= h; v[2] -= (cor * .034F + .06F + (float) Math.sin(edad * .11F + v[0] * 1.6F + v[1]) * (.09F + an * .16F)) * h; v[1] += cor * .012F * h; v[0] += (float) Math.sin(edad * .07F + v[1] * 1.3F) * .07F * h; return true; }); p.popPose();
            p.translate(0, .07F * K, 0); p.mulPose(giro(q[4] + 5 * an + res * .6F, gi * .65F, 0)); p.pushPose(); pieza("s_torso", p, out, luz, false, hay, null); p.popPose();
            { p.pushPose(); p.translate(0, .49F * K, 0); float mira = j == null ? 0 : j.getViewXRot(pt); p.mulPose(giro(Math.clamp(mira, -35, 35) * .5F - q[4] * .4F, -q[3] * .7F, 0)); pieza("s_cabeza", p, out, luz, false, hay, null); p.popPose(); }
            for (int s = 1; s >= -1; s -= 2) { boolean der = s < 0, usa = t >= 0 && (m == 2 || m == 0 && der || m == 1 && !der); float ho = usa ? q[0] : 0, co = (der ? -32 : -12) + (usa ? q[1] : 0) - 14 * an, ad = usa ? q[2] : 0; p.pushPose(); p.translate(s * .2F * K, .325F * K, -.01F * K); p.mulPose(giro((der ? -10 : 2) + ho + s0 * s * 24 * an - ai * 25 + res * 2, -s * ad, s * (3 + ai * 25))); pieza(der ? "s_brazo_der" : "s_brazo_izq", p, out, luz, false, hay, dobla(CODO, co));
                if (der) { p.translate(0, CODO, 0); p.mulPose(giro(co, 0, 0)); p.translate(-.187F * K, -.535F * K - CODO, .1F * K); pieza("s_katana", p, out, luz, false, hay, null); Malla.de("s_katana_acero").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, false, arma("s_katana_acero", hay, null)); } p.popPose(); }
        }
        p.popPose();
    }
}
