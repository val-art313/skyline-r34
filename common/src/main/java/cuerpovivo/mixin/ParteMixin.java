package cuerpovivo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cuerpovivo.cliente.Dibujo;
import cuerpovivo.cliente.Doblable;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Codos y rodillas: si la parte esta doblada la dibuja el mod, con todo lo que lleve encima. */
@Mixin(value = ModelPart.class, priority = 1500)
abstract class ParteMixin implements Doblable {
    @Shadow @Final private List<ModelPart.Cube> cubes;
    @Shadow @Final private Map<String, ModelPart> children;
    @Shadow public boolean visible;
    @Shadow public boolean skipDraw;
    @Unique private float vivo$a;
    @Unique private float vivo$j;
    @Unique private boolean vivo$no;
    @Shadow public abstract void translateAndRotate(PoseStack s);
    @Override public void vivo$doblar(float a, float j) { vivo$a = a; vivo$j = j; }
    @Override public float vivo$angulo() { return vivo$a; }
    @Override public float vivo$donde() { return vivo$j; }
    @Override public void vivo$ocultar(boolean si) { vivo$no = si; }

    /** El juego acomoda el modelo de nuevo en cada cuadro: ahi vuelve a estar derecho y a la vista. */
    @Inject(method = "resetPose", at = @At("TAIL"))
    private void vivo$derecha(CallbackInfo ci) { vivo$a = 0; vivo$no = false; }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), cancellable = true)
    private void vivo$dibuja(PoseStack s, VertexConsumer b, int luz, int capa, int color, CallbackInfo ci) {
        if (vivo$no) { ci.cancel(); return; }
        if (vivo$a == 0) return;
        ci.cancel(); if (!visible) return;
        float a = vivo$a, j = vivo$j; s.pushPose(); translateAndRotate(s);
        if (!skipDraw) for (ModelPart.Cube c : cubes) Dibujo.caja(c, s.last(), b, luz, capa, color, a, j);
        for (ModelPart h : children.values()) {
            if (h.x == 0 && h.y == 0 && h.z == 0 && h.xRot == 0 && h.yRot == 0 && h.zRot == 0) { // la segunda capa de la ropa: se dobla igual
                Doblable d = (Doblable) (Object) h; float v = d.vivo$angulo(), w = d.vivo$donde(); d.vivo$doblar(a, j); h.render(s, b, luz, capa, color); d.vivo$doblar(v, w);
            } else { s.pushPose(); Dibujo.seguir(s, a, j, h.y); h.render(s, b, luz, capa, color); s.popPose(); }
        }
        s.popPose();
    }
}
