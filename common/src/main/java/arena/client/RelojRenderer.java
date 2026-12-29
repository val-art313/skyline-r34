package arena.client;

import static arena.client.Dibujo.*;
import arena.Reloj;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class RelojRenderer extends Base<Reloj> {
    public RelojRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Reloj r, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = r.duenio(); float hay = r.hay(pt), cre = tramo(hay, .3F, 1), ap = suave(Mth.lerp(pt, r.aprietaO, r.aprieta)); if (j != null) { float va = tramo(hay, 0, .5F); chorro(p, out, cero, punta(j, pt), cero.add(0, .15, 0), .8F, .06F, .22F, 0, va, edad, luz, .5F); }
        if (cre < .02F) return; float an = Math.max(.75F, r.ancho() * 1.35F) * 1.25F, al = r.alto() * 1.22F + .15F; p.pushPose(); p.mulPose(new org.joml.Matrix4f().rotateY((1 - cre) * 4 + edad * .03F)); p.scale(an, al * cre, an);
        Malla.de("reloj").dibujar(p, out, arena(), luz, 0xFFFFFF, 1, false, (k, v) -> { float d = (v[1] - .5F) / .3F, q = 1 - .78F * ap * (float) Math.exp(-d * d), w = ap * 2.2F * (v[1] - .5F), c = (float) Math.cos(w), s = (float) Math.sin(w), x = v[0] * q, z = v[2] * q; v[0] = x * c - z * s; v[2] = x * s + z * c; return true; }); p.popPose();
    }
}
