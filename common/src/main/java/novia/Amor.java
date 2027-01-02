package novia;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Amor {
    public static final String ID = "agostina";
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("timbre"));
    public static final SoundEvent TIMBRE = SoundEvent.createVariableRangeEvent(id("timbre")), BESO = SoundEvent.createVariableRangeEvent(id("beso")), BAILE = SoundEvent.createVariableRangeEvent(id("baile"));
    public static final SoundEvent[] SONIDOS = {TIMBRE, BESO, BAILE};
    public static final TagKey<Item> FLORES = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("small_flowers"));
    public static Supplier<Item> item; public static Supplier<EntityType<Novia>> novia;
    /** Manda un pedido al servidor. Lo completa cada modloader. */ public static Consumer<CustomPacketPayload> alServidor = m -> { };
    /** Abre la charla. Lo completa el lado del jugador. */ public static Consumer<Novia> abrir = n -> { };
    private Amor() { }
    /** Llega de los jugadores: solo le habla a la Agostina del que toco el boton. */
    public static void recibir(Orden o, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator()) return; Novia n = Novia.de(p); if (n == null) { p.sendOverlayMessage(Component.translatable("agostina.falta")); return; } n.pedir(p, o.que(), o.dato());
    }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static Item crearItem() { return new TimbreItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.RARE)); }
    /** No se guarda con el mundo: el timbre la vuelve a traer, asi nunca queda repetida ni perdida. */
    public static EntityType<Novia> crearNovia() {
        return EntityType.Builder.<Novia>of(Novia::new, MobCategory.MISC).sized(.6F, 1.75F).eyeHeight(1.53F).clientTrackingRange(10).updateInterval(1).noSave().noSummon().fireImmune().noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE, id("agostina")));
    }
}
