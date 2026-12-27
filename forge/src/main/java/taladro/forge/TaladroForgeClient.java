package taladro.forge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import taladro.*;
import taladro.client.*;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class TaladroForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Taladros.ID);
    static void init(BusGroup bus) {
        TaladroClient.init(); Taladros.alServidor = m -> TaladroForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("taladradora", () -> (EntityRendererProvider<Taladradora>) TaladradoraRenderer::new); DIBUJOS.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : TaladroClient.teclas(KeyMapping.Category.register(Taladros.id("taladradora")))) e.register(t); });
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { TaladroClient.tick(Minecraft.getInstance()); }); AddGuiOverlayLayersEvent.BUS.addListener(e -> { e.getLayeredDraw().add(Taladros.id("tablero"), (g, t) -> Hud.draw(g)); });
    }
}
