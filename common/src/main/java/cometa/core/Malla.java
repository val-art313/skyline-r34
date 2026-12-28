package cometa.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** El modelo 3D de la tabla: el cuerpo y, aparte, lo que brilla. En bloques, con la proa hacia +Z. */
public final class Malla {
    public static final int CUERPO = 0, BRILLO = 1; private static Malla[] piezas; public final float[] v; public final char[] i;
    private Malla(float[] v, char[] i) { this.v = v; this.i = i; }
    public static synchronized Malla[] todas() {
        if (piezas == null) try (InputStream e = Malla.class.getResourceAsStream("/assets/tabla_cometa/malla/tabla.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            Malla[] p = new Malla[d.readInt()]; for (int q = 0; q < p.length; q++) { int n = d.readInt(), m = d.readInt(); float[] v = new float[n * 8]; for (int k = 0; k < v.length; k++) v[k] = d.readFloat(); char[] i = new char[m]; for (int k = 0; k < m; k++) i[k] = d.readChar(); p[q] = new Malla(v, i); } piezas = p;
        } catch (IOException x) { throw new IllegalStateException("falta la malla de la tabla", x); }
        return piezas;
    }
}
