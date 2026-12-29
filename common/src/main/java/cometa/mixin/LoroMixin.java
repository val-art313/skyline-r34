package cometa.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cometa.client.EstadoCometa;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.animal.parrot.Parrot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Los loros siguen en el hombro cuando el cuerpo se inclina. */
@Mixin(ParrotOnShoulderLayer.class)
abstract class LoroMixin {
    @Inject(method = "submitOnShoulder", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER), require = 0)
    private void cometa$espalda(PoseStack p, SubmitNodeCollector out, int luz, AvatarRenderState s, Parrot.Variant v, float a, float b, boolean izquierda, CallbackInfo ci) { if (s instanceof EstadoCometa e && e.cometa$extra() != null) e.cometa$extra().alCuerpo(p); }
}
