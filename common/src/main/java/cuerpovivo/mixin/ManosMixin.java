package cuerpovivo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cuerpovivo.cliente.Cliente;
import cuerpovivo.cliente.Primera;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La mano en primera persona: siempre una sola, y ninguna al mirar para abajo. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class ManosMixin {
    @Unique private static final String ARMA = "submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    @Shadow private void submitPlayerArm(PoseStack s, SubmitNodeCollector c, int luz, float baja, float golpe, InteractionHand h, HumanoidArm l, PlayerRenderState p) { throw new AssertionError(); }
    @Unique private static HumanoidArm vivo$lado(PlayerRenderState p, InteractionHand h) { HumanoidArm m = p.avatarRenderState.mainArm; return h == InteractionHand.MAIN_HAND ? m : m.getOpposite(); }
    /** El golpe lo hace el mod (menos el de las lanzas). Con un paquete que sabe pegar, el arco clasico al mismo tiempo que el cuerpo. */
    @ModifyVariable(method = ARMA, at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float vivo$sinGolpe(float g, PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h) { AvatarRenderState a = p.avatarRenderState; return !Cliente.manos() || a == null || a.currentSwing != null && a.currentSwing.animation().type() != SwingAnimationType.WHACK ? g : Cliente.golpeSimple(vivo$lado(p, h) == HumanoidArm.RIGHT ? 0 : 1); }
    /** Colgado de un borde se guarda lo que lleva. */
    @ModifyVariable(method = ARMA, at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float vivo$guarda(float b, PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h, float g, ItemStack s) { if (h == InteractionHand.MAIN_HAND && Cliente.manos()) b = Cliente.sinHundir(s, b); return b + (!Cliente.manos() || s.isEmpty() ? 0 : Cliente.guardada() * 1.8F) + Primera.guardada() * 1.3F; }
    /** Mirando para abajo los brazos se ven en el cuerpo: en la pantalla no queda ninguno. */
    @Inject(method = ARMA, at = @At("HEAD"), cancellable = true)
    private void vivo$soloCuerpo(PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h, float g, ItemStack i, float b, PoseStack s, SubmitNodeCollector c, int luz, CallbackInfo ci) { if (Primera.brazos()) ci.cancel(); }
    @Inject(method = ARMA, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void vivo$mueve(PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h, float g, ItemStack i, float b, PoseStack s, SubmitNodeCollector c, int luz, CallbackInfo ci) { if (Cliente.manos()) Cliente.mano(s, vivo$lado(p, h) == HumanoidArm.RIGHT); }
    @Inject(method = "submitHandsWithItems", at = @At("TAIL"))
    private void vivo$agarra(float pt, PoseStack s, SubmitNodeCollector c, PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, CallbackInfo ci) {
        if (!Cliente.manos() || p.avatarRenderState == null || p.avatarRenderState.isInvisible || f.isScoping || f.mainHandItem.isEmpty()) return; float w = Cliente.guardada() * (1 - Primera.guardada()); if (w < .02F || Primera.brazos()) return;
        InteractionHand h = InteractionHand.MAIN_HAND; HumanoidArm l = vivo$lado(p, h); s.pushPose(); Cliente.mano(s, l == HumanoidArm.RIGHT); submitPlayerArm(s, c, p.avatarRenderState.lightCoords, 1 - w, 0, h, l, p); s.popPose();
    }
}
