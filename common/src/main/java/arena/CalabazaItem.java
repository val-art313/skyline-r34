package arena;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
public class CalabazaItem extends Item {
    public CalabazaItem(Item.Properties p) { super(p); }
    @Override public InteractionResult use(Level l, Player p, InteractionHand h) {
        SimpleContainer c = ((Portador) p).arena$caja(); if (!c.getItem(0).isEmpty()) return InteractionResult.PASS; if (l.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack s = p.getItemInHand(h); c.setItem(0, s.copyWithCount(1)); s.shrink(1); l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BRUSH_SAND_COMPLETED, SoundSource.PLAYERS, 1, .8F); return InteractionResult.SUCCESS;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        out.accept(Component.translatable("arenas_vivas.ayuda1").withStyle(ChatFormatting.GOLD)); out.accept(Component.translatable("arenas_vivas.ayuda2", Component.keybind("key.arenas_vivas.doble"), Component.keybind("key.arenas_vivas.mirar"), Component.keybind("key.arenas_vivas.golem"), Component.keybind("key.arenas_vivas.bola")).withStyle(ChatFormatting.GRAY)); out.accept(Component.translatable("arenas_vivas.ayuda3").withStyle(ChatFormatting.GRAY));
    }
}
