package parlante;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Parlantes {
    public static final String ID = "parlante_portatil";
    /** Se escucha en un diametro de 100 bloques: 50 para cada lado. */ public static final double RADIO = 50;
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("parlante"));
    public static final ResourceKey<EntityType<?>> ENTIDAD_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("parlante"));

    public static Supplier<Item> item; public static Supplier<EntityType<ParlanteEntity>> entidad;
    public static BiConsumer<ServerPlayer, CustomPacketPayload> alCliente = (p, m) -> { };
    public static Consumer<CustomPacketPayload> alServidor = m -> { };
    /** Abre la interfaz: numero de entidad, o -1 - casilla del inventario. Lo completa el cliente. */ public static IntConsumer abrir = n -> { };

    private Parlantes() { }
    public static Identifier id(String ruta) { return Identifier.fromNamespaceAndPath(ID, ruta); }
    public static Item crearItem() { return new ParlanteItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1)); }
    public static EntityType<ParlanteEntity> crearEntidad() { return EntityType.Builder.<ParlanteEntity>of(ParlanteEntity::new, MobCategory.MISC).sized(.72F, .62F).eyeHeight(.4F).clientTrackingRange(10).updateInterval(2).fireImmune().noLootTable().build(ENTIDAD_KEY); }
}
