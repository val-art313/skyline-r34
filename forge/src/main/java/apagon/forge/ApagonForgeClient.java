package apagon.forge;

import apagon.*;
import apagon.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class ApagonForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Apagon.ID); private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> CABLES = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Apagon.ID);
    static void recibir(Aviso m) { ApagonClient.recibir(m); }
    static void init(BusGroup bus) {
        ApagonClient.init(); DIBUJOS.register("inquilino", () -> (EntityRendererProvider<Inquilino>) InquilinoRenderer::new); DIBUJOS.register("cuarto", () -> (EntityRendererProvider<CuartoEntity>) CuartoRenderer::new); DIBUJOS.register("escondite", () -> (EntityRendererProvider<Escondite>) VacioRenderer::new); DIBUJOS.register(bus);
        CABLES.register("nodo", () -> (BlockEntityRendererProvider<NodoBE, CablesRenderer.Estado>) CablesRenderer::new); CABLES.register("heladera", () -> (BlockEntityRendererProvider<HeladeraBE, CablesRenderer.Estado>) CablesRenderer::new); CABLES.register(bus);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { ApagonClient.tick(Minecraft.getInstance()); }); AddGuiOverlayLayersEvent.BUS.addListener(e -> { e.getLayeredDraw().add(Apagon.id("pantalla"), (g, t) -> Hud.draw(g)); }); /*PRUEBA*/
    }
}
