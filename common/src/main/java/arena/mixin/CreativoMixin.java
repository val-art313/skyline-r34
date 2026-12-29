package arena.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** En creativo el servidor solo acepta los lugares del juego: se suma el de la calabaza. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CreativoMixin { @ModifyConstant(method = "handleSetCreativeModeSlot", constant = @Constant(intValue = 45)) private int arena$lugar(int n) { return n + 1; } }
