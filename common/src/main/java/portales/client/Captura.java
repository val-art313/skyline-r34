package portales.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import portales.Portales;
import portales.core.Recorte;

/**
 * Se hace pasar por el destino de dibujo del juego: recibe los modelos de los seres que estan del otro lado y los recorta
 * con la forma del portal. Es un proxy para no depender de los metodos extra que agrega cada modloader.
 */
final class Captura implements InvocationHandler, VertexConsumer {
    private static final Object FORMAT = RenderTypes.entityCutout(Portales.id("textures/portal/blanco.png")).format();
    final SubmitNodeCollector collector = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(), new Class<?>[]{SubmitNodeCollector.class}, this);
    private final Recorte cut; private final Map<RenderType, Lote> out; private Lote lot;
    private final double[] q = new double[4 * Recorte.F]; private int k; private float nx, ny, nz; private int color, overlay, light; private boolean open;

    /** Las normales tienen que quedar como estan del otro lado, aunque este portal mire para otra parte. */ private final portales.Marco from, to;
    Captura(Recorte cut, Map<RenderType, Lote> out, portales.Marco from, portales.Marco to) { this.from = from; this.to = to; this.cut = cut; this.out = out; }

    @Override @SuppressWarnings({"unchecked", "rawtypes"}) public Object invoke(Object proxy, Method m, Object[] a) throws Throwable {
        switch (m.getName()) {
            case "order": return proxy;
            case "hashCode": return System.identityHashCode(proxy);
            case "equals": return proxy == a[0];
            case "toString": return "Captura";
            case "submitModel": if (a.length == 9 && java.lang.reflect.Modifier.isAbstract(m.getModifiers())) { if (begin((RenderType) a[3])) { Model model = (Model) a[0]; model.setupAnim(a[1]); VertexConsumer c = this; if (a[7] instanceof UvMapping u) c = u.wrap(this); model.renderToBuffer((PoseStack) a[2], c, (Integer) a[4], (Integer) a[5], (Integer) a[6]); end(); } return null; } break;
            case "submitCustomGeometry": if (begin((RenderType) a[1])) { ((SubmitNodeCollector.CustomGeometryRenderer) a[2]).render(((PoseStack) a[0]).last(), this); end(); } return null;
            case "submitBlockModel": if (begin((RenderType) a[1])) { blocks((PoseStack) a[0], (List<BlockStateModelPart>) a[2], (int[]) a[3], (Integer) a[4]); end(); } return null;
            default: break;
        }
        if (m.isDefault()) return InvocationHandler.invokeDefault(proxy, m, a); return null;
    }
    private boolean begin(RenderType t) { if (t == null || t.format() != FORMAT) return false; lot = out.computeIfAbsent(t, x -> new Lote()); k = 0; open = false; return true; }
    private void blocks(PoseStack pose, List<BlockStateModelPart> parts, int[] tints, int lt) {
        Matrix4fc m = pose.last().pose(); for (BlockStateModelPart p : parts) for (int i = 0; i <= 6; i++) for (BakedQuad b : p.getQuads(i < 6 ? Direction.values()[i] : null)) { int t = b.materialInfo().tintIndex(), col = t >= 0 && t < tints.length ? tints[t] | 0xFF000000 : -1; Direction d = b.direction();
            for (int j = 0; j < 4; j++) { Vector3fc v = b.position(j); long uv = b.packedUV(j); addVertex(x(m, v.x(), v.y(), v.z()), y(m, v.x(), v.y(), v.z()), z(m, v.x(), v.y(), v.z()), col, UVPair.unpackU(uv), UVPair.unpackV(uv), OverlayTexture.NO_OVERLAY, lt, d.getStepX(), d.getStepY(), d.getStepZ()); } }
    }
    private static float x(Matrix4fc m, float a, float b, float c) { return m.m00() * a + m.m10() * b + m.m20() * c + m.m30(); }
    private static float y(Matrix4fc m, float a, float b, float c) { return m.m01() * a + m.m11() * b + m.m21() * c + m.m31(); }
    private static float z(Matrix4fc m, float a, float b, float c) { return m.m02() * a + m.m12() * b + m.m22() * c + m.m32(); }

    private void end() { flush(); }
    /** Cierra el vertice abierto; cada cuatro se recorta una cara. */
    private void flush() {
        if (!open) return; open = false; q[k * Recorte.F + 5] = 1; if (++k < 4) return; k = 0; Lote l = lot; int c = color, o = overlay, t = light; net.minecraft.world.phys.Vec3 g = from.localDir(to.worldDir(new net.minecraft.world.phys.Vec3(-nx, ny, -nz))); float a = (float) g.x, b = (float) g.y, d = (float) g.z;
        cut.quad(q, 0, (px, py, pz, u, v, s, id) -> l.add(px, py, pz, c, u, v, o, t, a, b, d));
    }
    @Override public VertexConsumer addVertex(float x, float y, float z) { flush(); open = true; int i = k * Recorte.F; q[i] = x; q[i + 1] = y; q[i + 2] = z; color = -1; overlay = OverlayTexture.NO_OVERLAY; return this; }
    @Override public void addVertex(float x, float y, float z, int c, float u, float v, int o, int l, float a, float b, float d) { addVertex(x, y, z); color = c; setUv(u, v); overlay = o; light = l; nx = a; ny = b; nz = d; }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) { color = a << 24 | r << 16 | g << 8 | b; return this; }
    @Override public VertexConsumer setColor(int c) { color = c; return this; }
    @Override public VertexConsumer setUv(float u, float v) { q[k * Recorte.F + 3] = u; q[k * Recorte.F + 4] = v; return this; }
    @Override public VertexConsumer setUv1(int u, int v) { overlay = u & 0xFFFF | v << 16; return this; }
    @Override public VertexConsumer setUv2(int u, int v) { light = u & 0xFFFF | v << 16; return this; }
    @Override public VertexConsumer setUv3(float u, float v) { return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { nx = x; ny = y; nz = z; return this; }
    @Override public VertexConsumer setLineWidth(float w) { return this; }
}
