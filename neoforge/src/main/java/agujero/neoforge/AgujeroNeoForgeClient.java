package agujero.neoforge;

import agujero.*;
import agujero.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = Agujero.ID, dist = Dist.CLIENT)
public final class AgujeroNeoForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Agujero.ID);
    public AgujeroNeoForgeClient(IEventBus bus) {
        AgujeroNeoForge.llega = Cliente::recibir; DIBUJOS.register("devorado", () -> (EntityRendererProvider<Devorado>) DevoradoRenderer::new); DIBUJOS.register("caida", () -> (EntityRendererProvider<Caida>) CaidaRenderer::new); for (String n : Agujero.MONSTRUOS) DIBUJOS.register(n, () -> (EntityRendererProvider<Monstruo>) c -> new MonstruoRenderer(c, n)); bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e) -> { var c = new net.minecraft.client.KeyMapping.Category(Agujero.id("teclas")); e.registerCategory(c); e.register(Cliente.tecla(c)); }); Cliente.pedir = () -> net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new Tecla()); DIBUJOS.register(bus);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { Cliente.tick(Minecraft.getInstance()); }); bus.addListener((RegisterHudLayersEvent e) -> e.registerAboveAll(Agujero.id("pantalla"), Hud::draw));
    }
}
