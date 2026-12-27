package taladro;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Se usa sobre el piso y aparece la maquina adelante. Si no entra grande, aparece en el modo mas grande que entre. */
public class TaladradoraItem extends Item {
    private static final int[] TAMANOS = {0, 2, 3, 4};
    public TaladradoraItem(Item.Properties p) { super(p); }

    @Override public InteractionResult useOn(UseOnContext c) {
        if (!(c.getLevel() instanceof ServerLevel nivel)) return InteractionResult.SUCCESS;
        Player p = c.getPlayer(); if (p != null && !p.mayBuild()) return InteractionResult.FAIL; Vec3 en = c.getClickLocation(); float giro = p == null ? 0 : p.getYRot(); double r = Math.toRadians(giro);
        for (int m : TAMANOS) for (double d : new double[]{4.5, 3, 6, 1, 0}) {
            double k = d * Modo.de(m).escala(); Taladradora t = new Taladradora(Taladros.entidad.get(), nivel); t.poner(en.x - Math.sin(r) * k, en.y + .02, en.z + Math.cos(r) * k, giro, m); if (!t.entra()) continue;
            nivel.addFreshEntity(t); if (p == null || !p.hasInfiniteMaterials()) c.getItemInHand().shrink(1); nivel.playSound(null, en.x, en.y, en.z, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, .5F, .7F); return InteractionResult.SUCCESS;
        }
        if (p instanceof ServerPlayer s) s.sendOverlayMessage(Component.translatable("taladradora.sin_lugar")); return InteractionResult.FAIL;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { for (int i = 1; i < 4; i++) out.accept(Component.translatable("taladradora.ayuda" + i).withStyle(ChatFormatting.GRAY)); }
}
