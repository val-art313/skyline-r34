package r34.mixin;

import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import r34.R34Entity;

/** La posicion del auto llega con DrivePayload. El paquete de botes y caballos se ignora: si no, el servidor lo rechaza en cada tick y devuelve el auto para atras. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class MoveVehicleMixin {
    @Shadow public ServerPlayer player;
    @Inject(method = "handleMoveVehicle", at = @At("HEAD"), cancellable = true)
    private void skyline_r34$auto(ServerboundMoveVehiclePacket packet, CallbackInfo ci) { if (player.getRootVehicle() instanceof R34Entity) ci.cancel(); }
}
