package cometa.forge;

import cometa.*;
import cometa.client.*;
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
final class CometaForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Cometa.ID);
    static void init(BusGroup bus) {
        CometaClient.init(); Cometa.alServidor = m -> CometaForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("tabla", () -> (EntityRendererProvider<Tabla>) TablaRenderer::new); DIBUJOS.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : CometaClient.teclas(KeyMapping.Category.register(Cometa.id("tabla")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { CometaClient.tick(Minecraft.getInstance()); });
    }
}
