package apagon;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A que otros bloques esta conectado este. Los dos extremos lo anotan. */
public final class Cables {
    public static final int LARGO = 24, MAXIMO = 8;
    private final Set<BlockPos> otros = new LinkedHashSet<>();
    public Set<BlockPos> otros() { return otros; }
    void leer(ValueInput e) { otros.clear(); for (BlockPos p : e.listOrEmpty("cables", BlockPos.CODEC)) otros.add(p.immutable()); }
    void guardar(ValueOutput s) { var l = s.list("cables", BlockPos.CODEC); for (BlockPos p : otros) l.add(p); }
    /** Un cable cada 6 bloques, para que no salga carisimo. */ public static int cuesta(BlockPos a, BlockPos b) { return Math.max(1, (int) Math.ceil(Math.sqrt(a.distSqr(b)) / 6)); }
    public static void unir(Nodo a, Nodo b) { a.cables().otros.add(b.be().getBlockPos().immutable()); b.cables().otros.add(a.be().getBlockPos().immutable()); a.cambio(); b.cambio(); }
    static void cortar(Nodo a, Nodo b) { a.cables().otros.remove(b.be().getBlockPos()); b.cables().otros.remove(a.be().getBlockPos()); a.cambio(); b.cambio(); }
    /** Al romper el bloque se sueltan sus cables y se caen al piso. */
    static void soltar(Nodo a, BlockPos p) {
        Level l = a.be().getLevel(); if (l == null || l.isClientSide()) return; int n = 0;
        for (BlockPos o : a.cables().otros) { n += cuesta(p, o); if (l.isLoaded(o) && l.getBlockEntity(o) instanceof Nodo b) { b.cables().otros.remove(p); b.cambio(); } }
        a.cables().otros.clear(); if (n > 0) Block.popResource(l, p, new ItemStack(Apagon.item("cable"), Math.min(64, n)));
    }
}
