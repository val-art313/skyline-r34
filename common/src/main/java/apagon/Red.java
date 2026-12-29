package apagon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** La instalacion electrica: desde el generador, por los cables, hasta donde llegue. */
public final class Red {
    /** Lo que da un generador, y cuantos bloques puede alimentar. */ public static final int CAPACIDAD = 24, LIMITE = 256;
    private static final Set<NodoBE> GENERADORES = Collections.newSetFromMap(new WeakHashMap<>());
    private Red() { }
    static void anotar(NodoBE g) { GENERADORES.add(g); }
    public static void limpiar() { GENERADORES.clear(); }

    /** Lo que gasta cada cosa. */
    static int gasto(BlockState s) {
        if (s.getBlock() instanceof HeladeraBlock) return 3; if (!(s.getBlock() instanceof Aparato a)) return 0;
        return switch (a.tipo) { case LAMPARA, TUBO, CAMARA, ALARMA -> 1; case TELE, MONITOR -> 2; default -> 0; };
    }
    private static boolean pasa(BlockState s) { return !(s.getBlock() instanceof Aparato a) || switch (a.tipo) { case TABLERO, TRANSFORMADOR, INTERRUPTOR -> s.getValue(Aparato.ACTIVO); default -> true; }; }

    /** Todos los bloques a los que llega la corriente desde ahi, del mas cercano al mas lejano. */
    public static List<BlockPos> recorrer(Level l, BlockPos o, boolean todo) {
        List<BlockPos> f = new ArrayList<>(); Set<BlockPos> v = new HashSet<>(); f.add(o); v.add(o);
        for (int i = 0; i < f.size() && f.size() < LIMITE; i++) { BlockPos p = f.get(i); Nodo n = Nodo.en(l, p); if (n == null) continue; if (!todo && i > 0 && !pasa(n.be().getBlockState())) continue; for (BlockPos q : n.cables().otros()) if (v.add(q) && Nodo.en(l, q) != null) f.add(q); }
        return f;
    }
    /** Reparte la corriente. Si se pide de mas, salta la termica; sin tablero, se ahoga el motor. */
    static void repartir(ServerLevel l, NodoBE g) {
        List<BlockPos> f = recorrer(l, g.getBlockPos(), false); int pide = 0; for (BlockPos p : f) pide += gasto(l.getBlockState(p)); g.pide = pide;
        if (pide > CAPACIDAD) { if (!saltar(l, f)) g.apagar("ahogo"); return; } long t = l.getGameTime() + 12; for (BlockPos p : f) { Nodo n = Nodo.en(l, p); if (n != null) n.energia(t); }
    }
    /** Baja la primera termica que encuentre. */
    static boolean saltar(ServerLevel l, List<BlockPos> f) {
        for (BlockPos p : f) { BlockState s = l.getBlockState(p); if (s.getBlock() instanceof Aparato a && a.tipo == Aparato.Tipo.TABLERO && s.getValue(Aparato.ACTIVO)) { l.setBlock(p, s.setValue(Aparato.ACTIVO, false), Block.UPDATE_ALL); Efectos.sonar(l, p, "termica", 1.4F, 1); Efectos.chispas(l, p, 14); return true; } } return false;
    }
    /** El generador prendido mas cercano. */
    public static NodoBE cercano(ServerLevel l, BlockPos o, double lejos, boolean prendido) {
        NodoBE m = null; double d = lejos * lejos; for (NodoBE g : GENERADORES) { if (g.isRemoved() || g.getLevel() != l || prendido && !g.getBlockState().getValue(Aparato.ACTIVO)) continue; double k = g.getBlockPos().distSqr(o); if (k < d) { d = k; m = g; } } return m;
    }
    /** Hay luz de verdad: el generador anda y le llega a algo. */
    static boolean anda(ServerLevel l, BlockPos g) { if (g == null || !l.isLoaded(g) || !(l.getBlockEntity(g) instanceof NodoBE n) || !n.getBlockState().hasProperty(Aparato.ACTIVO) || !n.getBlockState().getValue(Aparato.ACTIVO)) return false; for (BlockPos p : recorrer(l, g, false)) if (gasto(l.getBlockState(p)) > 0) return true; return false; }
}
