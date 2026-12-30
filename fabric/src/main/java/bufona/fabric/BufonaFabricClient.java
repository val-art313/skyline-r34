package bufona.fabric;

import bufona.*;
import bufona.client.CompaneraRenderer;
import bufona.client.Teclas;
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

public final class BufonaFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Bufona.id("companera")); EntityRendererProvider<Companera> r = CompaneraRenderer::new; Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r);
        Bufona.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; for (KeyMapping t : Teclas.crear(KeyMapping.Category.register(Bufona.id("companera")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(Teclas::tick);
    }
}
