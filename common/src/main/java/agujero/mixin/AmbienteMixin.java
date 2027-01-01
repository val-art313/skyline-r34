package agujero.mixin;

import agujero.client.Ambiente;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El color del cielo, la niebla, las nubes y la luz salen de aca. */
@Mixin(EnvironmentAttributeProbe.class)
abstract class AmbienteMixin {
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void agujero$tinie(EnvironmentAttribute<?> a, float pt, CallbackInfoReturnable<Object> ci) { Object v = ci.getReturnValue(), n = Ambiente.cambiar(a, v, pt); if (n != v) ci.setReturnValue(n); }
}
