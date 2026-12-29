package arena;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Arena {
    public static final String ID = "arenas_vivas";
    /** Ticks sin tocar nada para que la arena cuide al jugador: 5 segundos. */ public static final int QUIETO = 100;
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("calabaza"));
    public static Supplier<Item> item; public static Supplier<EntityType<Manto>> manto; public static Supplier<EntityType<Reloj>> reloj; public static Supplier<EntityType<Doble>> doble; public static Supplier<EntityType<Golem>> golem; public static Supplier<EntityType<Ojo>> ojo;
    public static Consumer<CustomPacketPayload> alServidor = m -> { };
    private Arena() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    private static ResourceKey<EntityType<?>> k(String n) { return ResourceKey.create(Registries.ENTITY_TYPE, id(n)); }
    public static Item crearItem() { return new CalabazaItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }
    private static <T extends Entity> EntityType.Builder<T> b(EntityType.EntityFactory<T> f, float w, float h) { return EntityType.Builder.of(f, MobCategory.MISC).sized(w, h).clientTrackingRange(10).noSave().noSummon().fireImmune().noLootTable(); }
    public static EntityType<Manto> crearManto() { return b(Manto::new, .5F, .5F).updateInterval(2).build(k("manto")); }
    public static EntityType<Reloj> crearReloj() { return b(Reloj::new, .5F, .5F).updateInterval(1).build(k("reloj")); }
    public static EntityType<Doble> crearDoble() { return b(Doble::new, .6F, 1.8F).eyeHeight(1.62F).updateInterval(2).build(k("doble")); }
    public static EntityType<Golem> crearGolem() { /* sin noSave: el juego no deja subirse a lo que no se guarda */ return EntityType.Builder.<Golem>of(Golem::new, MobCategory.MISC).sized(3F, 8F).clientTrackingRange(10).noSummon().fireImmune().noLootTable().updateInterval(1).build(k("golem")); }
    public static EntityType<Ojo> crearOjo() { return b(Ojo::new, .5F, .5F).eyeHeight(.25F).updateInterval(1).build(k("ojo")); }
    public static AttributeSupplier.Builder atributos() { return Doble.atributos(); }

    public static boolean es(ItemStack s) { return s.is(item.get()); }
    public static ItemStack puesta(Player p) { return ((Portador) p).arena$caja().getItem(0); }
    public static boolean lleva(LivingEntity e) { return e instanceof Player p && es(puesta(p)); }
    /** Adentro de la bola o de la piramide: nada lo empuja. */ public static boolean fijo(Object e) { if (!(e instanceof Portador p)) return false; Manto m = p.arena$manto(); return m != null && !m.isRemoved() && m.tiene(Manto.CUPULA | Manto.VIGIA); }
    /** Llega de los jugadores. */
    public static void recibir(Orden o, ServerPlayer p) { if (p == null || !p.isAlive() || p.isSpectator()) return; Manto m = ((Portador) p).arena$manto(); if (m != null && lleva(p)) m.orden(o, p); }
}
