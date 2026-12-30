package bufona;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Clic derecho la llama; agachado, la despide; agachado sobre una cama, la manda a esa cama. Mientras brilla, ella esta con vos. */
public class CascabelItem extends Item {
    public CascabelItem(Item.Properties p) { super(p); }

    public static boolean activo(ItemStack s) { return s.is(Bufona.item.get()) && Boolean.TRUE.equals(s.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)); }
    /** Si lleva un cascabel prendido, aunque lo tenga agarrado con el mouse. */
    public static boolean lleva(Player p) {
        Inventory v = p.getInventory();
        for (int i = 0; i < v.getContainerSize(); i++) if (activo(v.getItem(i))) return true;
        return activo(p.containerMenu.getCarried());
    }
    /** Prende o apaga todos los que lleva: son de la misma amiga. */
    private static void prender(Player p, boolean si) {
        Inventory v = p.getInventory();
        for (int i = 0; i < v.getContainerSize(); i++) { ItemStack s = v.getItem(i); if (s.is(Bufona.item.get())) { if (si) s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); else s.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE); } }
    }

    /** Que personaje es y si anda en cuatro patas: queda guardado en el cascabel. */
    public static int dato(Player p, String que) { Inventory v = p.getInventory(); ItemStack s = p.containerMenu.getCarried(); for (int i = 0; i < v.getContainerSize() && !activo(s); i++) s = v.getItem(i); return activo(s) ? s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(que, 0) : 0; }
    public static void guardar(Player p, int modelo, boolean gata) {
        Inventory v = p.getInventory(); for (int i = -1; i < v.getContainerSize(); i++) { ItemStack s = i < 0 ? p.containerMenu.getCarried() : v.getItem(i); if (activo(s)) CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putInt("modelo", modelo); t.putInt("gata", gata ? 1 : 0); }); }
    }

    @Override public InteractionResult use(Level l, Player p, InteractionHand h) {
        if (!(p instanceof ServerPlayer j)) return InteractionResult.SUCCESS;
        l.playSound(null, p.getX(), p.getY(), p.getZ(), Bufona.CASCABEL, SoundSource.PLAYERS, .8F, p.isShiftKeyDown() ? .8F : 1);
        if (p.isShiftKeyDown()) { if (lleva(p)) { prender(p, false); Companera c = Companera.de(j); if (c != null) c.despedir(); j.sendOverlayMessage(Component.translatable("amiga_bufona.chau")); } return InteractionResult.SUCCESS; }
        prender(p, true); Companera c = Companera.de(j); if (c != null) c.llamar(); else if (Companera.asegurar(j) == null) j.sendOverlayMessage(Component.translatable("amiga_bufona.sin_lugar"));
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult useOn(UseOnContext x) {
        if (!x.getClickedBlockState().is(BlockTags.BEDS) || x.getPlayer() == null) return InteractionResult.PASS;
        if (x.getPlayer() instanceof ServerPlayer j) {
            j.level().playSound(null, j.getX(), j.getY(), j.getZ(), Bufona.CASCABEL, SoundSource.PLAYERS, .8F, 1.15F); prender(j, true); Companera c = Companera.asegurar(j);
            if (c == null) j.sendOverlayMessage(Component.translatable("amiga_bufona.sin_lugar")); else if (!c.aLaCama(x.getClickedPos(), true)) j.sendOverlayMessage(Component.translatable("amiga_bufona.cama_ocupada"));
        }
        return InteractionResult.SUCCESS;
    }
    @Override public void inventoryTick(ItemStack s, ServerLevel n, Entity e, EquipmentSlot z) { if (e instanceof ServerPlayer j && j.tickCount % 10 == 0 && activo(s)) Companera.asegurar(j); }

    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
        for (int k = 1; k <= 5; k++) out.accept(Component.translatable("amiga_bufona.ayuda" + k).withStyle(k == 1 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }
}
