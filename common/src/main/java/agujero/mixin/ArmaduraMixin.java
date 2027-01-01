package agujero.mixin;

import agujero.client.Placas;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le suma las placas 3D a la armadura que dibuja el juego. */
@Mixin(HumanoidArmorLayer.class)
abstract class ArmaduraMixin {
    @Inject(method = "renderArmorPiece", at = @At("TAIL"))
    private void agujero$placas(PoseStack p, SubmitNodeCollector out, ItemStack i, EquipmentSlot r, int luz, HumanoidRenderState s, CallbackInfo ci) { if (((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> m) Placas.poner(p, out, i, r, luz, s, m); }
}
