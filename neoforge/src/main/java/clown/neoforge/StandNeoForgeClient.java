package clown.neoforge;

import clown.Stand;
import clown.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Stand.ID, dist = Dist.CLIENT)
public final class StandNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Stand.ID);
    public StandNeoForgeClient(IEventBus bus) { StandClient.init(); Stand.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(StandNeoForge.NUCLEO, NucleoRenderer::new); DIBUJOS.registerRenderer(StandNeoForge.RATA, ClownRatRenderer::new); DIBUJOS.registerRenderer(StandNeoForge.TRAMPA, TrampaRenderer::new); DIBUJOS.registerRenderer(StandNeoForge.SOMBRERO, SombreroRenderer::new); bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Stand.id("stand")); e.registerCategory(c); for (KeyMapping t : StandClient.teclas(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { StandClient.tick(Minecraft.getInstance()); }
}
