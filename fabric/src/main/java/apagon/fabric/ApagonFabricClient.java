package apagon.fabric;

import apagon.*;
import apagon.client.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

public final class ApagonFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ApagonClient.init(); EntityRendererProvider<Inquilino> a = InquilinoRenderer::new; EntityRendererProvider<CuartoEntity> b = CuartoRenderer::new; EntityRendererProvider<Escondite> c = VacioRenderer::new; dibujo("inquilino", a); dibujo("cuarto", b); dibujo("escondite", c);
        BlockEntityRendererProvider<NodoBE, CablesRenderer.Estado> n = CablesRenderer::new; BlockEntityRendererProvider<HeladeraBE, CablesRenderer.Estado> h = CablesRenderer::new; bloque("nodo", n); bloque("heladera", h);
        ClientPlayNetworking.registerGlobalReceiver(Aviso.TYPE, (m, x) -> ApagonClient.recibir(m)); ClientTickEvents.END_CLIENT_TICK.register(ApagonClient::tick); HudElementRegistry.addLast(Apagon.id("pantalla"), Hud::draw);
    }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static void dibujo(String n, EntityRendererProvider<?> p) { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Apagon.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, p); }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static void bloque(String n, BlockEntityRendererProvider<?, ?> p) { ResourceKey k = ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Apagon.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, k, p); }
}
