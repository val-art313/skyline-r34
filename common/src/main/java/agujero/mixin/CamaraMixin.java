package agujero.mixin;

import agujero.client.Cliente;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CamaraMixin {
    @Shadow protected abstract void setRotation(float y, float x);
    @Shadow public abstract float yRot();
    @Shadow public abstract float xRot();
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void agujero$tiembla(float pt, CallbackInfo ci) { float k = Cliente.temblor(pt); if (k > .002F) { double t = System.nanoTime() / 1e9; setRotation(yRot() + k * (float) (Math.sin(t * 47) + .6 * Math.sin(t * 83 + 1)), xRot() + k * (float) (Math.sin(t * 53 + 2) + .6 * Math.sin(t * 91))); } }
}
