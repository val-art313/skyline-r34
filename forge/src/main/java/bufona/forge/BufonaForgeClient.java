package bufona.forge;

import bufona.*;
import bufona.client.CompaneraRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

final class BufonaForgeClient {
    private static final DeferredRegister<EntityRendererProvider<?>> DIBUJOS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Bufona.ID);
    static void init(BusGroup bus) { DIBUJOS.register("companera", () -> (EntityRendererProvider<Companera>) CompaneraRenderer::new); DIBUJOS.register(bus); /*PRUEBA*/ }
}
