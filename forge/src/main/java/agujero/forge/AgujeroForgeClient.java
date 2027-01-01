package agujero.forge;

import agujero.*;
import agujero.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class AgujeroForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Agujero.ID);
    static void recibir(Aviso m) { Cliente.recibir(m); }
    static void init(BusGroup bus) {
        DIBUJOS.register("devorado", () -> (EntityRendererProvider<Devorado>) DevoradoRenderer::new); DIBUJOS.register("caida", () -> (EntityRendererProvider<Caida>) CaidaRenderer::new); DIBUJOS.register(bus);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); }); AddGuiOverlayLayersEvent.BUS.addListener(e -> { e.getLayeredDraw().add(Agujero.id("pantalla"), (g, t) -> Hud.draw(g)); });
    }
}
