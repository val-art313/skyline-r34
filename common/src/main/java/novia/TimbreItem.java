package novia;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** El timbre de la recepcion. Clic derecho la llama; agachado, se despide. Mientras brilla, ella esta con vos. */
public class TimbreItem extends Item {
    public TimbreItem(Item.Properties p) { super(p); }
    public static boolean activo(ItemStack s) { return s.is(Amor.item.get()) && Boolean.TRUE.equals(s.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)); }
    private static ItemStack elActivo(Player p) { Inventory v = p.getInventory(); ItemStack s = p.containerMenu.getCarried(); for (int i = 0; i < v.getContainerSize() && !activo(s); i++) s = v.getItem(i); return activo(s) ? s : ItemStack.EMPTY; }
    /** Si lleva un timbre prendido, aunque lo tenga agarrado con el mouse. */
    public static boolean lleva(Player p) { return !elActivo(p).isEmpty(); }
    public static void prender(ItemStack s, boolean si) { if (si) s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); else s.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE); }
    private static void prenderTodos(Player p, boolean si) { Inventory v = p.getInventory(); for (int i = 0; i < v.getContainerSize(); i++) if (v.getItem(i).is(Amor.item.get())) prender(v.getItem(i), si); }
    /** La ropa y el amor que juntaron quedan guardados en el timbre. */
    public static int dato(Player p, String que) { return elActivo(p).getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(que, 0); }
    public static void guardar(Player p, String que, int n) { ItemStack s = elActivo(p); if (!s.isEmpty() && dato(p, que) != n) CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt(que, n)); }

    @Override public InteractionResult use(Level l, Player p, InteractionHand h) {
        if (!(p instanceof ServerPlayer j)) return InteractionResult.SUCCESS; l.playSound(null, p.getX(), p.getY(), p.getZ(), Amor.TIMBRE, SoundSource.PLAYERS, .8F, p.isShiftKeyDown() ? .84F : 1);
        if (p.isShiftKeyDown()) { if (lleva(p)) { prenderTodos(p, false); Novia n = Novia.de(j); if (n != null) n.despedir(); j.sendOverlayMessage(Component.translatable("agostina.chau")); } return InteractionResult.SUCCESS; }
        if (!lleva(p)) prender(p.getItemInHand(h), true); Novia n = Novia.de(j); if (n != null) n.llamar(); else if (Novia.asegurar(j) == null) j.sendOverlayMessage(Component.translatable("agostina.sin_lugar")); return InteractionResult.SUCCESS;
    }
    @Override public void inventoryTick(ItemStack s, ServerLevel n, Entity e, EquipmentSlot z) { if (e instanceof ServerPlayer j && j.tickCount % 10 == 0 && activo(s)) Novia.asegurar(j); }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { for (int k = 1; k <= 5; k++) out.accept(Component.translatable("agostina.ayuda" + k).withStyle(k == 1 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY)); }
}
