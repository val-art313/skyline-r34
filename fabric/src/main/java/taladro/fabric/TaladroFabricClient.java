package taladro.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import taladro.*;
import taladro.client.*;

public final class TaladroFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() {
        TaladroClient.init(); Taladros.alServidor = ClientPlayNetworking::send; EntityRendererProvider<Taladradora> r = TaladradoraRenderer::new; ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Taladros.id("taladradora")); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r);
        for (KeyMapping t : TaladroClient.teclas(KeyMapping.Category.register(Taladros.id("taladradora")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(TaladroClient::tick); HudElementRegistry.addLast(Taladros.id("tablero"), Hud::draw);
    }
}
