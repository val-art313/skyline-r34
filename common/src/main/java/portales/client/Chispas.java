package portales.client;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

/** El aro de chispas moradas. Todo sale de una cuenta segun el tiempo: no guarda nada, y se ve igual desde los dos lados. */
final class Chispas {
    // la textura chispas.png: arriba la chispa alargada, abajo a la izquierda el resplandor redondo, abajo a la derecha la franja del aro
    private static final int LIGHT = LightCoordsUtil.FULL_BRIGHT;
    private Chispas() { }
    private static float h(int i, int k) { int x = i * 374761393 + k * 668265263; x = (x ^ x >>> 13) * 1274126177; return ((x ^ x >>> 16) & 0xFFFFFF) / 16777216F; }
    private static int argb(float a, int rgb) { return (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | rgb; }
    private static int tint(float k) { return k < .07F ? 0xFFF4FF : k < .28F ? 0xE2A8FF : k < .62F ? 0xB84DFF : 0x8420FF; }

    /** r radio, force 0..1 (cuanto brilla), burst 0..1 (recien abierto: salen mas chispas), n cantidad. */
    static void ring(Lote o, float r, float t, float force, float burst, int n, float size) { ring(o, r, t, force, burst, n, size, -1, 0); }
    /** gy, gz: para donde queda el abajo del mundo en los ejes del portal. */
    static void ring(Lote o, float r, float t, float force, float burst, int n, float size, float gy, float gz) {
        if (r < .01F || force <= 0) return; float w = size;
        // resplandor del borde: tres franjas que laten y giran distinto
        for (int layer = 0; layer < 3; layer++) { float wide = w * (layer == 0 ? .78F : layer == 1 ? .30F : .085F), a = force * (layer == 0 ? .55F : layer == 1 ? .85F : 1); int rgb = layer == 0 ? 0x6A12E0 : layer == 1 ? 0xB04DFF : 0xF6E4FF, seg = 56;
            for (int i = 0; i < seg; i++) { double p = Math.PI * 2 * i / seg, q = Math.PI * 2 * (i + 1) / seg; float a0 = a * wave(p, t, layer), a1 = a * wave(q, t, layer), r0 = r + wob(p, t, w), r1 = r + wob(q, t, w), z = (layer - 1) * .004F; band(o, p, q, r0 - wide * .5F, r0 + wide * .5F, r1 - wide * .5F, r1 + wide * .5F, z, argb(a0, rgb), argb(a1, rgb)); } }
        // chispas que corren por el aro dejando estela
        for (int i = 0; i < n; i++) { float s = h(i, 1), life = 5 + 9 * h(i, 2), age = (t + life * h(i, 3)) / life; int turn = (int) Math.floor(age); age -= turn; float seed = h(i + turn * 131, 4), speed = .10F + .16F * h(i + turn * 131, 5);
            double a = Math.PI * 2 * seed - age * life * speed; float out = (h(i + turn * 131, 6) - .36F) * .30F * w + age * age * .42F * w * s; float len = (.30F + .62F * h(i, 7)) * w * (.5F + r * .4F), fade = (1 - age) * Math.min(1, age * 8) * force; streak(o, a, r + out, len, .040F * w * (1.3F - age * .6F), (h(i + turn, 8) - .5F) * .12F * w, argb(fade, tint(h(i + turn * 7, 9) * .5F + age * .5F))); }
        // chispas que se sueltan y caen
        int fly = (int) (n * (.60F + burst)); for (int i = 0; i < fly; i++) { float life = 9 + 13 * h(i, 11), age = (t + life * h(i, 12)) / life; int turn = (int) Math.floor(age); age -= turn; int k = i * 7 + turn * 977; double a = Math.PI * 2 * h(k, 13); float time = age * life / 20, v = (1.1F + 2.6F * h(k, 14)) * w * (1 + burst), tan = v * (.55F + .4F * h(k, 15)), rad = v * (.25F + .75F * h(k, 16));
            double c = Math.cos(a), s = Math.sin(a), vx = c * rad + s * tan, vy = s * rad - c * tan; double x = c * r + vx * time, y = s * r + vy * time + 3.2 * gy * w * time * time, z = (h(k, 17) - .5) * 1.1 * w * time + 3.2 * gz * w * time * time; double dx = vx, dy = vy + 6.4 * gy * w * time, l = Math.sqrt(dx * dx + dy * dy) + 1e-6, len = Math.min(.55, l * .10) * w + .02 * w; line(o, x, y, z, x - dx / l * len, y - dy / l * len, z, .034F * w * (1.2F - age * .7F), argb((1 - age * age) * force, tint(h(k, 18) * .4F + age * .7F))); }
    }
    private static float wave(double a, float t, int l) { return (float) (.72 + .28 * Math.sin(a * (3 + l * 2) + t * (.32 + l * .11)) * Math.sin(a * 5 - t * .21)); }
    private static float wob(double a, float t, float w) { return (float) (Math.sin(a * 6 + t * .5) * .012 + Math.sin(a * 11 - t * .8) * .008) * w; }
    private static void band(Lote o, double p, double q, float a, float b, float c, float d, float z, int c0, int c1) {
        float u0 = .5F, u1 = 1, v0 = .27F, v1 = .98F, um = (u0 + u1) / 2; double cp = Math.cos(p), sp = Math.sin(p), cq = Math.cos(q), sq = Math.sin(q); v(o, cp * a, sp * a, z, c0, um, v0); v(o, cp * b, sp * b, z, c0, um, v1); v(o, cq * d, sq * d, z, c1, um, v1); v(o, cq * c, sq * c, z, c1, um, v0);
    }
    private static void streak(Lote o, double a, float r, float len, float w, float z, int c) { double b = a + len / Math.max(.2F, r); line(o, Math.cos(a) * r, Math.sin(a) * r, z, Math.cos(b) * r, Math.sin(b) * r, z, w, c); }
    /** Una linea brillante de la cabeza a la cola, con dos caras cruzadas para que se vea desde cualquier angulo. */
    private static void line(Lote o, double x, double y, double z, double x2, double y2, double z2, float w, int c) {
        double dx = x2 - x, dy = y2 - y, l = Math.sqrt(dx * dx + dy * dy) + 1e-6, px = -dy / l * w, py = dx / l * w; x -= dx / l * w; y -= dy / l * w;
        v(o, x + px, y + py, z, c, 0, 0); v(o, x - px, y - py, z, c, 0, .25F); v(o, x2 - px, y2 - py, z2, c, 1, .25F); v(o, x2 + px, y2 + py, z2, c, 1, 0);
        v(o, x, y, z + w, c, 0, 0); v(o, x, y, z - w, c, 0, .25F); v(o, x2, y2, z2 - w, c, 1, .25F); v(o, x2, y2, z2 + w, c, 1, 0);
    }
    /** Resplandor redondo, mirando al frente del portal. */
    static void glow(Lote o, double x, double y, double z, float r, int c) { v(o, x - r, y - r, z, c, .01F, .99F); v(o, x + r, y - r, z, c, .49F, .99F); v(o, x + r, y + r, z, c, .49F, .27F); v(o, x - r, y + r, z, c, .01F, .27F); }
    static void v(Lote o, double x, double y, double z, int c, float u, float v) { o.add(x, y, z, c, u, v, OverlayTexture.NO_OVERLAY, LIGHT, 0, 1, 0); }

    /** La energia que tapa el portal hasta que se conecta: un remolino entre los radios in y out. */
    static void skin(Lote o, float in, float out, float t, float alpha) {
        if (out - in < .01F) return; for (int layer = 0; layer < 2; layer++) { float spin = t * (layer == 0 ? -.045F : .028F), zoom = layer == 0 ? 1 : .72F, z = layer == 0 ? 0 : .012F, a = alpha * (layer == 0 ? 1 : .55F); int seg = 40, rings = 4;
            for (int i = 0; i < seg; i++) for (int j = 0; j < rings; j++) { double p = Math.PI * 2 * i / seg, q = Math.PI * 2 * (i + 1) / seg; float r0 = in + (out - in) * j / rings, r1 = in + (out - in) * (j + 1) / rings; w(o, p, r0, z, spin, zoom, a, out); w(o, p, r1, z, spin, zoom, a, out); w(o, q, r1, z, spin, zoom, a, out); w(o, q, r0, z, spin, zoom, a, out); } }
    }
    private static void w(Lote o, double a, float r, float z, float spin, float zoom, float alpha, float max) { double b = a + spin; float k = r / (float) portales.PortalEntity.RADIUS * .49F * zoom; o.add(Math.cos(a) * r, Math.sin(a) * r, z, argb(alpha, 0xFFFFFF), .5F + (float) Math.cos(b) * k, .5F + (float) Math.sin(b) * k, OverlayTexture.NO_OVERLAY, LIGHT, 0, 1, 0); }
}
