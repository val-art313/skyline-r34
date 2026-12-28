package cometa.mixin;

import cometa.client.CapaTabla;
import cometa.client.CometaClient;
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

/** Prepara la pose de cada jugador y agrega la tabla que lleva en la mano. */
@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
    private AvatarRendererMixin(EntityRendererProvider.Context c, PlayerModel m, float s) { super(c, m, s); }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void cometa$capa(EntityRendererProvider.Context c, boolean fino, CallbackInfo ci) { addLayer(new CapaTabla(this)); }
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void cometa$pose(Avatar a, AvatarRenderState s, float pt, CallbackInfo ci) { CometaClient.extraer(a, s, pt); }
}
