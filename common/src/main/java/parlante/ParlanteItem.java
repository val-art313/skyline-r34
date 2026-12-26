package parlante;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El parlante en la mano. Clic derecho en un bloque: apoyarlo. Al aire, o agachado: interfaz. */
public class ParlanteItem extends Item {
    public ParlanteItem(Item.Properties p) { super(p); }

    @Override public InteractionResult use(Level nivel, Player p, InteractionHand mano) {
        if (nivel.isClientSide()) Parlantes.abrir.accept(-1 - (mano == InteractionHand.MAIN_HAND ? p.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND)); return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer(); if (p != null && p.isSecondaryUseActive()) return InteractionResult.PASS; if (!(c.getLevel() instanceof ServerLevel nivel)) return InteractionResult.SUCCESS;
        Direction d = c.getClickedFace(); Vec3 en = c.getClickLocation(); double x = en.x + d.getStepX() * .37, z = en.z + d.getStepZ() * .37, y = d == Direction.UP ? en.y : d == Direction.DOWN ? en.y - .63 : en.y - .31;
        ParlanteEntity e = new ParlanteEntity(Parlantes.entidad.get(), nivel); boolean entra = false; double cx = Math.floor(en.x - d.getStepX() * .01) + .5, cz = Math.floor(en.z - d.getStepZ() * .01) + .5;
        for (double[] o : new double[][]{{x, y, z}, {x, y + .32, z}, {d.getStepX() == 0 ? cx : x, y, d.getStepZ() == 0 ? cz : z}}) { e.snapTo(o[0], o[1] + .001, o[2], p == null ? 0 : p.getYRot() + 180, 0); AABB b = e.getBoundingBox(); if (nivel.noCollision(e, b.deflate(.02))) { entra = true; break; } }
        if (!entra) { if (p instanceof net.minecraft.server.level.ServerPlayer s) s.sendOverlayMessage(Component.translatable("parlante_portatil.sin_lugar")); return InteractionResult.FAIL; }
        ItemStack i = c.getItemInHand(); Ajustes a = Central.de(i); Central.soltar(a.id); e.ajustes(a); if (i.getHoverName() != null && i.getCustomName() != null) e.setCustomName(i.getCustomName());
        nivel.addFreshEntity(e); if (p != null && p.hasInfiniteMaterials()) Ajustes.borrar(i); else i.shrink(1); nivel.playSound(null, x, y, z, SoundEvents.CUSHION_PLACE, SoundSource.BLOCKS, .8F, .9F); return InteractionResult.SUCCESS;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        for (int i = 1; i < 4; i++) out.accept(Component.translatable("parlante_portatil.ayuda" + i).withStyle(ChatFormatting.GRAY));
    }
}
