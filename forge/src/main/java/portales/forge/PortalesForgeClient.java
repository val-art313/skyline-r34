package portales.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import portales.*;
import portales.client.*;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class PortalesForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> RENDERERS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Portales.ID);
    static void init(BusGroup bus) {
        PortalesClient.init(); Portales.toServer = m -> PortalesForge.NET.send(m, PacketDistributor.SERVER.noArg()); RENDERERS.register("portal", () -> (EntityRendererProvider<PortalEntity>) PortalRenderer::new); RENDERERS.register("cuerpo", () -> (EntityRendererProvider<Cuerpo>) CuerpoRenderer::new); RENDERERS.register(bus);
        TickEvent.ClientTickEvent.Pre.BUS.addListener(e -> { PortalesClient.before(Minecraft.getInstance()); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { PortalesClient.after(Minecraft.getInstance()); });
        AddGuiOverlayLayersEvent.BUS.addListener(e -> { e.getLayeredDraw().add(Portales.id("astral"), (g, t) -> HudAstral.draw(g)); });
    }
    static void on(Mensajes.Estado m) { PortalesClient.on(m); }
    static void on(Mensajes.Cruce m) { PortalesClient.on(m); }
    static void on(Mensajes.Vista m) { PortalesClient.on(m); }
    static void on(Mensajes.Seres m) { PortalesClient.on(m); }
}
