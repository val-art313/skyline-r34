package ajedrez;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.AABB;

/** Clic derecho en el piso: apoya el tablero de 3x3, con Pelusa del otro lado. */
public class TableroItem extends Item {
    public TableroItem(Item.Properties p) { super(p); }
    @Override public InteractionResult useOn(UseOnContext c) {
        if (!(c.getLevel() instanceof ServerLevel n)) return InteractionResult.SUCCESS; Player p = c.getPlayer(); if (p != null && !p.mayBuild()) return InteractionResult.FAIL;
        if (c.getClickedFace() != Direction.UP) return no(p, "arriba"); BlockPos b = c.getClickedPos(); TableroEntity e = new TableroEntity(Ajedrez.tablero.get(), n); e.snapTo(b.getX() + .5, c.getClickLocation().y, b.getZ() + .5, 0, 0);
        AABB caja = e.getBoundingBox(); if (!n.noBlockCollision(e, caja.inflate(-.01, 0, -.01).move(0, .01, 0)) || !n.getEntitiesOfClass(TableroEntity.class, caja.inflate(-.01)).isEmpty()) return no(p, "lugar");
        if (p != null) { e.lado(TableroEntity.ladoDe(e, p)); if (!e.hayLugar(e.lado())) for (int k = 0; k < 4; k++) if (e.hayLugar(k)) { e.lado(k); break; } }
        n.addFreshEntity(e); c.getItemInHand().consume(1, p); n.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, .8F, .8F); return InteractionResult.SUCCESS;
    }
    private static InteractionResult no(Player p, String que) { if (p instanceof ServerPlayer s) s.sendOverlayMessage(Component.translatable("ajedrez_pelusa.no." + que)); return InteractionResult.FAIL; }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { for (int i = 1; i < 4; i++) out.accept(Component.translatable("ajedrez_pelusa.ayuda" + i).withStyle(ChatFormatting.GRAY)); }
}
