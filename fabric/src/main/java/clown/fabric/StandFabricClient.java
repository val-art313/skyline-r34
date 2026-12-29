package clown.fabric;

import clown.*;
import clown.client.*;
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
import net.minecraft.world.entity.Entity;

public final class StandFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) private static <T extends Entity> void d(String n, EntityRendererProvider<T> r) { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Stand.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r); }
    @Override public void onInitializeClient() {
        StandClient.init(); Stand.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; d("nucleo", NucleoRenderer::new); d("clown_rat", ClownRatRenderer::new); d("trampa", TrampaRenderer::new); d("sombrero", SombreroRenderer::new);
        for (KeyMapping t : StandClient.teclas(KeyMapping.Category.register(Stand.id("stand")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(StandClient::tick);
    }
}
