package garras.fabric;

import garras.*;
import garras.client.*;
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

public final class GarrasFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() {
        Garras.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; EntityRendererProvider<BrazosEntity> r = BrazosRenderer::new; ResourceKey key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Garras.id("brazos")); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, key, r);
        KeyMappingHelper.registerKeyMapping(GarrasClient.crearTecla(KeyMapping.Category.register(Garras.id("garras"))));
        ClientTickEvents.START_CLIENT_TICK.register(GarrasClient::antes); ClientTickEvents.END_CLIENT_TICK.register(GarrasClient::despues);
    }
}
