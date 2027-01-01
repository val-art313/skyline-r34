package agujero.client;

import agujero.Agujero;
import agujero.nucleo.Fases;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Dibuja la luna que tapa al sol y el agujero negro, con su propio shader, en el lugar donde iria el sol. */
public final class Cielo {
    private static final RenderPipeline TUBO = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET).withLocation(Agujero.id("pipeline/cielo")).withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withVertexShader(Agujero.id("core/cielo")).withFragmentShader(Agujero.id("core/cielo"))
        .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), ColorTargetState.WRITE_COLOR)).withVertexBinding(0, DefaultVertexFormat.POSITION_TEX).withPrimitiveTopology(PrimitiveTopology.QUADS).withCull(false).build();
    private static GpuBuffer cuadro; private static boolean roto; /** Para las pruebas: cuantas veces se dibujo cada uno. */ public static int lunas, agujeros;
    private Cielo() { }
    private static float pt() { return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false); }
    public static boolean roto() { return roto; }
    public static boolean hay() { return !roto && Cliente.ahora(1) >= 0; }
    private static GpuBuffer cuadro() {
        if (cuadro == null) try (ByteBufferBuilder m = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 4)) { BufferBuilder b = new BufferBuilder(m, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX); b.addVertex(-1, 0, -1).setUv(0, 0); b.addVertex(1, 0, -1).setUv(1, 0); b.addVertex(1, 0, 1).setUv(1, 1); b.addVertex(-1, 0, 1).setUv(0, 1); try (MeshData d = b.buildOrThrow()) { cuadro = RenderSystem.getDevice().createBuffer(() -> "Agujero negro", GpuBuffer.USAGE_VERTEX, d.vertexBuffer()); } } return cuadro;
    }
    private static void dibujar(RenderPass r, PoseStack p, float medio, Vector4f color, Vector3f modo) {
        if (roto) return; var tubo = RenderSystem.getCompiledPipelineNullable(TUBO, r.activeSubpass()); if (tubo == null) { roto = true; System.err.println("[Agujero Negro] la placa de video no pudo con el shader del cielo"); return; }
        var pila = RenderSystem.getModelViewStack(); pila.pushMatrix(); pila.mul(p.last().pose()); pila.translate(0, 100, 0); pila.scale(medio, 1, medio); Matrix4f m = new Matrix4f(pila); pila.popMatrix(); var datos = RenderSystem.getDynamicUniforms().writeTransform(m, color, modo, new Matrix4f()); var orden = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indices = orden.getBuffer(6); r.setPipeline(tubo); RenderSystem.bindDefaultUniforms(r); r.setUniform("DynamicTransforms", datos); r.setVertexBuffer(0, cuadro().slice()); r.setIndexBuffer(indices, orden.type()); r.drawIndexed(6, 1, 0, 0, 0);
    }
    private static float segundos(float t) { return t / 20; }
    /** En vez del sol. Devuelve true si ya se abrio. */
    public static boolean agujero(RenderPass r, PoseStack p) {
        float t = Cliente.ahora(pt()); if (roto || t < Fases.ABRE) return false; agujeros++; float pulso = Math.max(Cliente.pulso(pt()), 1.4F * (1 - Fases.entre(t, Fases.ABRE, Fases.ABRE + 46))); dibujar(r, p, Fases.tamanio(t), new Vector4f(segundos(t), Fases.forma(t), 1, pulso), new Vector3f(1, 0, 0)); return !roto;
    }
    /** Encima del sol, mientras llega. */
    public static void luna(RenderPass r, PoseStack p) { float t = Cliente.ahora(pt()); if (roto || t < 0 || t >= Fases.ABRE) return; lunas++; p.pushPose(); p.rotateDegrees(Axis.XP, Fases.separada(t)); dibujar(r, p, 30, new Vector4f(segundos(t), 0, 1, 0), new Vector3f(0, Fases.tapado(t), 0)); p.popPose(); }
}
