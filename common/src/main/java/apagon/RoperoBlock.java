package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Para esconderse. */
public class RoperoBlock extends AltoBlock {
    public RoperoBlock(BlockBehaviour.Properties p) { super(p); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player j, BlockHitResult r) {
        if (!(l instanceof ServerLevel w) || !(j instanceof ServerPlayer q)) return InteractionResult.SUCCESS; BlockPos b = abajo(s) ? p : p.below(); if (j.isPassenger()) return InteractionResult.SUCCESS;
        if (!w.getEntitiesOfClass(Escondite.class, new net.minecraft.world.phys.AABB(b)).isEmpty()) { q.sendOverlayMessage(Component.translatable("apagon.ropero.ocupado")); return InteractionResult.SUCCESS; }
        Escondite.meter(w, b, s.getValue(Aparato.MIRA), q); return InteractionResult.SUCCESS;
    }
}
