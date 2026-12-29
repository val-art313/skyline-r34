package apagon.client;

import apagon.Aparato;
import apagon.Apagon;
import apagon.Nodo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los cables que cuelgan entre un aparato y otro. */
public class CablesRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, CablesRenderer.Estado> {
    private static final RenderType GOMA = RenderTypes.entityCutout(Apagon.id("textures/entity/cable.png")); private static final int TRAMOS = 14; private static final float GRUESO = .028F;
    /** Un cable: puntos y la luz en cada uno. */ public record Hilo(float[] p, int[] luz) { }
    public static class Estado extends BlockEntityRenderState { public List<Hilo> hilos = List.of(); }
    public CablesRenderer(BlockEntityRendererProvider.Context c) { }
    @Override public Estado createRenderState() { return new Estado(); }
    @Override public void extractRenderState(T b, Estado s, float pt, Vec3 camara, ModelFeatureRenderer.CrumblingOverlay o) {
        BlockEntityRenderer.super.extractRenderState(b, s, pt, camara, o); List<Hilo> f = new ArrayList<>(); BlockPos p = b.getBlockPos(); Level l = b.getLevel(); if (l != null && b instanceof Nodo n) for (BlockPos q : n.cables().otros()) if (p.compareTo(q) < 0 || !l.isLoaded(q)) f.add(hilo(l, p, b.getBlockState(), q, l.getBlockState(q))); s.hilos = f;
    }
    private static Hilo hilo(Level l, BlockPos p, BlockState s, BlockPos q, BlockState t) {
        Vec3 a = Aparato.enganche(s), b = Aparato.enganche(t).add(q.getX() - p.getX(), q.getY() - p.getY(), q.getZ() - p.getZ()); double d = a.distanceTo(b), h = Math.hypot(b.x - a.x, b.z - a.z), cae = Math.min(1.4, .05 * d + .006 * d * d) * Math.min(1, h / Math.max(.01, d)); float[] f = new float[(TRAMOS + 1) * 3]; int[] z = new int[TRAMOS + 1];
        for (int i = 0; i <= TRAMOS; i++) { double k = i / (double) TRAMOS; Vec3 v = a.lerp(b, k).add(0, -cae * 4 * k * (1 - k), 0); f[i * 3] = (float) v.x; f[i * 3 + 1] = (float) v.y; f[i * 3 + 2] = (float) v.z; BlockPos c = BlockPos.containing(v.add(p.getX(), p.getY() + .05, p.getZ())); z[i] = LightCoordsUtil.pack(l.getBrightness(LightLayer.BLOCK, c), l.getBrightness(LightLayer.SKY, c)); }
        for (int i = 1; i <= TRAMOS; i++) if (z[i] == 0) z[i] = z[i - 1]; for (int i = TRAMOS - 1; i >= 0; i--) if (z[i] == 0) z[i] = z[i + 1]; return new Hilo(f, z);
    }
    @Override public void submit(Estado s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) { if (!s.hilos.isEmpty()) { List<Hilo> h = s.hilos; out.submitCustomGeometry(p, GOMA, (q, v) -> { for (Hilo x : h) dibujar(x, q, v); }); } }
    private static void dibujar(Hilo h, PoseStack.Pose q, VertexConsumer v) {
        float[] p = h.p; int n = TRAMOS * 3; float dx = p[n] - p[0], dz = p[n + 2] - p[2], l = (float) Math.hypot(dx, dz), lx = l < .01F ? 1 : -dz / l, lz = l < .01F ? 0 : dx / l, ax = l < .01F ? 0 : 0, r = GRUESO; float[][] e = l < .01F ? new float[][]{{1, 0, 0}, {0, 0, 1}, {-1, 0, 0}, {0, 0, -1}} : new float[][]{{lx, 0, lz}, {0, 1, 0}, {-lx, 0, -lz}, {0, -1, 0}};
        for (int i = 0; i < TRAMOS; i++) for (int k = 0; k < 4; k++) { float[] a = e[k], b = e[(k + 1) % 4]; int A = i * 3, B = A + 3; float nx = a[0] + b[0], ny = a[1] + b[1], nz = a[2] + b[2]; punto(q, v, p, A, a, r, 0, 0, h.luz[i], nx, ny, nz); punto(q, v, p, B, a, r, 1, 0, h.luz[i + 1], nx, ny, nz); punto(q, v, p, B, b, r, 1, 1, h.luz[i + 1], nx, ny, nz); punto(q, v, p, A, b, r, 0, 1, h.luz[i], nx, ny, nz); }
    }
    private static void punto(PoseStack.Pose q, VertexConsumer v, float[] p, int i, float[] e, float r, float u, float w, int luz, float nx, float ny, float nz) { v.addVertex(q, p[i] + e[0] * r, p[i + 1] + e[1] * r, p[i + 2] + e[2] * r).setColor(-1).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(q, nx * .7F, ny * .7F, nz * .7F); }
    @Override public boolean shouldRenderOffScreen() { return true; } @Override public int getViewDistance() { return 96; }
    /** NeoForge pregunta cuanto lugar ocupa. */ public AABB getRenderBoundingBox(T b) { return new AABB(b.getBlockPos()).inflate(26); }
}
