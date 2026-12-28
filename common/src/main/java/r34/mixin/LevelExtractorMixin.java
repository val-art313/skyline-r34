package r34.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import r34.R34Entity;
import r34.client.R34Renderer;

/**
 * El juego no dibuja una entidad mientras la seccion del mundo donde esta parada se esta cargando o apareciendo de a poco.
 * Un auto rapido entra seguido en secciones nuevas y desaparecia por un instante: con estos vehiculos, y quien va adentro, alcanza con que esten a la vista.
 */
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    @Shadow @Final private LevelRenderer levelRenderer;
    @Inject(method = "isEntityVisible", at = @At("RETURN"), cancellable = true, require = 1)
    private void r34$siempre(Entity e, Frustum f, double x, double y, double z, float pt, long fade, CallbackInfoReturnable<Boolean> r) {
        if (r.getReturnValueZ() || !(e instanceof R34Entity) && !(e.getVehicle() instanceof R34Entity)) return; Minecraft m = Minecraft.getInstance();
        if (m.level != null && (levelRenderer.entityRenderDispatcher().shouldRender(e, f, x, y, z, pt) || m.player != null && e.hasIndirectPassenger(m.player))) { r.setReturnValue(true); if (e instanceof R34Entity) R34Renderer.rescued++; }
    }
}
