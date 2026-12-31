package pergamino.neoforge;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import pergamino.*;
import pergamino.client.*;

@Mod(value = Pergamino.ID, dist = Dist.CLIENT)
public final class PergaminoNeoForgeClient {
    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ESPECIALES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Pergamino.ID);
    public PergaminoNeoForgeClient(IEventBus bus) {
        Cliente.init(FMLPaths.GAMEDIR.get()); Pergamino.alServidor = m -> ClientPacketDistributor.sendToServer(m); ESPECIALES.register("pergamino", () -> EnMano.Unbaked.MAP_CODEC); ESPECIALES.register(bus);
        bus.addListener(this::teclas); bus.addListener((RegisterHudLayersEvent e) -> e.registerAboveAll(Pergamino.id("pantalla"), Hud::dibujar)); NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> Cliente.tick(Minecraft.getInstance())); /*PRUEBA*/
    }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Pergamino.id("teclas")); e.registerCategory(c); for (KeyMapping t : Cliente.teclas(c)) e.register(t); }
}
