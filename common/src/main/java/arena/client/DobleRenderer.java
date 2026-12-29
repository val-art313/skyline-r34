package arena.client;

import static arena.client.Dibujo.*;
import arena.Doble;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** El jugador hecho de arena: su propia skin sobre un cuerpo redondeado, con una capa de granos. */
public class DobleRenderer extends Base<Doble> {
    public DobleRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .5F; }
    @Override void dibujar(Doble d, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        if (!(d.duenio() instanceof AbstractClientPlayer j)) return; float hay = d.hay(pt), cre = tramo(hay, .25F, 1); if (hay < .999F) chorro(p, out, cero, punta(j, pt), cero.add(0, .2 + cre * .8, 0), .7F, .06F, .28F, tramo(hay, .85F, 1), tramo(hay, 0, .35F), edad, luz, .4F); if (cre < .02F) return;
        var skin = j.getSkin(); var piel = RenderTypes.entityCutoutCull(skin.body().texturePath()); var grano = RenderTypes.entityCutoutCull(CHORRO); String f = skin.model() == PlayerModelType.SLIM ? "fino" : "ancho";
        float cuerpo = Mth.rotLerp(pt, d.yBodyRotO, d.yBodyRot), mira = Mth.wrapDegrees(Mth.rotLerp(pt, d.yHeadRotO, d.yHeadRot) - cuerpo), arr = d.getXRot(pt), w = d.walkAnimation.position(pt) * .6662F, v = Math.min(1, d.walkAnimation.speed(pt)), at = d.getSwingAnimation(pt), gol = (float) Math.sin(at * Math.PI), res = (float) Math.sin(edad * .067F) * 3;
        p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(180 - cuerpo) + (1 - cre) * 3)); float a = .9375F * (.4F + .6F * cre); p.scale(-a, -.9375F * cre, a); p.translate(0, -1.501F, 0);
        pieza(p, out, "c_cabeza", 0, 0, 0, arr, mira, 0, luz, piel, grano); pieza(p, out, "c_cuerpo", 0, 0, 0, 0, gol * 12, 0, luz, piel, grano); float o = (float) Math.toDegrees(Math.cos(w) * v);
        pieza(p, out, "c_brazo_d_" + f, -5, 2, 0, -o - gol * 95, 0, 3 + res, luz, piel, grano); pieza(p, out, "c_brazo_i_" + f, 5, 2, 0, o, 0, -3 - res, luz, piel, grano); pieza(p, out, "c_pierna_d", -1.9F, 12, 0, o * 1.3F, 0, 0, luz, piel, grano); pieza(p, out, "c_pierna_i", 1.9F, 12, 0, -o * 1.3F, 0, 0, luz, piel, grano); p.popPose();
    }
    private static void pieza(PoseStack p, SubmitNodeCollector out, String n, float x, float y, float z, float gx, float gy, float gz, int luz, net.minecraft.client.renderer.rendertype.RenderType piel, net.minecraft.client.renderer.rendertype.RenderType grano) { p.pushPose(); p.translate(x / 16, y / 16, z / 16); p.mulPose(giro(gx, gy, gz)); Malla m = Malla.de(n); m.dibujar(p, out, piel, luz, 0xFFD9A0, 1, false, null); p.scale(1.025F, 1.012F, 1.025F); m.dibujar(p, out, grano, luz, 0xFFFFFF, 2.3F, false, (k, v) -> (k * 2654435761L >>> 5 & 7) < 3); p.popPose(); }
}
