package arsenal.mixin;

import arsenal.cliente.Cliente;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Cuerpo Vivo guarda las manos al mirar para abajo; apuntando con la mira se quedan en la pantalla, para poder apuntar al piso. Si no esta, no hace nada. */
@Pseudo
@Mixin(targets = "cuerpovivo.cliente.Primera", remap = false)
abstract class CuerpoVivoMixin {
    @ModifyVariable(method = "mirar", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static float arsenal$mira(float baja) { return Cliente.conMira() ? 0 : baja; }
}
