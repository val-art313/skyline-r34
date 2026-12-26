package garras.client;

import com.mojang.blaze3d.vertex.PoseStack;
import garras.BrazosEntity;
import garras.Garras;
import garras.core.Vec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

/** Dibuja la mochila, los brazos y las garras. */
public class BrazosRenderer extends EntityRenderer<BrazosEntity, BrazosState> {
    private static final Identifier METAL = Garras.id("textures/garras/metal.png"); /** Cuantas caras se dibujaron la ultima vez (lo mira la prueba). */ public static int caras; public static double tardo;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    public BrazosRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public BrazosState createRenderState() { return new BrazosState(); }
    @Override public boolean shouldRender(BrazosEntity e, Frustum f, double x, double y, double z, float pt) { return e.datos != null && e.distanceToSqr(x, y, z) < 128 * 128 && (e.distanceToSqr(x, y, z) < 36 || f.isVisible(e.getBoundingBox().inflate(4.5))); }
    @Override public void extractRenderState(BrazosEntity e, BrazosState s, float pt) {
        super.extractRenderState(e, s, pt); s.datos = (GarrasClient.Datos) e.datos; s.pt = pt; if (s.datos == null) return; Minecraft mc = Minecraft.getInstance();
        s.marco = GarrasClient.marco(s.datos.p, s.datos, pt); s.propio = s.datos.p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
    }
    @Override public void submit(BrazosState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        ClientLevel l = Minecraft.getInstance().level; if (s.datos == null || s.marco == null || l == null || !s.datos.listo) return; long t0 = System.nanoTime();
        Matrix4f m = camera.viewRotationMatrix; Vec ojo = new Vec(camera.pos.x, camera.pos.y, camera.pos.z), der = m == null ? new Vec(1, 0, 0) : new Vec(m.m00(), m.m10(), m.m20()), arr = m == null ? Vec.ARRIBA : new Vec(m.m01(), m.m11(), m.m21());
        Vec c = s.marco.punto(0, 1.1, 0); int base = luz(l, c.x(), c.y(), c.z(), 0); double x = s.x, y = s.y, z = s.z; Lote o = new Lote();
        s.datos.figura.dibujar(s.datos.arnes, s.marco, s.pt, ojo, der, arr, s.propio, (a, b, d) -> luz(l, a, b, d, base), (a, b, d, u, v, col, lz) -> o.add(a - x, b - y, d - z, u, v, col, lz == -1 ? LightCoordsUtil.FULL_BRIGHT : lz));
        caras = s.datos.figura.caras; if (o.n >= 4) out.submitCustomGeometry(pose, RenderTypes.entityCutoutCull(METAL), o::draw); tardo += ((System.nanoTime() - t0) / 1e6 - tardo) * .1;
    }
    /** Adentro de un bloque no hay luz: ahi vale la del cuerpo. */
    private int luz(ClientLevel l, double x, double y, double z, int base) { pos.set((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); int v = LightCoordsUtil.getLightCoords(l, pos); return v == 0 ? base : v; }
}
