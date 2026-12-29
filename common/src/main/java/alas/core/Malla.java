package alas.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** El modelo de un ala (la otra es su espejo): plumas sueltas y piel. En bloques, con el origen en el hombro: x hacia afuera, y hacia abajo, z hacia la espalda. */
public final class Malla {
    /** Numeros por vertice: lugar, textura, normal, cuanto se dobla y sombra. */ public static final int V = 10; /** De la mitad de la espalda al hombro. */ public static final float SEPARA = .05F; private static Malla[] todas; public static float codoX, codoY;
    /** Por pieza: abanico, doblez, fase y normal. */ public final float[] pieza; /** Primer vertice de cada pieza, y al final el total. */ public final int[] desde; public final float[] v; /** De a cuatro. */ public final char[] caras;

    private Malla(DataInputStream d) throws IOException {
        int p = d.readInt(), n = d.readInt(), c = d.readInt(); pieza = new float[p * 6]; desde = new int[p + 1]; v = new float[n * V]; caras = new char[c * 4];
        for (int k = 0; k < p; k++) { for (int j = 0; j < 6; j++) pieza[k * 6 + j] = d.readFloat(); desde[k + 1] = desde[k] + d.readInt(); }
        for (int k = 0; k < v.length; k++) v[k] = d.readFloat(); for (int k = 0; k < caras.length; k++) caras[k] = d.readChar();
    }
    /** 0: completa. 1: liviana, para verla de lejos. */
    public static synchronized Malla de(int nivel) {
        if (todas == null) try (InputStream e = Malla.class.getResourceAsStream("/assets/alas_de_angel/malla/alas.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            codoX = d.readFloat(); codoY = d.readFloat(); todas = new Malla[]{new Malla(d), new Malla(d)};
        } catch (IOException | NullPointerException x) { throw new IllegalStateException("falta la malla de las alas", x); }
        return todas[nivel];
    }

    /** Pone el ala en una postura. Devuelve lugar y normal (6 numeros) de cada vertice. */
    public float[] mover(Postura q, float lado) {
        float[] o = new float[v.length / V * 6]; float cr = cos(q.alza), sr = sin(q.alza), cp = cos(q.inclina), sp = sin(q.inclina), cy = cos(q.atras), sy = sin(q.atras);
        // hombro: primero alza, despues inclina, despues lleva atras
        float a00 = cr, a01 = sr, a10 = -sr * cp, a11 = cr * cp, a12 = -sp, a20 = -sr * sp, a21 = cr * sp, a22 = cp;
        float h00 = a00 * cy - a20 * sy, h01 = a01 * cy - a21 * sy, h02 = -a22 * sy, h20 = a00 * sy + a20 * cy, h21 = a01 * sy + a21 * cy, h22 = a22 * cy;
        for (int k = 0, p = 0; p < desde.length - 1; p++, k += 6) {
            float cf = cos(q.abanico * pieza[k]), sf = sin(q.abanico * pieza[k]), cb = cos(q.dobla * pieza[k + 1]), sb = sin(q.dobla * pieza[k + 1]), fase = pieza[k + 2];
            // codo: abre el abanico y dobla la punta
            float b00 = cf * cb, b01 = sf * cb, b02 = -sb, b10 = -sf, b11 = cf, b20 = cf * sb, b21 = sf * sb, b22 = cb;
            float m00 = h00 * b00 + h01 * b10 + h02 * b20, m01 = h00 * b01 + h01 * b11 + h02 * b21, m02 = h00 * b02 + h02 * b22, m10 = a10 * b00 + a11 * b10 + a12 * b20, m11 = a10 * b01 + a11 * b11 + a12 * b21, m12 = a10 * b02 + a12 * b22, m20 = h20 * b00 + h21 * b10 + h22 * b20, m21 = h20 * b01 + h21 * b11 + h22 * b21, m22 = h20 * b02 + h22 * b22;
            float lx = codoX + q.estira * pieza[k + 1], tx = h00 * lx + h01 * codoY, ty = a10 * lx + a11 * codoY, tz = h20 * lx + h21 * codoY;
            float dob = q.pluma + q.temblor * (float) (Math.sin(q.tiempo + fase) * .6 + Math.sin(q.tiempo * 1.7 + fase * 2.3) * .4), nx = pieza[k + 3] * dob, ny = pieza[k + 4] * dob, nz = pieza[k + 5] * dob;
            for (int i = desde[p]; i < desde[p + 1]; i++) {
                int a = i * V, b = i * 6; float f = v[a + 8]; f *= f; float x = v[a] + nx * f - codoX, y = v[a + 1] + ny * f - codoY, z = v[a + 2] + nz * f, u = v[a + 5], w = v[a + 6], r = v[a + 7];
                float px = m00 * x + m01 * y + m02 * z + tx, pz = m20 * x + m21 * y + m22 * z + tz; o[b] = px * lado; o[b + 1] = m10 * x + m11 * y + m12 * z + ty;
                float tope = -.005F - Math.max(0, Math.abs(px + SEPARA) - .40F) * 1.5F; o[b + 2] = pz < tope ? tope + (pz - tope) * .06F : pz; // la espalda: ninguna pluma la atraviesa
                o[b + 3] = (m00 * u + m01 * w + m02 * r) * lado; o[b + 4] = m10 * u + m11 * w + m12 * r; o[b + 5] = m20 * u + m21 * w + m22 * r;
            }
        }
        return o;
    }
    private static float cos(float g) { return (float) Math.cos(Math.toRadians(g)); } private static float sin(float g) { return (float) Math.sin(Math.toRadians(g)); }
}
