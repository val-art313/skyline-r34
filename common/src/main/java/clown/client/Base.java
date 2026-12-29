package clown.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

abstract class Base<T extends Entity> extends EntityRenderer<T, Estado<T>> {
    Base(EntityRendererProvider.Context c) { super(c); }
    @Override public Estado<T> createRenderState() { return new Estado<>(); }
    @Override public boolean shouldRender(T e, Frustum f, double x, double y, double z, float pt) { return e.distanceToSqr(x, y, z) < 160 * 160; }
    @Override public void extractRenderState(T e, Estado<T> s, float pt) { super.extractRenderState(e, s, pt); s.e = e; s.pt = pt; }
    @Override public void submit(Estado<T> s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) { if (s.e != null) dibujar(s.e, s.pt, s.lightCoords, s.ageInTicks, new Vec3(s.x, s.y, s.z), p, out); }
    abstract void dibujar(T e, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out);
}
