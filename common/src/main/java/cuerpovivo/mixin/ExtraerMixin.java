package cuerpovivo.mixin;

import cuerpovivo.cliente.Cliente;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Calcula la pose de cada jugador una vez por cuadro. */
@Mixin(AvatarRenderer.class)
abstract class ExtraerMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void vivo$estado(Avatar a, AvatarRenderState s, float pt, CallbackInfo ci) { Cliente.extraer(a, s, pt); }
}
