package pergamino.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import pergamino.*;
import pergamino.client.*;

public final class PergaminoFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() {
        Cliente.init(FabricLoader.getInstance().getGameDir()); Pergamino.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); else Cliente.aviso(Cliente.texto("no.servidor")); };
        ResourceKey k = ResourceKey.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Pergamino.id("pergamino")); Registry.register((WritableRegistry) BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, k, EnMano.Unbaked.MAP_CODEC);
        for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(Pergamino.id("teclas")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(Cliente::tick); HudElementRegistry.addLast(Pergamino.id("pantalla"), Hud::dibujar);
    }
}
