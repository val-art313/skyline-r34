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
    private void arena$pose(Avatar a, AvatarRenderState s, float pt, CallbackInfo ci) { ((EstadoArena) s).arena$cruza(a instanceof Player p ? ArenaClient.cruza(p, pt) : 0); if (((EstadoArena) s).arena$cruza() > .3F) { s.nameTag = null; s.scoreText = null; } if (a.getVehicle() instanceof arena.Golem) s.isPassenger = false; }
}
