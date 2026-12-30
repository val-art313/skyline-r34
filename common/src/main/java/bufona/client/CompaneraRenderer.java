package bufona.client;

import bufona.Bufona;
import bufona.Companera;
import bufona.core.Animo;
import bufona.core.Cuerpo;
import bufona.core.Modelo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Dobla la malla con los huesos de la pose y la dibuja. */
public class CompaneraRenderer extends EntityRenderer<Companera, EstadoCompanera> {
    /** La malla de cada personaje, de cerca y de lejos, y su textura. Se leen la primera vez que hacen falta. */
    private record Dibujo(Cuerpo cerca, Cuerpo lejos, Cuerpo gataCerca, Cuerpo gataLejos, RenderType piel) { }
    private static final Dibujo[] DIBUJOS = new Dibujo[Modelo.CUANTOS]; private static float[] puntos = new float[0], normales = puntos;
    public CompaneraRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .55F; dibujo(0); }
    private static Cuerpo leer(String n) throws IOException { try (InputStream e = CompaneraRenderer.class.getResourceAsStream("/assets/amiga_bufona/malla/" + n + ".bin")) { return e == null ? null : new Cuerpo(e); } }
    private static synchronized Dibujo dibujo(int i) {
        if (DIBUJOS[i] == null) try { String n = Modelo.de(i).id; Cuerpo c = leer(n), l = leer(n + "_lejos"), g = leer(n + "_gata"), h = leer(n + "_gata_lejos"); if (c == null) throw new IOException(n); DIBUJOS[i] = new Dibujo(c, l == null ? c : l, g == null ? c : g, h != null ? h : l == null ? c : l, RenderTypes.entityCutoutCull(Bufona.id("textures/entity/" + n + ".png"))); int t = Math.max(c.p.length, DIBUJOS[i].gataCerca.p.length); if (puntos.length < t) { puntos = new float[t]; normales = new float[t]; } } catch (IOException x) { throw new IllegalStateException("falta el modelo de la companera", x); }
        return DIBUJOS[i];
    }
    @Override public EstadoCompanera createRenderState() { return new EstadoCompanera(); }
    /** El gorro, los brazos arriba y los brincos salen del cuerpo. */
    @Override protected AABB getBoundingBoxForCulling(Companera e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(1, 1.3, 1); }
    @Override public void extractRenderState(Companera e, EstadoCompanera s, float pt) {
        super.extractRenderState(e, s, pt); Animo.Datos d = s.d = new Animo.Datos(); s.modelo = e.numero(); d.m = e.modelo(); d.gatea = Mth.lerp(pt, e.gateaO, e.gatea); d.edad = e.tickCount + pt; d.paso = e.walkAnimation.position(pt); d.vel = e.walkAnimation.speed(pt); d.modo = e.modoVisto; d.sentada = Mth.lerp(pt, e.sientaO, e.sienta); d.tiempo = e.tiempo + pt; d.golpe = e.getSwingAnimation(pt); d.saludo = e.saludo < 0 ? -1 : e.saludo + pt; d.agacha = Mth.lerp(pt, e.agachaO, e.agacha); d.salto = e.salto; d.aire = Mth.lerp(pt, e.aireO, e.aire);
        float c = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); s.cuerpo = d.modo == 0 ? c : Mth.rotLerp(Math.clamp(d.sentada * 2, 0, 1), c, e.giro()); d.giro = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo); d.mira = e.getXRot(pt);
        d.vertical = e.fisica.vertical(pt); d.adelante = e.fisica.adelante(pt); d.costado = e.fisica.costado(pt); d.amortigua = e.fisica.amortigua(pt); d.sube = e.sube;
        d.beso = e.besoT < 0 ? -1 : e.besoT + pt; d.vuela = e.besoVuela; Player j = d.beso < 0 ? null : e.level().getNearestPlayer(e, d.vuela ? 16 : 3);
        if (j != null) { // mira al jugador, y la boca va a su cachete
            Vec3 a = e.getPosition(pt), b = j.getPosition(pt); double x = b.x - a.x, z = b.z - a.z; d.cacheteZ = (float) Math.clamp(Math.sqrt(x * x + z * z) - .27, .2, 1.3); d.cacheteY = (float) (b.y - a.y + j.getEyeHeight() - .1);
            if (!d.vuela) { float k = Math.min(1, d.beso / 5); s.cuerpo = Mth.rotLerp(k, s.cuerpo, (float) Math.toDegrees(Math.atan2(-x, z))); d.giro = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo); }
        }
    }
    @Override public void submit(EstadoCompanera s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); Dibujo k = dibujo(s.modelo); boolean le = s.distanceToCameraSq > 26 * 26, ga = s.d.gatea > 0; Cuerpo z = ga ? le ? k.gataLejos : k.gataCerca : le ? k.lejos : k.cerca; /* de lejos, menos detalle */ float es = s.d.m.escala; float[] h = Animo.pose(s.d).huesos(z); int luz = s.lightCoords; float baja = 1 - Math.clamp(s.d.sentada, 0, 1);
        p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-s.cuerpo)).scale(es).translate(0, -Cuerpo.SUELO * baja, 0)); out.submitCustomGeometry(p, k.piel, (q, v) -> puntos(z, es, h, q, v, luz)); p.popPose();
    }
    private static synchronized void puntos(Cuerpo b, float es, float[] h, PoseStack.Pose pose, VertexConsumer out, int luz) {
        b.doblar(h, puntos, normales); Matrix4f m = pose.pose(); float e = 1 / es, m00 = m.m00(), m10 = m.m10(), m20 = m.m20(), m30 = m.m30(), m01 = m.m01(), m11 = m.m11(), m21 = m.m21(), m31 = m.m31(), m02 = m.m02(), m12 = m.m12(), m22 = m.m22(), m32 = m.m32();
        for (char i : b.q) {
            int a = i * 3; float x = puntos[a], y = puntos[a + 1], z = puntos[a + 2], r = normales[a], s = normales[a + 1], t = normales[a + 2], l = e / Math.max(1e-6F, (float) Math.sqrt(r * r + s * s + t * t));
            out.addVertex(m00 * x + m10 * y + m20 * z + m30, m01 * x + m11 * y + m21 * z + m31, m02 * x + m12 * y + m22 * z + m32, 0xFF000000 | b.color[i], b.u[i * 2], b.u[i * 2 + 1], OverlayTexture.NO_OVERLAY, luz, (m00 * r + m10 * s + m20 * t) * l, (m01 * r + m11 * s + m21 * t) * l, (m02 * r + m12 * s + m22 * t) * l);
        }
    }
}
