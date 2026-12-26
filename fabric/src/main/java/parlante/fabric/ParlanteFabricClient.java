package parlante.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import parlante.*;
import parlante.client.*;

public final class ParlanteFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"}) @Override public void onInitializeClient() {
        ParlanteClient.init(Minecraft.getInstance().gameDirectory.toPath()); Parlantes.alServidor = ClientPlayNetworking::send; EntityRendererProvider<ParlanteEntity> r = ParlanteRenderer::new;
        ResourceKey a = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Parlantes.id("parlante")), b = ResourceKey.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Parlantes.id("parlante"));
        Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, a, r); Registry.register((WritableRegistry) BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, b, ParlanteEnMano.Unbaked.MAP_CODEC);
        ClientPlayNetworking.registerGlobalReceiver(Mensajes.Estado.TYPE, (m, c) -> ParlanteClient.on(m)); ClientPlayNetworking.registerGlobalReceiver(Mensajes.Fuera.TYPE, (m, c) -> ParlanteClient.on(m)); ClientTickEvents.END_CLIENT_TICK.register(ParlanteClient::tick);
    }
}
