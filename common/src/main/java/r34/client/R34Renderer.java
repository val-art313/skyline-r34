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
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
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
    private final CarSpec spec; private CarPainter painter;

    public R34Renderer(EntityRendererProvider.Context c, CarSpec spec) { super(c); this.spec = spec; this.shadowRadius = 0; }
    @Override public R34State createRenderState() { return new R34State(); }

    @Override public void extractRenderState(R34Entity e, R34State s, float pt) {
        super.extractRenderState(e, s, pt); CarFrame f = s.frame; int g = e.flags();
        f.yaw = (float) -Math.toRadians(e.yRotO + Mth.wrapDegrees(e.getYRot() - e.yRotO) * pt); f.pitch = (float) Math.toRadians(e.xRotO + (e.getXRot() - e.xRotO) * pt); f.roll = (float) Math.toRadians(e.rollO + (e.rollNow - e.rollO) * pt);
        f.steer = e.steerO + (e.steerNow - e.steerO) * pt; f.wipe = e.wipeO + (e.wipe - e.wipeO) * pt; f.wet = e.wetO + (e.wet - e.wetO) * pt; f.rain = e.wet > e.wetO || e.wet >= 1 ? 1 : 0;
        for (int i = 0; i < 4; i++) { f.spin[i] = e.spinO[i] + (e.spin[i] - e.spinO[i]) * pt; f.susp[i] = e.suspO[i] + (e.susp[i] - e.suspO[i]) * pt; }
        f.time = (e.tickCount + pt) / 20F; f.low = (g & DrivePayload.LOW) != 0; f.high = (g & DrivePayload.HIGH) != 0; f.brake = (g & DrivePayload.BRAKE) != 0; f.reverse = (g & DrivePayload.REVERSE) != 0; f.dark = e.dark(); f.snow = e.snow(); f.cover = e.cover(); f.sand = e.sand(); f.red = e.red();
        float blink = blink(e.tickCount + pt); f.turnL = (g & DrivePayload.LEFT) != 0 ? blink : 0; f.turnR = (g & DrivePayload.RIGHT) != 0 ? blink : 0;
        Minecraft mc = Minecraft.getInstance(); f.inside = mc.options.getCameraType().isFirstPerson() && mc.player != null && mc.player.getVehicle() == e; f.light = s.lightCoords; s.map = R34Client.INSTANCE.map(e);
    }
    /** 1,4 destellos por segundo con encendido y apagado de lampara incandescente. */
    private static float blink(float t) { float k = t % 14; return k < 7 ? Math.min(1, k / 1.6f) : Math.max(0, 1 - (k - 7) / 1.6f); }

    @Override public void submit(R34State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        super.submit(s, pose, out, camera); if (painter == null) painter = new CarPainter(R34Client.model(spec), spec);
        CarFrame f = s.frame; f.cx = (float) ((camera.pos.x - s.x) / CarModel.SCALE); f.cy = (float) ((camera.pos.y - s.y) / CarModel.SCALE); f.cz = (float) ((camera.pos.z - s.z) / CarModel.SCALE); List<CarPainter.Layer> layers = painter.layers(f); int order = 0;
        if (s.map != null && (f.low || f.high)) { HeadlightMap map = s.map; double x = s.x, y = s.y, z = s.z; send(out, order++, pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), 1, sink -> map.emit(x, y, z, f, sink)); }
        for (CarPainter.Layer l : layers) send(out, order++, pose, l.translucent ? RenderTypes.entityTranslucent(tex(l.texture)) : RenderTypes.entityCutout(tex(l.texture)), (float) CarModel.SCALE, l.emitter);
    }
    private static Identifier tex(String n) { return TEX.computeIfAbsent(n, k -> R34.id("textures/" + k + ".png")); }
    private static void send(SubmitNodeCollector out, int order, PoseStack pose, RenderType type, float k, CarPainter.Emitter e) {
        out.order(order).submitCustomGeometry(pose, type, (p, buffer) -> e.emit(sink(p, buffer, k)));
    }
    /** La luz ya viene resuelta por vertice: la normal va siempre hacia arriba para que el sombreado del juego quede en 1. */
    private static CarPainter.Sink sink(PoseStack.Pose p, VertexConsumer b, float s) {
        Matrix4fc m = p.pose(); float a = m.m00() * s, c = m.m01() * s, d = m.m02() * s, g = m.m10() * s, h = m.m11() * s, i = m.m12() * s, j = m.m20() * s, k = m.m21() * s, l = m.m22() * s, tx = m.m30(), ty = m.m31(), tz = m.m32(), n = 1 / (float) Math.sqrt(g * g + h * h + i * i), nx = g * n, ny = h * n, nz = i * n;
        return (x, y, z, color, u, v, light) -> b.addVertex(a * x + g * y + j * z + tx, c * x + h * y + k * z + ty, d * x + i * y + l * z + tz, color, u, v, OverlayTexture.NO_OVERLAY, light, nx, ny, nz);
    }
}
