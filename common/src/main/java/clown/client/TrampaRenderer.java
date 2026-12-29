package clown.client;

import clown.Trampa;
import clown.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;

/** La caja que atrapa mobs, con sus espadas de luz. */
public class TrampaRenderer extends Base<Trampa> {
    public TrampaRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override void dibujar(Trampa r, float pt, int luz, float edad, Vec3 cero, PoseStack p, SubmitNodeCollector out) {
        float t = r.edad + pt, w = r.ancho(), h = r.alto(); boolean rota = r.termino(); p.pushPose(); p.scale(w / 3, h / 3, w / 3);
        if (rota) Dibujo.rota(p, out, Curva.lin(Math.max(0, r.rota) + pt, 0, Trampa.FIN - Trampa.ROMPE), h / 3, luz);
        else { float s = .35F * Curva.tramo(t, 18, 21) * (1 - Curva.tramo(t, Trampa.MATA, Trampa.MATA + 3)) + (t > Trampa.MATA ? .7F * (1 - Curva.lin(t, Trampa.MATA, Trampa.ROMPE)) : 0); Dibujo.caja(p, out, Curva.lin(t, 0, Trampa.ARMA), 0, s, edad, luz); }
        p.popPose(); if (rota && r.edad < Trampa.MATA) return; float va = rota ? 1 - Curva.lin(Math.max(0, r.rota) + pt, 0, 9) : 1; if (va <= .01F) return;
        for (int k = 0; k < Rata.ESPADAS; k++) {
            float ap = Curva.rebote(t, Trampa.APUNTA + k * .5F, Trampa.APUNTA + 7 + k * .5F) * va; if (ap < .02F) continue; float c = Trampa.CLAVA + k * Trampa.PASO, mete = Curva.tramo(t, c, c + 2.6F) - .16F * Curva.tramo(t, c - 3, c) * (1 - Curva.tramo(t, c, c + 1)); Mat m = Rata.clavada(k, mete, w, h); m.escala(ap, ap, .3F + .7F * ap); Dibujo.luz(p, out, m);
        }
    }
}
