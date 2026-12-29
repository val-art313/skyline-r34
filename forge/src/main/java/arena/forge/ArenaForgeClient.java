package arena.forge;

import arena.*;
import arena.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

final class ArenaForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Arena.ID);
    static void init(BusGroup bus) {
        ArenaClient.init(); Arena.alServidor = m -> ArenaForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("manto", () -> (EntityRendererProvider<Manto>) MantoRenderer::new); DIBUJOS.register("reloj", () -> (EntityRendererProvider<Reloj>) RelojRenderer::new); DIBUJOS.register("doble", () -> (EntityRendererProvider<Doble>) DobleRenderer::new); DIBUJOS.register("golem", () -> (EntityRendererProvider<Golem>) GolemRenderer::new); DIBUJOS.register("ojo", () -> (EntityRendererProvider<Ojo>) OjoRenderer::new); DIBUJOS.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : ArenaClient.teclas(KeyMapping.Category.register(Arena.id("calabaza")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { ArenaClient.tick(Minecraft.getInstance()); });
    }
}
