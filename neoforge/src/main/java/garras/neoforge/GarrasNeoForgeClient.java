package garras.neoforge;

import garras.Garras;
import garras.client.*;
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

@Mod(value = Garras.ID, dist = Dist.CLIENT)
public final class GarrasNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Garras.ID);
    public GarrasNeoForgeClient(IEventBus bus) {
        Garras.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(GarrasNeoForge.BRAZOS, BrazosRenderer::new);
        bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::antes); NeoForge.EVENT_BUS.addListener(this::despues);
    }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Garras.id("garras")); e.registerCategory(c); e.register(GarrasClient.crearTecla(c)); }
    private void antes(ClientTickEvent.Pre e) { GarrasClient.antes(Minecraft.getInstance()); }
    private void despues(ClientTickEvent.Post e) { GarrasClient.despues(Minecraft.getInstance()); }
}
