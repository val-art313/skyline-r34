package novia.forge;

import novia.*;
import novia.client.NoviaRenderer;
import novia.client.Cliente;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

final class NoviaForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Amor.ID);
    static void init(BusGroup bus) { DIBUJOS.register("agostina", () -> (EntityRendererProvider<Novia>) NoviaRenderer::new); DIBUJOS.register(bus);
        Amor.alServidor = m -> NoviaForge.RED.send(m, PacketDistributor.SERVER.noArg()); RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Cliente.crear(KeyMapping.Category.register(Amor.id("agostina")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); }); /*PRUEBA*/
    }
}
