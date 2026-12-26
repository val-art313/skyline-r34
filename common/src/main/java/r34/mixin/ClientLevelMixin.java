package r34.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import r34.R34Entity;

/** Minecraft no sabe que el auto tiene techo: quita la lluvia de las columnas de la cabina en la que viaja el jugador. */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true, require = 0)
    private void skyline_r34$techo(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof R34Entity car && car.covers(pos.getX() + .5, pos.getZ() + .5)) cir.setReturnValue(Biome.Precipitation.NONE);
    }
}
