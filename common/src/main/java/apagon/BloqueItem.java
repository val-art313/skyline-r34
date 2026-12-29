package apagon;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class BloqueItem extends BlockItem {
    private final String clave;
    public BloqueItem(Block b, Item.Properties p, String clave) { super(b, p); this.clave = clave; }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { out.accept(Component.translatable("apagon.ayuda." + clave).withStyle(ChatFormatting.GRAY)); int g = Red.gasto(getBlock().defaultBlockState()); if (g > 0) out.accept(Component.translatable("apagon.gasto", g).withStyle(ChatFormatting.GOLD)); }
}
