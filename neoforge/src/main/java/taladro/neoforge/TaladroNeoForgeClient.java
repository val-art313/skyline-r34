package taladro.neoforge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import taladro.Taladros;
import taladro.client.*;

@Mod(value = Taladros.ID, dist = Dist.CLIENT)
public final class TaladroNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Taladros.ID);
    public TaladroNeoForgeClient(IEventBus bus) {
        TaladroClient.init(); Taladros.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(TaladroNeoForge.ENTIDAD, TaladradoraRenderer::new);
        bus.addListener(this::teclas); bus.addListener(this::tablero); NeoForge.EVENT_BUS.addListener(this::tick);
    }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Taladros.id("taladradora")); e.registerCategory(c); for (KeyMapping t : TaladroClient.teclas(c)) e.register(t); }
    private void tablero(RegisterHudLayersEvent e) { e.registerAboveAll(Taladros.id("tablero"), Hud::draw); }
    private void tick(ClientTickEvent.Post e) { TaladroClient.tick(Minecraft.getInstance()); }
}
