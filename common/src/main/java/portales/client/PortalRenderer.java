package portales.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import portales.Marco;
import portales.Mensajes;
import portales.PortalEntity;
import portales.Portales;
import portales.core.Recorte;

/** Dibuja el portal: lo que se ve del otro lado recortado en circulo, el remolino y las chispas. Solo usa tipos de render del juego. */
public class PortalRenderer extends EntityRenderer<PortalEntity, PortalState> {
    static final Identifier WHITE = Portales.id("textures/portal/blanco.png"), SPARK = Portales.id("textures/portal/chispas.png"), SWIRL = Portales.id("textures/portal/remolino.png");
    /** Cuantas caras se dibujaron la ultima vez (lo mira la prueba). */ public static int lastQuads, lastBeings;
    private final Recorte cut = new Recorte(); private final double[] q = new double[4 * Recorte.F];

    public PortalRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public PortalState createRenderState() { return new PortalState(); }
    @Override protected boolean affectedByCulling(PortalEntity e) { return true; }
    @Override public boolean shouldRender(PortalEntity e, Frustum f, double x, double y, double z, float pt) { return e.trail != null || e.distanceToSqr(x, y, z) < 9 || super.shouldRender(e, f, x, y, z, pt); }

    @Override public void extractRenderState(PortalEntity e, PortalState s, float pt) {
        super.extractRenderState(e, s, pt); s.trail = (Estela) e.trail; s.partial = pt; if (s.trail != null) return; if (e.age == 0 && e.settled() && !e.closing()) e.settle(); s.at = e.frame(); s.ring = Mth.lerp(pt, e.ringO, e.ring); s.hole = PortalEntity.ease(Mth.lerp(pt, e.holeO, e.hole)); s.time = e.age + pt; s.linked = e.linked(); s.partial = pt; s.lado = PortalesClient.lado(e.getId(), true);
        s.burst = Math.max(Math.max(0, 1 - (e.open + pt) / 34F), s.linked ? Math.max(0, 1 - e.hole) : 0); PortalesClient.Paso p = PortalesClient.paso(e); boolean near = !Double.isNaN(p.z) && Math.abs(p.z) < 1.5; s.side = p.left > 0 || !near ? p.side : p.z > 0 ? 1 : -1; s.through = (p.left > 0 || near) && !s.at.flat();
    }

    @Override public void submit(PortalState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        if (s.trail != null) { s.trail.draw(s, pose, out, camera, eye(camera), entityRenderDispatcher); return; } super.submit(s, pose, out, camera); float r = (float) PortalEntity.RADIUS * s.ring; if (r < .01F) return;
        Lado l = s.lado; boolean view = s.linked && l.mesh != null; float hole = view ? r * s.hole : 0;
        if (view && l.view.blind()) { double z = s.at.local(eye(camera)).z; if (s.through && z * s.side < .02 ? s.side < 0 : z < 0) { s.at = s.at.back(); s.side = -s.side; } }
        pose.pushPose(); pose.translate(0F, (float) PortalEntity.CENTER, 0F); pose.mulPose(matrix(s.at)); Vec3 up = s.at.localDir(new Vec3(0, 1, 0)); for (Lote t : new Lote[]{l.back, l.solid, l.clear, l.haze, l.skin, l.spark}) t.up(up); float gy = (float) -up.y, gz = (float) -up.z;
        if (hole > .01F) scene(s, l, hole, pose, out, camera);
        l.skin.clear(); l.spark.clear(); if (hole < r - .02F) Chispas.skin(l.skin, hole, r, s.time, view ? 1 - .5F * s.hole : 1);
        float far = (float) Math.sqrt(camera.pos.distanceToSqr(s.x, s.y + PortalEntity.CENTER, s.z)); int n = far < 24 ? 300 : far < 60 ? 170 : 80;
        Chispas.ring(l.spark, r, s.time, Math.min(1, s.ring * 3), s.burst, n, 1, gy, gz); if (hole > .02F && hole < r - .06F) Chispas.ring(l.spark, hole, s.time * 1.3F + 40, 1, .6F, 80, .6F, gy, gz);
        if (s.ring < .5F) Chispas.glow(l.spark, 0, 0, .02, .5F + r, (int) (255 * Math.max(0, 1 - s.ring * 2)) << 24 | 0xD9A0FF);
        // las chispas de cerca se verian enormes cuando uno cruza: se apagan solas por estar pegadas a la camara
        send(out, 10, pose, RenderTypes.entityTranslucentEmissive(SWIRL), l.skin); send(out, 12, pose, RenderTypes.entityTranslucentEmissive(SPARK), l.spark); pose.popPose();
    }
    static void send(SubmitNodeCollector out, int order, PoseStack pose, RenderType t, Lote l) { if (l.n >= 4) out.order(order).submitCustomGeometry(pose, t, l::draw); }

