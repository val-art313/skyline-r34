package bufona.neoforge;

import bufona.Bufona;
import bufona.client.CompaneraRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = Bufona.ID, dist = Dist.CLIENT)
public final class BufonaNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers DIBUJOS = DependentDeferredRegister.createEntityRenderers(Bufona.ID);
    public BufonaNeoForgeClient(IEventBus bus) { DIBUJOS.register(bus); DIBUJOS.registerRenderer(BufonaNeoForge.COMPANERA, CompaneraRenderer::new); /*PRUEBA*/ }
}
