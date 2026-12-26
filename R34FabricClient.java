package r34.fabric;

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
import r34.R34;
import r34.R34Entity;
import r34.client.Hud;
import r34.client.R34Client;
import r34.client.R34Renderer;

public final class R34FabricClient implements ClientModInitializer {
    @Override @SuppressWarnings({"unchecked", "rawtypes"}) public void onInitializeClient() {
        R34Client.init(); R34.sendToServer = ClientPlayNetworking::send;
        EntityRendererProvider<R34Entity> provider = R34Renderer::new;
        ResourceKey key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, R34.id("skyline"));
        Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
        for (KeyMapping k : R34Client.keys(KeyMapping.Category.register(R34.id("auto")))) KeyMappingHelper.registerKeyMapping(k);
        ClientTickEvents.END_CLIENT_TICK.register(R34Client::tick);
        HudElementRegistry.addLast(R34.id("tablero"), Hud::draw);
    }
}
