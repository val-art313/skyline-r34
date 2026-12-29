package clown.forge;

import clown.*;
import clown.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

final class StandForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Stand.ID);
    static void init(BusGroup bus) {
        StandClient.init(); Stand.alServidor = m -> StandForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("nucleo", () -> (EntityRendererProvider<Nucleo>) NucleoRenderer::new); DIBUJOS.register("clown_rat", () -> (EntityRendererProvider<ClownRat>) ClownRatRenderer::new); DIBUJOS.register("trampa", () -> (EntityRendererProvider<Trampa>) TrampaRenderer::new); DIBUJOS.register("sombrero", () -> (EntityRendererProvider<Sombrero>) SombreroRenderer::new); DIBUJOS.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : StandClient.teclas(KeyMapping.Category.register(Stand.id("stand")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { StandClient.tick(Minecraft.getInstance()); });
    }
}
