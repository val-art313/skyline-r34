package clown;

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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Stand {
    public static final String ID = "clown_stand"; public static final String[] SONIDOS = {"arma", "rompe", "resorte", "globo", "fuerza", "luz"};
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("stand"));
    public static Supplier<Item> item; public static Supplier<EntityType<Nucleo>> nucleo; public static Supplier<EntityType<ClownRat>> rata; public static Supplier<EntityType<Trampa>> trampa; public static Supplier<EntityType<Sombrero>> sombrero; public static final Map<String, Supplier<SoundEvent>> sonidos = new HashMap<>();
    public static Consumer<CustomPacketPayload> alServidor = m -> { };
    private Stand() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    static void suena(Level l, double x, double y, double z, String n, float v, float t) { l.playSound(null, x, y, z, sonidos.get(n).get(), SoundSource.PLAYERS, v, t); }
    static void suena(Entity e, String n, float v, float t) { suena(e.level(), e.getX(), e.getY() + .5, e.getZ(), n, v, t); }
    private static ResourceKey<EntityType<?>> k(String n) { return ResourceKey.create(Registries.ENTITY_TYPE, id(n)); }
    public static Item crearItem() { return new StandItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }
    private static <T extends Entity> EntityType.Builder<T> b(EntityType.EntityFactory<T> f, float w, float h) { return EntityType.Builder.of(f, MobCategory.MISC).sized(w, h).clientTrackingRange(10).updateInterval(1).noSave().noSummon().fireImmune().noLootTable(); }
    public static EntityType<Nucleo> crearNucleo() { return b(Nucleo::new, .5F, .5F).build(k("nucleo")); }
    public static EntityType<ClownRat> crearRata() { return b(ClownRat::new, .9F, 2F).build(k("clown_rat")); }
    public static EntityType<Trampa> crearTrampa() { return b(Trampa::new, .5F, .5F).build(k("trampa")); }
    public static EntityType<Sombrero> crearSombrero() { return b(Sombrero::new, .5F, .5F).eyeHeight(.25F).build(k("sombrero")); }

    public static boolean es(ItemStack s) { return s.is(item.get()); }
    public static ItemStack puesto(Player p) { return ((Portador) p).clown$lugar().getItem(0); }
    public static boolean lleva(LivingEntity e) { return e instanceof Player p && es(puesto(p)); }
    /** Adentro de la caja de payaso: nada lo mueve. */ public static boolean adentro(Object e) { if (!(e instanceof Portador p)) return false; Nucleo m = p.clown$nucleo(); return m != null && !m.isRemoved() && m.caja(); }
    /** Llega de los jugadores. */
    public static void recibir(Orden o, ServerPlayer p) { if (p == null || !p.isAlive() || p.isSpectator()) return; Nucleo m = ((Portador) p).clown$nucleo(); if (m != null && lleva(p)) m.orden(o, p); }
}
