package cuerpovivo.mixin;

import cuerpovivo.cliente.Llevado;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Guarda la pose junto al estado de dibujo del jugador. */
@Mixin(AvatarRenderState.class)
abstract class EstadoMixin implements Llevado {
    @Unique private Pose vivo$p;
    @Unique private boolean vivo$si;
    @Override public Pose vivo$pose() { if (vivo$p == null) vivo$p = new Pose(); return vivo$p; }
    @Override public boolean vivo$activo() { return vivo$si; }
    @Override public void vivo$activo(boolean si) { vivo$si = si; }
}
