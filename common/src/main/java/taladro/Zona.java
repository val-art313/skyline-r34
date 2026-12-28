package taladro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * El corte alineado a los bloques. La usan igual el servidor (para romper) y el cliente (para mostrar): lo que se ve marcado es lo que se rompe.
 * Las capas se cuentan hacia adelante: la capa n ocupa de n a n+1 medido en el sentido en que avanza la broca.
 */
public final class Zona {
    public static final int LIBRE = 0, ROMPE = 1, DURO = 2, LIQUIDO = 3;
    public final Direction dir, frente; public final Modo modo; /** El eje de la broca, ya acomodado a los bloques. */ public final Vec3 centro;
    /** Lugar del eje a lo largo del tunel. */ public final double t; /** Primera y ultima capa que ocupa la maquina. */ public final int desde, hasta;
    private final Direction.Axis largo, lado, arriba; private final int signo, lado0, arriba0;

    public Zona(Vec3 o, Direction dir, Direction frente, Modo modo) {
        this.dir = dir; this.frente = frente; this.modo = modo; largo = dir.getAxis(); lado = frente.getClockWise().getAxis(); arriba = dir.getAxis() == Direction.Axis.Y ? frente.getAxis() : Direction.Axis.Y; signo = dir.getAxisDirection().getStep();
        lado0 = (int) Math.floor(o.get(lado) - modo.ancho() / 2.0 + .5 + 1e-6); arriba0 = (int) Math.floor(o.get(arriba) - modo.alto() / 2.0 + .5 + 1e-6); double[] c = {o.x, o.y, o.z}; c[lado.ordinal()] = lado0 + modo.ancho() / 2.0; c[arriba.ordinal()] = arriba0 + modo.alto() / 2.0; centro = new Vec3(c[0], c[1], c[2]);
        t = o.get(largo) * signo; double s = modo.escala(); desde = (int) Math.floor(t - 2.5 * s + .05); hasta = (int) Math.ceil(t + 4.3 * s - .05) - 1;
    }
    /** Hasta donde puede llegar el eje si la capa n todavia esta entera: la punta entra casi un bloque. */ public double tope(int n) { return n - 4.5 * modo.escala(); }
    public Vec3 en(double t) { double[] c = {centro.x, centro.y, centro.z}; c[largo.ordinal()] = t * signo; return new Vec3(c[0], c[1], c[2]); }
    /** Bloque de la capa n; i a lo ancho, j a lo alto (se puede pasar de los bordes para mirar las paredes). */
    public BlockPos bloque(int n, int i, int j) { int[] c = new int[3]; c[largo.ordinal()] = signo > 0 ? n : -n - 1; c[lado.ordinal()] = lado0 + i; c[arriba.ordinal()] = arriba0 + j; return new BlockPos(c[0], c[1], c[2]); }
    public Vec3 centroDe(int n) { return en(n + .5); }
    public boolean horizontal() { return largo != Direction.Axis.Y; }

    public static int tipo(Level l, BlockPos p, BlockState s) {
        if (s.isAir() || s.is(Blocks.LIGHT) || s.is(Blocks.MOVING_PISTON)) return LIBRE; if (s.getBlock() instanceof LiquidBlock) return LIQUIDO;
        if (s.getDestroySpeed(l, p) < 0) return s.getCollisionShape(l, p).isEmpty() ? LIBRE : DURO; return ROMPE;
    }
    /** Los bloques del piso del tunel, entre dos capas (solo cuando va derecho). */
    public java.util.List<BlockPos> suelo(int a, int b) { java.util.List<BlockPos> l = new java.util.ArrayList<>(); if (horizontal()) for (int n = a; n <= b; n++) for (int i = 0; i < modo.ancho(); i++) l.add(bloque(n, i, -1)); return l; }
    public boolean libre(Level l, int n) { for (int i = 0; i < modo.ancho(); i++) for (int j = 0; j < modo.alto(); j++) { BlockPos p = bloque(n, i, j); if (tipo(l, p, l.getBlockState(p)) != LIBRE) return false; } return true; }
    /** Hay algo irrompible en esa capa. */ public boolean dura(Level l, int n) { for (int i = 0; i < modo.ancho(); i++) for (int j = 0; j < modo.alto(); j++) { BlockPos p = bloque(n, i, j); if (tipo(l, p, l.getBlockState(p)) == DURO) return true; } return false; }
    /** Se puede pasar por esa capa sin chocar. */ public boolean pasa(Level l, int n) { for (int i = 0; i < modo.ancho(); i++) for (int j = 0; j < modo.alto(); j++) { BlockPos p = bloque(n, i, j); if (!l.getBlockState(p).getCollisionShape(l, p).isEmpty()) return false; } return true; }
    public boolean cargada(Level l, int n) { return l.isLoaded(bloque(n, 0, 0)) && l.isLoaded(bloque(n, modo.ancho() - 1, modo.alto() - 1)); }
    /** La proxima capa con algo para romper: la que toca la punta o la siguiente. */ public int proxima(Level l) { for (int n = hasta + 1; n <= hasta + (modo.gigante() ? 3 : 2); n++) if (!libre(l, n)) return n; return hasta + 1; }
}
