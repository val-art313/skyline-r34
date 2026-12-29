package arena.mixin;

import arena.client.EstadoArena;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class AvatarRenderStateMixin implements EstadoArena {
    @Unique private float arena$t, arena$b;
    @Override public float arena$medita() { return arena$t; } @Override public float arena$baja() { return arena$b; }
    @Override public void arena$medita(float t, float b) { arena$t = t; arena$b = b; }
}
