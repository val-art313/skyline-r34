package clown;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotStand extends Slot {
    private static final Identifier VACIO = Stand.id("slot_stand");
    public SlotStand(Container c, int x, int y) { super(c, 0, x, y, Slot.Section.EQUIPMENT); }
    @Override public boolean mayPlace(ItemStack s) { return Stand.es(s); }
    @Override public int getMaxStackSize() { return 1; }
    @Override public Identifier getNoItemIcon() { return VACIO; }
    @Override public Component getNarrationName() { return Component.translatable("clown_stand.slot"); }
}
