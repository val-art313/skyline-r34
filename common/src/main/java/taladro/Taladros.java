package taladro;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Taladros {
    public static final String ID = "taladradora";
    public static final String[] SONIDOS = {"motor", "taladrar", "arranque", "apagado", "traba"};
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("taladradora"));
    public static final ResourceKey<EntityType<?>> ENTIDAD_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("taladradora"));
    /** El aviso de "se va a romper un bloque" de cada modloader: asi los mods de zonas protegidas pueden decir que no. */
    public interface Permiso { boolean puede(ServerLevel nivel, ServerPlayer jugador, BlockPos pos, BlockState estado); }

    public static Supplier<Item> item; public static Supplier<EntityType<Taladradora>> entidad; public static final Map<String, Supplier<SoundEvent>> sonidos = new HashMap<>();
    public static Permiso permiso = (n, j, p, e) -> true; public static Consumer<CustomPacketPayload> alServidor = m -> { };

    private Taladros() { }
    public static Identifier id(String ruta) { return Identifier.fromNamespaceAndPath(ID, ruta); }
    public static SoundEvent sonido(String n) { return sonidos.get(n).get(); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static Item crearItem() { return new TaladradoraItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1)); }
    public static EntityType<Taladradora> crearEntidad() { return EntityType.Builder.<Taladradora>of(Taladradora::new, MobCategory.MISC).sized(3.4F, 3.4F).eyeHeight(.5F).clientTrackingRange(10).updateInterval(1).fireImmune().noLootTable().build(ENTIDAD_KEY); }
    /** Llega de quien maneja. */
    public static void recibir(Boton b, ServerPlayer p) { if (p != null && p.getVehicle() instanceof Taladradora t && t.conductor() == p) { if (b.que() == Boton.BROCA) { if (t.es(Taladradora.PRENDIDA | Taladradora.PONE) != (b.valor() == 1)) t.alternar(p); } else if (b.que() == Boton.MODO) t.cambiarModo(b.valor(), p); } }
}
