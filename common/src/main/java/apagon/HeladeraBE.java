package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class HeladeraBE extends RandomizableContainerBlockEntity implements Nodo {
    private NonNullList<ItemStack> cosas = NonNullList.withSize(27, ItemStack.EMPTY); private final Cables cables = new Cables(); private long hasta; private int edad;
    public HeladeraBE(BlockPos p, BlockState s) { super(Apagon.heladera.get(), p, s); }
    @Override public Cables cables() { return cables; } @Override public void energia(long h) { hasta = h; }
    static void tick(Level l, BlockPos p, BlockState s, HeladeraBE b) {
        if ((++b.edad & 3) != 0) return; boolean on = l.getGameTime() <= b.hasta; if (s.getValue(Aparato.ACTIVO) == on) return; l.setBlock(p, s.setValue(Aparato.ACTIVO, on), Block.UPDATE_CLIENTS); BlockState a = l.getBlockState(p.above()); if (a.is(s.getBlock())) l.setBlock(p.above(), a.setValue(Aparato.ACTIVO, on), Block.UPDATE_CLIENTS);
    }
    @Override public int getContainerSize() { return 27; } @Override protected NonNullList<ItemStack> getItems() { return cosas; } @Override protected void setItems(NonNullList<ItemStack> n) { cosas = n; }
    @Override protected Component getDefaultName() { return Component.translatable("block.apagon.heladera"); }
    @Override protected AbstractContainerMenu createMenu(int i, Inventory v) { return ChestMenu.threeRows(i, v, this); }
    @Override protected void loadAdditional(ValueInput e) { super.loadAdditional(e); cosas = NonNullList.withSize(27, ItemStack.EMPTY); if (!tryLoadLootTable(e)) ContainerHelper.loadAllItems(e, cosas); cables.leer(e); }
    @Override protected void saveAdditional(ValueOutput s) { super.saveAdditional(s); if (!trySaveLootTable(s)) ContainerHelper.saveAllItems(s, cosas); cables.guardar(s); }
    /** Al jugador solo le llegan los cables: lo de adentro se ve recien al abrirla. */
    @Override public CompoundTag getUpdateTag(HolderGetter.Provider r) { CompoundTag t = saveCustomOnly(r); t.remove("Items"); t.remove("LootTable"); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void preRemoveSideEffects(BlockPos p, BlockState s) { super.preRemoveSideEffects(p, s); Cables.soltar(this, p); }
    public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(Cables.LARGO); }
}
