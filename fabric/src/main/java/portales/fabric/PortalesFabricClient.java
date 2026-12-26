package portales.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import portales.*;
import portales.client.*;

public final class PortalesFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        PortalesClient.init(); Portales.toServer = ClientPlayNetworking::send; EntityRendererProvider<PortalEntity> a = PortalRenderer::new; EntityRendererProvider<Cuerpo> b = CuerpoRenderer::new; renderer("portal", a); renderer("cuerpo", b);
        ClientPlayNetworking.registerGlobalReceiver(Mensajes.Estado.TYPE, (m, c) -> PortalesClient.on(m)); ClientPlayNetworking.registerGlobalReceiver(Mensajes.Cruce.TYPE, (m, c) -> PortalesClient.on(m)); ClientPlayNetworking.registerGlobalReceiver(Mensajes.Vista.TYPE, (m, c) -> PortalesClient.on(m)); ClientPlayNetworking.registerGlobalReceiver(Mensajes.Seres.TYPE, (m, c) -> PortalesClient.on(m));
        ClientTickEvents.START_CLIENT_TICK.register(PortalesClient::before); ClientTickEvents.END_CLIENT_TICK.register(PortalesClient::after); HudElementRegistry.addLast(Portales.id("astral"), HudAstral::draw);
    }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static void renderer(String n, EntityRendererProvider<?> p) { ResourceKey key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Portales.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, key, p); }
}
