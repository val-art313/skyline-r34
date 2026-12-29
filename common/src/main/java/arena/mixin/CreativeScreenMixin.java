package arena.mixin;

import arena.SlotCalabaza;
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
    private static final String NUEVO = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V";
    protected CreativeScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu m, Inventory i, Component c) { super(m, i, c); }
    @Shadow public abstract boolean isInventoryOpen();
    @ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = NUEVO), index = 2) private int arena$x(Slot s, int i, int x, int y) { return s instanceof SlotCalabaza ? 127 : x; }
    @ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = NUEVO), index = 3) private int arena$y(Slot s, int i, int x, int y) { return s instanceof SlotCalabaza ? 20 : y; }
    @Inject(method = "extractBackground", at = @At("TAIL")) private void arena$marco(GuiGraphicsExtractor g, CallbackInfo ci) { if (isInventoryOpen()) g.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("container/slot"), leftPos + 126, topPos + 19, 18, 18); }
}
