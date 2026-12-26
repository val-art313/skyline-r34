package parlante.forge;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import parlante.*;
import parlante.client.*;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class ParlanteForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Parlantes.ID); private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ESPECIALES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Parlantes.ID);
    static void init(BusGroup bus) {
        ParlanteClient.init(net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get()); Parlantes.alServidor = m -> ParlanteForge.RED.send(m, PacketDistributor.SERVER.noArg()); DIBUJOS.register("parlante", () -> (EntityRendererProvider<ParlanteEntity>) ParlanteRenderer::new); DIBUJOS.register(bus); ESPECIALES.register("parlante", () -> ParlanteEnMano.Unbaked.MAP_CODEC); ESPECIALES.register(bus);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { ParlanteClient.tick(Minecraft.getInstance()); });
    }
    static void on(Mensajes.Estado m) { ParlanteClient.on(m); }
    static void on(Mensajes.Fuera m) { ParlanteClient.on(m); }
}
