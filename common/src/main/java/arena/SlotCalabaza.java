package arena;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotCalabaza extends Slot {
    private static final Identifier VACIO = Arena.id("slot_calabaza");
    public SlotCalabaza(Container c, int x, int y) { super(c, 0, x, y, Slot.Section.EQUIPMENT); }
    @Override public boolean mayPlace(ItemStack s) { return Arena.es(s); }
    @Override public int getMaxStackSize() { return 1; }
    @Override public Identifier getNoItemIcon() { return VACIO; }
    @Override public Component getNarrationName() { return Component.translatable("arenas_vivas.slot"); }
}
