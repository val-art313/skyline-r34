package cuerpovivo.mixin;

import cuerpovivo.cliente.Primera;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** En primera persona agrega el cuerpo propio a lo que se dibuja. */
@Mixin(LevelExtractor.class)
abstract class CuerpoMixin {
    @Shadow private EntityRenderState extractEntity(Entity e, float pt) { throw new AssertionError(); }
    @Inject(method = "extractVisibleEntities", at = @At("TAIL"))
    private void vivo$cuerpo(Camera c, Frustum f, DeltaTracker t, LevelRenderState s, CallbackInfo ci) {
        if (!Primera.toca(c)) return;
        Primera.empieza(c); try { s.entityRenderStates.add(extractEntity(c.entity(), t.getGameTimeDeltaPartialTick(true))); } finally { Primera.termina(); }
    }
}
