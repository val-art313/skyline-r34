package alas.mixin;

import alas.client.EstadoAlas;
import alas.core.Postura;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class AvatarRenderStateMixin implements EstadoAlas {
    @Unique private Postura alas$postura;
    @Override public Postura alas$postura() { return alas$postura; }
    @Override public void alas$postura(Postura p) { alas$postura = p; }
}
