package cuerpovivo.neoforge;

import java.util.function.Consumer;
import cuerpovivo.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(CuerpoVivo.ID)
public final class CuerpoVivoNeoForge {
    /** Lo completa la parte del jugador. */
    static Consumer<HaceOtro> llega = m -> { };
    public CuerpoVivoNeoForge(IEventBus bus) { bus.addListener(this::mensajes); CuerpoVivo.alJugador = (p, m) -> { if (p.connection.hasChannel(m.type())) PacketDistributor.sendToPlayer(p, m); }; }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").optional().playToServer(Hace.TYPE, Hace.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) CuerpoVivo.recibir(m, p); }).playToClient(HaceOtro.TYPE, HaceOtro.CODEC, (m, c) -> llega.accept(m)); }
}
