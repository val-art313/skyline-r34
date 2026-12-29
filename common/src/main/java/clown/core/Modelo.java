package clown.core;

import java.io.*;
import java.util.*;

/** Modelo con huesos: cada punto sigue a uno o dos. Se lee de modelos.bin. */
public final class Modelo {
    public String[] nombres; public int[] padre; public float[] piv, p, u; public byte[] n; byte[] a, b, w; public int puntos; public final Map<String, char[]> grupos = new LinkedHashMap<>();
    private static Map<String, Modelo> todos;
    public static synchronized Modelo de(String s) {
        if (todos == null) try (InputStream e = Modelo.class.getResourceAsStream("/assets/clown_stand/malla/modelos.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) { Map<String, Modelo> m = new HashMap<>(); for (int k = d.readInt(); k > 0; k--) { String q = d.readUTF(); m.put(q, new Modelo(d)); } todos = m; } catch (IOException x) { throw new IllegalStateException("faltan los modelos del stand", x); }
        return todos.get(s);
    }
    private Modelo(DataInputStream d) throws IOException {
        int h = d.readInt(); nombres = new String[h]; padre = new int[h]; piv = new float[h * 3]; for (int k = 0; k < h; k++) { nombres[k] = d.readUTF(); padre[k] = d.readInt(); for (int e = 0; e < 3; e++) piv[k * 3 + e] = d.readFloat(); }
        puntos = d.readInt(); p = f(d, puntos * 3); n = b(d, puntos * 3); u = f(d, puntos * 2); a = b(d, puntos); b = b(d, puntos); w = b(d, puntos);
        for (int g = d.readInt(); g > 0; g--) { String s = d.readUTF(); char[] c = new char[d.readInt() * 4]; for (int k = 0; k < c.length; k++) c[k] = d.readChar(); grupos.put(s, c); }
    }
    private static float[] f(DataInputStream d, int n) throws IOException { float[] r = new float[n]; for (int k = 0; k < n; k++) r[k] = d.readFloat(); return r; }
    private static byte[] b(DataInputStream d, int n) throws IOException { byte[] r = new byte[n]; d.readFully(r); return r; }
    public int hueso(String s) { for (int k = 0; k < nombres.length; k++) if (nombres[k].equals(s)) return k; throw new NoSuchElementException(s); }

    /** Giros y corrimientos de cada hueso, en grados y en medidas del modelo. */
    public final class Pose {
        public final float[] r = new float[padre.length * 3], t = new float[padre.length * 3], e = new float[padre.length * 3]; public final Mat[] m = new Mat[padre.length]; public Pose() { Arrays.fill(e, 1); for (int k = 0; k < m.length; k++) m[k] = new Mat(); }
        public Pose g(int h, float x, float y, float z) { r[h * 3] += x; r[h * 3 + 1] += y; r[h * 3 + 2] += z; return this; }
        public Pose t(int h, float x, float y, float z) { t[h * 3] += x; t[h * 3 + 1] += y; t[h * 3 + 2] += z; return this; }
        /** Calcula donde queda cada hueso. */
        public Pose lista(Mat base) { for (int k = 0; k < m.length; k++) { int i = k * 3; m[k].igual(padre[k] < 0 ? base : m[padre[k]]).mueve(piv[i] + t[i], piv[i + 1] + t[i + 1], piv[i + 2] + t[i + 2]).gz(r[i + 2]).gy(r[i + 1]).gx(r[i]).escala(e[i], e[i + 1], e[i + 2]).mueve(-piv[i], -piv[i + 1], -piv[i + 2]); } return this; }
        public Modelo modelo() { return Modelo.this; }
    }
    /** Cambia un punto ya colocado. */ public interface Cambio { void hacer(float[] q, int i); }
    /** Los puntos en su lugar: x, y, z, normal x, y, z de cada uno. */
    public float[] puntos(Pose s, Cambio f) {
        float[] o = new float[puntos * 6];
        for (int k = 0; k < puntos; k++) {
            int i = k * 3, j = k * 6; float x = p[i], y = p[i + 1], z = p[i + 2], nx = n[i], ny = n[i + 1], nz = n[i + 2], q = (w[k] & 255) / 255F; Mat g = s.m[a[k] & 255], h = s.m[b[k] & 255]; float[] c = g.m;
            if (q > 0) { o[j] = g.x(x, y, z) * (1 - q) + h.x(x, y, z) * q; o[j + 1] = g.y(x, y, z) * (1 - q) + h.y(x, y, z) * q; o[j + 2] = g.z(x, y, z) * (1 - q) + h.z(x, y, z) * q; if (q > .5F) c = h.m; } else { o[j] = g.x(x, y, z); o[j + 1] = g.y(x, y, z); o[j + 2] = g.z(x, y, z); }
            float a = c[0] * nx + c[1] * ny + c[2] * nz, b = c[4] * nx + c[5] * ny + c[6] * nz, d = c[8] * nx + c[9] * ny + c[10] * nz, l = 1 / Math.max(1e-6F, (float) Math.sqrt(a * a + b * b + d * d)); o[j + 3] = a * l; o[j + 4] = b * l; o[j + 5] = d * l; if (f != null) f.hacer(o, j);
        }
        return o;
    }
}
