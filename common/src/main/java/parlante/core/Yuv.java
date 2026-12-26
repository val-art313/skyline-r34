package parlante.core;

import java.nio.IntBuffer;

/** De I420 (BT.709, rango de TV) a los pixeles ABGR que usa el juego. */
public final class Yuv {
    private static final int[] Y = new int[256], RV = new int[256], GU = new int[256], GV = new int[256], BU = new int[256]; private static final int[] TOPE = new int[1024];
    static {
        for (int i = 0; i < 256; i++) { Y[i] = (int) Math.round((i - 16) * 1.16438 * 1024); int c = i - 128; RV[i] = (int) Math.round(c * 1.79274 * 1024); GU[i] = (int) Math.round(c * -.21325 * 1024); GV[i] = (int) Math.round(c * -.53291 * 1024); BU[i] = (int) Math.round(c * 2.11240 * 1024); }
        for (int i = 0; i < 1024; i++) TOPE[i] = Math.max(0, Math.min(255, i - 384));
    }
    private Yuv() { }
    public static void convertir(byte[] d, int w, int h, IntBuffer out) {
        int cw = (w + 1) / 2, ch = (h + 1) / 2, u0 = w * h, v0 = u0 + cw * ch; int[] fila = new int[w];
        for (int y = 0; y < h; y++) {
            int o = y * w, c = (y >> 1) * cw, r = 0, g = 0, b = 0;
            for (int x = 0; x < w; x++) {
                if ((x & 1) == 0) { int u = d[u0 + c + (x >> 1)] & 255, v = d[v0 + c + (x >> 1)] & 255; r = RV[v]; g = GU[u] + GV[v]; b = BU[u]; }
                int l = Y[d[o + x] & 255] + 512; fila[x] = 0xFF000000 | TOPE[(l + b >> 10) + 384] << 16 | TOPE[(l + g >> 10) + 384] << 8 | TOPE[(l + r >> 10) + 384];
            }
            out.put(y * w, fila, 0, w);
        }
    }
}
