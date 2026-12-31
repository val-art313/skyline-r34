package pergamino;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El pergamino: clic derecho (o la Z) abre el panel; agachado sobre un bloque trae la construccion ahi. */
public class PergaminoItem extends Item {
    /** Los completa el cliente. */
    public static Runnable abrir = () -> { };
    public static Consumer<BlockPos> traer = p -> { };
    public PergaminoItem(Item.Properties p) { super(p); }

    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer();
        if (p == null || !p.isShiftKeyDown()) return InteractionResult.PASS;
        if (c.getLevel().isClientSide()) traer.accept(c.getClickedPos().relative(c.getClickedFace()));
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult use(Level l, Player p, InteractionHand m) {
        if (l.isClientSide()) abrir.run();
        return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        for (int i = 1; i < 4; i++) out.accept(Component.translatable(Pergamino.ID + ".ayuda" + i).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
