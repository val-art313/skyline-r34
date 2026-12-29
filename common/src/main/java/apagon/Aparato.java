package apagon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Todo lo que se enchufa. ACTIVO es: prendido, o en el tablero y el transformador, que esta sano y deja pasar. */
public class Aparato extends Block implements EntityBlock {
    public enum Lugar { PISO, PARED, TECHO }
    public enum Tipo {
        GENERADOR(Lugar.PISO, false, 0, 1, 0, 2, 16, 14, 14), TABLERO(Lugar.PARED, false, 0, 3, 1, 12, 13, 15, 16), TRANSFORMADOR(Lugar.PISO, false, 0, 2, 0, 2, 14, 16, 14), AISLADOR(Lugar.PISO, false, 0, 5, 0, 5, 11, 16, 11), INTERRUPTOR(Lugar.PARED, false, 0, 5, 4, 14, 11, 12, 16),
        LAMPARA(Lugar.TECHO, true, 15, 4, 2, 4, 12, 16, 12), TUBO(Lugar.TECHO, true, 15, 0, 12, 5, 16, 16, 11), TELE(Lugar.PISO, true, 7, 1, 0, 3, 15, 14, 13), CAMARA(Lugar.PARED, true, 1, 5, 4, 3, 11, 13, 16), MONITOR(Lugar.PISO, true, 5, 1, 0, 4, 15, 14, 14), ALARMA(Lugar.PARED, true, 3, 4, 4, 9, 12, 12, 16), FUSIBLERA(Lugar.PARED, false, 0, 2, 1, 12, 14, 15, 16);
        public final Lugar lugar; public final boolean consume; final int luz; final double[] c;
        Tipo(Lugar l, boolean consume, int luz, double... c) { lugar = l; this.consume = consume; this.luz = luz; this.c = c; }
    }
    public static final EnumProperty<Direction> MIRA = BlockStateProperties.HORIZONTAL_FACING; public static final BooleanProperty ACTIVO = BlockStateProperties.LIT;
    public final Tipo tipo; private final VoxelShape[] formas = new VoxelShape[4];

