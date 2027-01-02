package novia.core;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** El cuerpo de Agostina: una malla que se dobla con huesos. La arma herramientas/cuerpo.py. Las medidas son en pixeles de Minecraft, con el frente hacia +z. */
public final class Figura {
    public static final int TORSO = 0, CABEZA = 1, MECHON_D = 2, MECHON_I = 3, PELO_ATRAS = 4, BRAZO_D = 5, ANTEBRAZO_D = 6, FLOR = 7, BRAZO_I = 8, ANTEBRAZO_I = 9, PIERNA_D = 10, CANILLA_D = 11, PIERNA_I = 12, CANILLA_I = 13, CUANTOS = 14;
    private static final int[] PADRE = {-1, TORSO, CABEZA, CABEZA, CABEZA, TORSO, BRAZO_D, ANTEBRAZO_D, TORSO, BRAZO_I, -1, PIERNA_D, -1, PIERNA_I};
    private static final float[][] EJE = {{0, 16.2F, 0}, {0, 26, -.3F}, {-2.3F, 28.6F, 1}, {2.3F, 28.6F, 1}, {0, 28.6F, -1.2F}, {-2.25F, 24.5F, -.3F}, {-4.69F, 19.55F, -.3F}, {-6.88F, 14.7F, .2F}, {2.25F, 24.5F, -.3F}, {4.69F, 19.55F, -.3F}, {-1.7F, 15.6F, -.2F}, {-1.3F, 8.45F, .3F}, {1.7F, 15.6F, -.2F}, {1.3F, 8.45F, .3F}};
    /** El modelo viene con los brazos abiertos y las piernas juntas: esto lo acomoda. */ private static final float[] CIERRA = {0, 0, 0, 0, 0, .2F, 0, 0, -.2F, 0, -.05F, 0, .05F, 0};
    /** Lo que mide, en bloques, y cuanto ocupa un pixel del modelo. */ public static final float ALTO = 2.5F, ESCALA = ALTO / 31.92F;
    private static final float CARA = 224 / 1536F;
    public interface Salida { void punto(float x, float y, float z, float u, float v, float nx, float ny, float nz); }
    private final int n; private final float[] p, nn, uv; private final byte[] h, w, cara, ropa; private final char[] tri; private final float[] q, m;
    public Figura(InputStream en) throws IOException {
        try (DataInputStream e = new DataInputStream(new java.io.BufferedInputStream(en, 1 << 16))) {
            n = e.readInt(); int t = e.readInt(); p = new float[n * 3]; for (int i = 0; i < p.length; i++) p[i] = e.readFloat(); nn = new float[n * 3]; for (int i = 0; i < nn.length; i++) nn[i] = e.readByte() / 127F; uv = new float[n * 2]; for (int i = 0; i < uv.length; i++) uv[i] = e.readFloat();
            h = new byte[n * 3]; e.readFully(h); w = new byte[n * 3]; e.readFully(w); cara = new byte[n]; e.readFully(cara); tri = new char[t * 3]; for (int i = 0; i < tri.length; i++) tri[i] = e.readChar(); ropa = new byte[t]; e.readFully(ropa); q = new float[n * 3]; m = new float[n * 3];
        }
    }
    /** Donde queda cada hueso en esta pose. */
    public static Mat[] huesos(Mat base, Pose p) {
        Mat r = base.copia().escala(ESCALA).mover(p.x, p.y, p.z).girar(0, p.giro, 0); if (p.ladea != 0 || p.vuelca != 0) r.girar(p.vuelca, 0, p.ladea); Mat[] m = new Mat[CUANTOS];
        for (int i = 0; i < CUANTOS; i++) { Mat q = (PADRE[i] < 0 ? r : m[PADRE[i]]).copia(); float[] e = EJE[i]; q.mover(e[0], e[1], e[2]).girar(p.r[i][0], p.r[i][1], p.r[i][2]); if (CIERRA[i] != 0) q.girar(0, 0, CIERRA[i]); m[i] = q.mover(-e[0], -e[1], -e[2]); } return m;
    }
    /** Dobla la malla y manda cada triangulo como un cuadrado con dos puntas juntas. Se dibuja de a una por vez. */
    public synchronized void dibujar(Salida s, Mat base, Pose p, int ropa) {
        Mat[] k = huesos(base, p); float e = 1 / (ESCALA * (float) Math.sqrt(base.a * base.a + base.d * base.d + base.g * base.g));
        for (int i = 0, a = 0; i < n; i++, a += 3) {
            float x = this.p[a], y = this.p[a + 1], z = this.p[a + 2], u = nn[a], v = nn[a + 1], o = nn[a + 2], X = 0, Y = 0, Z = 0, U = 0, V = 0, O = 0;
            for (int j = 0; j < 3; j++) { int g = w[a + j] & 255; if (g == 0) continue; float f = g / 255F; Mat t = k[h[a + j]]; X += f * (t.a * x + t.b * y + t.c * z + t.x); Y += f * (t.d * x + t.e * y + t.f * z + t.y); Z += f * (t.g * x + t.h * y + t.i * z + t.z); U += f * (t.a * u + t.b * v + t.c * o); V += f * (t.d * u + t.e * v + t.f * o); O += f * (t.g * u + t.h * v + t.i * o); }
            q[a] = X; q[a + 1] = Y; q[a + 2] = Z; m[a] = U * e; m[a + 1] = V * e; m[a + 2] = O * e;
        }
        int quiere = 1 << ropa | (p.flor ? 64 : 0); float du = p.cara * CARA;
        for (int i = 0; i < this.ropa.length; i++) { if ((this.ropa[i] & quiere) == 0) continue; int a = tri[i * 3], b = tri[i * 3 + 1], c = tri[i * 3 + 2]; uno(s, a, du); uno(s, b, du); uno(s, c, du); uno(s, c, du); }
    }
    private void uno(Salida s, int i, float du) { int a = i * 3; s.punto(q[a], q[a + 1], q[a + 2], uv[i * 2] + (cara[i] != 0 ? du : 0), uv[i * 2 + 1], m[a], m[a + 1], m[a + 2]); }
}
