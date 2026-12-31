package arsenal.mixin;

import arsenal.cliente.Lleva;
import arsenal.cliente.Porte;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Guarda el arma junto al estado de dibujo del jugador. */
@Mixin(AvatarRenderState.class)
abstract class EstadoMixin implements Lleva {
    @Unique private Porte arsenal$p;
    @Override public Porte arsenal$porte() { return arsenal$p; }
    @Override public void arsenal$porte(Porte p) { arsenal$p = p; }
}
