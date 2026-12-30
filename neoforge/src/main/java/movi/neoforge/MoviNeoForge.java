package movi.neoforge;

import java.util.function.Consumer;
import movi.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Movi.ID)
public final class MoviNeoForge {
    /** Lo completa la parte del jugador. */
    static Consumer<Aviso> llega = m -> { };
    public MoviNeoForge(IEventBus bus) { bus.addListener(this::mensajes); Movi.alCliente = (p, m) -> { if (p.connection.hasChannel(m.type())) PacketDistributor.sendToPlayer(p, m); }; }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").optional().playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Movi.recibir(m, p); }).playToClient(Aviso.TYPE, Aviso.CODEC, (m, c) -> llega.accept(m)); }
}
