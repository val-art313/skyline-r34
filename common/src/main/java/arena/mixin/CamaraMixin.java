package arena.mixin;

import arena.client.ArenaClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** La camara se aleja del samurai cuadro por cuadro, mientras se arma. */
@Mixin(Camera.class)
abstract class CamaraMixin { @ModifyVariable(method = "getMaxZoom", at = @At("HEAD"), argsOnly = true) private float arena$lejos(float f) { return f + ArenaClient.lejos((Camera) (Object) this); } }
