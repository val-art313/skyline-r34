package portales.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import portales.Foto;
import portales.Marco;

/**
 * Al cruzar a un lugar lejano, el juego tarda un momento en recibir esa zona y se veria el mundo vacio. Mientras tanto se
 * dibuja, en su lugar exacto, el mismo paisaje que ya se veia por el portal; cada pedazo se va cuando aparece el de verdad.
 */
final class Estela {
    private final Lado side; private final Malla mesh; private final Foto.Abierta photo; private final Marco at; private final Lote solid = new Lote(), clear = new Lote(); int age; boolean done;
    Estela(Lado l) { side = l; mesh = l.mesh; photo = l.photo; at = l.view.frame(); solid.up(new Vec3(0, 1, 0)); clear.up(new Vec3(0, 1, 0)); }

    void draw(PortalState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera, Vec3 eye, EntityRenderDispatcher dispatcher) {
        solid.clear(); clear.clear(); Minecraft mc = Minecraft.getInstance(); ClientLevel level = mc.level; if (level == null) return;
        int sx = photo.ox >> 4, sy = photo.oy >> 4, sz = photo.oz >> 4; boolean[] ready = new boolean[8 * 8 * 8]; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < ready.length; i++) { p.set((sx + (i >> 6) << 4) + 8, (sy + (i >> 3 & 7) << 4) + 8, (sz + (i & 7) << 4) + 8); ready[i] = level.isInsideBuildHeight(p) && mc.levelRenderer.isSectionCompiledAndVisible(p, 2500L); }
        Malla m = mesh; Marco f = at; double[] w = new double[3];
        for (int i = 0; i < m.n; i++) { int k = i * 7; double nx = m.c[k + 4], ny = m.c[k + 5], nz = m.c[k + 6], l = Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-9, back = .3 / l; world(f, m.c[k] - nx * back, m.c[k + 1] - ny * back, m.c[k + 2] - nz * back, w);
            int a = (Mth.floor(w[0]) >> 4) - sx, b = (Mth.floor(w[1]) >> 4) - sy, c = (Mth.floor(w[2]) >> 4) - sz; if (a < 0 || b < 0 || c < 0 || a > 7 || b > 7 || c > 7 || ready[a << 6 | b << 3 | c]) continue;
            Lote to = m.clear[i] ? clear : solid; for (int j = 0; j < 4; j++) { int o = i * 24 + j * 6; world(f, m.v[o], m.v[o + 1], m.v[o + 2], w);
                // apenas mas cerca del ojo: en pantalla cae igual y no parpadea contra lo que va apareciendo
                to.add(eye.x + (w[0] - eye.x) * .998 - s.x, eye.y + (w[1] - eye.y) * .998 - s.y, eye.z + (w[2] - eye.z) * .998 - s.z, PortalRenderer.shade(m.color[i], m.v[o + 5]), m.v[o + 3], m.v[o + 4], OverlayTexture.NO_OVERLAY, m.light[i], 0, 1, 0); } }
        if (age > 5 && solid.n == 0) { done = true; return; }
        PortalRenderer.send(out, 0, pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), solid); PortalRenderer.send(out, 7, pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), clear);
        for (Map.Entry<Integer, Lado.Doble> d : side.beings.entrySet()) { Entity e = d.getValue().e; if (e == null || d.getValue().real || seen(mc, level.getEntity(d.getKey())) || !Lado.ok(e)) continue;
            try { Vec3 q = e.getPosition(s.partial); EntityRenderState es = dispatcher.extractEntity(e, s.partial); es.lightCoords = photo.light(Mth.floor(q.x) - photo.ox, Mth.floor(q.y + .5) - photo.oy, Mth.floor(q.z) - photo.oz); es.shadowPieces.clear(); es.nameTag = null; dispatcher.submit(es, camera, q.x - s.x, q.y - s.y, q.z - s.z, pose, out); } catch (RuntimeException | LinkageError ex) { Lado.broken(e, ex); } }
        for (var e : side.boxes) { BlockPos b = e.getBlockPos(); int a = (b.getX() >> 4) - sx, g = (b.getY() >> 4) - sy, c = (b.getZ() >> 4) - sz; if (a < 0 || g < 0 || c < 0 || a > 7 || g > 7 || c > 7 || ready[a << 6 | g << 3 | c]) continue;
            pose.pushPose(); pose.translate(b.getX() - s.x, b.getY() - s.y, b.getZ() - s.z); try { PortalRenderer.box(e, s.partial, camera, pose, out, photo.light(b.getX() - photo.ox, b.getY() - photo.oy, b.getZ() - photo.oz)); } catch (RuntimeException | LinkageError ignored) { } pose.popPose(); }
    }
    /** El juego no dibuja un animal que ya llego hasta que aparece el pedazo de terreno en que esta. */
    private static boolean seen(Minecraft mc, Entity e) { return e != null && mc.levelRenderer.isSectionCompiledAndVisible(e.blockPosition(), 750L); }
    private static void world(Marco f, double x, double y, double z, double[] w) { x = -x; z = -z; w[0] = f.cx + f.r.x * x + f.u.x * y + f.n.x * z; w[1] = f.cy + f.r.y * x + f.u.y * y + f.n.y * z; w[2] = f.cz + f.r.z * x + f.u.z * y + f.n.z * z; }
}
