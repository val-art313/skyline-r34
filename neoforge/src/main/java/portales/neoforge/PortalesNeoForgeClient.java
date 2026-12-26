package portales.neoforge;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import portales.Mensajes;
import portales.Portales;
import portales.client.*;

@Mod(value = Portales.ID, dist = Dist.CLIENT)
public final class PortalesNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS = DependentDeferredRegister.createEntityRenderers(Portales.ID);

    public PortalesNeoForgeClient(IEventBus bus) {
        PortalesClient.init(); Portales.toServer = m -> ClientPacketDistributor.sendToServer(m); RENDERERS.register(bus); RENDERERS.registerRenderer(PortalesNeoForge.PORTAL, PortalRenderer::new); RENDERERS.registerRenderer(PortalesNeoForge.BODY, CuerpoRenderer::new);
        bus.addListener(this::hud); bus.addListener(this::payloads); NeoForge.EVENT_BUS.addListener(this::before); NeoForge.EVENT_BUS.addListener(this::after);
    }
    private void payloads(RegisterClientPayloadHandlersEvent e) { e.register(Mensajes.Estado.TYPE, (m, c) -> PortalesClient.on(m)); e.register(Mensajes.Cruce.TYPE, (m, c) -> PortalesClient.on(m)); e.register(Mensajes.Vista.TYPE, (m, c) -> PortalesClient.on(m)); e.register(Mensajes.Seres.TYPE, (m, c) -> PortalesClient.on(m)); }
    private void hud(RegisterHudLayersEvent e) { e.registerAboveAll(Portales.id("astral"), HudAstral::draw); }
    private void before(ClientTickEvent.Pre e) { PortalesClient.before(Minecraft.getInstance()); }
    private void after(ClientTickEvent.Post e) { PortalesClient.after(Minecraft.getInstance()); }
}
