package ajedrez.fabric;

import ajedrez.*;
import ajedrez.client.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

public final class AjedrezFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Ajedrez.id("tablero")); EntityRendererProvider<TableroEntity> r = TableroRenderer::new; Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r); Ajedrez.alServidor = ClientPlayNetworking::send; ClientTickEvents.END_CLIENT_TICK.register(AjedrezClient::tick); }
}
