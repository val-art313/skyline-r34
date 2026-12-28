package r34.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureProviderMipped2d;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4fc;
import r34.DrivePayload;
import r34.R34;
import r34.R34Entity;
import r34.core.CarFrame;
import r34.core.CarModel;
import r34.core.CarPainter;
import r34.core.CarSpec;
import r34.core.HeadlightMap;

/** Pasa las capas de CarPainter a Minecraft usando solo tipos de render que trae el juego: anda con OpenGL y con Vulkan. */
public class R34Renderer extends EntityRenderer<R34Entity, R34State> {
    private static final Map<String, Identifier> TEX = new HashMap<>();
    /** Para la prueba de parpadeo: cuadros dibujados y cuadros en los que el juego lo hubiera escondido. */
    public static int drawn, rescued;
    private final CarSpec spec; private CarPainter painter;

    public R34Renderer(EntityRendererProvider.Context c, CarSpec spec) { super(c); this.spec = spec; this.shadowRadius = 0; }
    /** Las alas del apero salen de la caja del tractor: sin esto desaparecerian al mirar solo una punta. */
    @Override protected AABB getBoundingBoxForCulling(R34Entity e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(spec.tool ? 4.5 : .3); }
    @Override public R34State createRenderState() { return new R34State(); }

    @Override public void extractRenderState(R34Entity e, R34State s, float pt) {
        drawn++; super.extractRenderState(e, s, pt); CarFrame f = s.frame; int g = e.flags();
        f.yaw = (float) -Math.toRadians(e.yRotO + Mth.wrapDegrees(e.getYRot() - e.yRotO) * pt); f.pitch = (float) Math.toRadians(e.xRotO + (e.getXRot() - e.xRotO) * pt); f.roll = (float) Math.toRadians(e.rollO + (e.rollNow - e.rollO) * pt);
        f.steer = e.steerO + (e.steerNow - e.steerO) * pt; f.wipe = e.wipeO + (e.wipe - e.wipeO) * pt; f.wet = e.wetO + (e.wet - e.wetO) * pt; f.rain = e.wet > e.wetO || e.wet >= 1 ? 1 : 0;
        for (int i = 0; i < 4; i++) { f.spin[i] = e.spinO[i] + (e.spin[i] - e.spinO[i]) * pt; f.susp[i] = e.suspO[i] + (e.susp[i] - e.suspO[i]) * pt; }
        f.tool = e.toolO + (e.toolNow - e.toolO) * pt; f.time = (e.tickCount + pt) / 20F; f.low = (g & DrivePayload.LOW) != 0; f.high = (g & DrivePayload.HIGH) != 0; f.brake = (g & DrivePayload.BRAKE) != 0; f.reverse = (g & DrivePayload.REVERSE) != 0; f.dark = e.darkO + (e.darkNow - e.darkO) * pt; f.snow = e.snow(); f.cover = e.cover(); f.sand = e.sand(); f.red = e.red();
        float blink = blink(e.tickCount + pt); f.turnL = (g & DrivePayload.LEFT) != 0 ? blink : 0; f.turnR = (g & DrivePayload.RIGHT) != 0 ? blink : 0;
        Minecraft mc = Minecraft.getInstance(); f.inside = mc.options.getCameraType().isFirstPerson() && mc.player != null && mc.player.getVehicle() == e; f.light = e.skyLight < 0 ? s.lightCoords : Math.round((e.blockLightO + (e.blockLight - e.blockLightO) * pt) * 16) | Math.round((e.skyLightO + (e.skyLight - e.skyLightO) * pt) * 16) << 16; f.ground = e.shadow; f.px = s.x; f.py = s.y; f.pz = s.z; { var cam = mc.gameRenderer.mainCamera().position(); f.lod = e.lod = CarPainter.lodFor(Math.sqrt(cam.distanceToSqr(s.x, s.y, s.z)) / CarModel.SCALE, e.lod); } s.map = R34Client.INSTANCE.map(e); s.work = R34Client.INSTANCE.work(e);
    }
    /** 1,4 destellos por segundo con encendido y apagado de lampara incandescente. */
    private static float blink(float t) { float k = t % 14; return k < 7 ? Math.min(1, k / 1.6f) : Math.max(0, 1 - (k - 7) / 1.6f); }

