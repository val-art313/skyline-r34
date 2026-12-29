package ajedrez;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Ajedrez {
    public static final String ID = "ajedrez_pelusa"; public static final float ANCHO = 3, ALTO = .3715F;
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("tablero"));
    public static final Map<String, SoundEvent> SONIDOS = new LinkedHashMap<>();
    static { for (String s : new String[]{"mover", "comer", "jaque", "final", "maullido", "ronroneo", "triste"}) SONIDOS.put(s, SoundEvent.createVariableRangeEvent(id(s))); }
    public static Supplier<Item> item; public static Supplier<EntityType<TableroEntity>> tablero;
    /** Manda un mensaje al servidor. Lo completa el cliente. */ public static Consumer<CustomPacketPayload> alServidor = m -> { };
    private Ajedrez() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static Item crearItem() { return new TableroItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.UNCOMMON)); }
    public static EntityType<TableroEntity> crearTablero() { return EntityType.Builder.<TableroEntity>of(TableroEntity::new, MobCategory.MISC).sized(ANCHO, ALTO).eyeHeight(.6F).clientTrackingRange(8).updateInterval(20).fireImmune().noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE, id("tablero"))); }
}
