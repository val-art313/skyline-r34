package apagon.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** La malla de El Inquilino: puntos con textura, brillo propio y los huesos que los mueven. Mide en bloques. */
public final class Cuerpo {
    public static final int CADERA = 0, PECHO = 1, CABEZA = 2, BRAZO_I = 3, ANTE_I = 4, MANO_I = 5, BRAZO_D = 6, ANTE_D = 7, MANO_D = 8, MUSLO_I = 9, PIERNA_I = 10, PIE_I = 11, MUSLO_D = 12, PIERNA_D = 13, PIE_D = 14, HUESOS = 15;
    public final int puntos; public final int[] padre = new int[HUESOS]; public final float[][] pivote = new float[HUESOS][3]; public final float[] p, n, u, w; public final boolean[] brilla; public final byte[] h; public final char[] q;
    public Cuerpo(InputStream e) throws IOException {
        try (DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            int b = d.readInt(); if (b != HUESOS) throw new IOException("huesos: " + b); for (int i = 0; i < b; i++) { padre[i] = d.readByte(); for (int k = 0; k < 3; k++) pivote[i][k] = d.readFloat(); }
            puntos = d.readInt(); int c = d.readInt(); p = new float[puntos * 3]; n = new float[puntos * 3]; u = new float[puntos * 2]; brilla = new boolean[puntos]; h = new byte[puntos * 4]; w = new float[puntos * 4]; q = new char[c * 4];
            for (int i = 0; i < puntos; i++) { for (int k = 0; k < 3; k++) p[i * 3 + k] = d.readShort() / 8000F; for (int k = 0; k < 3; k++) n[i * 3 + k] = d.readByte() / 127F; for (int k = 0; k < 2; k++) u[i * 2 + k] = d.readUnsignedShort() / 65535F; brilla[i] = d.readByte() != 0; for (int k = 0; k < 4; k++) h[i * 4 + k] = d.readByte(); for (int k = 0; k < 4; k++) w[i * 4 + k] = d.readUnsignedByte() / 255F; }
            for (int i = 0; i < q.length; i++) q[i] = d.readChar();
        }
    }
    /** m: 12 numeros por hueso. */
    public void doblar(float[] m, float[] op, float[] on) {
        for (int i = 0; i < puntos; i++) {
            int a = i * 3; float x = p[a], y = p[a + 1], z = p[a + 2], r = n[a], s = n[a + 1], t = n[a + 2], X = 0, Y = 0, Z = 0, R = 0, S = 0, T = 0;
            for (int k = 0; k < 4; k++) { float g = w[i * 4 + k]; if (g == 0) continue; int b = h[i * 4 + k] * 12; X += g * (m[b] * x + m[b + 1] * y + m[b + 2] * z + m[b + 3]); Y += g * (m[b + 4] * x + m[b + 5] * y + m[b + 6] * z + m[b + 7]); Z += g * (m[b + 8] * x + m[b + 9] * y + m[b + 10] * z + m[b + 11]); R += g * (m[b] * r + m[b + 1] * s + m[b + 2] * t); S += g * (m[b + 4] * r + m[b + 5] * s + m[b + 6] * t); T += g * (m[b + 8] * r + m[b + 9] * s + m[b + 10] * t); }
            op[a] = X; op[a + 1] = Y; op[a + 2] = Z; on[a] = R; on[a + 1] = S; on[a + 2] = T;
        }
    }
}
