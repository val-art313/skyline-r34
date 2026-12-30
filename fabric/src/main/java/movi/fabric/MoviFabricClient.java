package movi.fabric;

import movi.*;
import movi.client.Cliente;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public final class MoviFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        Movi.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; ClientPlayNetworking.registerGlobalReceiver(Aviso.TYPE, (m, x) -> Cliente.recibir(m));
        for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(Movi.id("movimiento")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(Cliente::tick);
    }
}
