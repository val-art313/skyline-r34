package garras;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class GarrasItem extends Item {
    public GarrasItem(Item.Properties p) { super(p); }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        for (int i = 1; i <= 3; i++) out.accept(Component.translatable("garras_mecanicas.ayuda" + i, Component.keybind("key.jump"), Component.keybind("key.sneak"), Component.keybind("key.garras_mecanicas.guardar")).withStyle(i == 1 ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
