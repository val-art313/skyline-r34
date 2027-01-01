package agujero.client;

import agujero.Agujero;
import agujero.Cuchillas;
import agujero.Monstruo;
import agujero.Tejedora;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/** Los tres monstruos. El volador usa sus tomas grabadas; los otros dos se mueven con cuentas. */
public class MonstruoRenderer extends EntityRenderer<Monstruo, EstadoMonstruo> {
    private final String que; private final Modelo m; private final RenderType piel; private static final RenderType HEBRA = RenderTypes.entityCutout(Agujero.id("textures/entity/hebra.png")); public static int dibujos;
    public MonstruoRenderer(EntityRendererProvider.Context c, String que) { super(c); this.que = que; m = Modelo.leer(que); piel = RenderTypes.entityCutout(Agujero.id("textures/entity/" + que + ".png")); shadowRadius = que.equals("tejedora") ? .9F : .5F; }
    @Override public EstadoMonstruo createRenderState() { return new EstadoMonstruo(); }
    @Override protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(Monstruo e, float parcial) { return super.getBoundingBoxForCulling(e, parcial).inflate(e.estado() == 0 ? 1.5 : 16); }
    @Override public void extractRenderState(Monstruo e, EstadoMonstruo s, float pt) {
        super.extractRenderState(e, s, pt); s.cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); s.cabeza = Math.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo), -60, 60); s.mira = e.getXRot(pt); s.paso = e.walkAnimation.position(pt); s.anda = Math.min(1, e.walkAnimation.speed(pt)); s.edad = e.tickCount + pt; s.muerte = e.deathTime > 0 ? e.deathTime + pt : 0; s.golpe = e.hurtTime > 0 || e.deathTime > 0; s.ataca = e.isAggressive(); s.golpea = e.getSwingAnimation(pt); s.estado = e.estado(); s.antes = e.antes; s.lleva = e.tickCount - e.cambio + pt;
        Entity v = s.estado != 0 && e.presa() >= 0 ? e.level().getEntity(e.presa()) : null; s.presa = v == null ? null : v.getPosition(pt).add(0, v.getBbHeight() * .55, 0).subtract(e.getPosition(pt));
    }
    @Override public void submit(EstadoMonstruo s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); dibujos++; float k = Math.min(1, s.muerte / 20); int capa = OverlayTexture.pack(0, s.golpe), luz = s.lightCoords; float[] q = switch (que) { case "aullador" -> vuela(s); case "cuchillas" -> corta(s); default -> teje(s); };
        p.pushPose(); if (k > 0) { p.translate(0, k * 1.6F, 0); p.scale(1 - k, 1 + k * 1.5F, 1 - k); } if (que.equals("aullador")) { p.translate(0, .6F, 0); p.rotateDegrees(Axis.YP, 180 - s.cuerpo); p.rotateDegrees(Axis.XP, -s.mira * (s.estado == 1 ? .9F : .35F)); } else { float g = que.equals("cuchillas") && s.estado == Cuchillas.GIRA ? -Fases(s.lleva / 18) * 1080 : 0; p.rotateDegrees(Axis.YP, -s.cuerpo + g); }
        out.submitCustomGeometry(p, piel, (e, o) -> m.dibujar(e, o, q, -1, luz, capa)); p.popPose(); if (que.equals("tejedora") && s.presa != null && s.lleva > 9) hebra(s, p, out, c);
    }
    private static float Fases(float x) { return agujero.nucleo.Fases.suave(x); }

    // ---- el volador
    private float[] toma(EstadoMonstruo s, int e, float t) { return switch (e) { case 1 -> m.toma(1, 9 + 8 * (float) Math.sin(t * .35), false); case 2 -> m.toma(2, t * .95F, false); default -> m.toma(0, s.edad * 1.5F, true); }; }
    private float[] vuela(EstadoMonstruo s) { float[] a = toma(s, s.estado, s.lleva); if (s.lleva < 6) a = Modelo.mezcla(toma(s, s.antes, s.lleva + 20), a, s.lleva / 6); return s.muerte > 0 ? Modelo.mezcla(a, m.toma(3, s.muerte * 1.2F, false), Math.min(1, s.muerte / 5)) : a; }

    // ---- el de las cuchillas.  Huesos: 0 cadera 1 panza 2 pecho 3 cabeza; brazos 4-6 y 7-9; piernas 10-12 y 13-15
    private float[] corta(EstadoMonstruo s) {
        Modelo.Pose q = m.new Pose(); float w = s.paso * .75F, a = s.anda, r = (float) Math.sin(s.edad * .08), tic = Math.max(0, (float) Math.sin(s.edad * .37) * (float) Math.sin(s.edad * .11) - .7F) * 40, e = s.estado == 0 ? 0 : Fases(s.lleva / (s.estado == 1 ? 9 : 4)), at = s.ataca ? 1 : 0;
        q.gira(1, 4 + 12 * a + r, 0, 0).gira(2, 3 + 8 * a + 2 * r, (float) Math.sin(w) * 9 * a, 0).gira(3, s.mira * .7F - 7 - 16 * a, s.cabeza * .8F, tic); q.baja(-.05F * a + .05F * a * (float) Math.abs(Math.cos(w)));
        for (int i = 0; i < 2; i++) {
            int l = i == 0 ? 1 : -1, b = 4 + i * 3, c = 10 + i * 3; float f = (float) Math.sin(w + i * Math.PI), g = (float) Math.cos(w + i * Math.PI); float sx = -14 + 26 * a * f - 20 * at, sz = l * (4 + 2 * r), sy = 0, ex = -24 - 14 * a - 14 * at;
            if (s.estado == Cuchillas.ENVION) { sx = Mth.lerp(e, sx, 62); sz = l * Mth.lerp(e, 4, 30); ex = Mth.lerp(e, ex, -50); } else if (s.estado == Cuchillas.SALTA) { sx = Mth.lerp(e, 62, -128); sz = l * 14; ex = -20; } else if (s.estado == Cuchillas.GIRA) { sx = Mth.lerp(e, -128, -8); sz = l * Mth.lerp(e, 14, 72); ex = -6; }
            if (s.golpea > 0) { float h = (float) Math.sin(Math.sqrt(s.golpea) * Math.PI), j = i == 0 ? h : (float) Math.sin(s.golpea * Math.PI); sx -= 95 * j; ex -= 12 * j; sy = -l * 34 * j; }
            q.gira(b, sx, sy, sz).gira(b + 1, ex, 0, 0).gira(b + 2, -6, 0, 0); float mu = -34 * f * a, ca = Math.max(0, g) * 46 * a; if (s.estado == Cuchillas.ENVION) { mu = Mth.lerp(e, mu, -38); ca = Mth.lerp(e, ca, 52); } else if (s.estado == Cuchillas.SALTA) { mu = i == 0 ? -52 : 30; ca = 40; } q.gira(c, mu, 0, l * 2).gira(c + 1, ca, 0, 0).gira(c + 2, -ca * .45F + 6 * a * f, 0, 0);
        }
        if (s.estado == Cuchillas.ENVION) q.baja(-.24F * e).gira(1, 24 * e, 0, 0); return q.armar();
    }

    // ---- la de seis patas.  Huesos: 0 base 1 cintura 2 torso; cada pata son tres, desde el 3
    private float[] teje(EstadoMonstruo s) {
        Modelo.Pose q = m.new Pose(); float a = s.anda, w = s.paso * 1.05F, r = (float) Math.sin(s.edad * .07), e = s.estado == 0 ? 0 : s.lleva < 9 ? -Fases(s.lleva / 9) : Mth.lerp(Fases((s.lleva - 9) / 4), -1, 1), at = (float) Math.sin(s.golpea * Math.PI);
        q.baja(.03F * r + .05F * a * (float) Math.sin(w * 2)).gira(1, 6 * r + 8 * a + 26 * e + 30 * at, s.cabeza * .5F, 5 * (float) Math.sin(s.edad * .045)).gira(2, 4 * (float) Math.sin(s.edad * .07 + 1) + s.mira * .4F + 22 * e + 22 * at, s.cabeza * .5F, 4 * (float) Math.sin(s.edad * .09));
        for (int j = 0; j < (m.huesos - 3) / 3; j++) { int b = 3 + j * 3; float dx = m.eje[b + 1][0], dz = m.eje[b + 1][2], l = (float) Math.sqrt(dx * dx + dz * dz); dx /= l; dz /= l; double f = w + (j % 2) * Math.PI; float sube = Math.max(0, (float) Math.cos(f)) * 26 * a, gira = (float) Math.sin(f) * 20 * a * (dx > 0 ? 1 : -1), toque = Math.max(0, (float) Math.sin(s.edad * .13 + j * 1.9) - .9F) * 90 * (1 - a); if (dz > .3F) sube += 58 * at + (e < 0 ? -30 * e : 0);
            q.giraEn(b, 0, 1, 0, gira).giraEn(b, -dz, 0, dx, sube + toque + 2 * r).giraEn(b + 1, -dz, 0, dx, -sube * .55F).giraEn(b + 2, -dz, 0, dx, sube * .3F); } return q.armar();
    }
    private void hebra(EstadoMonstruo s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        float k = Math.min(1, (s.lleva - 9) / 3); Vector3f ojo = new Vector3f((float) (c.pos.x - s.x), (float) (c.pos.y - s.y), (float) (c.pos.z - s.z)); double g = Math.toRadians(s.cuerpo); Vector3f a = new Vector3f((float) (-Math.sin(g) * .55), 1.35F, (float) (Math.cos(g) * .55)), b = new Vector3f((float) s.presa.x, (float) s.presa.y, (float) s.presa.z).lerp(a, 1 - k);
        out.submitCustomGeometry(p, HEBRA, (q, o) -> { for (int h = 0; h < 3; h++) { Vector3f u = new Vector3f(a); for (int i = 1; i <= 10; i++) { float t = i / 10F, z = (float) Math.sin(t * Math.PI), f = (float) Math.sin(t * 9 + h * 2.1 + s.edad * .8) * .09F * z * (1.3F - k); Vector3f v = new Vector3f(a).lerp(b, t).add(f, -.12F * z * (h - 1) + f, f); Cajas.cinta(q, o, u, v, ojo, .013F, .013F, h == 1 ? 0xFFD8B4A6 : 0xFFA8705F); u = v; } } });
    }
}
