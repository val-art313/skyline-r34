package pergamino.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pergamino.client.Dibujo;

/** Agrega la construccion morada a lo que el juego dibuja en el mundo. */
@Mixin(LevelRenderer.class)
abstract class MundoMixin {
    @Inject(method = "submitFeatures", at = @At("HEAD")) private void pergamino$dibuja(LevelRenderState s, SubmitNodeCollector out, boolean b, CallbackInfo ci) { Dibujo.mundo(s, out); }
}
