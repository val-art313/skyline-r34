package agujero.mixin;

import agujero.client.Cielo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
abstract class CieloMixin {
    @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
    private void agujero$sol(RenderPass r, float lluvia, PoseStack p, CallbackInfo ci) { if (Cielo.agujero(r, p)) ci.cancel(); }
    @Inject(method = "renderSun", at = @At("TAIL"))
    private void agujero$eclipse(RenderPass r, float lluvia, PoseStack p, CallbackInfo ci) { Cielo.luna(r, p); }
    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void agujero$luna(RenderPass r, MoonPhase f, float lluvia, PoseStack p, CallbackInfo ci) { if (Cielo.hay()) ci.cancel(); }
}
