package novia.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** El cuerpo de Agostina: cajas como las de Minecraft, colgadas de huesos. Las medidas salen de figura.txt. */
public final class Figura {
    public static final int TORSO = 0, CABEZA = 1, MECHON_D = 2, MECHON_I = 3, PELO_ATRAS = 4, BRAZO_D = 5, ANTEBRAZO_D = 6, FLOR = 7, BRAZO_I = 8, ANTEBRAZO_I = 9, PIERNA_D = 10, CANILLA_D = 11, PIERNA_I = 12, CANILLA_I = 13, CUANTOS = 14;
    private static final List<String> NOMBRES = List.of("torso", "cabeza", "mechon_d", "mechon_i", "pelo_atras", "brazo_d", "antebrazo_d", "flor", "brazo_i", "antebrazo_i", "pierna_d", "canilla_d", "pierna_i", "canilla_i");
    private static final int[] PADRE = {-1, TORSO, CABEZA, CABEZA, CABEZA, TORSO, BRAZO_D, ANTEBRAZO_D, TORSO, BRAZO_I, -1, PIERNA_D, -1, PIERNA_I};
    private static final float[][] EJE = {{0, 12, 0}, {0, 24, 0}, {-4.5F, 31.5F, .8F}, {4.5F, 31.5F, .8F}, {0, 31.5F, -3}, {-5, 22.5F, 0}, {-5.5F, 18, 0}, {-5.5F, 12, 1}, {5, 22.5F, 0}, {5.5F, 18, 0}, {-2, 12, 0}, {-2, 6, 0}, {2, 12, 0}, {2, 6, 0}};
    /** Un pixel de Minecraft en bloques: mide casi lo mismo que el jugador, un poquito menos. */ private static final float T = 1024; public static final float ESCALA = .0545F, ALTO = 32.5F * ESCALA;
    public interface Salida { void punto(float x, float y, float z, float u, float v, float nx, float ny, float nz); }
    /** Un lado de una caja: cuatro esquinas (x, y, z, u, v) y hacia donde mira. */
    private record Lado(int hueso, boolean rostro, float[] p, float nx, float ny, float nz) { }
    private final List<Lado> lados = new ArrayList<>(); private final float caras;
    public Figura(InputStream en) throws IOException {
        float ca = 0; try (BufferedReader r = new BufferedReader(new InputStreamReader(en, StandardCharsets.UTF_8))) {
            for (String l; (l = r.readLine()) != null; ) {
                if (l.isBlank() || l.startsWith("#")) continue; String[] s = l.trim().split(" +"); if (s[0].equals("caras")) { ca = Float.parseFloat(s[1]); continue; }
                int h = NOMBRES.indexOf(s[1]); if (h < 0) throw new IOException("hueso " + s[1]); float[] n = new float[11]; for (int i = 0; i < 11; i++) n[i] = Float.parseFloat(s[i + 2]); caja(h, s[0].equals("cabeza"), n);
            }
        }
        caras = ca / T;
    }
    /** La forma del cuerpo: la cintura mas fina que los hombros, y los brazos que se afinan hasta la muñeca. Devuelve cuanto se angosta a esa altura. */
    private static float forma(int h, float y) {
        if (h == TORSO) return y > 21.5F || y < 11.9F ? 1 : 1 - .125F * (float) Math.exp(-Math.pow((y - 16.6F) / 2.7F, 2)); if (h == BRAZO_D || h == BRAZO_I) return y > 23 ? .93F : 1 - .008F * (24 - y); if (h == ANTEBRAZO_D || h == ANTEBRAZO_I) return .952F - .019F * (18 - y); return 1;
    }
    private static final float[] TIRAS = {21.5F, 20, 18.6F, 17.3F, 16, 14.6F, 13.2F, 11.9F};
    private void caja(int h, boolean cabeza, float[] n) {
        float x = n[0], y = n[1], z = n[2], X = n[3], Y = n[4], Z = n[5], w = n[6], a = n[7], d = n[8], u = n[9], v = n[10];
        lado(h, false, u, v + d, d, a, x, Y, z, x, Y, Z, x, y, Z, x, y, z, -1, 0, 0); lado(h, cabeza, u + d, v + d, w, a, x, Y, Z, X, Y, Z, X, y, Z, x, y, Z, 0, 0, 1);
        lado(h, false, u + d + w, v + d, d, a, X, Y, Z, X, Y, z, X, y, z, X, y, Z, 1, 0, 0); lado(h, false, u + 2 * d + w, v + d, w, a, X, Y, z, x, Y, z, x, y, z, X, y, z, 0, 0, -1);
        lado(h, false, u + d, v, w, d, x, Y, z, X, Y, z, X, Y, Z, x, Y, Z, 0, 1, 0); lado(h, false, u + d + w, v, w, d, x, y, z, X, y, z, X, y, Z, x, y, Z, 0, -1, 0);
    }
    /** Esquinas: arriba izquierda, arriba derecha, abajo derecha, abajo izquierda, como se ve la textura. */
    private void lado(int h, boolean rostro, float u, float v, float w, float a, float... q) {
        float arriba = q[1], abajo = q[7]; if (h == TORSO && q[13] == 0 && arriba > 21.5F && abajo < 13) { // parte el torso en tiras para poder darle forma
            float de = arriba; for (int i = 0; i <= TIRAS.length; i++) { float a2 = i < TIRAS.length ? Math.max(TIRAS[i], abajo) : abajo; if (de - a2 < .01F) continue; float[] r = q.clone(); r[1] = r[4] = de; r[7] = r[10] = a2; cuatro(h, false, u, v + (arriba - de) / (arriba - abajo) * a, w, (de - a2) / (arriba - abajo) * a, r); de = a2; } return;
        }
        cuatro(h, rostro, u, v, w, a, q);
    }
    private void cuatro(int h, boolean rostro, float u, float v, float w, float a, float[] q) {
        float e = .03F; float[][] t = {{u + e, v + e}, {u + w - e, v + e}, {u + w - e, v + a - e}, {u + e, v + a - e}}; float[] p = new float[20]; boolean abajo = q[13] < 0; float cx = h == BRAZO_D || h == ANTEBRAZO_D ? -5.5F : h == BRAZO_I || h == ANTEBRAZO_I ? 5.5F : 0;
        for (int i = 0; i < 4; i++) { int k = abajo ? i : 3 - i; /* en sentido contrario a las agujas */ float f = forma(h, q[k * 3 + 1]); p[i * 5] = cx + (q[k * 3] - cx) * f; p[i * 5 + 1] = q[k * 3 + 1]; p[i * 5 + 2] = q[k * 3 + 2] * (h == TORSO ? .5F + f * .5F : f); p[i * 5 + 3] = (rostro ? (k == 1 || k == 2 ? 63.98F : .02F) : t[k][0]) / T; p[i * 5 + 4] = (rostro ? (k >= 2 ? 63.98F : .02F) : t[k][1]) / T; }
        lados.add(new Lado(h, rostro, p, q[12], q[13], q[14]));
    }
    /** Donde queda cada hueso en esta pose. */
    public static Mat[] huesos(Mat base, Pose p) {
        Mat r = base.copia().escala(ESCALA).mover(p.x, p.y, p.z).girar(0, p.giro, 0); if (p.ladea != 0 || p.vuelca != 0) r.girar(p.vuelca, 0, p.ladea); Mat[] m = new Mat[CUANTOS];
        for (int i = 0; i < CUANTOS; i++) { Mat q = (PADRE[i] < 0 ? r : m[PADRE[i]]).copia(); float[] e = EJE[i]; m[i] = q.mover(e[0], e[1], e[2]).girar(p.r[i][0], p.r[i][1], p.r[i][2]).mover(-e[0], -e[1], -e[2]); } return m;
    }
    public void dibujar(Salida s, Mat base, Pose p) {
        Mat[] m = huesos(base, p); float du = p.cara * 64 / T;
        for (Lado l : lados) {
            if (l.hueso == FLOR && !p.flor) continue; Mat k = m[l.hueso]; float e = 1 / (ESCALA * largo(base)), nx = (k.a * l.nx + k.b * l.ny + k.c * l.nz) * e, ny = (k.d * l.nx + k.e * l.ny + k.f * l.nz) * e, nz = (k.g * l.nx + k.h * l.ny + k.i * l.nz) * e; float[] q = l.p;
            for (int i = 0; i < 20; i += 5) { float x = q[i], y = q[i + 1], z = q[i + 2]; s.punto(k.a * x + k.b * y + k.c * z + k.x, k.d * x + k.e * y + k.f * z + k.y, k.g * x + k.h * y + k.i * z + k.z, q[i + 3] + (l.rostro ? du : 0), q[i + 4] + (l.rostro ? caras : 0), nx, ny, nz); }
        }
    }
    private static float largo(Mat m) { return (float) Math.sqrt(m.a * m.a + m.d * m.d + m.g * m.g); }
}
