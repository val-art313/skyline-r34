package cometa;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Cometa {
    public static final String ID = "tabla_cometa";
    public static final String[] SONIDOS = {"zumbido", "viento", "turbo", "truco", "subir", "guardar"};
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("tabla"));
    public static final ResourceKey<EntityType<?>> ENTIDAD_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("tabla"));
    public static Supplier<Item> item; public static Supplier<EntityType<Tabla>> entidad; public static final Map<String, Supplier<SoundEvent>> sonidos = new HashMap<>();
    public static Consumer<CustomPacketPayload> alServidor = m -> { };

    private Cometa() { }
    public static Identifier id(String ruta) { return Identifier.fromNamespaceAndPath(ID, ruta); }
    public static SoundEvent sonido(String n) { return sonidos.get(n).get(); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static Item crearItem() { return new TablaItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }
    public static EntityType<Tabla> crearEntidad() { return EntityType.Builder.<Tabla>of(Tabla::new, MobCategory.MISC).sized(1.3F, .45F).eyeHeight(.3F).clientTrackingRange(12).updateInterval(1).fireImmune().noLootTable().build(ENTIDAD_KEY); }
    /** Llega de los jugadores. */
    public static void recibir(Orden o, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator()) return; if (o.que() == Orden.LLAMAR) { Tabla.llamar(p); return; }
        if (p.getVehicle() instanceof Tabla t && t.getFirstPassenger() == p) t.orden(o, p);
    }
}
