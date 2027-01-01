package agujero.mixin;

import agujero.Diario;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class UsaMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void agujero$toca(ServerPlayer p, Level l, ItemStack i, InteractionHand h, BlockHitResult r, CallbackInfoReturnable<InteractionResult> ci) { Diario.toca(l, r.getBlockPos()); }
}
