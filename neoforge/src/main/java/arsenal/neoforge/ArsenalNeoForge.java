package arsenal.neoforge;

import arsenal.*;
import arsenal.nucleo.Arma;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Arsenal.ID)
public final class ArsenalNeoForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Arsenal.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Arsenal.ID);
    /** Lo completa la parte del jugador. */
    static Consumer<Eco> llega = m -> { };
    public ArsenalNeoForge(IEventBus bus) {
        for (String n : Arsenal.SONIDOS) Arsenal.sonidos.put(n, SONIDOS.register(n, () -> Arsenal.crearSonido(n))); for (Arma a : Arma.values()) Arsenal.items.put(a, ITEMS.register(a.id, () -> Arsenal.crear(a))); SONIDOS.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes);
        Arsenal.alJugador = (p, m) -> { if (p.connection.hasChannel(m.type())) PacketDistributor.sendToPlayer(p, m); };
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.COMBAT)) for (Arma a : Arma.values()) e.accept(Arsenal.items.get(a).get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Pide.TYPE, Pide.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Disparo.recibir(m, p); }).playToClient(Eco.TYPE, Eco.CODEC, (m, c) -> llega.accept(m)); }
}
