package parlante.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** El modelo 3D del parlante cuando esta en la mano, tirado o en un marco. */
public final class ParlanteEnMano implements NoDataSpecialModelRenderer {
    @Override public void submit(PoseStack p, SubmitNodeCollector out, int luz, int capa, boolean brillo, int borde) {
        p.pushPose(); p.translate(.5F, .2F, .5F); out.submitCustomGeometry(p, RenderTypes.entitySolid(ParlanteRenderer.TELA), (q, v) -> Lote.parlante().dibujar(q, v, luz, capa)); p.popPose();
    }
    @Override public void getExtents(Consumer<Vector3fc> c) { for (int i = 0; i < 8; i++) c.accept(new Vector3f((i & 1) == 0 ? -.15F : .88F, (i & 2) == 0 ? .2F : .82F, (i & 4) == 0 ? .3F : .7F)); }
    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());
        @Override public MapCodec<Unbaked> type() { return MAP_CODEC; }
        @Override public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext c) { return new ParlanteEnMano(); }
    }
}
