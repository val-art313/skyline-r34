package arsenal.nucleo;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/** El modelo 3D de un arma con sus animaciones. Derecha +x, arriba +y, el cano hacia -z; 1 = 16 pixeles del modelo original. Lo arma herramientas/hornear.py. */
public final class Modelo {
    /** Cada cuadrado: normal (3) y cuatro veces x y z u v. */
    public static final int POR_CARA = 23;
    public final String[] piezas, manos; public final float[][] caras; public final Map<String, Clip> clips = new LinkedHashMap<>();
    /** Donde esta el cuerpo del arma en reposo. */
    private final Tr reposo;

    /** Una animacion: en cada cuadro el cuerpo, las piezas y las manos (derecha e izquierda). */
    public final class Clip {
        public final float dura; final Tr[][] cuadros;
        Clip(float dura, Tr[][] c) { this.dura = dura; cuadros = c; }
        public void en(float t, Tr[] o) {
            float f = Giro.limitar(t / dura, 0, 1) * (cuadros.length - 1); int a = (int) f, b = Math.min(a + 1, cuadros.length - 1); f -= a;
            for (int i = 0; i < o.length; i++) o[i] = cuadros[a][i].hacia(cuadros[b][i], f);
        }
    }
    public int pistas() { return 1 + piezas.length + manos.length; }
    public int pieza(String n) { for (int i = 0; i < piezas.length; i++) if (piezas[i].equals(n)) return i; return -1; }

    private static String texto(DataInputStream d) throws IOException { byte[] b = new byte[d.readUnsignedShort()]; d.readFully(b); return new String(b, java.nio.charset.StandardCharsets.UTF_8); }
    public Modelo(InputStream de) {
        try (DataInputStream d = new DataInputStream(new BufferedInputStream(de, 1 << 16))) {
            piezas = new String[d.readInt()]; caras = new float[piezas.length][];
            for (int p = 0; p < piezas.length; p++) { piezas[p] = texto(d); float[] v = caras[p] = new float[d.readInt() * POR_CARA]; for (int i = 0; i < v.length; i++) v[i] = d.readFloat(); }
            manos = new String[d.readInt()]; for (int i = 0; i < manos.length; i++) manos[i] = texto(d);
            int n = d.readInt(); Map<String, Clip> c = new LinkedHashMap<>();
            for (int k = 0; k < n; k++) {
                String nombre = texto(d); float dura = d.readFloat(); Tr[][] q = new Tr[d.readInt()][1 + piezas.length + manos.length];
                for (Tr[] f : q) for (int i = 0; i < f.length; i++) f[i] = new Tr(d.readFloat(), d.readFloat(), d.readFloat(), new Giro().poner(d.readFloat(), d.readFloat(), d.readFloat(), d.readFloat()), d.readFloat());
                c.put(nombre, new Clip(dura, q));
            }
            Tr r = c.get("quieto").cuadros[0][0]; reposo = r;
            for (Clip x : c.values()) for (Tr[] f : x.cuadros) f[0] = f[0].mover(-r.x, -r.y, -r.z);
            clips.putAll(c);
        } catch (IOException e) { throw new IllegalStateException("no se pudo leer el modelo del arma", e); }
    }
    public float tam() { return reposo.s; }
}
