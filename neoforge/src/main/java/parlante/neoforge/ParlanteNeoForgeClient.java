package parlante.neoforge;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import parlante.*;
import parlante.client.*;

@Mod(value = Parlantes.ID, dist = Dist.CLIENT)
public final class ParlanteNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Parlantes.ID); private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ESPECIALES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Parlantes.ID);

    public ParlanteNeoForgeClient(IEventBus bus) {
        ParlanteClient.init(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get()); Parlantes.alServidor = m -> ClientPacketDistributor.sendToServer(m); DIBUJOS.register(bus); DIBUJOS.registerRenderer(ParlanteNeoForge.ENTIDAD, ParlanteRenderer::new); ESPECIALES.register("parlante", () -> ParlanteEnMano.Unbaked.MAP_CODEC); ESPECIALES.register(bus);
        bus.addListener(this::mensajes); NeoForge.EVENT_BUS.addListener(this::tick);
    }
    private void mensajes(RegisterClientPayloadHandlersEvent e) { e.register(Mensajes.Estado.TYPE, (m, c) -> ParlanteClient.on(m)); e.register(Mensajes.Fuera.TYPE, (m, c) -> ParlanteClient.on(m)); }
    private void tick(ClientTickEvent.Post e) { ParlanteClient.tick(Minecraft.getInstance()); }
}
