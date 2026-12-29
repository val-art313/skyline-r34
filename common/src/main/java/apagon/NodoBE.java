package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Lo que recuerda cada aparato: sus cables y, si es el generador, el combustible. */
public class NodoBE extends BlockEntity implements Nodo {
    public static final int TANQUE = 24000, CARBON = 2400;
    private final Cables cables = new Cables(); private long hasta, titila, negro, negroFin; public int combustible, pide; public boolean roto; int tirones;
    /** Del lado del jugador. */ public Object sonido; public int edad;
    public NodoBE(BlockPos p, BlockState s) { super(Apagon.nodo.get(), p, s); }
    @Override public Cables cables() { return cables; }
    @Override public void energia(long h) { hasta = h; }
    public Aparato.Tipo tipo() { return getBlockState().getBlock() instanceof Aparato a ? a.tipo : Aparato.Tipo.AISLADOR; }
    /** Durante ese rato la luz va y viene. */ void titilar(long fin) { titila = fin; }
    /** Queda sin imagen entre esos dos momentos, aunque haya corriente. */ void negro(long desde, long fin) { negro = desde; negroFin = fin; }

    static void tick(Level l, BlockPos p, BlockState s, NodoBE n) {
        n.edad++; if (l.isClientSide()) { Apagon.enCliente.accept(n); return; } ServerLevel w = (ServerLevel) l; Aparato.Tipo t = n.tipo(); long h = l.getGameTime();
        if (t == Aparato.Tipo.GENERADOR) {
            if (n.edad % 20 == 1) Red.anotar(n); if (!s.getValue(Aparato.ACTIVO)) return; if (n.edad % 200 == 0) n.setChanged();
            if (--n.combustible <= 0) { n.combustible = 0; n.apagar("ahogo"); return; } if (n.edad % 5 == 0) Red.repartir(w, n); return;
        }
        if (!t.consume || (n.edad & 1) != 0) return; boolean on = h <= n.hasta; if (on && h < n.titila && Math.floorMod((h / 3) * 31 + p.hashCode() * 7L, 5) < 2) on = false; if (on && h >= n.negro && h < n.negroFin) on = false;
        if (s.getValue(Aparato.ACTIVO) != on) { l.setBlock(p, s.setValue(Aparato.ACTIVO, on), Block.UPDATE_CLIENTS); if (on && t == Aparato.Tipo.TUBO) Efectos.sonar(w, p, "zumbido", .25F, 1.3F); }
        if (on && t == Aparato.Tipo.ALARMA && n.edad % 24 == 0 && !l.getEntitiesOfClass(Inquilino.class, new net.minecraft.world.phys.AABB(p).inflate(18)).isEmpty()) Efectos.sonar(w, p, "alarma", 1.6F, 1);
    }
    void apagar(String sonido) { if (level instanceof ServerLevel w && getBlockState().getValue(Aparato.ACTIVO)) { w.setBlock(worldPosition, getBlockState().setValue(Aparato.ACTIVO, false), Block.UPDATE_ALL); Efectos.sonar(w, worldPosition, sonido, 1, 1); Efectos.humo(w, worldPosition, 6); tirones = 0; setChanged(); } }

    @Override protected void loadAdditional(ValueInput e) { super.loadAdditional(e); cables.leer(e); combustible = e.getIntOr("combustible", 0); roto = e.getBooleanOr("roto", false); }
    @Override protected void saveAdditional(ValueOutput s) { super.saveAdditional(s); cables.guardar(s); if (combustible > 0) s.putInt("combustible", combustible); if (roto) s.putBoolean("roto", true); }
    @Override public CompoundTag getUpdateTag(HolderGetter.Provider r) { return saveCustomOnly(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void preRemoveSideEffects(BlockPos p, BlockState s) { super.preRemoveSideEffects(p, s); Cables.soltar(this, p); }
    /** Forge pregunta cuanto lugar ocupa lo que se dibuja: los cables son largos. */ public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(Cables.LARGO); }
}
