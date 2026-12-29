package arena.mixin;

import arena.client.ArenaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** El juego solo dibuja el cuerpo propio si la camara lo sigue a el: mirando por el ojo tambien tiene que verse. */
@Mixin(LevelExtractor.class)
abstract class VermeMixin { @Redirect(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;", ordinal = 3), require = 0) private Entity arena$verme(Camera c) { return ArenaClient.verme() ? Minecraft.getInstance().player : c.entity(); } }
