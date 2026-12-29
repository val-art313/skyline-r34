package bufona.fabric;

import bufona.*;
import bufona.client.CompaneraRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

public final class BufonaFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Bufona.id("companera")); EntityRendererProvider<Companera> r = CompaneraRenderer::new; Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, r); }
}
