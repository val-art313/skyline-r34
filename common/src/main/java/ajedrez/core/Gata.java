package ajedrez.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** Pelusa: la malla con pelo, sus huesos y como se mueve. Mira hacia +z. */
public final class Gata {
    /** Como esta en un momento. giro y sube: hacia donde mira la cabeza, en radianes. */
    public static final class Animo { public float edad, giro, sube, pata = -1, habla, contenta, triste; public boolean echada, piensa; }
    private static Gata sentada, echada; private final float[] p, uv; private final byte[] n, h1, h2; private final int[] color, peso; private final boolean acostada;
    private Gata(DataInputStream d, boolean e) throws IOException { acostada = e; int v = d.readInt(); p = new float[v * 3]; uv = new float[v * 2]; n = new byte[v * 3]; h1 = new byte[v]; h2 = new byte[v]; color = new int[v]; peso = new int[v]; for (int i = 0; i < v; i++) { p[i * 3] = d.readFloat(); p[i * 3 + 1] = d.readFloat(); p[i * 3 + 2] = d.readFloat(); uv[i * 2] = d.readFloat(); uv[i * 2 + 1] = d.readFloat(); d.readFully(n, i * 3, 3); color[i] = 0xFF000000 | d.readUnsignedByte() << 16 | d.readUnsignedByte() << 8 | d.readUnsignedByte(); h1[i] = d.readByte(); h2[i] = d.readByte(); peso[i] = d.readUnsignedByte(); } }
    public static synchronized Gata de(boolean echada) {
        if (sentada == null) try (InputStream e = Gata.class.getResourceAsStream("/assets/ajedrez_pelusa/malla/pelusa.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) { Gata a = new Gata(d, false); Gata.echada = new Gata(d, true); sentada = a; } catch (IOException x) { throw new IllegalStateException("falta el modelo de Pelusa", x); } return echada ? Gata.echada : sentada;
    }
    public int puntos() { return peso.length; }
    private static float suave(float a, float b, float x) { float t = Math.clamp((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }
    /** Numero parejo entre 0 y 1 para cada n, para que los gestos no se repitan igual. */ private static float azar(int n) { double s = Math.sin(n * 127.1 + 3.7) * 43758.5453; return (float) (s - Math.floor(s)); }
    /** 0 = ojos abiertos, 1 = entrecerrados, 2 = cerrados. */
    static int ojos(Animo a) { if (a.contenta > .5F) return 1; int k = (int) (a.edad / 70); float f = a.edad - k * 70 - azar(k) * 50; if (f >= 0 && f < 6) return f < 1.5F || f > 4.5F ? 1 : 2; if (a.echada && azar(k / 3 + 91) < .6F) return 2; return a.piensa || a.triste > .5F ? 1 : 0; }

    private Mat[] huesos(Mat base, Animo a) {
        Mat[] h = new Mat[10]; float t = a.edad, res = (float) Math.sin(t * .11F); float[] cue = acostada ? new float[]{-.05F, .45F, .25F} : new float[]{0, .78F, .09F}, H = acostada ? new float[]{-.06F, .60F, .33F} : new float[]{0, .93F, .15F};
        float pat = a.pata < 0 ? 0 : a.pata, sube = suave(0, .35F, pat) * (1 - suave(.62F, 1, pat)), toca = suave(.35F, .48F, pat) * (1 - suave(.55F, .75F, pat));
        Mat c = h[0] = new Mat(base).mover(0, 0, 0).escala(1 + .006 * res, 1 + .010 * res, 1 + .008 * res); if (!acostada) c.en(new float[]{0, .1F, -.2F}, .10 * sube + .05 * toca + .06 * a.triste, 0, .03 * sube);
        float gi = a.giro + .05F * (float) Math.sin(t * .021F), su = a.sube + .03F * (float) Math.sin(t * .034F + 1) + (a.habla > 0 ? .07F * (float) Math.sin(t * .9F) * a.habla : 0) - .22F * a.triste + .10F * a.contenta, ld = -.13F * (1 - a.contenta) + .10F * (float) Math.sin(t * .013F) * (a.piensa ? 2.2F : .6F) + (a.contenta > 0 ? .10F * (float) Math.sin(t * .35F) * a.contenta : 0);
        Mat k = h[1] = new Mat(c).en(cue, -Math.clamp(su, -.75F, .6F), Math.clamp(gi, -1.25F, 1.25F), ld); h[9] = k;
        h[2] = new Mat(c).en(acostada ? new float[]{-.1F, .15F, .2F} : new float[]{-.092F, .47F, .09F}, acostada ? -.25 * sube : -1.25 * sube + .35 * toca, -.1 * sube, 0); h[3] = new Mat(c);
        float[][] co = acostada ? new float[][]{{.66F, .13F, -.2F}, {.81F, .07F, -.02F}, {.77F, .06F, .18F}} : new float[][]{{0, .13F, -.42F}, {.27F, .07F, -.44F}, {.43F, .06F, -.08F}}; Mat q = new Mat(c); float fu = .10F + (a.piensa ? .10F : 0) + .12F * a.contenta, ve = a.contenta > 0 ? .2F : .085F;
        for (int i = 0; i < 3; i++) { q = new Mat(q).en(co[i], -(i == 2 ? .22 : .05) * Math.max(0, Math.sin(t * ve - i * .9)) * (a.echada ? .5 : 1), fu * (.5 + .5 * i) * Math.sin(t * ve - i * .9), 0); h[4 + i] = q; }
        for (int i = 0; i < 2; i++) { int s = i == 0 ? -1 : 1, m = (int) (t / 55) + i * 31; float f = t - (float) Math.floor(t / 55) * 55 - azar(m) * 40, tic = azar(m + 7) < .45F && f > 0 && f < 9 ? (float) Math.sin(f / 9 * Math.PI * 3) * .28F : 0; h[7 + i] = new Mat(k).en(new float[]{H[0] + s * .124F, H[1] + .115F, H[2] - .014F}, -.35F * a.triste, s * (tic + .1F * a.triste), -s * (.55F * a.triste + tic * .4F - .08F * a.contenta)); }
        return h;
    }
    public void dibujar(Lienzo l, Mat base, Animo a) {
        Mat[] h = huesos(base, a); float ojo = ojos(a) * 256F / 2048; int q = peso.length; for (int i = 0; i < q; i++) {
            Mat m = h[h1[i]], o = h[h2[i]]; int b = i * 3; float w = peso[i] / 255F, v = 1 - w, x = p[b], y = p[b + 1], z = p[b + 2], nx = n[b] / 127F, ny = n[b + 1] / 127F, nz = n[b + 2] / 127F; float A = m.a * w + o.a * v, B = m.b * w + o.b * v, C = m.c * w + o.c * v, D = m.d * w + o.d * v, E = m.e * w + o.e * v, F = m.f * w + o.f * v, G = m.g * w + o.g * v, K = m.h * w + o.h * v, I = m.i * w + o.i * v;
            float X = A * nx + B * ny + C * nz, Y = D * nx + E * ny + F * nz, Z = G * nx + K * ny + I * nz, s = 1 / Math.max(1e-6F, (float) Math.sqrt(X * X + Y * Y + Z * Z)); l.punto(A * x + B * y + C * z + m.x * w + o.x * v, D * x + E * y + F * z + m.y * w + o.y * v, G * x + K * y + I * z + m.z * w + o.z * v, color[i], uv[i * 2] + (h1[i] == 9 ? ojo : 0), uv[i * 2 + 1], X * s, Y * s, Z * s); }
    }
}
