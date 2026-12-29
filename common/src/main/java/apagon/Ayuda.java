package apagon;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Item con una explicacion corta de para que sirve. */
public class Ayuda extends Item {
    private final String clave; private final int lineas;
    public Ayuda(Item.Properties p, String clave, int lineas) { super(p); this.clave = clave; this.lineas = lineas; }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { for (int k = 1; k <= lineas; k++) out.accept(Component.translatable("apagon.ayuda." + clave + k).withStyle(ChatFormatting.GRAY)); }
}
