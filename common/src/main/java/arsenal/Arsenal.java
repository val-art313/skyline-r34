package arsenal;

import arsenal.nucleo.Arma;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Arsenal {
    public static final String ID = "arsenal_vivo";
    public static final String[] SONIDOS = {"ak12_tiro", "escopeta_tiro", "ak12_sacar", "escopeta_sacar", "cargador_sale", "cargador_entra", "cerrojo", "bomba_atras", "bomba_adelante", "cartucho", "mover", "impacto"};
    public static final ResourceKey<DamageType> BALA = ResourceKey.create(Registries.DAMAGE_TYPE, id("bala"));
    public static final Map<Arma, Supplier<? extends Item>> items = new EnumMap<>(Arma.class); public static final Map<String, Supplier<SoundEvent>> sonidos = new HashMap<>();
    /** Lo completa cada cargador: como mandar mensajes. */
    public static Consumer<Pide> alServidor = m -> { }; public static BiConsumer<ServerPlayer, Eco> alJugador = (p, m) -> { };

    private Arsenal() { }
    public static Identifier id(String n) { return Identifier.fromNamespaceAndPath(ID, n); }
    public static ResourceKey<Item> clave(Arma a) { return ResourceKey.create(Registries.ITEM, id(a.id)); }
    public static Item crear(Arma a) { return new ArmaItem(a, new Item.Properties().setId(clave(a)).stacksTo(1).rarity(Rarity.RARE)); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static SoundEvent sonido(String n) { return sonidos.get(n).get(); }
    /** El arma que es, o null. */
    public static Arma de(ItemStack s) { return s.getItem() instanceof ArmaItem i ? i.arma : null; }
}
