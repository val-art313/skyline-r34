package parlante.core;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

/** Separa el video y el audio que FFmpeg manda juntos por un mismo tubo (AVI con I420 y PCM de 16 bits). */
public final class Avi {
    public interface Destino {
        void formato(int ancho, int alto, double fps, int hz, int canales);
        /** datos == null: se repite el cuadro anterior. */ void video(byte[] datos) throws InterruptedException;
        void audio(byte[] datos) throws InterruptedException;
        /** Donde guardar un cuadro de n bytes; se puede reusar uno viejo. */ default byte[] lugar(int n) { return new byte[n]; }
    }
    private final InputStream in; private final Destino out; private final byte[] h = new byte[8];
    private int ancho, alto, hz, canales; private double fps; private boolean listo; private int tipo = -1, pista = -1, video = -1, audio = -1;

    public Avi(InputStream in, Destino out) { this.in = in; this.out = out; }

    private boolean lleno(byte[] b, int n) throws IOException {
        int k = in.readNBytes(b, 0, n); if (k == 0 && n > 0) return false; if (k < n) throw new EOFException(); return true;
    }
    private void saltar(long n) throws IOException { while (n > 0) { long k = in.skip(n); if (k <= 0) { if (in.read() < 0) throw new EOFException(); k = 1; } n -= k; } }
    private static long u32(byte[] b, int o) { return (b[o] & 255L) | (b[o + 1] & 255L) << 8 | (b[o + 2] & 255L) << 16 | (b[o + 3] & 255L) << 24; }
    private static int u16(byte[] b, int o) { return (b[o] & 255) | (b[o + 1] & 255) << 8; }
    private static String cc(byte[] b, int o) { return new String(b, o, 4, java.nio.charset.StandardCharsets.ISO_8859_1); }

    public void leer() throws IOException, InterruptedException {
        try {
            while (lleno(h, 8)) {
                String id = cc(h, 0); long n = u32(h, 4), pad = n + (n & 1);
                if (id.equals("RIFF") || id.equals("LIST")) { byte[] t = in.readNBytes(4); if (t.length < 4) return; if (cc(t, 0).equals("INFO")) saltar(pad - 4); else if (cc(t, 0).equals("movi")) avisar(); continue; }
                if (id.equals("strh") || id.equals("strf")) {
                    if (n > 4096) throw new IOException("cabecera rara"); byte[] b = in.readNBytes((int) pad); if (b.length < pad) return;
                    if (id.equals("strh")) { pista++; String t = cc(b, 0); tipo = t.equals("vids") ? 0 : t.equals("auds") ? 1 : 2; if (tipo == 0) { video = pista; long e = u32(b, 20), r = u32(b, 24); fps = e == 0 ? 0 : (double) r / e; } else if (tipo == 1) audio = pista; }
                    else if (tipo == 0) { ancho = (int) u32(b, 4); alto = Math.abs((int) u32(b, 8)); }
                    else if (tipo == 1) { canales = u16(b, 2); hz = (int) u32(b, 4); }
                    continue;
                }
                int p = Character.digit(h[0], 10) * 10 + Character.digit(h[1], 10); boolean dato = h[0] >= '0' && h[0] <= '9' && h[1] >= '0' && h[1] <= '9';
                if (dato && p == video && h[2] == 'd') { if (n == 0) out.video(null); else { byte[] b = trozo(n, pad, true); if (b == null) return; out.video(b); } }
                else if (dato && p == audio && h[2] == 'w') { byte[] b = trozo(n, pad, false); if (b == null) return; if (b.length > 0) out.audio(b); }
                else saltar(pad);
            }
        } catch (EOFException e) { /* se corto: vale lo que ya llego */ }
    }
    private byte[] trozo(long n, long pad, boolean cuadro) throws IOException {
        if (n > 64L << 20) throw new IOException("dato demasiado grande"); avisar(); byte[] b = cuadro ? out.lugar((int) n) : new byte[(int) n]; if (in.readNBytes(b, 0, (int) n) < n) return null; if (pad > n) in.read(); return b;
    }
    private void avisar() { if (!listo) { listo = true; out.formato(video < 0 ? 0 : ancho, video < 0 ? 0 : alto, fps, audio < 0 ? 0 : hz, canales); } }
}
