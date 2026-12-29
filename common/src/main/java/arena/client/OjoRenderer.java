package arena.client;

import static arena.client.Dibujo.*;
import arena.Ojo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class OjoRenderer extends Base<Ojo> {
    public OjoRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Ojo o, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = o.duenio(); boolean mio = j == net.minecraft.client.Minecraft.getInstance().player && ArenaClient.mirando(); if (mio && net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson()) return; float h = suave(o.hay(pt)); if (h < .02F) return; Vec3 c = (mio ? ArenaClient.camara().getPosition(pt) : cero).add(0, .25, 0), q = c; if (j != null) { Vec3 a = punta(j, pt); q = a.lerp(c, h); chorro(p, out, cero, a, q, .3F, .035F, .05F, 0, 1, edad, luz, .2F); }
        p.pushPose(); p.translate(q.x - cero.x, q.y - cero.y, q.z - cero.z); float e = .4F * h; if (j != null) p.mulPose(giro(j.getViewXRot(pt), -j.getViewYRot(pt) + (1 - h) * 360, 0)); p.scale(e, e, e); Malla.de("ojo").dibujar(p, out, RenderTypes.entityCutoutCull(OJO), luz); p.popPose();
    }
}
