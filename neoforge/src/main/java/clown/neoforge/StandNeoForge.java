package clown.neoforge;

import clown.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Stand.ID)
public final class StandNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Stand.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Stand.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Stand.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Nucleo>> NUCLEO = ENTIDADES.register("nucleo", () -> Stand.crearNucleo());
    static final DeferredHolder<EntityType<?>, EntityType<ClownRat>> RATA = ENTIDADES.register("clown_rat", () -> Stand.crearRata());
    static final DeferredHolder<EntityType<?>, EntityType<Trampa>> TRAMPA = ENTIDADES.register("trampa", () -> Stand.crearTrampa());
    static final DeferredHolder<EntityType<?>, EntityType<Sombrero>> SOMBRERO = ENTIDADES.register("sombrero", () -> Stand.crearSombrero());
    private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("stand", () -> Stand.crearItem());
    public StandNeoForge(IEventBus bus) { for (String n : Stand.SONIDOS) Stand.sonidos.put(n, SONIDOS.register(n, () -> Stand.crearSonido(n))); Stand.nucleo = NUCLEO; Stand.rata = RATA; Stand.trampa = TRAMPA; Stand.sombrero = SOMBRERO; SONIDOS.register(bus); Stand.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.COMBAT)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Stand.recibir(m, p); }); }
}
