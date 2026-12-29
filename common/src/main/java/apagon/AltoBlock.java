package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Muebles de dos bloques de alto. */
public abstract class AltoBlock extends Block {
    public static final EnumProperty<DoubleBlockHalf> MITAD = BlockStateProperties.DOUBLE_BLOCK_HALF; private static final VoxelShape CAJA = box(0, 0, 0, 16, 16, 16);
    protected AltoBlock(BlockBehaviour.Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(Aparato.MIRA, Direction.NORTH).setValue(Aparato.ACTIVO, false).setValue(MITAD, DoubleBlockHalf.LOWER)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(Aparato.MIRA, Aparato.ACTIVO, MITAD); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return CAJA; }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(Aparato.MIRA, r.rotate(s.getValue(Aparato.MIRA))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(Aparato.MIRA))); }
    public static boolean abajo(BlockState s) { return s.getValue(MITAD) == DoubleBlockHalf.LOWER; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { BlockPos p = c.getClickedPos(); return p.getY() < c.getLevel().getMinY() + c.getLevel().getHeight() - 1 && c.getLevel().getBlockState(p.above()).canBeReplaced(c) ? defaultBlockState().setValue(Aparato.MIRA, c.getHorizontalDirection().getOpposite()) : null; }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack i) { l.setBlock(p.above(), s.setValue(MITAD, DoubleBlockHalf.UPPER), UPDATE_ALL); }
    @Override protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos q, BlockState o, RandomSource r) { return d == (abajo(s) ? Direction.UP : Direction.DOWN) && !(o.is(this) && abajo(o) != abajo(s)) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, l, t, p, d, q, o, r); }
    /** En creativo, romper la mitad de arriba no tiene que soltar el item de la de abajo. */
    @Override public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player j) { if (!l.isClientSide() && j.isCreative() && !abajo(s)) { BlockPos q = p.below(); if (l.getBlockState(q).is(this)) l.setBlock(q, Blocks.AIR.defaultBlockState(), UPDATE_ALL | UPDATE_SUPPRESS_DROPS); } return super.playerWillDestroy(l, p, s, j); }
}
