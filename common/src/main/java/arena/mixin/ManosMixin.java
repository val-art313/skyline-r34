package arena.mixin;

import arena.client.ArenaClient;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mirando por el ojo no se ven las manos: quedan abajo, fuera de la pantalla. */
@Mixin(FirstPersonHandsAndItems.class)
abstract class ManosMixin { @Inject(method = "extractRenderState", at = @At("TAIL")) private void arena$manos(LocalPlayer p, float pt, FirstPersonHandsAndItemsRenderState s, CallbackInfo ci) { if (ArenaClient.mirando()) s.mainHandHeight = s.oldMainHandHeight = s.offHandHeight = s.oldOffHandHeight = -3; } }
