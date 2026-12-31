package pergamino;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Pergamino {
    public static final String ID = "pergamino_constructor";
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("pergamino"));
    public static Supplier<Item> item;
    /** Manda un mensaje al servidor. Lo completa el cliente. */
    public static Consumer<CustomPacketPayload> alServidor = m -> { };
    private Pergamino() { }

    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static Item crearItem() { return new PergaminoItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.EPIC)); }
    public static boolean es(ItemStack s) { return !s.isEmpty() && s.getItem() == item.get(); }
    public static boolean enMano(Player p) { return es(p.getMainHandItem()) || es(p.getOffhandItem()); }
    /** Para construir alcanza con llevarlo encima. */
    public static boolean lleva(Player p) {
        if (enMano(p)) return true;
        for (ItemStack s : p.getInventory().getNonEquipmentItems()) if (es(s)) return true;
        return false;
    }
}
