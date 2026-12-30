package bufona.forge;

import bufona.*;
import bufona.client.CompaneraRenderer;
import bufona.client.Teclas;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

final class BufonaForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Bufona.ID);
    static void init(BusGroup bus) { DIBUJOS.register("companera", () -> (EntityRendererProvider<Companera>) CompaneraRenderer::new); DIBUJOS.register(bus);
        Bufona.alServidor = m -> BufonaForge.RED.send(m, PacketDistributor.SERVER.noArg()); RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Teclas.crear(KeyMapping.Category.register(Bufona.id("companera")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Teclas.tick(Minecraft.getInstance()); }); /*PRUEBA*/
    }
}
