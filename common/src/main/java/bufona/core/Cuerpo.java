package bufona.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** La malla del personaje: puntos con su textura, su color y los huesos que los mueven. */
public final class Cuerpo {
    public static final int CADERA = 0, TORSO = 1, PECHO = 2, CABEZA = 3, GORRO_D = 4, GORRO_I = 5, PUNTA_D = 6, PUNTA_I = 7, BRAZO_D = 8, ANTEBRAZO_D = 9, MANO_D = 10, BRAZO_I = 11, ANTEBRAZO_I = 12, MANO_I = 13, MUSLO_D = 14, PIERNA_D = 15, PIE_D = 16, MUSLO_I = 17, PIERNA_I = 18, PIE_I = 19, PELO = 20, HUESOS = 21;
    /** Bloques por unidad del modelo: queda de 3 bloques de alto. */ public static final float ESCALA = 3 / 126.1F;
    /** Altura de la suela. */ public static final float SUELO = -4.6F;
    public final int puntos, cuadros; public final int[] padre; public final float[][] pivote; public final float[] p, n, u, w; public final int[] color; public final byte[] h; public final char[] q;

    public Cuerpo(InputStream e) throws IOException {
        try (DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            int b = d.readInt(); if (b != HUESOS) throw new IOException("huesos: " + b); padre = new int[b]; pivote = new float[b][3];
            for (int i = 0; i < b; i++) { padre[i] = d.readByte(); for (int k = 0; k < 3; k++) pivote[i][k] = d.readFloat(); }
            puntos = d.readInt(); cuadros = d.readInt(); p = new float[puntos * 3]; n = new float[puntos * 3]; u = new float[puntos * 2]; color = new int[puntos]; h = new byte[puntos * 4]; w = new float[puntos * 4]; q = new char[cuadros * 4];
            for (int i = 0; i < puntos; i++) {
                for (int k = 0; k < 3; k++) p[i * 3 + k] = d.readShort() / 200F; for (int k = 0; k < 3; k++) n[i * 3 + k] = d.readByte() / 127F; for (int k = 0; k < 2; k++) u[i * 2 + k] = d.readUnsignedShort() / 65535F;
                color[i] = d.readUnsignedByte() << 16 | d.readUnsignedByte() << 8 | d.readUnsignedByte(); for (int k = 0; k < 4; k++) h[i * 4 + k] = d.readByte(); for (int k = 0; k < 4; k++) w[i * 4 + k] = d.readUnsignedByte() / 255F;
            }
            for (int i = 0; i < q.length; i++) q[i] = d.readChar();
        }
    }

    /** Pone la malla en una pose. m: 12 numeros por hueso. Deja puntos y normales en las unidades del modelo. */
    public void doblar(float[] m, float[] op, float[] on) {
        for (int i = 0; i < puntos; i++) {
            int a = i * 3; float x = p[a], y = p[a + 1], z = p[a + 2], r = n[a], s = n[a + 1], t = n[a + 2], X = 0, Y = 0, Z = 0, R = 0, S = 0, T = 0;
            for (int k = 0; k < 4; k++) { float g = w[i * 4 + k]; if (g == 0) continue; int b = h[i * 4 + k] * 12; X += g * (m[b] * x + m[b + 1] * y + m[b + 2] * z + m[b + 3]); Y += g * (m[b + 4] * x + m[b + 5] * y + m[b + 6] * z + m[b + 7]); Z += g * (m[b + 8] * x + m[b + 9] * y + m[b + 10] * z + m[b + 11]); R += g * (m[b] * r + m[b + 1] * s + m[b + 2] * t); S += g * (m[b + 4] * r + m[b + 5] * s + m[b + 6] * t); T += g * (m[b + 8] * r + m[b + 9] * s + m[b + 10] * t); }
            op[a] = X; op[a + 1] = Y; op[a + 2] = Z; on[a] = R; on[a + 1] = S; on[a + 2] = T;
        }
    }
}
