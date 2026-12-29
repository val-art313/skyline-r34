package ajedrez.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Las piezas y el mueble, sacados del modelo del usuario. */
public final class Malla {
    /** Materiales de la imagen "brillo": como se ve cada cosa segun para donde mira. */ public static final int BLANCO = 0, NEGRO = 1, ORO = 2, CASILLA_BLANCA = 3, CASILLA_NEGRA = 4;
    private static final String[] NOMBRES = {null, "peon", "caballo", "alfil", "torre", "dama", "rey"}; private static Map<String, Malla> todas;
    private float[] p, uv; private byte[] n, mat; private int[] sombra; private char[] q; public float alto;
    public static Malla pieza(int tipo, boolean lejos) { return de(NOMBRES[tipo] + (lejos ? "_lejos" : "")); }
    public static synchronized Malla de(String nombre) {
        if (todas == null) try (InputStream e = Malla.class.getResourceAsStream("/assets/ajedrez_pelusa/malla/ajedrez.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            Map<String, Malla> r = new HashMap<>(); int k = d.readInt(); while (k-- > 0) {
                byte[] b = new byte[d.readByte()]; d.readFully(b); int v = d.readInt(), c = d.readInt(); Malla m = new Malla(); m.p = new float[v * 3]; m.uv = new float[v * 2]; m.n = new byte[v * 3]; m.sombra = new int[v]; m.mat = new byte[v]; m.q = new char[c * 4];
                for (int i = 0; i < v; i++) { for (int j = 0; j < 3; j++) m.p[i * 3 + j] = d.readFloat(); m.alto = Math.max(m.alto, m.p[i * 3 + 1]); m.uv[i * 2] = d.readFloat(); m.uv[i * 2 + 1] = d.readFloat(); for (int j = 0; j < 3; j++) m.n[i * 3 + j] = d.readByte(); m.sombra[i] = d.readUnsignedByte(); m.mat[i] = d.readByte(); }
                for (int i = 0; i < c * 4; i++) m.q[i] = d.readChar(); r.put(new String(b, java.nio.charset.StandardCharsets.UTF_8), m);
            } todas = r;
        } catch (IOException x) { throw new IllegalStateException("falta el modelo del ajedrez", x); } return todas.get(nombre);
    }
    /** Solo lo pulido (o solo lo dorado, si cuerpo < 0). El brillo sale de comparar hacia donde mira la superficie con donde esta la camara (en 0, 0, 0). */
    public void pulido(Lienzo l, Mat m, int cuerpo, int tinte) {
        float s = 1 / 127F / (float) Math.sqrt(m.a * m.a + m.d * m.d + m.g * m.g); int tr = tinte >> 16 & 255, tg = tinte >> 8 & 255, tb = tinte & 255;
        for (int i = 0; i < q.length; i += 4) {
            int mt = mat[q[i]]; if (mt == 2 || cuerpo < 0 && mt != 1) continue; int cel = mt == 1 ? ORO : cuerpo; for (int k = 0; k < 4; k++) {
                int a = q[i + k], b = a * 3; float x = p[b], y = p[b + 1], z = p[b + 2], X = m.a * x + m.b * y + m.c * z + m.x, Y = m.d * x + m.e * y + m.f * z + m.y, Z = m.g * x + m.h * y + m.i * z + m.z; float nx = n[b] * s, ny = n[b + 1] * s, nz = n[b + 2] * s;
                int o = 70 + sombra[a] * 185 / 255; brillo(l, X, Y, Z, m.a * nx + m.b * ny + m.c * nz, m.d * nx + m.e * ny + m.f * nz, m.g * nx + m.h * ny + m.i * nz, cel, 0xFF000000 | o * tr / 255 << 16 | o * tg / 255 << 8 | o * tb / 255); } }
    }
    static void brillo(Lienzo l, float X, float Y, float Z, float nx, float ny, float nz, int cel, int color) {
        float d = 1 / Math.max(1e-6F, (float) Math.sqrt(X * X + Y * Y + Z * Z)), dx = -X * d, dy = -Y * d, dz = -Z * d, h = (float) Math.sqrt(dx * dx + dz * dz), rx, rz; if (h < 1e-4F) { rx = 1; rz = 0; } else { rx = dz / h; rz = -dx / h; }
        float ux = dy * rz, uy = dz * rx - dx * rz, uz = -dy * rx, a = nx * rx + nz * rz, b = nx * ux + ny * uy + nz * uz; l.punto(X, Y, Z, color, (cel % 4 + .5F + a * .465F) / 4, (cel / 4 + .5F - b * .465F) / 2, 0, 1, 0);
    }
    public void madera(Lienzo l, Mat m) {
        float s = 1 / 127F / (float) Math.sqrt(m.a * m.a + m.d * m.d + m.g * m.g); for (int i = 0; i < q.length; i += 4) { if (mat[q[i]] != 2) continue; for (int k = 0; k < 4; k++) { int a = q[i + k], b = a * 3, o = 60 + sombra[a] * 195 / 255; float x = p[b], y = p[b + 1], z = p[b + 2], nx = n[b] * s, ny = n[b + 1] * s, nz = n[b + 2] * s; l.punto(m.a * x + m.b * y + m.c * z + m.x, m.d * x + m.e * y + m.f * z + m.y, m.g * x + m.h * y + m.i * z + m.z, 0xFF000000 | o * 0x10101, uv[a * 2], uv[a * 2 + 1], m.a * nx + m.b * ny + m.c * nz, m.d * nx + m.e * ny + m.f * nz, m.g * nx + m.h * ny + m.i * nz); } }
    }
}
