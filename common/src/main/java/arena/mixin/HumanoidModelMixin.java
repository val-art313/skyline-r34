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

/** Sentado con las piernas cruzadas y las manos en las rodillas. La armadura usa el mismo modelo, asi que acompania sola. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Unique private static void arena$va(ModelPart q, float t, float x, float y, float z, float a, float b, float c) { q.x += (x - q.x) * t; q.y += (y - q.y) * t; q.z += (z - q.z) * t; q.xRot += (a - q.xRot) * t; q.yRot += (b - q.yRot) * t; q.zRot += (c - q.zRot) * t; }
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void arena$pose(HumanoidRenderState s, CallbackInfo ci) {
        if (!(s instanceof EstadoArena e) || e.arena$medita() <= 0) return; HumanoidModel<?> m = (HumanoidModel<?>) (Object) this; float t = e.arena$medita(), y = e.arena$baja();
        arena$va(m.head, t, 0, y, 0, .22F, 0, 0); arena$va(m.body, t, 0, y, 0, 0, 0, 0); arena$va(m.rightArm, t, -5, 2 + y, 0, -.72F, -.12F, .24F); arena$va(m.leftArm, t, 5, 2 + y, 0, -.72F, .12F, -.24F);
        arena$va(m.rightLeg, t, -2.6F, 11.6F + y, -.4F, -1.50F, -.62F, .1F); arena$va(m.leftLeg, t, 2.6F, 11.6F + y, .6F, -1.36F, .62F, -.1F);
    }
}