    @Override public void submit(R34State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        super.submit(s, pose, out, camera); if (painter == null) painter = new CarPainter(R34Client.model(spec), spec);
        CarFrame f = s.frame; f.cx = (float) ((camera.pos.x - s.x) / CarModel.SCALE); f.cy = (float) ((camera.pos.y - s.y) / CarModel.SCALE); f.cz = (float) ((camera.pos.z - s.z) / CarModel.SCALE); List<CarPainter.Layer> layers = painter.layers(f); int order = 0;
        if (s.map != null && (f.low || f.high)) { HeadlightMap map = s.map; double x = s.x, y = s.y, z = s.z; send(out, order++, pose, RenderTypes.entityShadow(TextureAtlas.LOCATION_BLOCKS), 1, sink -> map.emit(x, y, z, f, facing(sink, f, (float) CarModel.SCALE))); }
        if (s.work != null && f.low) { HeadlightMap map = s.work; CarFrame r = HeadlightMap.rear(f, s.rear); double x = s.x, y = s.y, z = s.z; send(out, order++, pose, RenderTypes.entityShadow(TextureAtlas.LOCATION_BLOCKS), 1, sink -> map.emit(x, y, z, r, facing(sink, r, (float) CarModel.SCALE))); }
        for (CarPainter.Layer l : layers) if (l.soft) send(out, order++, pose, RenderTypes.entityShadow(tex(l.texture)), (float) CarModel.SCALE, s2 -> l.emitter.emit(facing(s2, f, 1))); else send(out, order++, pose, l.translucent ? RenderTypes.entityTranslucent(tex(l.texture)) : RenderTypes.entityCutout(tex(l.texture)), (float) CarModel.SCALE, l.emitter);
    }
    /** Este tipo de dibujo solo muestra la cara de adelante: cada quad se da vuelta si hace falta para mirar a la camara. */
    private static CarPainter.Sink facing(CarPainter.Sink out, CarFrame f, float k) {
        float[] p = new float[20]; int[] c = new int[8], n = {0};
        return (x, y, z, color, u, v, light) -> { int i = n[0], o = i * 5; p[o] = x; p[o + 1] = y; p[o + 2] = z; p[o + 3] = u; p[o + 4] = v; c[i] = color; c[i + 4] = light; if (++n[0] < 4) return; n[0] = 0;
            float ax = p[10] - p[0], ay = p[11] - p[1], az = p[12] - p[2], bx = p[15] - p[5], by = p[16] - p[6], bz = p[17] - p[7]; float d = (ay * bz - az * by) * (f.cx * k - p[0]) + (az * bx - ax * bz) * (f.cy * k - p[1]) + (ax * by - ay * bx) * (f.cz * k - p[2]);
            for (int q = 0; q < 4; q++) { int j = d >= 0 ? q : 3 - q; out.vertex(p[j * 5], p[j * 5 + 1], p[j * 5 + 2], c[j], p[j * 5 + 3], p[j * 5 + 4], c[j + 4]); } };
    }
    /** Con niveles de detalle: una textura grande vista de lejos, sin ellos, titila cada vez que algo se mueve. */
    private static Identifier tex(String n) { return TEX.computeIfAbsent(n, k -> { Identifier id = R34.id("textures/" + k + ".png"); Minecraft.getInstance().getTextureManager().registerProvider(id, new TextureProviderMipped2d(8)); return id; }); }
    private static void send(SubmitNodeCollector out, int order, PoseStack pose, RenderType type, float k, CarPainter.Emitter e) {
        out.order(order).submitCustomGeometry(pose, type, (p, buffer) -> e.emit(sink(p, buffer, k)));
    }
    /** La luz ya viene resuelta por vertice: la normal va siempre hacia arriba para que el sombreado del juego quede en 1. */
    private static CarPainter.Sink sink(PoseStack.Pose p, VertexConsumer b, float s) {
        Matrix4fc m = p.pose(); float a = m.m00() * s, c = m.m01() * s, d = m.m02() * s, g = m.m10() * s, h = m.m11() * s, i = m.m12() * s, j = m.m20() * s, k = m.m21() * s, l = m.m22() * s, tx = m.m30(), ty = m.m31(), tz = m.m32(), n = 1 / (float) Math.sqrt(g * g + h * h + i * i), nx = g * n, ny = h * n, nz = i * n;
        return (x, y, z, color, u, v, light) -> b.addVertex(a * x + g * y + j * z + tx, c * x + h * y + k * z + ty, d * x + i * y + l * z + tz, color, u, v, OverlayTexture.NO_OVERLAY, light, nx, ny, nz);
    }
}
