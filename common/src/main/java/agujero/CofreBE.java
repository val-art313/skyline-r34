package agujero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CofreBE extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> cosas = NonNullList.withSize(27, ItemStack.EMPTY);
    public CofreBE(BlockPos p, BlockState s) { super(Agujero.cofre.get(), p, s); }
    @Override public int getContainerSize() { return 27; }
    @Override protected NonNullList<ItemStack> getItems() { return cosas; }
    @Override protected void setItems(NonNullList<ItemStack> n) { cosas = n; }
    @Override protected Component getDefaultName() { return Component.translatable("block.agujero_negro.cofre_estelar"); }
    @Override protected AbstractContainerMenu createMenu(int i, Inventory v) { return ChestMenu.threeRows(i, v, this); }
    @Override protected void loadAdditional(ValueInput e) { super.loadAdditional(e); cosas = NonNullList.withSize(27, ItemStack.EMPTY); if (!tryLoadLootTable(e)) ContainerHelper.loadAllItems(e, cosas); }
    @Override protected void saveAdditional(ValueOutput s) { super.saveAdditional(s); if (!trySaveLootTable(s)) ContainerHelper.saveAllItems(s, cosas); }
}
