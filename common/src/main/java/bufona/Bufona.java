package bufona;

import bufona.core.Modelo;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
public final class Bufona {
    public static final String ID = "amiga_bufona";
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("cascabel"));
    public static final SoundEvent CASCABEL = SoundEvent.createVariableRangeEvent(id("cascabel")), BRINCO = SoundEvent.createVariableRangeEvent(id("brinco")), BESO = SoundEvent.createVariableRangeEvent(id("beso"));
    /** Lo que dice en voz alta. */ public static final SoundEvent NO_PARES = SoundEvent.createVariableRangeEvent(id("no_pares")), CORRETE = SoundEvent.createVariableRangeEvent(id("correte")), GO = SoundEvent.createVariableRangeEvent(id("go")),
        ESPERAME = SoundEvent.createVariableRangeEvent(id("esperame")), CON_VOS = SoundEvent.createVariableRangeEvent(id("con_vos")), ATRAS_MIO = SoundEvent.createVariableRangeEvent(id("atras_mio")), AGUANTA = SoundEvent.createVariableRangeEvent(id("aguanta"));
    /** Las mismas frases con las otras dos voces. */ public static final Map<SoundEvent, SoundEvent> OTRA = new LinkedHashMap<>(), TERCERA = new LinkedHashMap<>();
    static { for (SoundEvent s : new SoundEvent[]{NO_PARES, CORRETE, GO, ESPERAME, CON_VOS, ATRAS_MIO, AGUANTA}) { OTRA.put(s, SoundEvent.createVariableRangeEvent(id("otra_" + s.location().getPath()))); TERCERA.put(s, SoundEvent.createVariableRangeEvent(id("tercera_" + s.location().getPath()))); } }
    /** Esa frase en la voz de este personaje. */ public static SoundEvent en(SoundEvent s, int voz) { return voz == 2 ? TERCERA.get(s) : voz == 1 ? OTRA.get(s) : s; }
    public static Supplier<Item> item;
    public static Supplier<EntityType<Companera>> companera;
    /** Manda una tecla al servidor. Lo completa cada modloader. */ public static Consumer<CustomPacketPayload> alServidor = m -> { };
    private Bufona() { }
    /** Llega de los jugadores: solo mueve a la companera del que toco la tecla. */
    public static void recibir(Orden o, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator()) return; Companera c = Companera.de(p); if (c == null) { p.sendOverlayMessage(Component.translatable("amiga_bufona.falta")); return; }
        if (o.que() == Orden.MODELO) { c.cambiar(p); p.sendOverlayMessage(Component.translatable("amiga_bufona.ahora_es", Component.translatable("amiga_bufona.modelo." + c.modelo().id))); }
        else if (o.que() == Orden.BESO) c.besar(p);
        else if (o.que() == Orden.GATA) { p.sendOverlayMessage(Component.translatable(c.gatear(p) ? "amiga_bufona.cuatro_patas" : "amiga_bufona.dos_patas")); }
    }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static Item crearItem() { return new CascabelItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.RARE)); }
    /** No se guarda con el mundo: el cascabel la vuelve a traer, asi nunca queda repetida ni perdida. */
    public static EntityType<Companera> crearCompanera() {
        return EntityType.Builder.<Companera>of(Companera::new, MobCategory.MISC).sized(.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(10).updateInterval(2)
            .noSave().noSummon().fireImmune().noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE, id("companera")));
    }
}
