package movi.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import movi.client.Dibujo;
import movi.client.Doblable;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Codos, rodillas y cintura: si la parte esta doblada la dibuja el mod, con todo lo que lleve encima. */
@Mixin(value = ModelPart.class, priority = 1500)
abstract class ParteMixin implements Doblable {
    @Shadow @Final private List<ModelPart.Cube> cubes; @Shadow @Final private Map<String, ModelPart> children; @Shadow public boolean visible; @Shadow public boolean skipDraw; @Shadow public float x; @Shadow public float y; @Shadow public float z;
    @Unique private float movi$a; @Unique private float movi$j;
    @Shadow public abstract void translateAndRotate(PoseStack s);
    @Override public void movi$dobla(float a, float j) { movi$a = a; movi$j = j; } @Override public float movi$angulo() { return movi$a; } @Override public float movi$donde() { return movi$j; }
    @Inject(method = "resetPose", at = @At("TAIL")) private void movi$derecha(CallbackInfo ci) { movi$a = 0; }
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), cancellable = true)
    private void movi$dibuja(PoseStack s, VertexConsumer b, int luz, int capa, int color, CallbackInfo ci) {
        if (movi$a == 0) return; ci.cancel(); if (!visible) return; float a = movi$a, j = movi$j; s.pushPose(); translateAndRotate(s); if (!skipDraw) for (ModelPart.Cube c : cubes) Dibujo.caja(c, s.last(), b, luz, capa, color, a, j);
        for (ModelPart h : children.values()) {
            if (h.x == 0 && h.y == 0 && h.z == 0 && h.xRot == 0 && h.yRot == 0 && h.zRot == 0) { Doblable d = (Doblable) (Object) h; float v = d.movi$angulo(), w = d.movi$donde(); d.movi$dobla(a, j); h.render(s, b, luz, capa, color); d.movi$dobla(v, w); }
            else { s.pushPose(); if (h.y > j) Dibujo.punta(s, a, j, h.y, 0); h.render(s, b, luz, capa, color); s.popPose(); }
        }
        s.popPose();
    }
}
