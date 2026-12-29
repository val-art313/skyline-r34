package apagon;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

/** Clic la prende y la apaga; agachado, le cambia la pila. La "vida" del item es la carga: un punto por segundo prendida. */
public class Linterna extends Ayuda {
    /** Segundos que dura una pila. */ public static final int DURA = 600; public static final double ALCANCE = 22; private static final double CERCA = 9;
    public Linterna(Item.Properties p) { super(p, "linterna", 3); }
    public static boolean encendida(ItemStack s) { CustomModelData d; return s.getItem() instanceof Linterna && (d = s.get(DataComponents.CUSTOM_MODEL_DATA)) != null && Boolean.TRUE.equals(d.getBoolean(0)); }
    static void prender(ItemStack s, boolean si) { if (si) s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(true), List.of(), List.of())); else s.remove(DataComponents.CUSTOM_MODEL_DATA); }
    /** La que tiene prendida en la mano, o null. */ public static ItemStack enMano(Player p) { return encendida(p.getMainHandItem()) ? p.getMainHandItem() : encendida(p.getOffhandItem()) ? p.getOffhandItem() : null; }
    /** Con El Inquilino cerca, la luz falla: servidor y jugador lo calculan igual. */
    public static boolean alumbra(Player p) { return enMano(p) != null && !falla(p); }
    private static boolean falla(Player p) {
        double d = CERCA; for (Inquilino i : p.level().getEntitiesOfClass(Inquilino.class, p.getBoundingBox().inflate(CERCA))) if (i.modo() != Inquilino.SENTADO) d = Math.min(d, i.distanceTo(p)); if (d >= CERCA) return false;
        long t = p.level().getGameTime() / 6; return Math.floorMod(t * 2654435761L >>> 7 ^ t * 31, 16) < (d < 4 ? 6 : 3);
    }
    @Override public InteractionResult use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (!(l instanceof ServerLevel)) return InteractionResult.SUCCESS;
        if (p.isShiftKeyDown()) {
            if (s.getDamageValue() < 20) { p.sendOverlayMessage(Component.translatable("apagon.linterna.llena")); return InteractionResult.SUCCESS; } Inventory v = p.getInventory();
            for (int i = 0; i < v.getContainerSize(); i++) if (p.isCreative() || v.getItem(i).is(Apagon.item("pila"))) { if (!p.isCreative()) v.getItem(i).shrink(1); s.setDamageValue(0); sonar(l, p, 1.3F); p.sendOverlayMessage(Component.translatable("apagon.linterna.cambiada")); return InteractionResult.SUCCESS; }
            p.sendOverlayMessage(Component.translatable("apagon.linterna.sin_pilas")); return InteractionResult.SUCCESS;
        }
        boolean si = !encendida(s); if (si && s.getDamageValue() >= DURA - 1) { sonar(l, p, .8F); p.sendOverlayMessage(Component.translatable("apagon.linterna.vacia")); return InteractionResult.SUCCESS; } prender(s, si); sonar(l, p, si ? 1.1F : .9F); return InteractionResult.SUCCESS;
    }
    private static void sonar(Level l, Player p, float t) { l.playSound(null, p.getX(), p.getY(), p.getZ(), Apagon.sonido("linterna"), SoundSource.PLAYERS, .6F, t); }
    @Override public void inventoryTick(ItemStack s, ServerLevel n, Entity e, EquipmentSlot z) {
        if (!encendida(s) || e.tickCount % 20 != 0 || !(e instanceof Player p)) return; if (z != EquipmentSlot.MAINHAND && z != EquipmentSlot.OFFHAND) return; if (p.isCreative()) return; s.setDamageValue(Math.min(DURA - 1, s.getDamageValue() + 1)); if (s.getDamageValue() >= DURA - 1) { prender(s, false); sonar(n, p, .7F); p.sendOverlayMessage(Component.translatable("apagon.linterna.vacia")); }
    }
}
