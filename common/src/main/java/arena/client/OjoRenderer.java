package arena.client;

import static arena.client.Dibujo.*;
import arena.Ojo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class OjoRenderer extends Base<Ojo> {
    public OjoRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Ojo o, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = o.duenio(); if (j != null && ArenaClient.mirando()) return; float h = suave(o.hay(pt)); if (h < .02F) return; Vec3 c = cero.add(0, .25, 0), q = c; if (j != null) { Vec3 a = punta(j, pt); q = a.lerp(c, h); chorro(p, out, cero, a, q, .3F, .035F, .05F, 0, 1, edad, luz, .2F); }
        p.pushPose(); p.translate(q.x - cero.x, q.y - cero.y, q.z - cero.z); float e = .8F * h; p.scale(e, e, e); p.pushPose(); p.mulPose(giro(0, edad * 3, 0)); Malla.de("gema").dibujar(p, out, arena(), LightCoordsUtil.FULL_BRIGHT); p.popPose();
        for (int k = 0; k < 3; k++) { p.pushPose(); p.mulPose(giro(50 * k + 20 + edad * (2 + k), edad * (k - 1) * 2, 35 * k)); Malla.de("anillo" + (k + 1)).dibujar(p, out, arena(), luz); p.popPose(); } p.popPose();
    }
}
