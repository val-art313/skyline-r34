package apagon;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Un clic en cada extremo. Repetir los mismos dos lo saca. */
public class CableItem extends Ayuda {
    private record Punta(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> mundo, BlockPos lugar) { }
    private static final Map<UUID, Punta> PUNTAS = new HashMap<>();
    public CableItem(Item.Properties p) { super(p, "cable", 2); }
    static void limpiar() { PUNTAS.clear(); }
    private static InteractionResult avisar(ServerPlayer j, String k, Object... a) { j.sendOverlayMessage(Component.translatable("apagon.cable." + k, a)); return InteractionResult.SUCCESS; }
    @Override public InteractionResult useOn(UseOnContext c) {
        var l = c.getLevel(); BlockPos p = HeladeraBlock.base(l, c.getClickedPos()); if (!(l.getBlockEntity(p) instanceof Nodo b) || l.getBlockState(p).getBlock() instanceof Aparato x && x.tipo == Aparato.Tipo.FUSIBLERA) return InteractionResult.PASS; if (!(c.getPlayer() instanceof ServerPlayer j)) return InteractionResult.SUCCESS;
        Punta a = PUNTAS.remove(j.getUUID()); if (a == null || !a.mundo.equals(l.dimension()) || !l.isLoaded(a.lugar) || !(l.getBlockEntity(a.lugar) instanceof Nodo o)) { PUNTAS.put(j.getUUID(), new Punta(l.dimension(), p.immutable())); Efectos.sonar(j.level(), p, "interruptor", .4F, 1.6F); return avisar(j, "primero"); }
        if (a.lugar.equals(p)) return avisar(j, "suelto"); int n = Cables.cuesta(a.lugar, p);
        if (o.cables().otros().contains(p)) { Cables.cortar(o, b); if (!j.isCreative()) j.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(this, n)); return avisar(j, "sacado"); }
        if (a.lugar.distSqr(p) > Cables.LARGO * Cables.LARGO) return avisar(j, "lejos", Cables.LARGO); if (o.cables().otros().size() >= Cables.MAXIMO || b.cables().otros().size() >= Cables.MAXIMO) return avisar(j, "lleno", Cables.MAXIMO);
        if (!j.isCreative()) { if (c.getItemInHand().getCount() < n) return avisar(j, "falta", n); c.getItemInHand().shrink(n); }
        Cables.unir(o, b); Efectos.sonar(j.level(), p, "chispa", .5F, 1.4F); Efectos.chispas(j.level(), p, 5); return avisar(j, "listo");
    }
}
