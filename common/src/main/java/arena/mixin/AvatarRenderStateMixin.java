package arena.mixin;

import arena.client.EstadoArena;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class AvatarRenderStateMixin implements EstadoArena {
    @Unique private float arena$t;
    @Override public float arena$cruza() { return arena$t; } @Override public void arena$cruza(float t) { arena$t = t; }
}
