package clown;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Con clic derecho va directo a su lugar del inventario. */
public class StandItem extends Item {
    public StandItem(Item.Properties p) { super(p); }
    @Override public InteractionResult use(Level l, Player p, InteractionHand h) {
        SimpleContainer c = ((Portador) p).clown$lugar(); if (!c.getItem(0).isEmpty()) return InteractionResult.PASS; if (l.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack s = p.getItemInHand(h); c.setItem(0, s.copyWithCount(1)); s.shrink(1); Stand.suena(p, "resorte", .6F, 1.4F); return InteractionResult.SUCCESS;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        out.accept(Component.translatable("clown_stand.ayuda1").withStyle(ChatFormatting.GOLD)); out.accept(Component.translatable("clown_stand.ayuda2", Component.keybind("key.clown_stand.stand")).withStyle(ChatFormatting.LIGHT_PURPLE)); out.accept(Component.translatable("clown_stand.ayuda3", Component.keybind("key.clown_stand.caja")).withStyle(ChatFormatting.LIGHT_PURPLE)); out.accept(Component.translatable("clown_stand.ayuda4").withStyle(ChatFormatting.GRAY));
    }
}
