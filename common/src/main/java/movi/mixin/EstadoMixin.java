package movi.mixin;

import movi.client.Postura;
import movi.core.Pose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class EstadoMixin implements Postura {
    @Unique private Pose movi$p; @Unique private boolean movi$si;
    @Override public Pose movi$pose() { if (movi$p == null) movi$p = new Pose(); return movi$p; } @Override public boolean movi$activa() { return movi$si; } @Override public void movi$activa(boolean b) { movi$si = b; }
}
