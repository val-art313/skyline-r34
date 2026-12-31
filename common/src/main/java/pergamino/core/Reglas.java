package pergamino.core;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Que cuesta cada bloque, cuando esta bien puesto y cual es su otra mitad. Lo usan igual el juego y el servidor. */
public final class Reglas {
    /** Lo que hay que tener en el inventario para poner un bloque. */
    public record Costo(Item item, int n, Item extra) { }
    /** Cosas que cambian solas o con el uso: no cuentan como mal puesto, y no se regalan al construir. */
    private static final Set<String> SOLAS = Set.of("age", "stage", "moisture", "distance", "powered", "power", "lit", "occupied", "triggered", "enabled", "snowy", "attached", "disarmed", "extended", "locked", "signal_fire", "charges", "honey_level", "bites", "hatch", "dusted", "has_book", "has_record", "has_bottle_0", "has_bottle_1", "has_bottle_2", "eye", "short", "instrument", "unstable", "bottom", "ominous", "trial_spawner_state", "vault_state", "creaking_heart_state", "natural", "can_summon", "shrieking", "sculk_sensor_phase", "bloom", "crafting", "cracked", "tilt", "berries", "drag", "level", "hydration");
    /** Estas tampoco cuentan, pero al construir se ponen como dice el plano. */
    private static final Set<String> LIBRES = Set.of("open", "persistent", "in_wall", "waterlogged"), LADOS = Set.of("north", "south", "east", "west", "up");
    private static final String[] CUENTAN = {"candles", "pickles", "eggs", "layers", "flower_amount", "segment_amount"};
    private Reglas() { }

    /** Cambia los bloques que en el juego no se ponen a mano por el que si se pone. */
    public static BlockState normal(BlockState s) {
        Block b = s.getBlock();
        if (b == Blocks.STRUCTURE_VOID || b == Blocks.MOVING_PISTON || b == Blocks.CAVE_AIR || b == Blocks.VOID_AIR) return Blocks.AIR.defaultBlockState();
        if (b == Blocks.WATER_CAULDRON || b == Blocks.LAVA_CAULDRON || b == Blocks.POWDER_SNOW_CAULDRON) return Blocks.CAULDRON.defaultBlockState();
        if (b == Blocks.BUBBLE_COLUMN) return Blocks.WATER.defaultBlockState();
        if (b instanceof LiquidBlock && s.getValue(LiquidBlock.LEVEL) != 0) return Blocks.AIR.defaultBlockState();
        return s;
    }
    /** La mitad que aparece sola: arriba de las puertas, la cabecera de la cama. */
    public static boolean secundaria(BlockState s) {
        if (s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) == BedPart.HEAD) return true;
        return s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) == DoubleBlockHalf.UPPER;
    }
    /** Hacia donde esta la otra mitad, o nulo. */
    public static Direction pareja(BlockState s) {
        BedPart c = s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null);
        if (c != null) { Direction d = s.getValue(BlockStateProperties.HORIZONTAL_FACING); return c == BedPart.FOOT ? d : d.getOpposite(); }
        DoubleBlockHalf h = s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null);
        return h == null ? null : h == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
    }
    public static BlockState otraMitad(BlockState s) {
        BedPart c = s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null);
        if (c != null) return s.setValue(BlockStateProperties.BED_PART, c == BedPart.FOOT ? BedPart.HEAD : BedPart.FOOT);
        return s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
    }
    /** Nulo si no hace falta poner nada: aire, segundas mitades y cosas que aparecen solas. */
    public static Costo costo(BlockState s) {
        if (s.isAir() || secundaria(s)) return null;
        Block b = s.getBlock();
        if (b instanceof LiquidBlock) return b == Blocks.WATER ? new Costo(Items.WATER_BUCKET, 1, null) : b == Blocks.LAVA ? new Costo(Items.LAVA_BUCKET, 1, null) : null;
        if (b == Blocks.FARMLAND || b == Blocks.DIRT_PATH) return new Costo(Items.DIRT, 1, null);
        if (b instanceof FlowerPotBlock m && m.getPotted() != Blocks.AIR) { Item i = m.getPotted().asItem(); return new Costo(Items.FLOWER_POT, 1, i == Items.AIR ? null : i); }
        Item i = b.asItem();
        if (i == Items.AIR) return null;
        return new Costo(i, cantidad(s), null);
    }
    private static int cantidad(BlockState s) {
        if (s.getOptionalValue(BlockStateProperties.SLAB_TYPE).orElse(null) == SlabType.DOUBLE) return 2;
        for (Property<?> p : s.getProperties()) for (String c : CUENTAN) if (p.getName().equals(c) && s.getValue(p) instanceof Integer n) return Math.max(1, n);
        return 1;
    }
    /** El agua es infinita con dos baldes: con llevar uno alcanza y no se gasta. */
    public static boolean noSeGasta(Item i) { return i == Items.WATER_BUCKET; }

    private static boolean tierra(BlockState s) { return s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.FARMLAND) || s.is(Blocks.DIRT_PATH); }
    private static boolean lado(Block b, String n) {
        if (b instanceof StairBlock) return n.equals("shape");
        if (b instanceof ChestBlock) return n.equals("type");
        return LADOS.contains(n) && (b instanceof CrossCollisionBlock || b instanceof WallBlock || b instanceof RedstoneWireBlock || b instanceof TripWireBlock);
    }
    private static boolean sola(Block b, String n) { return SOLAS.contains(n) && !(n.equals("level") && b instanceof LightBlock); }

    /** Si lo que hay en el mundo ya es lo que pide el plano. */
    public static boolean iguales(BlockState plano, BlockState mundo) {
        if (plano == mundo) return true;
        if (plano.getBlock() != mundo.getBlock()) return tierra(plano) && tierra(mundo);
        if (plano.getBlock() instanceof LiquidBlock) return false;
        for (Property<?> p : plano.getProperties()) {
            String n = p.getName();
            if (sola(plano.getBlock(), n) || LIBRES.contains(n) || lado(plano.getBlock(), n)) continue;
            if (!plano.getValue(p).equals(mundo.getValue(p))) return false;
        }
        return true;
    }
    /** El plano no regala: los cultivos arrancan de semilla, las colmenas sin miel, los hornos apagados. */
    public static BlockState sano(BlockState s) {
        BlockState d = s.getBlock().defaultBlockState();
        if (s.getBlock() instanceof LiquidBlock) return d;
        for (Property<?> p : s.getProperties()) if (sola(s.getBlock(), p.getName())) s = copiar(d, s, p);
        if (s.hasProperty(BlockStateProperties.PERSISTENT)) s = s.setValue(BlockStateProperties.PERSISTENT, true);
        return s;
    }
    private static <T extends Comparable<T>> BlockState copiar(BlockState de, BlockState a, Property<T> p) { return a.setValue(p, de.getValue(p)); }
    public static BlockPos donde(BlockPos p, BlockState s) { Direction d = pareja(s); return d == null ? p : p.relative(d); }
}
