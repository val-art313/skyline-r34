package garras.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Los cuatro brazos de un jugador, y como se reparten el trabajo: nunca se sueltan todos a la vez. */
public final class Arnes {
    /** Una garra que se acaba de clavar. */ public record Golpe(Vec p, Vec n) { }
    public final Brazo[] b = new Brazo[4]; public final List<Golpe> golpes = new ArrayList<>(); public int sueltas;
    private final Random azar; private int tick, prisa; private Vec pies; /** 0 desplegado, 1 guardado en la espalda. */ public double guardado = 1, guardadoO = 1; public Vec normal = Vec.ARRIBA; private boolean trepaba;
    private final double[] fase = new double[4]; /** Las garras van un poco adelantadas: en el techo mas, para que el jugador las vea. */ private double sube = .22;

    public Arnes(long semilla) { azar = new Random(semilla); for (int i = 0; i < 4; i++) { b[i] = new Brazo(i); fase[i] = azar.nextDouble() * 6.28; } }
    public int agarradas() { int n = 0; for (Brazo a : b) if (a.modo == Brazo.Modo.AGARRE) n++; return n; }
    private int enAire() { int n = 0; for (Brazo a : b) if (a.modo == Brazo.Modo.PASO) n++; return n; }

    /** m: el cuerpo; yaw y pitch: para donde mira; trepa: esta colgado; guardar: brazos adentro. */
    public void tick(Terreno t, Marco m, Vec pos, float yaw, float pitch, boolean trepa, boolean guardar) {
        tick++; golpes.clear(); sueltas = 0; if (pies == null || pies.hasta(pos) > 8) { for (Brazo a : b) a.nacer(m); pies = pos; } Vec v = pos.menos(pies); pies = pos; for (Brazo a : b) a.guardar(); guardadoO = guardado;
        guardado = guardar ? Math.min(1, guardado + 1 / 14.0) : Math.max(0, guardado - 1 / 10.0); double fold = suave(guardado); if (guardar) trepa = false;
        Vec mira = Trepador.mirada(yaw, pitch), frente = Trepador.frente(yaw), centro = pos.mas(0, 1.0, 0); int cual = -1;
        if (trepa) { if (!trepaba) prisa = 14; else if (prisa > 0) prisa--; elegir(t, m, pos, centro, frente, v); } else for (Brazo a : b) if (a.modo != Brazo.Modo.LIBRE) { a.soltar(); sueltas++; } trepaba = trepa;
        for (Brazo a : b) {
            // en reposo flotan a los costados, respirando, y las garras miran lo mismo que el jugador
            double q = tick * .055 + fase[a.i], w = Math.sin(q) * .10 + Math.sin(q * 2.3 + 1) * .04, h = Math.cos(q * .83) * .11 + Math.sin(q * 1.9) * .05; Vec quiere, hacia; double abre = .02 + .16 * Math.sin(q * .7) + .08 * Math.sin(q * 3.1), dobla = .05 + .1 * Math.sin(q * .9 + 2);
            if (a.alto > 0) { quiere = m.punto(a.lado * (1.02 + w), 1.98 + h, .55 + w); hacia = mira.por(.9).mas(m.dir(-a.lado * .18, .02 + h * .8, .3)); }
            else { quiere = m.punto(a.lado * (1.22 + h), .92 + w, .42 + h); hacia = mira.por(.7).mas(m.dir(-a.lado * .1, -.12 + w, .5)); }
            Vec s = Brazo.salida(m, a.lado, a.alto), cerca = Brazo.enchufe(m, a.lado, a.alto).mas(s, .13); if (fold > 0) { quiere = quiere.hacia(cerca, fold); hacia = hacia.por(1 - fold).mas(s, fold * 2); abre = abre * (1 - fold) - .34 * fold; dobla = dobla * (1 - fold) - .25 * fold; }
            if (a.tick(quiere, hacia.unidad(mira), abre, dobla, v, fold > .5 ? .34 : .10)) golpes.add(new Golpe(a.ancla, a.anclaN)); if (fold > .97) { a.p = quiere; a.eje = s; }
            a.ondular(m, t, trepa, largo(a.p.hasta(Brazo.enchufe(m, a.lado, a.alto)), fold));
        }
    }
    static double suave(double k) { return k * k * (3 - 2 * k); }
    static double largo(double dist, double fold) { double l = Math.max(1.75, dist * 1.12 + .55); return Math.max(dist * 1.002, Math.min(Math.max(dist * 1.01, Brazo.MAX), l) * (1 - fold) + (dist + .01) * fold); }

