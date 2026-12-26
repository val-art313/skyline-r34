package portales;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Portales {
    public static final String ID = "portales_arcanos";
    /** 5 segundos. */ public static final int COOLDOWN = 100;
    public static final String[] SOUNDS = {"abrir", "cerrar", "chispas", "cruzar", "astral"};
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("anillo_arcano"));
    public static final ResourceKey<EntityType<?>> PORTAL_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("portal")), BODY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("cuerpo"));

    public static Supplier<Item> ring; public static Supplier<EntityType<PortalEntity>> portal; public static Supplier<EntityType<Cuerpo>> body;
    public static final java.util.Map<String, Supplier<SoundEvent>> SOUND = new java.util.HashMap<>();
    public static BiConsumer<ServerPlayer, CustomPacketPayload> toClient = (p, m) -> { };
    public static Consumer<CustomPacketPayload> toServer = m -> { };

    private Portales() { }
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }
    public static SoundEvent sound(String n) { return SOUND.get(n).get(); }
    public static SoundEvent createSound(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static Item createItem() { return new AnilloItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }
    public static EntityType<PortalEntity> createPortalType() { return EntityType.Builder.<PortalEntity>of(PortalEntity::new, MobCategory.MISC).sized(3.2F, 3.2F).clientTrackingRange(10).updateInterval(20).noSave().fireImmune().noLootTable().build(PORTAL_KEY); }
    public static EntityType<Cuerpo> createBodyType() { return EntityType.Builder.<Cuerpo>of(Cuerpo::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10).updateInterval(2).noSave().noLootTable().build(BODY_KEY); }
}
