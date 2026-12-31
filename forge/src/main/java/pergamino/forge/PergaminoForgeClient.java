package pergamino.forge;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import pergamino.*;
import pergamino.client.*;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class PergaminoForgeClient {
    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ESPECIALES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Pergamino.ID);
    static void init(BusGroup bus) {
        Cliente.init(FMLPaths.GAMEDIR.get()); Pergamino.alServidor = m -> PergaminoForge.RED.send(m, PacketDistributor.SERVER.noArg()); ESPECIALES.register("pergamino", () -> EnMano.Unbaked.MAP_CODEC); ESPECIALES.register(bus);
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(Pergamino.id("teclas")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); }); AddGuiOverlayLayersEvent.BUS.addListener(e -> { e.getLayeredDraw().add(Pergamino.id("pantalla"), (g, t) -> Hud.dibujar(g)); }); /*PRUEBA*/
    }
}
