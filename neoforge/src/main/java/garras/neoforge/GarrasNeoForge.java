package garras.neoforge;

import garras.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Garras.ID)
public final class GarrasNeoForge {
    private static final DeferredRegister<EntityType<?>> SERES = DeferredRegister.create(Registries.ENTITY_TYPE, Garras.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Garras.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Garras.ID);
    static final DeferredHolder<EntityType<?>, EntityType<BrazosEntity>> BRAZOS = SERES.register("brazos", () -> Garras.crearBrazos());
    private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("garras", () -> Garras.crearItem());

    public GarrasNeoForge(IEventBus bus) {
        for (String n : Garras.SONIDOS) Garras.SONIDO.put(n, SONIDOS.register(n, () -> Garras.crearSonido(n)));
        Garras.brazos = BRAZOS; Garras.item = ITEM; SERES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        bus.addListener(this::pestana); bus.addListener(this::mensajes); NeoForge.EVENT_BUS.addListener(this::tick); NeoForge.EVENT_BUS.addListener(this::fin);
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Estado.TYPE, Estado.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Servidor.recibir(p, m); }); }
    private void tick(ServerTickEvent.Post e) { Servidor.tick(e.getServer()); }
    private void fin(ServerStoppedEvent e) { Servidor.vaciar(); }
}
