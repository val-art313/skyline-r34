package r34.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import r34.R34Entity;
import r34.client.R34Client;

/** Minecraft no sabe que el auto tiene techo: quita la lluvia de la cabina en la que viaja el jugador, y su sonido de aire libre. */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true, require = 0)
    private void skyline_r34$techo(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof R34Entity car && car.covers(pos.getX() + .5, pos.getZ() + .5)) cir.setReturnValue(Biome.Precipitation.NONE);
    }
    /** Adentro del auto la lluvia suena contra el techo (lo hace EngineSounds), no como a la intemperie. */
    @Inject(method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void skyline_r34$lluvia(double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean delay, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (source == SoundSource.WEATHER && sound.location().getPath().startsWith("weather.rain") && mc.player != null && mc.player.getVehicle() instanceof R34Entity car && car.rainOn) { R34Client.rainMuted++; ci.cancel(); }
    }
}
