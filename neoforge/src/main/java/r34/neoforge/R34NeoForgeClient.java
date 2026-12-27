package r34.neoforge;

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
import r34.R34;
import r34.client.Hud;
import r34.client.R34Client;
import r34.client.R34Renderer;
import r34.core.CarSpec;

@Mod(value = R34.ID, dist = Dist.CLIENT)
public final class R34NeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS = DependentDeferredRegister.createEntityRenderers(R34.ID);

    public R34NeoForgeClient(IEventBus bus) {
        R34Client.init(); R34.sendToServer = p -> ClientPacketDistributor.sendToServer(p);
        RENDERERS.register(bus); RENDERERS.registerRenderer(R34NeoForge.CAR, c -> new R34Renderer(c, CarSpec.R34)); RENDERERS.registerRenderer(R34NeoForge.NSX, c -> new R34Renderer(c, CarSpec.NSX)); RENDERERS.registerRenderer(R34NeoForge.TRACTOR, c -> new R34Renderer(c, CarSpec.TRACTOR));
        bus.addListener(this::keys); bus.addListener(this::hud); NeoForge.EVENT_BUS.addListener(this::tick);
    }
    private void keys(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(R34.id("auto")); e.registerCategory(c); for (KeyMapping k : R34Client.keys(c)) e.register(k); }
    private void hud(RegisterHudLayersEvent e) { e.registerAboveAll(R34.id("tablero"), Hud::draw); }
    private void tick(ClientTickEvent.Post e) { R34Client.tick(Minecraft.getInstance()); }
}
