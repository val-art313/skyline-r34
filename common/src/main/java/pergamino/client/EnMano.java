package pergamino.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import pergamino.Pergamino;

/** El pergamino en 3D, con el modelo del usuario, en la mano, tirado o en un marco. */
public final class EnMano implements NoDataSpecialModelRenderer {
    private static final RenderType TELA = RenderTypes.entityCutout(Pergamino.id("textures/item/pergamino_modelo.png")); private static float[] malla;
    private static float[] malla() {
        if (malla == null) try (DataInputStream d = new DataInputStream(new BufferedInputStream(EnMano.class.getResourceAsStream("/assets/" + Pergamino.ID + "/malla/pergamino.bin")))) { float[] m = new float[d.readInt() * 24]; for (int i = 0; i < m.length; i++) m[i] = d.readFloat(); malla = m; } catch (IOException e) { throw new IllegalStateException("falta el modelo del pergamino", e); } return malla;
    }
    /** El juego dibuja de a cuatro puntos: el ultimo de cada triangulo va dos veces. */
    private static void dibujar(PoseStack.Pose q, VertexConsumer v, int luz, int capa) { float[] m = malla(); for (int t = 0; t < m.length; t += 24) for (int k = 0; k < 4; k++) { int i = t + Math.min(k, 2) * 8; v.addVertex(q, m[i], m[i + 1], m[i + 2]).setColor(-1).setUv(m[i + 3], m[i + 4]).setOverlay(capa).setLight(luz).setNormal(q, m[i + 5], m[i + 6], m[i + 7]); } }
    @Override public void submit(PoseStack p, SubmitNodeCollector out, int luz, int capa, boolean brillo, int borde) { out.submitCustomGeometry(p, TELA, (q, v) -> dibujar(q, v, luz, capa)); }
    @Override public void getExtents(Consumer<Vector3fc> c) { for (int i = 0; i < 8; i++) c.accept(new Vector3f((i & 1) == 0 ? .13F : .87F, (i & 2) == 0 ? 0 : 1, (i & 4) == 0 ? .39F : .61F)); }
    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());
        @Override public MapCodec<Unbaked> type() { return MAP_CODEC; }
        @Override public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext c) { return new EnMano(); }
    }
}
