package arsenal;

import arsenal.nucleo.Arma;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Un arma. No gasta municion ni se rompe, y con ella en la mano no se pican bloques. */
public class ArmaItem extends Item {
    public final Arma arma;
    public ArmaItem(Arma a, Item.Properties p) { super(p); arma = a; }
    @Override public boolean canDestroyBlock(ItemStack s, BlockState b, Level l, BlockPos p, LivingEntity e) { return false; }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        out.accept(Component.translatable("arsenal_vivo.infinita").withStyle(ChatFormatting.GOLD)); out.accept(Component.translatable("arsenal_vivo.ayuda1").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("arsenal_vivo.ayuda2", Component.keybind("key.arsenal_vivo.recargar"), Component.keybind("key.arsenal_vivo.mirar")).withStyle(ChatFormatting.GRAY));
    }
}
