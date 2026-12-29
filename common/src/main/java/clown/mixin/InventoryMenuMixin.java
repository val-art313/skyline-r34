package clown.mixin;

import clown.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El lugar del stand: arriba del de la mano izquierda, dejando libre el que usa Arenas Vivas. */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
    protected InventoryMenuMixin(MenuType<?> t, int i) { super(t, i); }
    @Inject(method = "<init>", at = @At("TAIL")) private void clown$slot(Inventory i, boolean a, Player p, CallbackInfo ci) { addSlot(new SlotStand(((Portador) p).clown$lugar(), 77, 26)); }
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true) private void clown$rapido(Player p, int k, CallbackInfoReturnable<ItemStack> ci) {
        Slot s = slots.get(k); if (s instanceof SlotStand || !s.hasItem() || !Stand.es(s.getItem()) || k < 9 || k > 45) return; for (Slot o : slots) if (o instanceof SlotStand && !o.hasItem()) { o.setByPlayer(s.getItem().copyWithCount(1)); s.remove(1); s.setChanged(); ci.setReturnValue(ItemStack.EMPTY); return; }
    }
}
