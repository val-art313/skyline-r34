package ajedrez.forge;

import ajedrez.*;
import ajedrez.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class AjedrezForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Ajedrez.ID);
    static void init(BusGroup bus) { Ajedrez.alServidor = m -> AjedrezForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("tablero", () -> (EntityRendererProvider<TableroEntity>) TableroRenderer::new); DIBUJOS.register(bus); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { AjedrezClient.tick(Minecraft.getInstance()); }); }
}
