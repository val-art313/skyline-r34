package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Guarda cosas. Con corriente, se le prende la luz de adentro. */
public class HeladeraBlock extends AltoBlock implements EntityBlock {
    public HeladeraBlock(BlockBehaviour.Properties p) { super(p); }
    /** La mitad que tiene la memoria. */ public static BlockPos base(Level l, BlockPos p) { BlockState s = l.getBlockState(p); return s.getBlock() instanceof HeladeraBlock && !abajo(s) ? p.below() : p; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return abajo(s) ? new HeladeraBE(p, s) : null; }
    @SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return !l.isClientSide() && t == Apagon.heladera.get() ? (BlockEntityTicker<T>) (BlockEntityTicker<HeladeraBE>) HeladeraBE::tick : null; }
    @Override protected InteractionResult useItemOn(ItemStack i, BlockState s, Level l, BlockPos p, Player j, InteractionHand h, BlockHitResult r) { return i.getItem() instanceof CableItem ? InteractionResult.PASS : InteractionResult.TRY_WITH_EMPTY_HAND; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player j, BlockHitResult r) { if (l instanceof ServerLevel && l.getBlockEntity(base(l, p)) instanceof HeladeraBE b) j.openMenu(b); return InteractionResult.SUCCESS; }
}
