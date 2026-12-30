package cuerpovivo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cuerpovivo.cliente.Dibujo;
import cuerpovivo.cliente.Llevado;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La elytra sigue a la espalda cuando el cuerpo se inclina. */
@Mixin(WingsLayer.class)
abstract class ElytraMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER), require = 0)
    private void vivo$espalda(PoseStack p, SubmitNodeCollector out, int luz, HumanoidRenderState s, float a, float b, CallbackInfo ci) { if (s instanceof Llevado l && l.vivo$activo()) Dibujo.espalda(p, l.vivo$pose(), s); }
}
