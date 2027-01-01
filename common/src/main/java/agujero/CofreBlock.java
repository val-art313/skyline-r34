package agujero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El cofre que cae del cielo. Guarda 27 cosas, como uno comun. */
public class CofreBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> MIRA = BlockStateProperties.HORIZONTAL_FACING; private static final VoxelShape CAJA = box(1, 0, 1, 15, 14, 15);
    public CofreBlock(BlockBehaviour.Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(MIRA, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(MIRA); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return CAJA; }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(MIRA, r.rotate(s.getValue(MIRA))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(MIRA))); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(MIRA, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CofreBE(p, s); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player j, BlockHitResult r) { if (l instanceof ServerLevel && l.getBlockEntity(p) instanceof CofreBE b) j.openMenu(b); return InteractionResult.SUCCESS; }
    /** Una columna de chispas para encontrarlo de lejos. */
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) { for (int i = 0; i < 3; i++) l.addAlwaysVisibleParticle(ParticleTypes.END_ROD, p.getX() + .2 + r.nextDouble() * .6, p.getY() + .9 + r.nextDouble() * 9, p.getZ() + .2 + r.nextDouble() * .6, 0, .04, 0); }
}
