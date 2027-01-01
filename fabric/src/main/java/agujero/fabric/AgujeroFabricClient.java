package agujero.fabric;

import agujero.*;
import agujero.client.*;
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

public final class AgujeroFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        EntityRendererProvider<Devorado> a = DevoradoRenderer::new; EntityRendererProvider<Caida> b = CaidaRenderer::new; dibujo("devorado", a); dibujo("caida", b); for (String n : Agujero.MONSTRUOS) { EntityRendererProvider<Monstruo> e = c -> new MonstruoRenderer(c, n); dibujo(n, e); }
        net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(Cliente.tecla(net.minecraft.client.KeyMapping.Category.register(Agujero.id("teclas")))); Cliente.pedir = () -> { if (ClientPlayNetworking.canSend(Tecla.TYPE)) ClientPlayNetworking.send(new Tecla()); };
        ClientPlayNetworking.registerGlobalReceiver(Aviso.TYPE, (m, x) -> Cliente.recibir(m)); ClientTickEvents.END_CLIENT_TICK.register(Cliente::tick); HudElementRegistry.addLast(Agujero.id("pantalla"), Hud::draw);
    }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static void dibujo(String n, EntityRendererProvider<?> p) { ResourceKey k = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Agujero.id(n)); Registry.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, k, p); }
}
