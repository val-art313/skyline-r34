package agujero;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Un objeto que cuenta en gris para que sirve. */
public class AyudaItem extends Item {
    public AyudaItem(Item.Properties p) { super(p); }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { out.accept(Component.translatable(getDescriptionId() + ".ayuda").withStyle(ChatFormatting.GRAY)); }
}
