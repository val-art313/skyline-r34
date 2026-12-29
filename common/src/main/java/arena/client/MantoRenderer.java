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

/** La calabaza en la espalda, la bola de arena y la piramide. */
public class MantoRenderer extends Base<Manto> {
    static final float RADIO = 1.5F, CENTRO = .95F;
    public MantoRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Manto m, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = m.duenio(); if (j == null || j.isSpectator()) return; Vec3 pie = j.getPosition(pt), tip = punta(j, pt); float hay = suave(m.hay(pt)); if (hay <= .01F) return; boolean yo = propia(j);
        float cup = Mth.lerp(pt, m.cupulaO, m.cupula), vig = Mth.lerp(pt, m.vigiaO, m.vigia), tap = suave(Mth.lerp(pt, m.taponO, m.tapon));
        p.pushPose(); p.translate(pie.x - cero.x, pie.y - cero.y, pie.z - cero.z);
        if (!yo && !j.isInvisible()) { p.pushPose(); p.mulPose(espalda(j, pt).scale(hay)); var t = RenderTypes.entityCutoutCull(CALABAZA); Malla.de("calabaza").dibujar(p, out, t, luz); Malla.de("faja").dibujar(p, out, t, luz); if (tap > 0) { p.translate(.1F * tap - .28F * tap, .2F * tap, 0); p.mulPose(giro(0, 0, 25 * tap)); } Malla.de("tapon").dibujar(p, out, t, luz); p.popPose(); }
        Vec3 a = tip.subtract(pie), ve = null; var mc = net.minecraft.client.Minecraft.getInstance(); if (j == mc.player && !yo) ve = mc.gameRenderer.mainCamera().position().subtract(pie);
        if (cup > .001F) bola(cup, a, edad, luz, p, out, yo, ve); if (vig > .001F) piramide(vig, a, j, pt, edad, luz, p, out, yo, ve); p.popPose();
    }
    /** Esfera perfecta: cada grano sale de la punta de la calabaza y se acomoda en su lugar. */
    private void bola(float t, Vec3 a, float edad, int luz, PoseStack p, SubmitNodeCollector out, boolean yo, Vec3 ve) {
        float ax = (float) a.x, ay = (float) a.y - CENTRO, az = (float) a.z; p.pushPose(); if (ve != null) ve = ve.add(0, -CENTRO, 0); p.translate(0, CENTRO, 0); bolaMalla(t, ax, ay, az, luz, p, out, ve);
        p.popPose();
        float q = tramo(t, 0, .3F) * (1 - tramo(t, .8F, 1)); if (q > .02F && !yo) for (int k = 0; k < 3; k++) { double w = k * 2.094 + edad * .22; chorro(p, out, Vec3.ZERO, a, new Vec3(Math.cos(w) * RADIO, .1 + 1.6 * t, Math.sin(w) * RADIO), .5F, .06F, .2F, 0, q, edad, luz, .5F); }
    }
    private void bolaMalla(float t, float ax, float ay, float az, int luz, PoseStack p, SubmitNodeCollector out, Vec3 ve) {
        ventana("bola", FINA, p, out, luz, ve, RADIO, () -> t >= .999F ? (k, v) -> { v[0] *= RADIO; v[1] *= RADIO; v[2] *= RADIO; return true; } : new Malla.Cambio() {
            int ult = -1; float s, cx, cy, cz; boolean ve;
            @Override public boolean hacer(int k, float[] v) {
                if (k != ult) { ult = k; float az0 = (k * 2654435761L >>> 7 & 1023) / 1023F; cx = v[0]; cy = v[1]; cz = v[2]; float orden = (cy + 1) * .5F * .45F + az0 * .15F; s = tramo(t, orden, orden + .4F); ve = s > .02F; } if (!ve) return false;
                float g = (1 - s) * 2.6F, co = (float) Math.cos(g), si = (float) Math.sin(g), h = s < .999F ? .35F + .65F * s : 1, x = cx * RADIO + (v[0] - cx) * RADIO * h, y = cy * RADIO + (v[1] - cy) * RADIO * h, z = cz * RADIO + (v[2] - cz) * RADIO * h, ex = x * co - z * si, ez = x * si + z * co, hin = 1 + .35F * (float) Math.sin(Math.PI * s); v[0] = ax + (ex * hin - ax) * s; v[1] = ay + (y * hin - ay) * s; v[2] = az + (ez * hin - az) * s; return true;
            }
        });
    }
    /** Si ve no es null (la camara, vista desde el centro), la cara de adelante queda translucida y por atras se ve el lado de adentro. */
    private static void ventana(String n, net.minecraft.resources.Identifier t, PoseStack p, SubmitNodeCollector out, int luz, Vec3 ve, float e, java.util.function.Supplier<Malla.Cambio> f) {
        Malla m = Malla.de(n); if (ve == null) { m.dibujar(p, out, RenderTypes.entityCutoutCull(t), luz, 0xFFFFFF, 1, false, f.get()); return; }
        for (int k = 0; k < 2; k++) { boolean frente = k == 1; Malla.Cambio c = f.get(); m.dibujar(p, out, frente ? RenderTypes.entityTranslucentCull(t) : RenderTypes.entityCutout(t), luz, frente ? 0x48FFFFFF : 0xFFFFFF, 1, false, (q, v) -> { int a = q * 12; float x = m.n[a], y = m.n[a + 1], z = m.n[a + 2]; boolean da = x * (ve.x - m.p[a] * e) + y * (ve.y - m.p[a + 1] * e) + z * (ve.z - m.p[a + 2] * e) > 0; return da == frente && c.hacer(q, v); }); }
    }
    /** Piramide: los ladrillos salen de la punta de la calabaza y se apilan de abajo hacia arriba. */
    private void piramide(float t, Vec3 a, Player j, float pt, float edad, int luz, PoseStack p, SubmitNodeCollector out, boolean yo, Vec3 ve) {
        float ax = (float) a.x, ay = (float) a.y, az = (float) a.z; final float e = 2.2F;
        ventana("piramide", PIRAMIDE, p, out, luz, ve, e, () -> t >= .999F ? (k, v) -> { v[0] *= e; v[1] *= e; v[2] *= e; return true; } : new Malla.Cambio() {
            int ult = -1; float s, cx, cy, cz;
            @Override public boolean hacer(int k, float[] v) {
                if (k != ult) { ult = k; cx = v[0]; cy = v[1]; cz = v[2]; float azar = (k * 2654435761L >>> 7 & 1023) / 1023F, orden = Math.clamp(cy / 1.56F, 0, 1) * .5F + azar * .12F; s = tramo(t, orden, orden + .38F); } if (s < .02F) return false;
                float h = .25F + .75F * s, x = (cx + (v[0] - cx) * h) * e, y = (cy + (v[1] - cy) * h) * e + (float) Math.sin(Math.PI * s) * 1.3F, z = (cz + (v[2] - cz) * h) * e, g = (1 - s) * 2, co = (float) Math.cos(g), si = (float) Math.sin(g), rx = x * co - z * si, rz = x * si + z * co; v[0] = ax + (rx - ax) * s; v[1] = ay + (y - ay) * s; v[2] = az + (rz - az) * s; return true;
            }
        });
        float fin = tramo(t, 0, .25F), va = tramo(t, .75F, 1); if (!yo && fin > .02F && va < .98F) for (int k = 0; k < 4; k++) { double w = k * Math.PI / 2 + edad * .15; chorro(p, out, Vec3.ZERO, a, new Vec3(Math.cos(w) * 2.3, .1 + t * 1.5, Math.sin(w) * 2.3), .9F, .07F, .25F, va, fin, edad, luz, .4F); }
    }
}
