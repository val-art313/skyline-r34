package cometa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cometa.Cometa;
import cometa.Tabla;
import cometa.core.Giro;
import cometa.core.Malla;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** Dibuja la tabla, lo que brilla y la estela. */
public class TablaRenderer extends EntityRenderer<Tabla, TablaState> {
    private static final Identifier PIEL = Cometa.id("textures/tabla/tabla.png"), BRILLO = Cometa.id("textures/tabla/brillo.png"), ESTELA = Cometa.id("textures/tabla/estela.png"); /** Para la prueba. */ public static int caras;
    public TablaRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .55F; }
    @Override public TablaState createRenderState() { return new TablaState(); }
    /** La estela sale de la caja: sin esto desapareceria al mirarla sin mirar la tabla. */
    @Override protected AABB getBoundingBoxForCulling(Tabla e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(e.dibujo instanceof Dibujo d ? 2 + Math.min(80, d.cinta.largo()) : 2); }
    @Override public void extractRenderState(Tabla e, TablaState s, float pt) { super.extractRenderState(e, s, pt); s.dibujo = CometaClient.dibujo(e); s.pt = pt; s.giro = Mth.rotLerp(pt, e.yRotO, e.getYRot()); s.dibujo.animo.cuadro(pt, s.cuadro); }

    @Override public void submit(TablaState s, PoseStack p, SubmitNodeCollector out, CameraRenderState camara) {
        super.submit(s, p, out, camara); float f = s.dibujo.fuerza(s.pt); p.pushPose(); p.translate(0, (float) Tabla.CENTRO, 0); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro))); p.translate(s.cuadro.tx, s.cuadro.ty, s.cuadro.tz); tabla(p, out, s.cuadro.tabla, 1, s.lightCoords, .72F + .28F * f + (float) Math.sin(s.ageInTicks * .11F) * .13F * (1 - f)); p.popPose();
        double[][] m = Dibujo.marco(s.cuadro, s.x, s.y + Tabla.CENTRO, s.z, s.giro); Lote l = new Lote(); s.dibujo.cinta.dibujar(m[0], m[1], m[2], f, s.pt, s.ageInTicks, camara.pos.x, camara.pos.y, camara.pos.z, s.x, s.y, s.z, (x, y, z, u, v, c) -> l.add(x, y, z, u, v, c, LightCoordsUtil.FULL_BRIGHT));
        // con "eyes" las capas se suman sin taparse entre ellas (antes se peleaban por cual iba adelante, y al girar titilaban); a cambio cada cara se ve de un solo lado, por eso van las dos
        l.dosCaras();
        caras = l.n; if (l.n >= 4) out.order(2).submitCustomGeometry(p, RenderTypes.eyes(ESTELA), l::draw);
    }
    /** La tabla sola, tambien para la mano. */
    static void tabla(PoseStack p, SubmitNodeCollector out, Giro g, float escala, int luz, float brillo) {
        Matrix4f r = new Matrix4f(g.a, g.d, g.g, 0, g.b, g.e, g.h, 0, g.c, g.f, g.i, 0, 0, 0, 0, 1).scale(escala); Malla[] m = Malla.todas(); int a = Math.max(0, Math.min(255, (int) (brillo * 255)));
        out.submitCustomGeometry(p, RenderTypes.entityCutout(PIEL), (q, v) -> dibujar(m[Malla.CUERPO], q, r, v, luz, -1)); out.order(1).submitCustomGeometry(p, RenderTypes.eyes(BRILLO), (q, v) -> dibujar(m[Malla.BRILLO], q, r, v, LightCoordsUtil.FULL_BRIGHT, a << 24 | 0xFFFFFF));
    }
    private static void dibujar(Malla malla, PoseStack.Pose pose, Matrix4f propia, VertexConsumer out, int luz, int color) {
        Matrix4f m = new Matrix4f(pose.pose()).mul(propia); float[] v = malla.v; char[] i = malla.i; float k = 1 / (float) Math.sqrt(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02());
        for (int t = 0; t < i.length; t += 3) for (int c = 0; c < 4; c++) { // el juego pide cuadrados: el ultimo punto se repite
            int a = i[t + Math.min(c, 2)] * 8; float x = v[a], y = v[a + 1], z = v[a + 2], nx = v[a + 5] * k, ny = v[a + 6] * k, nz = v[a + 7] * k;
            out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), color, v[a + 3], v[a + 4], OverlayTexture.NO_OVERLAY, luz, m.m00() * nx + m.m10() * ny + m.m20() * nz, m.m01() * nx + m.m11() * ny + m.m21() * nz, m.m02() * nx + m.m12() * ny + m.m22() * nz); }
    }
}
