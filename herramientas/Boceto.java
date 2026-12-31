import arsenal.nucleo.*;
import java.io.*;
import java.util.*;

/** Dibuja sin el juego: saca los triangulos de cada escena para mirarlos con boceto.py. */
public final class Boceto {
    static DataOutputStream o; static List<float[]> tri = new ArrayList<>();
    static void cara(float[] a, float[] b, float[] c, float u0, float v0, float u1, float v1, float u2, float v2, int tex) { tri.add(new float[]{a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], u0, v0, u1, v1, u2, v2, tex}); }
    static void pieza(Modelo m, int p, Tr t, int tex, boolean espejo) {
        float[] v = m.caras[p]; for (int i = 0; i < v.length; i += Modelo.POR_CARA) { float[][] q = new float[4][]; for (int k = 0; k < 4; k++) { int j = i + 3 + k * 5; q[k] = t.punto(espejo ? -v[j] : v[j], v[j + 1], v[j + 2]); } int j = i + 3; cara(q[0], q[1], q[2], v[j + 3], v[j + 4], v[j + 8], v[j + 9], v[j + 13], v[j + 14], tex); cara(q[0], q[2], q[3], v[j + 3], v[j + 4], v[j + 13], v[j + 14], v[j + 18], v[j + 19], tex); }
    }
    static final int[][] C = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
    static void caja(Tr t, float x0, float x1, float y0, float y1, float z0, float z1, float sx, float sy, float sz, int tex) {
        float[][] p = new float[8][]; for (int i = 0; i < 8; i++) p[i] = t.punto(((i & 4) == 0 ? x0 : x1) * sx, ((i & 2) == 0 ? y0 : y1) * sy, ((i & 1) == 0 ? z0 : z1) * sz);
        for (int[] c : C) { cara(p[c[0]], p[c[1]], p[c[2]], 0, 0, 0, 0, 0, 0, tex); cara(p[c[0]], p[c[2]], p[c[3]], 0, 0, 0, 0, 0, 0, tex); }
    }
    static void fin(String n) throws IOException { o.writeUTF(n); o.writeInt(tri.size()); for (float[] t : tri) for (float f : t) o.writeFloat(f); tri.clear(); }
    static void vista(Vista v) {
        Modelo m = v.arma.modelo(); int tex = v.arma.ordinal(); for (int i = 0; i < m.piezas.length; i++) if (v.seVe(m.piezas[i])) pieza(m, i, v.piezas[i], tex, false);
        brazo(v.manoD, v.arma.largoD); brazo(v.manoI, v.arma.largoI);
    }
    /** El brazo del jugador (4 x 12 x 4) con la mano en el origen y el hombro hacia +z. */
    static void brazo(Tr mano, float largo) { caja(mano, -.15F, .15F, -.15F, .15F, 0, 1, 1, 1, largo, 2); }
    static void corre(Vista v, Vista.Entrada e, float ticks) { for (float k = 0; k < ticks; k += .25F) { e.paso += e.vel * .25F * .6F; v.avanzar(e, .25F); } }
    static void cuerpo(Arma a, float baja, float gira, float alza, float corre, float bomba, float carga, boolean zurdo, boolean ojos) {
        Postura p = new Postura(); Postura.Datos d = new Postura.Datos(); d.arma = a; d.zurdo = zurdo; d.ojos = ojos; d.baja = baja * Giro.RAD; d.gira = gira * Giro.RAD; d.alza = alza; d.corre = corre; d.bomba = bomba; d.recarga = carga;
        p.hombroD[0] = -5; p.hombroD[1] = 2; p.hombroI[0] = 5; p.hombroI[1] = 2; p.calcular(d); Tr base = new Tr(0, 0, 0, new Giro().euler(0, 0, (float) Math.PI), 1 / 17.07F); base = Tr.en(0, 24 / 17.07F, 0).por(base);
        Tr cab = base.por(new Tr(0, 0, 0, new Giro().euler(d.baja, d.gira, 0), 1)); if (!ojos) caja(cab, -4, 4, -8, 0, -4, 4, 1, 1, 1, 2); caja(base.por(new Tr(0, 0, 0, p.torso, 1)), -4, 4, 0, 12, -2, 2, 1, 1, 1, 3);
        caja(base.por(new Tr(p.hombroD[0], p.hombroD[1], p.hombroD[2], p.brazoD, 1)), -3, 1, -2, 10, -2, 2, 1, p.estiraD, 1, 2); caja(base.por(new Tr(p.hombroI[0], p.hombroI[1], p.hombroI[2], p.brazoI, 1)), -1, 3, -2, 10, -2, 2, 1, p.estiraI, 1, 2);
        caja(base.mover(0, 0, 0), -3.9F, .1F, 12, 24, -2, 2, 1, 1, 1, 4); caja(base, -.1F, 3.9F, 12, 24, -2, 2, 1, 1, 1, 4); Modelo m = a.modelo(); for (int i = 0; i < m.piezas.length; i++) if (!m.piezas[i].equals("cartucho2")) pieza(m, i, base.por(p.arma).por(m.piezas[i].equals("bomba") ? Tr.en(0, 0, bomba * .62F) : Tr.NADA), a.ordinal(), zurdo);
        System.out.printf("%s baja %.0f alza %.1f: estira %.2f %.2f%n", a, baja, alza, p.estiraD, p.estiraI);
    }
    public static void main(String[] x) throws IOException {
        o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(x[0])));
        for (Arma a : Arma.values()) {
            Vista v = new Vista(); Vista.Entrada e = new Vista.Entrada(); v.sacar(a); String n = a.id;
            corre(v, e, 6); vista(v); fin("v-" + n + "-sacar-a"); corre(v, e, 7); vista(v); fin("v-" + n + "-sacar-b"); corre(v, e, 40); vista(v); fin("v-" + n + "-quieto");
            v.tiro(); corre(v, e, 1.25F); vista(v); fin("v-" + n + "-tiro"); corre(v, e, 9); vista(v); fin("v-" + n + "-tiro-b"); corre(v, e, 40);
            e.apunta = true; corre(v, e, 20); vista(v); fin("v-" + n + "-mira"); v.tiro(); corre(v, e, 1.25F); vista(v); fin("v-" + n + "-mira-tiro"); e.apunta = false; corre(v, e, 40);
            e.vel = .28F; e.corre = true; corre(v, e, 24); vista(v); fin("v-" + n + "-corre"); e.vel = 0; e.corre = false; corre(v, e, 30);
            v.recargar(); for (int k = 0; k < 6; k++) { corre(v, e, a == Arma.AK12 ? 9 : 13); vista(v); fin("v-" + n + "-carga-" + k); } corre(v, e, 200); v.mirar(); for (int k = 0; k < 4; k++) { corre(v, e, 20); vista(v); fin("v-" + n + "-mirar-" + k); }
            for (float[] q : new float[][]{{0, 0, 1, 0}, {0, 0, 0, 0}, {45, 0, 1, 0}, {-40, 0, 1, 0}, {0, 0, 0, 1}, {70, 0, 0, 0}}) for (int c = 0; c < 2; c++) { cuerpo(a, q[0], q[1], q[2], q[3], 0, 0, false, false); fin((c == 0 ? "f" : "l") + "-" + n + "-" + (int) q[0] + "-" + q[2] + "-" + q[3]); }
            cuerpo(a, 0, 0, 1, 0, 0, 0, true, false); fin("f-" + n + "-zurdo"); cuerpo(a, 0, 0, .3F, 0, 0, .4F, false, false); fin("f-" + n + "-recarga"); for (int w = 0; w < 2; w++) { Tr b = Tr.en(0, 24 / 17.07F, 0).por(new Tr(0, 0, 0, new Giro().euler(0, 0, (float) Math.PI), 1 / 17.07F)); caja(b, -4, 4, -8, 0, -4, 4, 1, 1, 1, 2); caja(b, -4, 4, 0, 12, -2, 2, 1, 1, 1, 3); Tr h = Tr.en(-5, 2, 0); caja(b.por(h), -3, 1, -2, 10, -2, 2, 1, 1, 1, 2); Modelo m = a.modelo(); Tr g = w == 0 ? Postura.espalda(a, Tr.NADA) : Postura.colgada(a, h, false); for (int i = 0; i < m.piezas.length; i++) if (!m.piezas[i].equals("cartucho2")) pieza(m, i, b.por(g), a.ordinal(), false); fin((w == 0 ? "b" : "l") + "-" + n + (w == 0 ? "-espalda" : "-colgada")); }
            cuerpo(a, 55, 0, 0, 0, 0, 0, false, true); fin("o55-" + n); cuerpo(a, 80, 0, 0, 0, 0, 0, false, true); fin("o80-" + n); cuerpo(a, 70, 0, 1, 0, 0, 0, false, true); fin("o70-" + n + "-tira");
        }
        o.writeUTF(""); o.close();
    }
}
