package clown.mixin;

import clown.SlotStand;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    protected CreativeScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu m, Inventory i, Component c) { super(m, i, c); }
    @Shadow public abstract boolean isInventoryOpen();
    @ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"), index = 2) private int clown$x(Slot s, int i, int x, int y) { return s instanceof SlotStand ? 146 : x; }
    @ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"), index = 3) private int clown$y(Slot s, int i, int x, int y) { return s instanceof SlotStand ? 20 : y; }
    @Inject(method = "extractBackground", at = @At("TAIL")) private void clown$marco(GuiGraphicsExtractor g, CallbackInfo ci) { if (isInventoryOpen()) g.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("container/slot"), leftPos + 145, topPos + 19, 18, 18); }
}
