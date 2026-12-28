package cometa.mixin;

import cometa.client.EstadoCometa;
import cometa.client.Extra;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class AvatarRenderStateMixin implements EstadoCometa {
    @Unique private Extra cometa$extra;
    @Override public Extra cometa$extra() { return cometa$extra; }
    @Override public void cometa$extra(Extra e) { cometa$extra = e; }
}
