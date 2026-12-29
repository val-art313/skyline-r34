package arena.neoforge;

import arena.Arena;
import arena.client.*;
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

@Mod(value = Arena.ID, dist = Dist.CLIENT)
public final class ArenaNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Arena.ID);
    public ArenaNeoForgeClient(IEventBus bus) { ArenaClient.init(); Arena.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(ArenaNeoForge.MANTO, MantoRenderer::new); DIBUJOS.registerRenderer(ArenaNeoForge.RELOJ, RelojRenderer::new); DIBUJOS.registerRenderer(ArenaNeoForge.DOBLE, DobleRenderer::new); DIBUJOS.registerRenderer(ArenaNeoForge.GOLEM, GolemRenderer::new); DIBUJOS.registerRenderer(ArenaNeoForge.OJO, OjoRenderer::new); bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Arena.id("calabaza")); e.registerCategory(c); for (KeyMapping t : ArenaClient.teclas(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { ArenaClient.tick(Minecraft.getInstance()); }
}
