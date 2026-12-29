package clown.client;

import clown.ClownRat;
import clown.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class ClownRatRenderer extends Base<ClownRat> {
    public ClownRatRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .45F; }
    @Override void dibujar(ClownRat r, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        if (r.fase < 0) return; Rata.Estado e = new Rata.Estado(); e.edad = edad; float t = r.faseT + pt; if (r.fase == ClownRat.SALIENDO) e.sale = Math.min(t, Rata.SALE + 6); else if (r.fase == ClownRat.ENTRANDO) e.entra = Math.min(t, Rata.ENTRA);
        else { e.va = Mth.lerp(pt, r.vaO, r.va); e.lado = Mth.lerp(pt, r.ladoO, r.lado); e.arriba = Mth.lerp(pt, r.arribaO, r.arriba); if (r.tira >= 0) { e.t = r.tira + pt; e.golpe = r.cual; } }
        Rata.Figura f = Rata.figura(e); p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-Mth.rotLerp(pt, r.giroO, r.giro)))); if (f.seVe) Dibujo.grupos(p, out, f.pose, f.aprieta, luz, Rata.GRUPOS);
        // los pedazos de la caja siguen cayendo un ratito despues de que sale
        float rota = f.hayCaja ? f.rota : t < 6 ? Curva.lin(t + Rata.SALE, 40, 64) : 1; if (f.hayCaja || rota < 1) { p.pushPose(); if (rota > 0) { p.scale(Rata.CAJA, Rata.CAJA, Rata.CAJA); Dibujo.rota(p, out, rota, Rata.CAJA, luz); } else { p.scale(Rata.CAJA, Rata.CAJA, Rata.CAJA); Dibujo.caja(p, out, f.caja, f.abre, f.tiembla, edad, luz); } p.popPose(); }
        p.popPose();
    }
}