    private void elegir(Terreno t, Marco m, Vec pos, Vec centro, Vec frente, Vec v) {
        Terreno.Contactos c = t.contactos(pos, 4.8); int k = c.mejor(false); if (k < 0) k = c.mejor(true); if (k < 0) return; Vec n = c.dir[k]; normal = normal.hacia(n, .3).unidad(n); n = normal;
        Vec arr = Trepador.subida(n, frente), der = m.der().sobre(n); if (der.largo() < .35) der = arr.cruz(n).por(arr.cruz(n).punto(m.der()) < 0 ? -1 : 1); der = der.unidad(); double dist = Math.max(.6, c.d[k] + .3), rapido = v.largo(); Vec delante = v.sobre(n).por(6.5).tope(1.7);
        sube = .22 + .4 * Math.max(0, -n.y()); Vec[] ideal = new Vec[4]; double peor = 0; int cual = -1, aire = enAire();
        for (Brazo a : b) {
            ideal[a.i] = centro.mas(n, -dist).mas(der, a.lado * .92).mas(arr, a.alto * .98 + sube).mas(delante); Vec e = Brazo.enchufe(m, a.lado, a.alto); double falta;
            if (a.modo == Brazo.Modo.PASO) continue;
            if (a.modo == Brazo.Modo.LIBRE) falta = 5 + a.quieto * .01 + (a.i % 3) * .1;
            else { boolean roto = !t.dentro(a.ancla, .06), lejos = a.p.hasta(e) > Brazo.MAX - .35; Vec d = a.ancla.menos(ideal[a.i]); double err = d.largo();
                // los que quedan atras se mueven antes que los que van adelante
                if (rapido > .03) err -= .35 * Math.max(0, d.punto(v) / rapido); double tope = rapido > .03 ? .95 : a.quieto > 16 ? .75 : 1.3; falta = roto ? 9 : lejos ? 8 : err > tope && a.quieto > 1 ? err : 0; if (roto) { a.soltar(); sueltas++; } }
            if (falta > peor) { peor = falta; cual = a.i; }
        }
        int max = prisa > 0 ? 3 : 2; if (cual < 0 || aire >= max || prisa > 0 && aire > 0 && tick % 2 == 0) return; Brazo a = b[cual];
        if (aire > 0 && prisa == 0 && peor < 5) { for (Brazo o : b) if (o.modo == Brazo.Modo.PASO && o.lado == a.lado && rapido < .22) return; if (agarradas() <= 2 && peor < 8) return; }
        Terreno.Toque q = buscar(t, a, centro, ideal[cual], n, arr, der, dist, Brazo.enchufe(m, a.lado, a.alto), c, k); if (q == null) { if (a.modo == Brazo.Modo.AGARRE && peor >= 8) a.soltar(); a.quieto = -azar.nextInt(4) * 50; return; }
        if (a.modo == Brazo.Modo.AGARRE) { if (peor < 8 && q.p().hasta(a.ancla) < .45) { a.quieto = 0; return; } sueltas++; }
        a.paso(q.p(), q.n(), (rapido > .22 ? 1.45 : rapido > .1 ? 1.15 : .95) * (prisa > 0 ? 1.15 : 1));
    }
    private static final double[][] PRUEBAS = {{1, 1}, {.55, 1.1}, {1.25, .6}, {.45, .4}, {1.2, 1.35}, {.3, 1.5}, {1.6, .2}, {-.15, .8}, {.8, -.3}, {.1, -.8}};
    /** Prueba varios lugares y se queda con el mejor: cerca de donde conviene, al alcance y lejos de las otras garras. */
    private Terreno.Toque buscar(Terreno t, Brazo a, Vec centro, Vec ideal, Vec n, Vec arr, Vec der, double dist, Vec enchufe, Terreno.Contactos c, int k) {
        Terreno.Toque mejor = null; double nota = 1e9; List<Vec> dirs = new ArrayList<>(); Vec corre = ideal.menos(centro.mas(n, -dist).mas(der, a.lado * .92).mas(arr, a.alto * .98 + sube));
        for (double[] w : PRUEBAS) dirs.add(n.por(-dist - .15).mas(der, a.lado * .92 * w[0] + azar.nextGaussian() * .07).mas(arr, a.alto * .98 * w[1] + sube + azar.nextGaussian() * .07).mas(corre));
        for (int j = 0; j < 6; j++) if (j != k && c.dir[j] != null && c.d[j] < 2.6) { Vec o = c.dir[j]; dirs.add(o.por(-c.d[j] - .4).mas(der.sobre(o), a.lado * .5).mas(arr.sobre(o), a.alto * .5)); dirs.add(o.por(-c.d[j] - .4).mas(der.sobre(o), a.lado * .2).mas(n, -.6)); }
        for (Vec d : dirs) { double l = d.largo(); if (l < .1) continue; Terreno.Toque q = t.rayo(centro, d.por(1 / l), Brazo.MAX); if (q == null) continue; double r = q.p().mas(q.n(), Brazo.APOYO).hasta(enchufe); if (r > Brazo.MAX - .6 || t.dentro(q.p().mas(q.n(), Brazo.APOYO), 0)) continue;
            double g = q.p().hasta(ideal) + (r < .5 ? 1 : 0); if (q.n().y() > .7) g += 1.2; for (Brazo o : b) if (o != a && o.ancla != null) { double e = o.ancla.hasta(q.p()); if (e < .55) g += (.55 - e) * 5; } g += borde(t, q) * .5; if (g < nota) { nota = g; mejor = q; } }
        return nota < 4 ? mejor : null;
    }
    /** En el filo de un bloque la garra no apoya bien. */
    private static double borde(Terreno t, Terreno.Toque q) { Vec u = q.n().costado(), w = q.n().cruz(u), p = q.p().mas(q.n(), -.05); int f = 0; for (int i = 0; i < 4; i++) if (!t.dentro(p.mas(i < 2 ? u : w, i % 2 == 0 ? .16 : -.16), 0)) f++; return f; }
}
