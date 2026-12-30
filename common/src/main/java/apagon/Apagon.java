package apagon;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los mapas. */
public final class Apagon {
    public static final String ID = "apagon";
    public static final String[] BLOQUES = {"generador", "tablero", "transformador", "aislador", "interruptor", "lampara", "tubo", "tele", "camara", "monitor", "alarma", "heladera", "ropero", "fusiblera"};
    public static final String[] ITEMS = {"cable", "linterna", "pila", "fusible"};
    public static final String[] SONIDOS = {"motor", "cuerda", "arranque", "ahogo", "termica", "interruptor", "zumbido", "chispa", "estatica", "alarma", "corazon", "respira", "jadeo", "golpe", "paso", "susto", "ambiente", "linterna", "fusible", "risa", "puerta_hotel"};
    public static final ResourceKey<Level> CUARTO = ResourceKey.create(Registries.DIMENSION, id("cuarto"));

    public static final Map<String, Supplier<Block>> bloques = new LinkedHashMap<>(); public static final Map<String, Supplier<Item>> items = new LinkedHashMap<>(); public static final Map<String, Supplier<SoundEvent>> sonidos = new LinkedHashMap<>();
    public static Supplier<BlockEntityType<NodoBE>> nodo; public static Supplier<BlockEntityType<HeladeraBE>> heladera;
    public static Supplier<EntityType<Inquilino>> inquilino; public static Supplier<EntityType<Escondite>> escondite; public static Supplier<EntityType<CuartoEntity>> cuarto;
    public static BiConsumer<ServerPlayer, CustomPacketPayload> alCliente = (p, m) -> { };
    /** Lo que solo existe del lado del jugador: sonido del motor y de la tele. */ public static Consumer<NodoBE> enCliente = n -> { };

    private Apagon() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static SoundEvent sonido(String n) { return sonidos.get(n).get(); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static Block bloque(String n) { return bloques.get(n).get(); } public static Item item(String n) { return items.get(n).get(); }

    public static Block crearBloque(String n) {
        boolean madera = n.equals("ropero"); BlockBehaviour.Properties p = BlockBehaviour.Properties.ofFullCopy(madera ? Blocks.OAK_PLANKS : Blocks.IRON_BLOCK).setId(ResourceKey.create(Registries.BLOCK, id(n))).noOcclusion().strength(n.equals("fusiblera") ? -1 : madera ? 2 : 1.5F, 6).isSuffocating((s, l, b) -> false).isViewBlocking((s, l, b, a) -> false).isRedstoneConductor((s, l, b) -> false).lightLevel(luz(n));
        return switch (n) { case "heladera" -> new HeladeraBlock(p); case "ropero" -> new RoperoBlock(p); default -> new Aparato(p, Aparato.Tipo.valueOf(n.toUpperCase(java.util.Locale.ROOT))); };
    }
    /** El juego calcula la luz mientras arma el bloque, antes de que sepa que aparato es: por eso va por nombre. */
    private static java.util.function.ToIntFunction<net.minecraft.world.level.block.state.BlockState> luz(String n) { int l = switch (n) { case "heladera" -> 3; case "ropero" -> 0; default -> Aparato.Tipo.valueOf(n.toUpperCase(java.util.Locale.ROOT)).luz; }; return s -> l > 0 && s.hasProperty(Aparato.ACTIVO) && s.getValue(Aparato.ACTIVO) ? l : 0; }
    public static Item crearItem(String n) {
        Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
        return switch (n) { case "cable" -> new CableItem(p); case "linterna" -> new Linterna(p.durability(Linterna.DURA)); case "pila" -> new Ayuda(p.stacksTo(16), "pila", 1); case "fusible" -> new Ayuda(p.stacksTo(16), "fusible", 1); default -> new BloqueItem(bloque(n), p.useBlockDescriptionPrefix(), n); };
    }
    private static Set<Block> aparatos() { Set<Block> s = new java.util.HashSet<>(); bloques.forEach((n, b) -> { if (b.get() instanceof Aparato) s.add(b.get()); }); return s; }
    public static BlockEntityType<NodoBE> crearNodo() { return new BlockEntityType<>(NodoBE::new, aparatos()); }
    public static BlockEntityType<HeladeraBE> crearHeladera() { return new BlockEntityType<>(HeladeraBE::new, Set.of(bloque("heladera"))); }
    private static ResourceKey<EntityType<?>> llave(String n) { return ResourceKey.create(Registries.ENTITY_TYPE, id(n)); }
    /** No se guardan con el mundo: el director los vuelve a traer si hace falta. */
    public static EntityType<Inquilino> crearInquilino() { return EntityType.Builder.<Inquilino>of(Inquilino::new, MobCategory.MISC).sized(.6F, 1.95F).eyeHeight(1.8F).clientTrackingRange(8).updateInterval(1).noSave().fireImmune().noLootTable().build(llave("inquilino")); }
    /** Este si se puede guardar, porque si no el juego no deja subirse; vacio desaparece solo. */
    public static EntityType<Escondite> crearEscondite() { return EntityType.Builder.<Escondite>of(Escondite::new, MobCategory.MISC).sized(.2F, .2F).clientTrackingRange(6).updateInterval(20).noSummon().fireImmune().noLootTable().build(llave("escondite")); }
    public static EntityType<CuartoEntity> crearCuarto() { return EntityType.Builder.<CuartoEntity>of(CuartoEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(8).updateInterval(20).noSave().noSummon().fireImmune().noLootTable().build(llave("cuarto")); }
}
