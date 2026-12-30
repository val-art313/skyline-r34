package bufona.neoforge;

import bufona.Bufona;
import bufona.client.CompaneraRenderer;
import bufona.client.Teclas;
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

@Mod(value = Bufona.ID, dist = Dist.CLIENT)
public final class BufonaNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Bufona.ID);
    public BufonaNeoForgeClient(IEventBus bus) { DIBUJOS.register(bus); DIBUJOS.registerRenderer(BufonaNeoForge.COMPANERA, CompaneraRenderer::new); Bufona.alServidor = m -> ClientPacketDistributor.sendToServer(m); bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); /*PRUEBA*/ }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Bufona.id("companera")); e.registerCategory(c); for (KeyMapping t : Teclas.crear(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { Teclas.tick(Minecraft.getInstance()); }
}
