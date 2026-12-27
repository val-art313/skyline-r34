package r34;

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
import r34.core.CarSpec;

/** Punto comun de los dos modloaders. Cada uno registra y completa los Supplier. */
public final class R34 {
    public static final String ID = "skyline_r34";
    public static final String[] SOUND_NAMES = {"motor_bajo", "motor_medio", "motor_alto", "turbo", "derrape", "rodadura", "bocina", "arranque", "descarga", "choque", "escobilla", "giro", "lluvia_cabina", "agua_ruedas", "nsx_bajo", "nsx_medio", "nsx_alto", "tractor_bajo", "tractor_medio", "tractor_alto", "tierra", "hidraulico"};
    public static final ResourceKey<EntityType<?>> ENTITY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("skyline"));
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("llave_r34"));

    public static final ResourceKey<EntityType<?>> NSX_ENTITY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("nsx"));
    public static final ResourceKey<Item> NSX_ITEM_KEY = ResourceKey.create(Registries.ITEM, id("llave_nsx"));

    public static final ResourceKey<EntityType<?>> TRACTOR_ENTITY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("tractor"));
    public static final ResourceKey<Item> TRACTOR_ITEM_KEY = ResourceKey.create(Registries.ITEM, id("llave_tractor"));

    public static Supplier<EntityType<R34Entity>> entity, nsxEntity, tractorEntity;
    public static Supplier<Item> item, nsxItem, tractorItem;
    public static final Map<String, Supplier<SoundEvent>> SOUNDS = new HashMap<>();
    /** Lo completa el cliente. */ public static Consumer<CustomPacketPayload> sendToServer = p -> { };

    private R34() { }
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }
    public static SoundEvent sound(String name) { return SOUNDS.get(name).get(); }
    public static SoundEvent createSound(String name) { return SoundEvent.createVariableRangeEvent(id(name)); }

    public static Supplier<EntityType<R34Entity>> typeOf(CarSpec s) { return s == CarSpec.TRACTOR ? tractorEntity : s == CarSpec.NSX ? nsxEntity : entity; }
    public static Supplier<Item> keyOf(CarSpec s) { return s == CarSpec.TRACTOR ? tractorItem : s == CarSpec.NSX ? nsxItem : item; }
    public static EntityType<R34Entity> createEntityType(CarSpec s) {
        return EntityType.Builder.<R34Entity>of((t, l) -> new R34Entity(t, l, s), MobCategory.MISC).sized(3.0F, (float) s.tall).clientTrackingRange(12).updateInterval(1).build(s == CarSpec.TRACTOR ? TRACTOR_ENTITY_KEY : s == CarSpec.NSX ? NSX_ENTITY_KEY : ENTITY_KEY);
    }
    public static Item createItem(CarSpec s) { return new R34KeyItem(new Item.Properties().setId(s == CarSpec.TRACTOR ? TRACTOR_ITEM_KEY : s == CarSpec.NSX ? NSX_ITEM_KEY : ITEM_KEY).stacksTo(1), s); }

    public static void handle(DrivePayload p, ServerPlayer player) {
        if (player.getVehicle() instanceof R34Entity car && car.getId() == p.car()) car.acceptDriver(p, player);
    }
}