    public Aparato(BlockBehaviour.Properties p, Tipo t) {
        super(p); tipo = t; double[] c = t.c; formas[Direction.NORTH.get2DDataValue()] = box(c[0], c[1], c[2], c[3], c[4], c[5]); formas[Direction.SOUTH.get2DDataValue()] = box(16 - c[3], c[1], 16 - c[5], 16 - c[0], c[4], 16 - c[2]); formas[Direction.EAST.get2DDataValue()] = box(16 - c[5], c[1], c[0], 16 - c[2], c[4], c[3]); formas[Direction.WEST.get2DDataValue()] = box(c[2], c[1], 16 - c[3], c[5], c[4], 16 - c[0]);
        registerDefaultState(defaultBlockState().setValue(MIRA, Direction.NORTH).setValue(ACTIVO, t == Tipo.TABLERO || t == Tipo.TRANSFORMADOR || t == Tipo.INTERRUPTOR));
    }
    static int luz(BlockState s) { return s.getBlock() instanceof Aparato a && a.tipo != null && s.getValue(ACTIVO) ? a.tipo.luz : 0; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(MIRA, ACTIVO); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return formas[s.getValue(MIRA).get2DDataValue()]; }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(MIRA, r.rotate(s.getValue(MIRA))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(MIRA))); }

    // ---- donde se pone
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction f = c.getHorizontalDirection().getOpposite(); if (tipo.lugar == Lugar.PARED) { if (c.getClickedFace().getAxis().isVertical()) return null; f = c.getClickedFace(); } BlockState s = defaultBlockState().setValue(MIRA, f); return canSurvive(s, c.getLevel(), c.getClickedPos()) ? s : null;
    }
    @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        if (tipo == Tipo.FUSIBLERA || tipo.lugar == Lugar.PISO) return true; Direction d = tipo.lugar == Lugar.TECHO ? Direction.UP : s.getValue(MIRA).getOpposite(); BlockPos q = p.relative(d); BlockState o = l.getBlockState(q); return o.isFaceSturdy(l, q, d.getOpposite(), net.minecraft.world.level.block.SupportType.CENTER);
    }
    @Override protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos q, BlockState o, RandomSource r) { return canSurvive(s, l, p) ? super.updateShape(s, l, t, p, d, q, o, r) : Blocks.AIR.defaultBlockState(); }

    // ---- la memoria
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new NodoBE(p, s); }
    @SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return t == Apagon.nodo.get() && tipo != Tipo.AISLADOR && tipo != Tipo.FUSIBLERA ? (BlockEntityTicker<T>) (BlockEntityTicker<NodoBE>) NodoBE::tick : null; }
    /** De donde sale el cable, dentro del bloque. */
    public static Vec3 enganche(BlockState s) {
        if (s.getBlock() instanceof HeladeraBlock) { Direction d = s.getValue(MIRA); return new Vec3(.5 - d.getStepX() * .42, .2, .5 - d.getStepZ() * .42); } if (!(s.getBlock() instanceof Aparato a)) return new Vec3(.5, .5, .5); Direction d = s.getValue(MIRA); double x = d.getStepX(), z = d.getStepZ();
        return switch (a.tipo) { case AISLADOR -> new Vec3(.5, .9, .5); case TRANSFORMADOR -> new Vec3(.5, .95, .5); case GENERADOR -> new Vec3(.5 + x * .42, .45, .5 + z * .42); case TABLERO -> new Vec3(.5 - x * .4, .92, .5 - z * .4); case INTERRUPTOR -> new Vec3(.5 - x * .44, .74, .5 - z * .44); case LAMPARA, TUBO -> new Vec3(.5, .97, .5); case TELE, MONITOR -> new Vec3(.5 - x * .3, .3, .5 - z * .3); case CAMARA -> new Vec3(.5 - x * .45, .78, .5 - z * .45); default -> new Vec3(.5 - x * .42, .72, .5 - z * .42); };
    }

    // ---- usarlo
    @Override protected InteractionResult useItemOn(ItemStack i, BlockState s, Level l, BlockPos p, Player j, InteractionHand h, BlockHitResult r) {
        if (i.getItem() instanceof CableItem) return InteractionResult.PASS; if (!(l.getBlockEntity(p) instanceof NodoBE n)) return InteractionResult.TRY_WITH_EMPTY_HAND; boolean cobre = i.is(Items.COPPER_INGOT);
        if (tipo == Tipo.GENERADOR) {
            int c = i.is(Items.COAL) || i.is(Items.CHARCOAL) ? NodoBE.CARBON : i.is(Items.COAL_BLOCK) ? NodoBE.CARBON * 9 : 0;
            if (c > 0) { if (l instanceof ServerLevel w) { if (n.combustible + c / 2 > NodoBE.TANQUE) { j.sendOverlayMessage(Component.translatable("apagon.generador.lleno")); return InteractionResult.SUCCESS; } n.combustible = Math.min(NodoBE.TANQUE, n.combustible + c); n.setChanged(); i.consume(1, j); Efectos.sonar(w, p, "fusible", .7F, .7F); medidor(n, j); } return InteractionResult.SUCCESS; }
            if (cobre && n.roto) { if (l instanceof ServerLevel w) { n.roto = false; n.setChanged(); i.consume(1, j); Efectos.chispas(w, p, 10); Efectos.sonar(w, p, "chispa", 1, 1); j.sendOverlayMessage(Component.translatable("apagon.generador.arreglado")); } return InteractionResult.SUCCESS; }
        }
        if (tipo == Tipo.TRANSFORMADOR && cobre && !s.getValue(ACTIVO)) { if (l instanceof ServerLevel w) { w.setBlock(p, s.setValue(ACTIVO, true), UPDATE_ALL); i.consume(1, j); Efectos.chispas(w, p, 16); Efectos.sonar(w, p, "chispa", 1, .8F); j.sendOverlayMessage(Component.translatable("apagon.transformador.arreglado")); } return InteractionResult.SUCCESS; }
        if (tipo == Tipo.FUSIBLERA && i.is(Apagon.item("fusible"))) { if (j instanceof ServerPlayer q) Cuarto.fusible(q, p, i); return InteractionResult.SUCCESS; }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    private static void medidor(NodoBE n, Player j) { int s = n.combustible / 20; j.sendOverlayMessage(Component.translatable("apagon.generador.tanque", n.combustible * 100 / NodoBE.TANQUE, String.format("%d:%02d", s / 60, s % 60), n.pide, Red.CAPACIDAD)); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player j, BlockHitResult r) {
        if (!(l.getBlockEntity(p) instanceof NodoBE n)) return InteractionResult.PASS; if (tipo != Tipo.GENERADOR && tipo != Tipo.TABLERO && tipo != Tipo.INTERRUPTOR && tipo != Tipo.MONITOR && tipo != Tipo.TRANSFORMADOR && tipo != Tipo.FUSIBLERA) return InteractionResult.PASS; if (!(l instanceof ServerLevel w)) return InteractionResult.SUCCESS;
        switch (tipo) {
            case GENERADOR -> tirar(w, p, s, n, j);
            case TABLERO, INTERRUPTOR -> { w.setBlock(p, s.cycle(ACTIVO), UPDATE_ALL); Efectos.sonar(w, p, tipo == Tipo.TABLERO ? "termica" : "interruptor", .8F, s.getValue(ACTIVO) ? .9F : 1.1F); }
            case TRANSFORMADOR -> j.sendOverlayMessage(Component.translatable(s.getValue(ACTIVO) ? "apagon.transformador.sano" : "apagon.transformador.quemado"));
            case FUSIBLERA -> j.sendOverlayMessage(Component.translatable("apagon.fusiblera"));
            default -> { if (!s.getValue(ACTIVO)) { j.sendOverlayMessage(Component.translatable("apagon.monitor.sin_luz")); break; } List<Long> f = new ArrayList<>(); f.add(p.asLong()); for (BlockPos q : Red.recorrer(l, p, true)) if (l.getBlockState(q).getBlock() instanceof Aparato a && a.tipo == Tipo.CAMARA && f.size() <= 12) f.add(q.asLong()); if (f.size() == 1) j.sendOverlayMessage(Component.translatable("apagon.monitor.sin_camaras")); else if (j instanceof ServerPlayer q) Apagon.alCliente.accept(q, new Aviso(Aviso.CAMARAS, 0, f.stream().mapToLong(Long::longValue).toArray())); }
        }
        return InteractionResult.SUCCESS;
    }
    /** La cuerda del arranque: a veces no prende de una. Agachado, lo apaga o mira el tanque. */
    private static void tirar(ServerLevel w, BlockPos p, BlockState s, NodoBE n, Player j) {
        if (s.getValue(ACTIVO)) { if (j.isShiftKeyDown()) n.apagar("ahogo"); else medidor(n, j); return; } if (j.isShiftKeyDown()) { medidor(n, j); return; }
        if (n.roto) { Efectos.sonar(w, p, "cuerda", .8F, .8F); Efectos.chispas(w, p, 6); j.sendOverlayMessage(Component.translatable("apagon.generador.roto")); return; } Efectos.sonar(w, p, "cuerda", 1, .95F + w.getRandom().nextFloat() * .1F); if (n.combustible <= 0) { j.sendOverlayMessage(Component.translatable("apagon.generador.vacio")); return; }
        Efectos.humo(w, p, 3); if (++n.tirones < 4 && w.getRandom().nextInt(3) != 0) { j.sendOverlayMessage(Component.translatable("apagon.generador.otra")); return; }
        n.tirones = 0; w.setBlock(p, s.setValue(ACTIVO, true), UPDATE_ALL); Efectos.sonar(w, p, "arranque", 1, 1); Red.anotar(n); Red.repartir(w, n);
    }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        boolean on = s.getValue(ACTIVO); Direction d = s.getValue(MIRA), c = d.getClockWise();
        if (tipo == Tipo.GENERADOR && on) for (int k = 0; k < 2; k++) l.addParticle(ParticleTypes.SMOKE, p.getX() + .5 + c.getStepX() * .4 - d.getStepX() * .25, p.getY() + .92, p.getZ() + .5 + c.getStepZ() * .4 - d.getStepZ() * .25, 0, .05 + r.nextDouble() * .03, 0);
        if (tipo == Tipo.TRANSFORMADOR && !on && r.nextInt(3) == 0) { l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + .3 + r.nextDouble() * .4, p.getY() + .9, p.getZ() + .3 + r.nextDouble() * .4, 0, .1, 0); l.addParticle(ParticleTypes.LARGE_SMOKE, p.getX() + .5, p.getY() + .9, p.getZ() + .5, 0, .03, 0); }
    }
}
