package clown.mixin;

import clown.client.StandClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El juego solo dibuja el cuerpo propio si la camara lo sigue a el: mirando por el sombrero tambien tiene que verse, mientras la caja se arma. */
@Mixin(LevelExtractor.class)
abstract class VermeMixin {
    @Redirect(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;", ordinal = 3), require = 0) private Entity clown$verme(Camera c) { return StandClient.verme() ? Minecraft.getInstance().player : c.entity(); }
    @Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true, require = 0) private void clown$tapado(Entity e, Frustum f, double x, double y, double z, float pt, long l, CallbackInfoReturnable<Boolean> ci) { if (clown.Trampa.tapado(e)) ci.setReturnValue(false); }
    /** Con el sombrero adentro de un bloque no se tapa la pantalla, como en modo espectador. */
    @Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true, require = 0) private static void clown$ver(LocalPlayer p, Frustum f, CallbackInfoReturnable<BlockState> ci) { if (StandClient.mirando()) ci.setReturnValue(null); }
}
