package clown.client;

import clown.Nucleo;
import clown.core.Curva;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** La caja de payaso del jugador: 3x3x3 bloques. */
public class NucleoRenderer extends Base<Nucleo> {
    public NucleoRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Nucleo m, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        Player j = m.duenio(); boolean c = m.caja(); if (j == null || !c && m.rompe < 0 || m.lugar == null) return; Vec3 q = m.lugar; p.pushPose(); p.translate(q.x - cero.x, q.y - cero.y, q.z - cero.z);
        if (c) Dibujo.caja(p, out, Curva.lin(m.arma + pt, 0, Nucleo.ARMA), 0, m.sacude > 0 ? (m.sacude - pt) / 8F * .55F : 0, edad, luz); else Dibujo.rota(p, out, Curva.lin(m.rompe + pt, 0, Nucleo.ROMPE), 1, luz); p.popPose();
    }
}
