package arena.fabric;

import arena.*;
import arena.client.*;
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

public final class ArenaFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) private static <T extends Entity> void d(String n, EntityRendererProvider<T> r) { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Arena.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r); }
    @Override public void onInitializeClient() {
        ArenaClient.init(); Arena.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; d("manto", MantoRenderer::new); d("reloj", RelojRenderer::new); d("doble", DobleRenderer::new); d("golem", GolemRenderer::new); d("ojo", OjoRenderer::new);
        for (KeyMapping t : ArenaClient.teclas(KeyMapping.Category.register(Arena.id("calabaza")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(ArenaClient::tick);
    }
}
