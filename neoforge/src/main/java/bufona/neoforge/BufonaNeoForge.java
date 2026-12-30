package bufona.neoforge;

import bufona.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Bufona.ID)
public final class BufonaNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Bufona.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Bufona.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Bufona.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Companera>> COMPANERA = ENTIDADES.register("companera", () -> Bufona.crearCompanera()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("cascabel", () -> Bufona.crearItem());
    public BufonaNeoForge(IEventBus bus) { SONIDOS.register("cascabel", () -> Bufona.CASCABEL); SONIDOS.register("brinco", () -> Bufona.BRINCO); SONIDOS.register("beso", () -> Bufona.BESO); SONIDOS.register("no_pares", () -> Bufona.NO_PARES); SONIDOS.register("correte", () -> Bufona.CORRETE); SONIDOS.register("go", () -> Bufona.GO); SONIDOS.register("esperame", () -> Bufona.ESPERAME); SONIDOS.register("con_vos", () -> Bufona.CON_VOS); SONIDOS.register("atras_mio", () -> Bufona.ATRAS_MIO); SONIDOS.register("aguanta", () -> Bufona.AGUANTA); Bufona.OTRA.values().forEach(s -> SONIDOS.register(s.location().getPath(), () -> s)); Bufona.TERCERA.values().forEach(s -> SONIDOS.register(s.location().getPath(), () -> s)); Bufona.companera = COMPANERA; Bufona.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus); bus.addListener(this::pestana); bus.addListener(this::atributos); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Bufona.recibir(m, p); }); }
    private void atributos(EntityAttributeCreationEvent e) { e.put(COMPANERA.get(), Companera.atributos().build()); }
}
