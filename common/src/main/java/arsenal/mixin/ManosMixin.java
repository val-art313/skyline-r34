package arsenal.mixin;

import arsenal.cliente.Cliente;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** El arma y las dos manos del jugador en primera persona. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class ManosMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void arsenal$manos(float pt, PoseStack p, SubmitNodeCollector out, PlayerRenderState s, FirstPersonHandsAndItemsRenderState f, CallbackInfo ci) { if (Cliente.manos(p, out, s.avatarRenderState)) ci.cancel(); }
}
