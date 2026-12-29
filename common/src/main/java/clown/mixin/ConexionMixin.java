package clown.mixin;

import clown.SlotStand;
import clown.Stand;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ConexionMixin {
    @Shadow public ServerPlayer player; @Shadow private boolean clientIsFloating; @Shadow private int aboveGroundTickCount;
    /** En creativo el servidor solo acepta los lugares del juego: el del stand se atiende aca. */
    @Inject(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hasInfiniteMaterials()Z", ordinal = 0), cancellable = true)
    private void clown$creativo(ServerboundSetCreativeModeSlotPacket q, CallbackInfo ci) {
        InventoryMenu m = player.inventoryMenu; int k = q.slotNum(); if (!player.hasInfiniteMaterials() || k < 0 || k >= m.slots.size() || !(m.slots.get(k) instanceof SlotStand s)) return; ItemStack i = q.itemStack();
        if (i.isEmpty() || Stand.es(i)) { s.setByPlayer(i.isEmpty() ? ItemStack.EMPTY : i.copyWithCount(1)); m.broadcastChanges(); } ci.cancel();
    }
    /** La caja puede quedar en el aire: que el servidor no crea que el jugador vuela con trampa. */
    @Inject(method = "tick", at = @At("HEAD")) private void clown$flota(CallbackInfo ci) { if (Stand.adentro(player)) { clientIsFloating = false; aboveGroundTickCount = 0; } }
}
