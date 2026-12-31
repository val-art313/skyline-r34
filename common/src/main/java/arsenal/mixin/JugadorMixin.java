package arsenal.mixin;

import arsenal.cliente.CapaArma;
import arsenal.cliente.Cliente;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prepara el arma de cada jugador y la agrega a su dibujo. */
@Mixin(AvatarRenderer.class)
abstract class JugadorMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
    private JugadorMixin(EntityRendererProvider.Context c, PlayerModel m, float s) { super(c, m, s); }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void arsenal$capa(EntityRendererProvider.Context c, boolean fino, CallbackInfo ci) { addLayer(new CapaArma(this)); }
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void arsenal$estado(Avatar a, AvatarRenderState s, float pt, CallbackInfo ci) { Cliente.extraer(a, s, pt); }
}
