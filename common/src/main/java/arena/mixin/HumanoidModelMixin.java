package arena.mixin;

import arena.client.EstadoArena;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Parado, con los brazos cruzados sobre el pecho. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Unique private static void arena$va(ModelPart q, float t, float x, float y, float z, float a, float b, float c) { q.x += (x - q.x) * t; q.y += (y - q.y) * t; q.z += (z - q.z) * t; q.xRot += (a - q.xRot) * t; q.yRot += (b - q.yRot) * t; q.zRot += (c - q.zRot) * t; }
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void arena$pose(HumanoidRenderState s, CallbackInfo ci) {
        if (!(s instanceof EstadoArena e) || e.arena$cruza() <= 0) return; HumanoidModel<?> m = (HumanoidModel<?>) (Object) this; float t = e.arena$cruza(), r = (float) Math.sin(s.ageInTicks * .067F) * .02F;
        arena$va(m.rightArm, t, -5, 3.2F, -.6F, -1.18F + r, -.92F, 0); arena$va(m.leftArm, t, 5, 2.4F, -1.0F, -1.02F + r, .92F, 0);
    }
}
