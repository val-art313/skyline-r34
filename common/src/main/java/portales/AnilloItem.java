package portales;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Anillo dorado con gema morada. Clic derecho: salir del cuerpo. Agachado: cerrar los portales. */
public class AnilloItem extends Item {
    public AnilloItem(Item.Properties p) { super(p); }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            if (p.isShiftKeyDown()) { if (!PortalEntity.closeAll(p)) p.sendOverlayMessage(Component.translatable("portales_arcanos.sin_portales")); }
            else if (!Astral.start(p)) return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        out.accept(Component.translatable("portales_arcanos.ayuda1").withStyle(ChatFormatting.LIGHT_PURPLE));
        out.accept(Component.translatable("portales_arcanos.ayuda2").withStyle(ChatFormatting.GRAY));
    }
}
