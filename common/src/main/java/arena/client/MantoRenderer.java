package arena.client;

import static arena.client.Dibujo.*;
import arena.Manto;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** La calabaza en la espalda, la bola de arena y el vigia. */
public class MantoRenderer extends Base<Manto> {
    static final float RADIO = 1.5F, CENTRO = .95F;
    public MantoRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Manto m, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = m.duenio(); if (j == null || j.isSpectator()) return; Vec3 pie = j.getPosition(pt), tip = punta(j, pt); float hay = suave(m.hay(pt)); if (hay <= .01F) return; boolean yo = propia(j);
        float cup = Mth.lerp(pt, m.cupulaO, m.cupula), vig = Mth.lerp(pt, m.vigiaO, m.vigia), tap = suave(Mth.lerp(pt, m.taponO, m.tapon));
        p.pushPose(); p.translate(pie.x - cero.x, pie.y - cero.y, pie.z - cero.z);
        if (!yo && !j.isInvisible()) { p.pushPose(); p.mulPose(espalda(j, pt).scale(hay)); var t = RenderTypes.entityCutoutCull(CALABAZA); Malla.de("calabaza").dibujar(p, out, t, luz); Malla.de("faja").dibujar(p, out, t, luz); if (tap > 0) { p.translate(.1F * tap - .28F * tap, .2F * tap, 0); p.mulPose(giro(0, 0, 25 * tap)); } Malla.de("tapon").dibujar(p, out, t, luz); p.popPose(); }
        Vec3 a = tip.subtract(pie);
        if (cup > .001F) bola(cup, a, edad, luz, p, out, yo); if (vig > .001F) vigia(vig, a, j, pt, edad, luz, p, out, yo); p.popPose();
    }
    /** Esfera perfecta: cada grano sale de la punta de la calabaza y se acomoda en su lugar. */
    private void bola(float t, Vec3 a, float edad, int luz, PoseStack p, SubmitNodeCollector out, boolean yo) {
        float ax = (float) a.x, ay = (float) a.y - CENTRO, az = (float) a.z; p.pushPose(); p.translate(0, CENTRO, 0);
        Malla.de("bola").dibujar(p, out, RenderTypes.entityCutoutCull(FINA), luz, 0xFFFFFF, 1, false, t >= .999F ? (k, v) -> { v[0] *= RADIO; v[1] *= RADIO; v[2] *= RADIO; return true; } : new Malla.Cambio() {
            int ult = -1; float s, cx, cy, cz; boolean ve;
            @Override public boolean hacer(int k, float[] v) {
                if (k != ult) { ult = k; float az0 = (k * 2654435761L >>> 7 & 1023) / 1023F; cx = v[0]; cy = v[1]; cz = v[2]; float orden = (cy + 1) * .5F * .45F + az0 * .15F; s = tramo(t, orden, orden + .4F); ve = s > .02F; } if (!ve) return false;
                float g = (1 - s) * 2.6F, co = (float) Math.cos(g), si = (float) Math.sin(g), h = s < .999F ? .35F + .65F * s : 1, x = cx * RADIO + (v[0] - cx) * RADIO * h, y = cy * RADIO + (v[1] - cy) * RADIO * h, z = cz * RADIO + (v[2] - cz) * RADIO * h, ex = x * co - z * si, ez = x * si + z * co, hin = 1 + .35F * (float) Math.sin(Math.PI * s); v[0] = ax + (ex * hin - ax) * s; v[1] = ay + (y * hin - ay) * s; v[2] = az + (ez * hin - az) * s; return true;
            }
        }); p.popPose();
        float q = tramo(t, 0, .3F) * (1 - tramo(t, .8F, 1)); if (q > .02F && !yo) for (int k = 0; k < 3; k++) { double w = k * 2.094 + edad * .22; chorro(p, out, Vec3.ZERO, a, new Vec3(Math.cos(w) * RADIO, .1 + 1.6 * t, Math.sin(w) * RADIO), .5F, .06F, .2F, 0, q, edad, luz, .5F); }
    }
    /** Estatua con alas que se planta sobre el jugador: la arena baja de la calabaza y la levanta. */
    private void vigia(float t, Vec3 a, Player j, float pt, float edad, int luz, PoseStack p, SubmitNodeCollector out, boolean yo) {
        float sube = tramo(t, .15F, .7F), abre = tramo(t, .5F, 1), res = (float) Math.sin(edad * .05F); float y = Mth.rotLerp(pt, j.yBodyRotO, j.yBodyRot); if (!yo) for (int k = 0; k < 4; k++) { double w = k * Math.PI / 2 + edad * .1; float fin = tramo(t, 0, .25F), va = tramo(t, .6F, .95F); chorro(p, out, Vec3.ZERO, a, new Vec3(Math.cos(w) * 1.6, .1, Math.sin(w) * 1.6), .9F, .07F, .3F, va, fin, edad, luz, .4F); }
        if (sube < .02F) return; p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-y) + (1 - sube) * 3)); float an = 1.75F * (.45F + .55F * sube); p.scale(an, 1.75F * sube, an); Malla.de("vigia").dibujar(p, out, arena(), luz);
        if (abre > .02F) { p.pushPose(); p.translate(0, 3.45F, -.42F); p.mulPose(new Matrix4f().rotateZ(edad * .02F)); p.scale(1.15F * abre, 1.15F * abre, 1.15F * abre); Malla.de("disco").dibujar(p, out, arena(), luz); p.popPose();
            for (int s = 1; s >= -1; s -= 2) for (int k = 0; k < 3; k++) { p.pushPose(); p.translate(s * .45F, 2.7F - .32F * k, -.4F); float plie = 1 - abre; p.mulPose(giro(0, -s * (28 + 6 * k + res * 4 - plie * 90), 0).mul(giro(0, 0, s * (40 - 36 * k + res * 3)))); float e = (1.1F - .1F * k) * (.2F + .8F * abre); p.scale(e, e, e); Malla.de("ala").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, s < 0, null); p.popPose(); } }
        p.popPose();
    }
}
