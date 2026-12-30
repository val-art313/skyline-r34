package cuerpovivo.fabric;

import cuerpovivo.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class CuerpoVivoFabric implements ModInitializer {
    @Override public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(Hace.TYPE, Hace.CODEC); PayloadTypeRegistry.clientboundPlay().register(HaceOtro.TYPE, HaceOtro.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Hace.TYPE, (m, c) -> CuerpoVivo.recibir(m, c.player())); CuerpoVivo.alJugador = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
    }
}
