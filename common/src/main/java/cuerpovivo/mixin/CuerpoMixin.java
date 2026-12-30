package cuerpovivo.mixin;

import cuerpovivo.cliente.Cliente;
import cuerpovivo.cliente.Convive;
import cuerpovivo.cliente.Primera;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** En primera persona agrega el cuerpo propio a lo que se dibuja. */
@Mixin(LevelExtractor.class)
abstract class CuerpoMixin {
    @Shadow private EntityRenderState extractEntity(Entity e, float pt) { throw new AssertionError(); }
    @Shadow public boolean isEntityVisible(Entity e, Frustum f, double x, double y, double z, float pt, long l) { throw new AssertionError(); }
    @Inject(method = "extractVisibleEntities", at = @At("HEAD"))
    private void vivo$empieza(Camera c, Frustum f, DeltaTracker t, LevelRenderState s, CallbackInfo ci) { Cliente.propio = false; }
    @Inject(method = "extractVisibleEntities", at = @At("TAIL"))
    private void vivo$cuerpo(Camera c, Frustum f, DeltaTracker t, LevelRenderState s, CallbackInfo ci) {
        Entity yo = Minecraft.getInstance().player;
        if (yo != null && !Cliente.propio && Convive.desdeAfuera(c.entity())) { Vec3 q = c.position(); float n = t.getGameTimeDeltaPartialTick(true); if (isEntityVisible(yo, f, q.x, q.y, q.z, n, 0L)) s.entityRenderStates.add(extractEntity(yo, n)); return; }
        if (!Primera.toca(c)) return;
        Entity e = c.entity(); float pt = t.getGameTimeDeltaPartialTick(true); Vec3 o = c.position();
        if (!isEntityVisible(e, f, o.x, o.y, o.z, pt, 0L)) { Primera.tapado(); return; } // otro mod lo tapa a proposito, por ejemplo adentro del samurai
        Primera.empieza(c); try { EntityRenderState q = extractEntity(e, pt); Primera.acomodar(q); s.entityRenderStates.add(q); } finally { Primera.termina(); }
    }
}
