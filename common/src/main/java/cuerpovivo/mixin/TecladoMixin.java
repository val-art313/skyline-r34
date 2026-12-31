package cuerpovivo.mixin;

import cuerpovivo.cliente.Cliente;
import cuerpovivo.cliente.Trepar;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Colgado, las teclas mueven las manos y no los pies; cubierto se camina despacio y no se corre. */
@Mixin(KeyboardInput.class)
abstract class TecladoMixin extends ClientInput {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vivo$teclas(CallbackInfo ci) {
        if (Trepar.agarrado()) { keyPresses = Input.EMPTY; moveVector = Vec2.ZERO; }
        else if (Trepar.frenaW || Trepar.frenaSalto) { Input k = keyPresses; boolean w = Trepar.frenaW; keyPresses = new Input(k.forward() && !w, k.backward(), k.left(), k.right(), k.jump() && !Trepar.frenaSalto, k.shift(), k.sprint() && !w); if (w) moveVector = new Vec2(moveVector.x, 0); }
        else if (Cliente.cubierto()) { Input k = keyPresses; keyPresses = new Input(k.forward(), k.backward(), k.left(), k.right(), false, k.shift(), false); moveVector = moveVector.scale(.45F); }
    }
}
