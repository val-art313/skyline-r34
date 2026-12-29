package clown.client;

import clown.Sombrero;
import clown.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Solo el sombrero del Clown Rat, con un ojo que llena el hueco. */
public class SombreroRenderer extends Base<Sombrero> {
    public SombreroRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Sombrero o, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Minecraft m = Minecraft.getInstance(); Player j = o.duenio(); boolean mio = j != null && j == m.player && StandClient.mirando(); if (j == m.player && !mio || mio && m.options.getCameraType().isFirstPerson()) return; float h = Curva.suave(o.hay(pt)); if (h < .02F) return;
        Vec3 c = (mio ? StandClient.camara().getPosition(pt) : cero).add(0, .25, 0); p.pushPose(); p.translate(c.x - cero.x, c.y - cero.y, c.z - cero.z); if (j != null) p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-j.getViewYRot(pt))).rotateX((float) Math.toRadians(j.getViewXRot(pt)))); p.scale(h, h, h);
        Dibujo.grupos(p, out, Rata.sombrero(edad, mio ? StandClient.camara().vel : 0), null, luz, "gorro", "ojo"); p.popPose();
    }
}
