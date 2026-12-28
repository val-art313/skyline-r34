package cometa.neoforge;

import cometa.Cometa;
import cometa.client.*;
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

@Mod(value = Cometa.ID, dist = Dist.CLIENT)
public final class CometaNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Cometa.ID);
    public CometaNeoForgeClient(IEventBus bus) { CometaClient.init(); Cometa.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(CometaNeoForge.ENTIDAD, TablaRenderer::new); bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Cometa.id("tabla")); e.registerCategory(c); for (KeyMapping t : CometaClient.teclas(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { CometaClient.tick(Minecraft.getInstance()); }
}