    private void scene(PortalState s, Lado l, float hole, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        Marco there = l.view.frame(); Vec3 eye = s.at.local(eye(camera)); boolean through = s.through && s.linked && eye.z * s.side < .02 && eye.x * eye.x + eye.y * eye.y < PortalEntity.RADIUS * PortalEntity.RADIUS; cut.eye(eye.x, eye.y, eye.z, hole, through, s.side); Malla m = l.mesh; double sign = cut.sign();
        l.back.clear(); l.solid.clear(); l.clear.clear(); l.haze.clear();
        // cielo y neblina, con el color que tiene el aire en este momento
        Vector4f fog = camera.fogData == null || camera.fogData.color == null ? new Vector4f(.7F, .8F, 1, 1) : camera.fogData.color; int low = rgb(fog.x, fog.y, fog.z, 1), high = rgb(fog.x * .60F, fog.y * .75F, Math.min(1, fog.z * 1.02F), 1);
        cut.backdrop(400, (a, b, d) -> mix(low, high, (float) Math.max(0, Math.min(1, there.worldDir(new Vec3(-a, b, -d)).y * 2.2))), (x, y, z, c) -> l.back.add(x, y, z, c, .5F, .5F, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0, 1, 0));
        cut.backdrop(33, (a, b, d) -> low & 0xFFFFFF | 0x48000000, (x, y, z, c) -> l.haze.add(x, y, z, c, .5F, .5F, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0, 1, 0));
        cut.backdrop(24, (a, b, d) -> low & 0xFFFFFF | 0x28000000, (x, y, z, c) -> l.haze.add(x, y, z, c, .5F, .5F, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0, 1, 0));
        int n = 0; if (l.order.length < m.n) l.order = new long[m.n];
        for (int i = 0; i < m.n; i++) { int k = i * 7; float x = m.c[k], y = m.c[k + 1], z = m.c[k + 2]; if ((eye.x - x) * m.c[k + 4] + (eye.y - y) * m.c[k + 5] + (eye.z - z) * m.c[k + 6] <= 0) continue; if (cut.misses(x, y, z, m.c[k + 3])) continue; int d = (int) ((90 + z * sign) * 1000); l.order[n++] = (long) Math.max(0, d) << 32 | i; }
        Arrays.sort(l.order, 0, n); int drawn = 0;
        for (int j = 0; j < n; j++) { int i = (int) l.order[j], o = i * 24; for (int k = 0; k < 24; k++) q[k] = m.v[o + k]; Lote to = m.clear[i] ? l.clear : l.solid; int before = to.n; cut.quad(q, i, (x, y, z, u, v, tone, id) -> to.add(x, y, z, shade(m.color[id], tone), u, v, OverlayTexture.NO_OVERLAY, m.light[id], 0, 1, 0)); drawn += (to.n - before) / 4; }
        lastQuads = drawn; send(out, 0, pose, RenderTypes.entityCutout(WHITE), l.back); send(out, 1, pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), l.solid);
        beings(s, l, eye, pose, out, camera); send(out, 6, pose, RenderTypes.entityTranslucent(WHITE), l.haze); send(out, 7, pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), l.clear);
    }
    /** Donde esta el ojo de verdad: al caminar el juego balancea la camara, y con el portal pegado a la cara eso se nota. */
    private static Vec3 eye(CameraRenderState c) {
        if (c.entityRenderState == null || c.viewRotationMatrix == null || c.entityRenderState.bob == 0 || !net.minecraft.client.Minecraft.getInstance().options.bobView().get()) return c.pos;
        float b = c.entityRenderState.bob, d = c.entityRenderState.backwardsInterpolatedWalkDistance * (float) Math.PI, x = -Mth.sin(d) * b * .5F, y = Math.abs(Mth.cos(d) * b); Matrix4f m = c.viewRotationMatrix;
        return c.pos.add(m.m00() * x + m.m01() * y, m.m10() * x + m.m11() * y, m.m20() * x + m.m21() * y);
    }
    /** Los seres del otro lado, con sus modelos de verdad. */
    private void beings(PortalState s, Lado l, Vec3 eye, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        for (Lote t : l.models.values()) t.clear(); Mensajes.Vista v = l.view; Marco there = v.frame(); Matrix4f turn = turn(there); Captura cap = new Captura(cut, l.models, s.at, there); int count = 0;
        for (Lado.Doble d : l.beings.values()) { Entity e = d.e; if (e == null || e.isRemoved() || !Lado.ok(e)) continue; Vec3 at = e.getPosition(s.partial), b = Marco.flip(there.local(at.add(0, e.getBbHeight() * .5, 0))), f = Marco.flip(there.local(at)); if (cut.misses(b.x, b.y, b.z, e.getBbHeight() + e.getBbWidth())) continue;
            try { EntityRenderState es = entityRenderDispatcher.extractEntity(e, s.partial); int x = Mth.floor(at.x) - l.photo.ox, y = Mth.floor(at.y + e.getBbHeight() * .5) - l.photo.oy, z = Mth.floor(at.z) - l.photo.oz; es.lightCoords = l.photo.light(x, y, z); es.nameTag = null; es.shadowPieces.clear(); es.outlineColor = 0;
                PoseStack p = new PoseStack(); p.translate((float) f.x, (float) f.y, (float) f.z); p.mulPose(turn); entityRenderDispatcher.submit(es, camera, 0, 0, 0, p, cap.collector); count++;
            } catch (RuntimeException | LinkageError ex) { Lado.broken(e, ex); } }
        // cofres, camas, carteles: el juego los dibuja aparte de los bloques
        for (net.minecraft.world.level.block.entity.BlockEntity e : l.boxes) { var at = e.getBlockPos(); Vec3 a = Marco.flip(there.local(new Vec3(at.getX(), at.getY(), at.getZ()))), m = Marco.flip(there.local(Vec3.atCenterOf(at))); if (cut.misses(m.x, m.y, m.z, 1.6)) continue;
            try { PoseStack p = new PoseStack(); p.translate((float) a.x, (float) a.y, (float) a.z); p.mulPose(turn); box(e, s.partial, camera, p, cap.collector, l.photo.light(at.getX() - l.photo.ox, at.getY() - l.photo.oy, at.getZ() - l.photo.oz)); } catch (RuntimeException | LinkageError ex) { l.boxes.remove(e); org.slf4j.LoggerFactory.getLogger("Portales Arcanos").warn("Este bloque no se puede dibujar a traves del portal: {}", ex.toString()); break; } }
        lastBeings = count; int o = 2; for (Map.Entry<RenderType, Lote> t : l.models.entrySet()) send(out, t.getKey().hasBlending() ? 5 : o, pose, t.getKey(), t.getValue());
    }
    /** De los ejes del portal al mundo. */ private static Matrix4f matrix(Marco m) { return new Matrix4f((float) m.r.x, (float) m.r.y, (float) m.r.z, 0, (float) m.u.x, (float) m.u.y, (float) m.u.z, 0, (float) m.n.x, (float) m.n.y, (float) m.n.z, 0, 0, 0, 0, 1); }
    /** Del mundo del otro lado a los ejes de este portal. */ private static Matrix4f turn(Marco m) { return new Matrix4f((float) -m.r.x, (float) m.u.x, (float) -m.n.x, 0, (float) -m.r.y, (float) m.u.y, (float) -m.n.y, 0, (float) -m.r.z, (float) m.u.z, (float) -m.n.z, 0, 0, 0, 0, 1); }
    static <T extends net.minecraft.world.level.block.entity.BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void box(T e, float pt, CameraRenderState camera, PoseStack p, SubmitNodeCollector out, int light) {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T, S> r = net.minecraft.client.Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(e); if (r == null) return; S s = r.createRenderState(); r.extractRenderState(e, s, pt, Vec3.atCenterOf(e.getBlockPos()), null); s.lightCoords = light; r.submit(s, p, out, camera);
    }
    static int shade(int c, float k) { return c & 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k); }
    private static int rgb(float r, float g, float b, float a) { return ch(a) << 24 | ch(r) << 16 | ch(g) << 8 | ch(b); }
    private static int ch(float v) { return (int) (Math.max(0, Math.min(1, v)) * 255); }
    private static int mix(int a, int b, float t) { return 0xFF000000 | (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t) << 16 | (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t) << 8 | (int) ((a & 255) * (1 - t) + (b & 255) * t); }
}
