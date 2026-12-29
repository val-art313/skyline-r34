package clown.core;

import static clown.core.Curva.*;

/** Movimientos de la caja de payaso. Mide 3x3x3 a tamanio 1, con el centro del piso en (0,0,0). */
public final class Caja {
    private Caja() { }
    public static final String[] GRUPOS = {"todo", "pompon00", "pompon01", "pompon10", "pompon11"}, ROTOS = {"todo", "pompon0", "pompon1", "pompon2", "pompon3"};
    /** armada: 0 a 1, se arma desde el piso. abre: 0 cerrada, 1 tapas abiertas. tiembla: cuanto se sacude. */
    public static Modelo.Pose armada(float t, float abre, float tiembla, float edad) {
        Modelo o = Modelo.de("caja"); Modelo.Pose s = o.new Pose(); int piso = 0, xm = 1, xp = 2, zm = 3, zp = 4, tm = 5, tp = 6;
        float crece = tramo(t, 0, .16F); s.e[0] = s.e[2] = Math.max(.001F, crece); s.e[1] = 1;
        // cada pared sale acostada del borde del piso y despues se levanta
        int[] par = {zp, xm, zm, xp}; float[] sube = new float[7];
        for (int k = 0; k < 4; k++) {
            int h = par[k]; float ini = .14F + k * .035F, largo = tramo(t, ini, ini + .16F), a = rebote(t, .30F + k * .055F, .66F + k * .055F), g = 90 * (1 - a); sube[h] = a; s.e[h * 3 + 1] = Math.max(.001F, largo);
            if (h == zp) s.g(h, g, 0, 0); else if (h == zm) s.g(h, -g, 0, 0); else if (h == xm) s.g(h, 0, 0, g); else s.g(h, 0, 0, -g);
        }
        // las tapas: al principio dobladas contra su pared, despues se cierran con un golpe
        float c = rebote(t, .74F, .97F), ab = abre * 205, g = (1 - c) * 172 + ab; s.g(tm, 0, 0, Math.min(205, g)); s.g(tp, 0, 0, -Math.min(205, g));
        float ap = tramo(t, .26F, .42F); for (int h : new int[]{tm, tp}) for (int e = 0; e < 3; e++) s.e[h * 3 + e] = Math.max(.001F, ap);
        float golpe = t > .93F && t < 1 ? seno((t - .93F) / .07F * Math.PI) * .04F : 0, q = tiembla;
        Mat b = new Mat().escala(1 + golpe, 1 - golpe * 1.4F, 1 + golpe); if (q > 0) b.gz(seno(edad * 2.3) * 3.2F * q).gx(seno(edad * 1.9 + 1) * 2.6F * q).mueve(0, Math.abs(seno(edad * 2.1)) * .05F * q, 0); return s.lista(b);
    }
    /** Se rompe en pedazos que saltan, caen y rebotan. t: 0 a 1. ex, ey, ez: tamanio, para que los pedazos no salten de mas en una caja chica. */
    public static Modelo.Pose rota(float t, float ey) {
        Modelo o = Modelo.de("pedazos"); Modelo.Pose s = o.new Pose(); float seg = t * 1.45F, k0 = (float) Math.pow(ey, -.45);
        for (int k = 0; k < o.padre.length; k++) {
            int i = k * 3; float x = o.piv[i], y = o.piv[i + 1], z = o.piv[i + 2], a = azar(k * 7 + 1), b = azar(k * 7 + 2), c = azar(k * 7 + 3), d = azar(k * 7 + 4), l = Math.max(.3F, (float) Math.hypot(x, z)), v = (1.0F + 1.7F * a) * k0, dx = x / l * v + (b - .5F) * k0, dz = z / l * v + (c - .5F) * k0, vy = (1.4F + 2.4F * d + y * .55F) * k0, gr = 11 * k0;
            float py = y + vy * seg - gr * seg * seg / 2, piso = .10F, fr = 1; if (py < piso) { float ti = (vy + (float) Math.sqrt(Math.max(0, vy * vy + 2 * gr * (y - piso)))) / gr, r = Math.max(0, seg - ti), vb = Math.min(2.2F * k0, (gr * ti - vy) * .32F); fr = r <= 0 ? 1 : (ti + (seg - ti) * .35F) / seg; py = Math.max(piso, piso + vb * r - gr * r * r / 2); }
            s.t(k, dx * seg * fr, py - y, dz * seg * fr); float gi = Math.min(1, seg * fr) * 330; s.g(k, gi * (a - .5F) * 2, gi * (b - .5F) * 2, gi * (c - .5F) * 2); float q = Math.max(.001F, 1 - tramo(t, .62F + d * .12F, .86F + d * .14F)); s.e[i] = s.e[i + 1] = s.e[i + 2] = q;
        }
        return s.lista(new Mat());
    }
}
