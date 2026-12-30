package movi.fabric;

import movi.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class MoviFabric implements ModInitializer {
    @Override public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); PayloadTypeRegistry.clientboundPlay().register(Aviso.TYPE, Aviso.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Movi.recibir(m, c.player())); Movi.alCliente = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
    }
}
