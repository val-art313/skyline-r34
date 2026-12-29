package apagon.neoforge;

import apagon.*;
import apagon.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = Apagon.ID, dist = Dist.CLIENT)
public final class ApagonNeoForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Apagon.ID); private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> CABLES = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Apagon.ID);
    public ApagonNeoForgeClient(IEventBus bus) {
        ApagonClient.init(); ApagonNeoForge.llega = ApagonClient::recibir; DIBUJOS.register("inquilino", () -> (EntityRendererProvider<Inquilino>) InquilinoRenderer::new); DIBUJOS.register("cuarto", () -> (EntityRendererProvider<CuartoEntity>) CuartoRenderer::new); DIBUJOS.register("escondite", () -> (EntityRendererProvider<Escondite>) VacioRenderer::new); DIBUJOS.register(bus);
        CABLES.register("nodo", () -> (BlockEntityRendererProvider<NodoBE, CablesRenderer.Estado>) CablesRenderer::new); CABLES.register("heladera", () -> (BlockEntityRendererProvider<HeladeraBE, CablesRenderer.Estado>) CablesRenderer::new); CABLES.register(bus);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ApagonClient.tick(Minecraft.getInstance())); bus.addListener((RegisterHudLayersEvent e) -> e.registerAboveAll(Apagon.id("pantalla"), Hud::draw)); /*PRUEBA*/
    }
}
