package arena.mixin;

import arena.client.ArenaClient;
import arena.client.EstadoArena;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void arena$pose(Avatar a, AvatarRenderState s, float pt, CallbackInfo ci) { float t = a instanceof Player p ? ArenaClient.medita(p, pt) : 0; ((EstadoArena) s).arena$medita(t, t > 0 ? ArenaClient.baja((Player) a, pt) : 0); if (t > .5F) s.isCrouching = false; }
}
