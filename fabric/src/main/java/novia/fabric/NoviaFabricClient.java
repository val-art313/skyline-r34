package novia.fabric;

import novia.*;
import novia.client.NoviaRenderer;
import novia.client.Cliente;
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

public final class NoviaFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Amor.id("agostina")); EntityRendererProvider<Novia> r = NoviaRenderer::new; Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r);
        Amor.alServidor = m -> { if (ClientPlayNetworking.canSend(m.type())) ClientPlayNetworking.send(m); }; for (KeyMapping t : Cliente.crear(KeyMapping.Category.register(Amor.id("agostina")))) KeyMappingHelper.registerKeyMapping(t); ClientTickEvents.END_CLIENT_TICK.register(Cliente::tick);
    }
}
