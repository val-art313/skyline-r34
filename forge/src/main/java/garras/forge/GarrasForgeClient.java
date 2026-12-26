package garras.forge;

import garras.*;
import garras.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class GarrasForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Garras.ID);
    static void init(BusGroup bus) {
        Garras.alServidor = m -> GarrasForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("brazos", () -> (EntityRendererProvider<BrazosEntity>) BrazosRenderer::new); DIBUJOS.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { e.register(GarrasClient.crearTecla(KeyMapping.Category.register(Garras.id("garras")))); });
        TickEvent.ClientTickEvent.Pre.BUS.addListener(e -> { GarrasClient.antes(Minecraft.getInstance()); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { GarrasClient.despues(Minecraft.getInstance()); });
    }
}
