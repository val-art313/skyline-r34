package ajedrez.client;

import ajedrez.*;
import ajedrez.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4fc;

/** Dibuja el tablero, las piezas, a Pelusa y su globo de texto. */
public class TableroRenderer extends EntityRenderer<TableroEntity, EstadoTablero> {
    private static Identifier imagen(String n) { return Ajedrez.id("textures/ajedrez/" + n + ".png"); }
    private static final Identifier MARCAS = imagen("marcas"); private static final RenderType MADERA = RenderTypes.entitySolid(imagen("madera")), BRILLO = RenderTypes.entitySolid(imagen("brillo")), SOBRE = RenderTypes.entityTranslucent(MARCAS), PELO = RenderTypes.entityCutout(imagen("pelusa")), GLOBO = RenderTypes.text(MARCAS); private static final float TAM = 1.18F;
    public TableroRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public EstadoTablero createRenderState() { return new EstadoTablero(); }
    /** Entran las piezas, Pelusa y el globo. */ @Override protected AABB getBoundingBoxForCulling(TableroEntity e, float pt) { return e.getBoundingBox().inflate(1.4, 0, 1.4).expandTowards(0, 2.4, 0); }

    @Override public void extractRenderState(TableroEntity e, EstadoTablero s, float pt) {
        super.extractRenderState(e, s, pt); Mirada m = e.mirada; s.giro = e.lado() * (float) Math.PI / 2; s.negras = e.negras(); s.lejos = s.distanceToCameraSq > 11 * 11; s.escena = Escena.armar(m.partida, m.vuelo(pt), m.elegida, m.mirada, s.negras, AjedrezClient.ayudas, AjedrezClient.ayudas ? m.riesgo() : 0, m.consejo()); s.animo = m.animo(pt); s.aplasta = m.aplasta(pt); s.frase = List.of(); s.globo = 0;
        if (m.habla()) { float t = e.tickCount + pt - m.fraseDesde; s.globo = Math.min(1, Math.min(t / 5, (130 - t) / 8)); s.frase = getFont().split(AjedrezClient.texto("frase." + m.frase), 128); s.anchoFrase = 0; for (var l : s.frase) s.anchoFrase = Math.max(s.anchoFrase, getFont().width(l)); }
    }
    private static Mat mat(PoseStack.Pose q) { Matrix4fc m = q.pose(); Mat r = new Mat(); r.a = m.m00(); r.b = m.m10(); r.c = m.m20(); r.x = m.m30(); r.d = m.m01(); r.e = m.m11(); r.f = m.m21(); r.y = m.m31(); r.g = m.m02(); r.h = m.m12(); r.i = m.m22(); r.z = m.m32(); return r; }
    private static Lienzo en(VertexConsumer v, int luz) { return (x, y, z, c, a, b, nx, ny, nz) -> v.addVertex(x, y, z, c, a, b, OverlayTexture.NO_OVERLAY, luz, nx, ny, nz); }
    @Override public void submit(EstadoTablero s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); if (s.escena == null) return; int luz = s.lightCoords; Escena e = s.escena; double g = s.giro, t = g + (s.negras ? Math.PI : 0); Gata.Animo a = s.animo; float ap = s.aplasta; boolean lejos = s.lejos;
        out.submitCustomGeometry(p, MADERA, (q, v) -> Escena.mueble(en(v, luz), mat(q).giraY(g))); out.submitCustomGeometry(p, BRILLO, (q, v) -> { Mat m = mat(q).giraY(t); Escena.casillas(en(v, luz), m); e.piezas(en(v, luz), m, lejos); });
        out.submitCustomGeometry(p, PELO, (q, v) -> Gata.de(a.echada).dibujar(en(v, luz), mat(q).giraY(g).mover(a.echada ? -.2 : 0, 0, -TableroEntity.PELUSA).escala(TAM * (2 - ap), TAM * ap, TAM * (2 - ap)), a));
        out.submitCustomGeometry(p, SOBRE, (q, v) -> { Lienzo l = en(v, luz); e.marcas(l, mat(q).giraY(t)); Mat m = mat(q).giraY(g); sombra(l, m, a.echada ? .18F : .05F, a.echada ? .95F : .62F, a.echada ? .62F : .72F); });
        if (s.globo > .01F && !s.frase.isEmpty()) globo(s, p, out, c);
    }
    private static void sombra(Lienzo l, Mat m, float x, float w, float h) { float z = -(float) TableroEntity.PELUSA - .05F, u = 3 / 8F + .001F, U = 4 / 8F - .001F, v = .001F, V = .249F; float[][] q = {{x - w, z - h, u, v}, {x - w, z + h, u, V}, {x + w, z + h, U, V}, {x + w, z - h, U, v}}; for (float[] k : q) l.punto(m.a * k[0] + m.b * .012F + m.c * k[1] + m.x, m.d * k[0] + m.e * .012F + m.f * k[1] + m.y, m.g * k[0] + m.h * .012F + m.i * k[1] + m.z, 0xB4000000, k[2], k[3], 0, 1, 0); }

    /** Al costado de la cabeza, a la derecha de quien mira: arriba quedaria fuera de la pantalla al mirar el tablero. */
    private void globo(EstadoTablero s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        double r = s.giro; float z = -(float) TableroEntity.PELUSA, alto = s.animo.echada ? .78F : 1.27F, k = .0125F * (.6F + .4F * s.globo); p.pushPose(); p.translate(Math.sin(r) * z, alto, Math.cos(r) * z); p.mulPose(new org.joml.Matrix4f().rotation(c.orientation)); p.translate(.36F, 0, .1F); p.scale(k, -k, k); int n = s.frase.size(), w = s.anchoFrase + 16, al = (int) (255 * s.globo); float h = (n * 10 + 12) / 2F;
        out.submitCustomGeometry(p, GLOBO, (q, v) -> { nueve(q, v, 7.5F, -h - 1.5F, 9 + w + 1.5F, h + 1.5F, 9.5F, al << 24 | 0x4A3A30, -.06F); pico(q, v, -2.5F, -6.5F, 8.5F, 6.5F, al << 24 | 0x4A3A30, -.05F); nueve(q, v, 9, -h, 9 + w, h, 8, al << 24 | 0xFFFDF8, 0); pico(q, v, .8F, -4.5F, 9.6F, 4.5F, al << 24 | 0xFFFDF8, .01F); });
        p.translate(0, 0, .35F); if (s.globo > .3F) for (int i = 0; i < n; i++) out.submitText(p, 17, -h + 7 + i * 10, s.frase.get(i), false, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, 0xFF33261F, 0, 0); p.popPose();
    }
    /** La punta del globo, acostada hacia Pelusa. */
    private static void pico(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, int c, float z) { float a = 1 / 8F + .001F, b = 3 / 4F + .001F, A = 2 / 8F - .001F, B = 1 - .001F; punto(q, v, x0, y0, z, a, B, c); punto(q, v, x0, y1, z, A, B, c); punto(q, v, x1, y1, z, A, b, c); punto(q, v, x1, y0, z, a, b, c); }
    /** Un rectangulo de puntas redondeadas: las esquinas no se estiran. */
    private static void nueve(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, float b, int c, float z) { float[] x = {x0, x0 + b, x1 - b, x1}, y = {y0, y0 + b, y1 - b, y1}, t = {0, .4F, .6F, 1}; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) parte(q, v, x[i], y[j], x[i + 1], y[j + 1], 24, t[i], t[j], t[i + 1], t[j + 1], c, z); }
    private static void parte(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, int cel, float u0, float v0, float u1, float v1, int c, float z) { float a = cel % 8 / 8F, b = cel / 8 / 4F; u0 = a + (.004F + u0 * .992F) / 8; u1 = a + (.004F + u1 * .992F) / 8; v0 = b + (.004F + v0 * .992F) / 4; v1 = b + (.004F + v1 * .992F) / 4; punto(q, v, x0, y0, z, u0, v0, c); punto(q, v, x0, y1, z, u0, v1, c); punto(q, v, x1, y1, z, u1, v1, c); punto(q, v, x1, y0, z, u1, v0, c); }
    private static void punto(PoseStack.Pose q, VertexConsumer v, float x, float y, float z, float a, float b, int c) { v.addVertex(q.pose(), x, y, z).setColor(c).setUv(a, b).setLight(LightCoordsUtil.FULL_BRIGHT); }
}
