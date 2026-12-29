package apagon.client;

import apagon.Apagon;
import apagon.CuartoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import org.joml.Matrix4f;

/** El cuarto de hotel: una malla por textura, iluminada bloque por bloque y suavizada. */
public class CuartoRenderer extends EntityRenderer<CuartoEntity, EstadoCuarto> {
    private static final String[] TEXTURAS = {"blanca", "piso", "pared", "sillon", "puerta", "agua", "cama", "cobija", "lamp", "madera", "deco"};
    private record Parte(RenderType tipo, float[] p, float[] n, float[] u, int[] color, char[] q) { }
    private static Parte[] partes;
    public CuartoRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    private static synchronized Parte[] partes() {
        if (partes == null) try (DataInputStream d = new DataInputStream(new BufferedInputStream(CuartoRenderer.class.getResourceAsStream("/assets/apagon/malla/cuarto.bin"), 1 << 16))) {
            Parte[] r = new Parte[d.readInt()]; for (int t = 0; t < r.length; t++) { int v = d.readInt(), c = d.readInt(); float[] p = new float[v * 3], n = new float[v * 3], u = new float[v * 2]; int[] k = new int[v]; char[] q = new char[c * 4]; for (int i = 0; i < v; i++) { for (int j = 0; j < 3; j++) p[i * 3 + j] = d.readShort() / 2000F; for (int j = 0; j < 3; j++) n[i * 3 + j] = d.readByte() / 127F; u[i * 2] = d.readFloat(); u[i * 2 + 1] = d.readFloat(); k[i] = 0xFF000000 | d.readUnsignedByte() << 16 | d.readUnsignedByte() << 8 | d.readUnsignedByte(); } for (int i = 0; i < q.length; i++) q[i] = d.readChar(); r[t] = new Parte(RenderTypes.entityCutout(Apagon.id("textures/entity/cuarto/" + TEXTURAS[t] + ".png")), p, n, u, k, q); } partes = r;
        } catch (IOException x) { throw new IllegalStateException("falta el cuarto", x); } return partes;
    }
    @Override public EstadoCuarto createRenderState() { return new EstadoCuarto(); }
    @Override public boolean shouldRender(CuartoEntity e, Frustum f, double x, double y, double z, float pt) { return true; } @Override protected boolean affectedByCulling(CuartoEntity e) { return false; }
    @Override public void extractRenderState(CuartoEntity e, EstadoCuarto s, float pt) {
        super.extractRenderState(e, s, pt); s.puestos = e.puestos(); BlockPos o = BlockPos.containing(e.position().add(.01, .01, .01)); BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(); int i = 0;
        for (int x = -1; x < 14; x++) for (int y = -1; y < 4; y++) for (int z = -1; z < 7; z++) s.luz[i++] = e.level().getBrightness(LightLayer.BLOCK, q.set(o.getX() + x, o.getY() + y, o.getZ() + z));
    }
    private static float en(int[] l, int x, int y, int z) { return l[(Math.clamp(x, 0, 12) + 1) * 40 + (Math.clamp(y, 0, 2) + 1) * 8 + Math.clamp(z, 0, 5) + 1]; }
    /** La luz en un punto, mezclando los bloques de alrededor. */
    private static int luz(int[] l, float x, float y, float z) {
        x -= .5F; y -= .5F; z -= .5F; int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); float fx = x - a, fy = y - b, fz = z - c, s = 0; for (int k = 0; k < 8; k++) { int i = k & 1, j = k >> 1 & 1, m = k >> 2; s += en(l, a + i, b + j, c + m) * (i == 1 ? fx : 1 - fx) * (j == 1 ? fy : 1 - fy) * (m == 1 ? fz : 1 - fz); } return LightCoordsUtil.smoothPack(Math.round(Math.max(0, Math.min(15, s)) * 16), 0);
    }
    @Override public void submit(EstadoCuarto s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) { int[] l = s.luz.clone(); for (Parte t : partes()) out.submitCustomGeometry(p, t.tipo, (q, v) -> dibujar(t, l, q, v)); }
    private static void dibujar(Parte t, int[] l, PoseStack.Pose pose, VertexConsumer out) {
        Matrix4f m = new Matrix4f(pose.pose()); int n = t.color.length; float[] w = new float[n * 6]; int[] z = new int[n];
        for (int i = 0; i < n; i++) { int a = i * 3, b = i * 6; float x = t.p[a], y = t.p[a + 1], k = t.p[a + 2], r = t.n[a], s = t.n[a + 1], e = t.n[a + 2]; w[b] = m.m00() * x + m.m10() * y + m.m20() * k + m.m30(); w[b + 1] = m.m01() * x + m.m11() * y + m.m21() * k + m.m31(); w[b + 2] = m.m02() * x + m.m12() * y + m.m22() * k + m.m32(); w[b + 3] = m.m00() * r + m.m10() * s + m.m20() * e; w[b + 4] = m.m01() * r + m.m11() * s + m.m21() * e; w[b + 5] = m.m02() * r + m.m12() * s + m.m22() * e; z[i] = luz(l, x + r * .3F, y + s * .3F, k + e * .3F); }
        for (char i : t.q) { int b = i * 6; out.addVertex(w[b], w[b + 1], w[b + 2], t.color[i], t.u[i * 2], t.u[i * 2 + 1], OverlayTexture.NO_OVERLAY, z[i], w[b + 3], w[b + 4], w[b + 5]); }
    }
}
