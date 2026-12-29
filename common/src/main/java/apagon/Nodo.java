package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Cualquier bloque al que se le puede enganchar un cable. */
public interface Nodo {
    Cables cables();
    default BlockEntity be() { return (BlockEntity) this; }
    /** Le llega corriente hasta ese momento. */ void energia(long hasta);
    default void cambio() { BlockEntity b = be(); b.setChanged(); if (b.getLevel() != null && !b.getLevel().isClientSide()) b.getLevel().sendBlockUpdated(b.getBlockPos(), b.getBlockState(), b.getBlockState(), Block.UPDATE_CLIENTS); }
    static Nodo en(net.minecraft.world.level.Level l, BlockPos p) { return l.isLoaded(p) && l.getBlockEntity(p) instanceof Nodo n ? n : null; }
}
