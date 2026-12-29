package ajedrez.neoforge;

import ajedrez.*;
import ajedrez.client.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Ajedrez.ID, dist = Dist.CLIENT)
public final class AjedrezNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Ajedrez.ID);
    public AjedrezNeoForgeClient(IEventBus bus) { Ajedrez.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(AjedrezNeoForge.TABLERO, TableroRenderer::new); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void tick(ClientTickEvent.Post e) { AjedrezClient.tick(Minecraft.getInstance()); }
}
