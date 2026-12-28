package cometa.fabric;

import cometa.*;
import cometa.client.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

public final class CometaFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() {
        CometaClient.init(); Cometa.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; EntityRendererProvider<Tabla> r = TablaRenderer::new; ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Cometa.id("tabla")); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r);
        for (KeyMapping t : CometaClient.teclas(KeyMapping.Category.register(Cometa.id("tabla")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(CometaClient::tick);
    }
}
