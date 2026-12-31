package arsenal.nucleo;

import static arsenal.nucleo.Giro.*;

/**
 * Como se agarra el arma con el cuerpo: el torso de perfil, el brazo derecho a la empunadura y el izquierdo adelante.
 * Los dos brazos van siempre rectos. Medidas en pixeles del modelo del jugador: abajo +y, el frente -z, la derecha del jugador -x.
 */
public final class Postura {
    public static final class Datos {
        public Arma arma; public boolean zurdo, ojos;
        /** Hacia donde mira la cabeza, en radianes; cuanto la tiene levantada, si corre, si esta moviendo la bomba, si carga, y el golpe del tiro. De 0 a 1. */
        public float baja, gira, alza, corre, bomba, recarga, recula;
    }
    /** Entra: el torso, el cuello y los hombros (derecho e izquierdo). */
    public final Giro torso = new Giro(); public final float[] cuello = new float[3], hombroD = new float[3], hombroI = new float[3];
    // ---- sale, ademas de torso y hombros
    public final Giro brazoD = new Giro(), brazoI = new Giro(); public float estiraD = 1, estiraI = 1; public Tr arma = Tr.NADA;

    private static void espejo(Giro g) { g.y = -g.y; g.z = -g.z; }
    private static void espejo(float[] p) { p[0] = -p[0]; }
    private void darVuelta() {
        espejo(torso); espejo(cuello); espejo(hombroD); espejo(hombroI);
        for (int i = 0; i < 3; i++) { float c = hombroD[i]; hombroD[i] = hombroI[i]; hombroI[i] = c; }
    }

    public void calcular(Datos d) {
        if (d.zurdo) darVuelta();
        float alza = suave(d.alza), corre = suave(d.corre) * (1 - alza), gira = d.zurdo ? -d.gira : d.gira, listo = 1 - alza;
        gira = limitar(gira, -1.2F, 1.2F);
        // el torso se pone de perfil
        Giro nuevo = new Giro().por(torso, new Giro().euler(0, d.arma.perfil * RAD * (d.ojos ? .42F - .20F * corre : .45F + .55F * alza - .2F * corre) + gira * .45F, 0)), inv = new Giro().inverso(torso); float[] p = new float[3];
        for (float[] h : new float[][]{hombroD, hombroI}) { inv.girar(h[0] - cuello[0], h[1] - cuello[1], h[2] - cuello[2], p); nuevo.girar(p[0], p[1], p[2], p); for (int i = 0; i < 3; i++) h[i] = cuello[i] + p[i]; }
        // hacia donde apunta
        float baja = d.baja; if (d.ojos) baja = Math.min(baja * mezcla(.42F, .60F, alza), .85F);
        float ab = mezcla(baja, baja * .55F + .40F, listo), ag = mezcla(gira, gira * .6F - .42F, listo); ab = mezcla(ab, .62F, corre); ag = mezcla(ag, -.95F, corre);
        Giro a = new Giro().euler(ab, ag, 0); float atras = d.recula * 1.3F;
        if (d.ojos) a.girar(3.4F, 3.6F, -8.6F + atras, p); else a.girar(2.4F, 2.6F + .4F * listo, -8.2F + atras, p); float gx = hombroD[0] + p[0], gy = hombroD[1] + p[1], gz = hombroD[2] + p[2];
        Giro r = new Giro().por(a, new Giro().euler(d.recula * .06F, 0, (float) Math.PI)); float k = d.arma.px; float[] q = d.arma.agarreD; r.girar(q[0] * k, q[1] * k, q[2] * k, p);
        arma = new Tr(gx - p[0], gy - p[1], gz - p[2], r, k);
        // las manos
        estiraD = brazo(torso, nuevo, hombroD, gx, gy, gz, brazoD);
        float[] i = d.arma.agarreI, c = d.arma.cargador; float w = suave(sin(d.recarga * 3.1416F) * 1.6F), baj = Math.abs(sin(d.recarga * 3.1416F * 3)) * w;
        float[] m = arma.punto(mezcla(i[0], c[0], w), mezcla(i[1], c[1], w) - baj * .5F, mezcla(i[2], c[2], w) + d.bomba * .62F);
        estiraI = brazo(torso, nuevo, hombroI, m[0], m[1], m[2], brazoI);
        torso.poner(nuevo);
        if (d.zurdo) { darVuelta(); espejo(brazoD); espejo(brazoI); Giro x = new Giro().poner(brazoD); brazoD.poner(brazoI); brazoI.poner(x); float e = estiraD; estiraD = estiraI; estiraI = e; arma = arma.espejo(); }
    }
    /** Apunta el brazo recto a un lugar. Devuelve cuanto se estira para llegar. */
    private static float brazo(Giro antes, Giro torso, float[] h, float x, float y, float z, Giro o) {
        float dx = x - h[0], dy = y - h[1], dz = z - h[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-4F; dx /= l; dy /= l; dz /= l;
        float[] b = new float[3]; torso.girar(0, 1, 0, b); float cx = b[1] * dz - b[2] * dy, cy = b[2] * dx - b[0] * dz, cz = b[0] * dy - b[1] * dx, w = 1 + b[0] * dx + b[1] * dy + b[2] * dz, n = (float) Math.sqrt(cx * cx + cy * cy + cz * cz + w * w);
        Giro g = n < 1e-3F ? new Giro() : new Giro().poner(cx / n, cy / n, cz / n, w / n); o.por(g, torso); return limitar((l + 1) / 10, .8F, 1.32F);
    }
    /** Con las manos ocupadas (trepando, nadando, cubriendose) el arma va cruzada en la espalda, con el cano para abajo. */
    public static Tr espalda(Arma a, Tr torso) {
        float s = sin(.62F), c = cos(.62F), k = a.px * .92F; Giro g = new Giro().ejes(0, 0, 1, -c, s, 0, -s, -c, 0); return torso.por(new Tr(-.6F, 8.4F, 3.1F, g, k)).por(Tr.en(0, -.22F, a == Arma.AK12 ? .45F : .95F));
    }
    /** Colgando de una sola mano. El brazo lo mueve otro; el arma lo sigue. */
    public static Tr colgada(Arma a, Tr brazo, boolean zurdo) {
        float k = a.px; float[] q = a.agarreD; Tr g = brazo.por(Tr.en(zurdo ? 1 : -1, 9, -.5F)).por(new Tr(0, 0, 0, new Giro().por(new Giro().euler(.95F, 0, 0), new Giro().euler(0, 0, (float) Math.PI)), k)); return g.por(Tr.en(-q[0], -q[1], -q[2]));
    }
}
