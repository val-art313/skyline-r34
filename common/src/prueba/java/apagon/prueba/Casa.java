package apagon.prueba;

import apagon.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Arma una casa con toda la instalacion conectada. o: la esquina de abajo. */
public final class Casa {
    public final BlockPos o, generador, trafo, tablero, llave, monitor, camara1, camara2, tele, ropero, heladera, lampara; private final ServerLevel n;
    private void rell(int x0, int y0, int z0, int x1, int y1, int z1, Block b) { for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) n.setBlock(o.offset(x, y, z), b.defaultBlockState(), 3); }
    private BlockPos pon(String b, int x, int y, int z, Direction d) { BlockPos p = o.offset(x, y, z); n.setBlock(p, Apagon.bloque(b).defaultBlockState().setValue(Aparato.MIRA, d), 3); return p; }
    private void alto(String b, int x, int z, Direction d) { BlockPos p = o.offset(x, 1, z); BlockState s = Apagon.bloque(b).defaultBlockState().setValue(Aparato.MIRA, d); n.setBlock(p, s, 2); n.setBlock(p.above(), s.setValue(AltoBlock.MITAD, DoubleBlockHalf.UPPER), 3); }
    private void unir(BlockPos... p) { for (int i = 1; i < p.length; i++) Cables.unir(Nodo.en(n, p[i - 1]), Nodo.en(n, p[i])); }
    public Casa(ServerLevel n, BlockPos o) {
        this.n = n; this.o = o; rell(0, 0, 0, 14, 5, 10, Blocks.OAK_PLANKS); rell(1, 1, 1, 13, 4, 9, Blocks.AIR); rell(0, 0, 0, 14, 0, 10, Blocks.SPRUCE_PLANKS); rell(8, 1, 1, 8, 4, 9, Blocks.STRIPPED_SPRUCE_LOG); rell(8, 1, 5, 8, 3, 6, Blocks.AIR); rell(4, 2, 0, 6, 3, 0, Blocks.GLASS); rell(6, 1, 10, 6, 2, 10, Blocks.AIR);
        n.setBlock(o.offset(6, 1, 10), Blocks.OAK_DOOR.defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.NORTH), 2); n.setBlock(o.offset(6, 2, 10), Blocks.OAK_DOOR.defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.NORTH).setValue(net.minecraft.world.level.block.DoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
        generador = pon("generador", -5, 0, 3, Direction.NORTH); rell(-3, 0, 7, -3, 3, 7, Blocks.SPRUCE_FENCE); BlockPos poste = pon("aislador", -3, 4, 7, Direction.NORTH); trafo = pon("transformador", -5, 0, 7, Direction.WEST);
        tablero = pon("tablero", 1, 2, 7, Direction.EAST); llave = pon("interruptor", 5, 2, 9, Direction.NORTH); lampara = pon("lampara", 4, 4, 5, Direction.NORTH); BlockPos l2 = pon("lampara", 11, 4, 3, Direction.NORTH), tubo = pon("tubo", 11, 4, 7, Direction.NORTH); tele = pon("tele", 2, 1, 2, Direction.SOUTH); monitor = pon("monitor", 12, 1, 8, Direction.NORTH); camara1 = pon("camara", 1, 4, 4, Direction.EAST); camara2 = pon("camara", 13, 4, 5, Direction.WEST); BlockPos al = pon("alarma", 5, 4, 1, Direction.SOUTH);
        alto("heladera", 10, 1, Direction.SOUTH); heladera = o.offset(10, 1, 1); alto("ropero", 6, 1, Direction.SOUTH); ropero = o.offset(6, 1, 1);
        unir(generador, trafo, poste, tablero, llave, lampara, l2, tubo); unir(tablero, tele); unir(tubo, monitor); unir(tablero, camara1); unir(tubo, camara2); unir(camara1, al); unir(l2, heladera); NodoBE g = (NodoBE) n.getBlockEntity(generador); g.combustible = 12000;
    }
    public NodoBE motor() { return (NodoBE) n.getBlockEntity(generador); }
    public void prender(boolean si) { n.setBlock(generador, n.getBlockState(generador).setValue(Aparato.ACTIVO, si), 3); }
    public boolean on(BlockPos p) { BlockState s = n.getBlockState(p); return s.hasProperty(Aparato.ACTIVO) && s.getValue(Aparato.ACTIVO); }
}
