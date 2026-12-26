package garras.core;

/** Convierte los brazos en caras. El brillo del metal se calcula aca, con una textura que hace de reflejo. */
public final class Figura {
    static final double GARRA = 1.0, SEPARA = .116;
    /** Zonas de la textura. */ static final int ACERO = 0, PULIDO = 1, GOMA = 2, LUZ = 3;
    public interface Salida { void v(double x, double y, double z, float u, float v, int color, int luz); }
    public interface Luces { int en(double x, double y, double z); }

    /** Un pedazo listo para copiar: por vertice x, y, z y normal; por cara zona y tono. */
    private static final class Pieza { final float[] p; final int[] zona; final float[] tono; final int n;
        Pieza(float[] contorno, float[] perfil) {
            int a = contorno.length / 2, b = perfil.length / 2 - 1; n = a * b; p = new float[n * 24]; zona = new int[n]; tono = new float[n]; float[] nx = new float[a], ny = new float[a];
            for (int i = 0; i < a; i++) { int h = (i + a - 1) % a, j = (i + 1) % a; float dx = contorno[j * 2] - contorno[h * 2], dy = contorno[j * 2 + 1] - contorno[h * 2 + 1], l = (float) Math.hypot(dx, dy); nx[i] = dy / l; ny[i] = -dx / l; }
            int q = 0; for (int k = 0; k < b; k++) { float z0 = perfil[k * 2], s0 = perfil[k * 2 + 1], z1 = perfil[k * 2 + 2], s1 = perfil[k * 2 + 3], nr = z1 - z0, nz = (s0 - s1) * .8F, l = (float) Math.hypot(nr, nz); nr /= l; nz /= l; float s = (s0 + s1) / 2;
                for (int i = 0; i < a; i++, q++) { int j = (i + 1) % a; vert(q, 0, contorno, i, s0, z0, nx, ny, nr, nz); vert(q, 1, contorno, j, s0, z0, nx, ny, nr, nz); vert(q, 2, contorno, j, s1, z1, nx, ny, nr, nz); vert(q, 3, contorno, i, s1, z1, nx, ny, nr, nz);
                    boolean ranura = s0 < .9F && s1 < .9F && z0 > .3F && z1 < .7F; zona[q] = s < .5F || ranura ? GOMA : ACERO; tono[q] = s < .45F ? .55F : s < .7F ? .62F : ranura ? .8F : Math.abs(nr) < .2F ? .7F : 1; } }
        }
        private void vert(int q, int k, float[] c, int i, float s, float z, float[] nx, float[] ny, float nr, float nz) { int o = q * 24 + k * 6; p[o] = c[i * 2] * s * Modelo.ANCHO; p[o + 1] = c[i * 2 + 1] * s * Modelo.ANCHO; p[o + 2] = (z - .5F) * Modelo.ALTO; p[o + 3] = nx[i] * nr; p[o + 4] = ny[i] * nr; p[o + 5] = nz; }
    }
    private static final Pieza CERCA = new Pieza(Modelo.CERCA, Modelo.PERFIL), LEJOS = new Pieza(Modelo.LEJOS, Modelo.PERFIL_LEJOS);

    private Salida out; private Luces luces; private double cx, cy, cz, rx, ry, rz, ux, uy, uz; private int luz; private boolean propio; /** Caras del ultimo dibujo. */ public int caras;
    private final double[] q = new double[24]; private final Curva curva = new Curva();
    private final Vec[] lado = new Vec[Curva.N + 1], tang = new Vec[Curva.N + 1];

    /**
     * Dibuja todo. ojo, derecha y arriba son los de la camara; pt es la fraccion de tick; propio: es el que mira en primera persona,
     * asi que no se dibuja la mochila ni lo que le quedaria pegado a los ojos.
     */
    public void dibujar(Arnes a, Marco m, float pt, Vec ojo, Vec derecha, Vec arriba, boolean propio, Luces luces, Salida out) {
        this.out = out; this.luces = luces; this.propio = propio; caras = 0; cx = ojo.x(); cy = ojo.y(); cz = ojo.z(); rx = derecha.x(); ry = derecha.y(); rz = derecha.z(); ux = arriba.x(); uy = arriba.y(); uz = arriba.z();
        double lejos = ojo.hasta(m.o()), fold = Arnes.suave(a.guardadoO + (a.guardado - a.guardadoO) * pt); boolean detalle = lejos < 14; luz = luces.en(m.o().x(), m.o().y() + 1.1, m.o().z()); if (!propio) mochila(m, fold);
        for (Brazo b : a.b) brazo(b, m, pt, fold, detalle, lejos);
    }

    private void brazo(Brazo b, Marco m, float pt, double fold, boolean detalle, double lejos) {
        if (b.p == null) return; Vec p = b.pO.hacia(b.p, pt), eje = b.ejeO.hacia(b.eje, pt).unidad(b.eje), onda = b.ondaO.hacia(b.onda, pt), lat = b.latO.hacia(b.lat, pt).sobre(eje).unidad(eje.costado()); Vec e = Brazo.enchufe(m, b.lado, b.alto), u = Brazo.sale(m, b.lado, b.alto, e, p);
        double largo = Arnes.largo(p.hasta(e), fold); curva.armar(e, u, p, eje, onda, largo); int n = Curva.N;
        // marcos que acompanan la curva sin girar de golpe
        Vec l = m.der().sobre(u).unidad(u.costado()); for (int i = 0; i <= n; i++) { int h = Math.max(0, i - 1), j = Math.min(n, i + 1); Vec t = new Vec(curva.x[j] - curva.x[h], curva.y[j] - curva.y[h], curva.z[j] - curva.z[h]).unidad(eje); l = l.sobre(t).unidad(t.costado()); lado[i] = l; tang[i] = t; }
        // el segmento y la garra son iguales cada 120 grados: se elige el giro mas parecido al de antes
        Vec f = l.sobre(eje).unidad(lat), g = eje.cruz(f); double giro = Math.atan2(lat.punto(g), lat.punto(f)), tercio = Math.PI * 2 / 3; giro += tercio * Math.round((b.torcion - giro) / tercio); if (Math.abs(giro) > 2.6) giro -= tercio * Math.round(giro / tercio); b.torcion = giro;
        double total = curva.largo(), paso = lejos > 30 ? SEPARA * 1.5 : SEPARA; Pieza z = detalle ? CERCA : LEJOS; int k = 0;
        for (double d = total - paso * .42; d > 0; d -= paso, k++) { double x = curva.indice(d); int i = Math.min(n - 1, (int) x); double r = x - i; double px = curva.x[i] + (curva.x[i + 1] - curva.x[i]) * r, py = curva.y[i] + (curva.y[i + 1] - curva.y[i]) * r, pz = curva.z[i] + (curva.z[i + 1] - curva.z[i]) * r;
            if (k % 5 == 0) luz = luces.en(px, py, pz); if (propio) { double ax = px - cx, ay = py - cy, az = pz - cz; if (ax * ax + ay * ay + az * az < .22) continue; }
            Vec t = tang[i].hacia(tang[i + 1], r).unidad(eje), a = lado[i].hacia(lado[i + 1], r).sobre(t).unidad(t.costado()); double y = giro * d / total; Vec c = t.cruz(a); a = a.por(Math.cos(y)).mas(c, Math.sin(y)); c = t.cruz(a);
            double s = 1.02 - .27 * d / total; pieza(z, px, py, pz, a, c, t, s, paso / SEPARA, k % 7 == 3 ? .86F : 1 - (k * 37 % 11) * .008F); }
        luz = luces.en(p.x() - eje.x() * .1, p.y() - eje.y() * .1, p.z() - eje.z() * .1); garra(p, lat, eje.cruz(lat), eje, b.apO + (b.ap - b.apO) * pt, b.puO + (b.pu - b.puO) * pt, b.brilloO + (b.brillo - b.brilloO) * pt);
    }

    private void pieza(Pieza z, double px, double py, double pz, Vec a, Vec c, Vec t, double s, double alto, float tono) {
        for (int i = 0; i < z.n; i++) { int o = i * 24; for (int k = 0; k < 4; k++) { int j = o + k * 6, w = k * 6; double x = z.p[j] * s, y = z.p[j + 1] * s, h = z.p[j + 2] * alto, nx = z.p[j + 3], ny = z.p[j + 4], nz = z.p[j + 5];
                q[w] = px + a.x() * x + c.x() * y + t.x() * h; q[w + 1] = py + a.y() * x + c.y() * y + t.y() * h; q[w + 2] = pz + a.z() * x + c.z() * y + t.z() * h; q[w + 3] = a.x() * nx + c.x() * ny + t.x() * nz; q[w + 4] = a.y() * nx + c.y() * ny + t.y() * nz; q[w + 5] = a.z() * nx + c.z() * ny + t.z() * nz; }
            cara(z.zona[i], z.tono[i] * tono); }
    }

    private void garra(Vec p, Vec a, Vec c, Vec t, double abre, double dobla, double brillo) {
        double s = GARRA, ca = Math.cos(abre), sa = Math.sin(abre), cb = Math.cos(abre + dobla), sb = Math.sin(abre + dobla), er = Modelo.CODO_R - Modelo.BASE_R, ez = Modelo.CODO_Z - Modelo.BASE_Z, kr = Modelo.BASE_R + er * ca + ez * sa, kz = Modelo.BASE_Z + ez * ca - er * sa; int n = Modelo.DEDO.length; double[][] d = new double[n][4];
        for (int i = 0; i < n; i++) { float[] f = Modelo.DEDO[i]; for (int k = 0; k < 2; k++) { double r = f[k * 2], z = f[k * 2 + 1]; if (i <= Modelo.CODO) { r -= Modelo.BASE_R; z -= Modelo.BASE_Z; d[i][k * 2] = Modelo.BASE_R + r * ca + z * sa; d[i][k * 2 + 1] = Modelo.BASE_Z + z * ca - r * sa; } else { r -= Modelo.CODO_R; z -= Modelo.CODO_Z; d[i][k * 2] = kr + r * cb + z * sb; d[i][k * 2 + 1] = kz + z * cb - r * sb; } } }
        for (int f = 0; f < 3; f++) { double w = f * Math.PI * 2 / 3; Vec r = a.por(Math.cos(w)).mas(c, Math.sin(w)), y = t.cruz(r);
            for (int i = 0; i < n - 1; i++) { double[] g = d[i], h = d[i + 1]; double w0 = Modelo.DEDO[i][4], w1 = Modelo.DEDO[i + 1][4], dr = h[0] - g[0], dz = h[1] - g[1], l = Math.hypot(dr, dz) + 1e-9, nr = dz / l, nz = -dr / l; float tono = i == Modelo.CODO - 1 || i == Modelo.CODO ? .86F : 1;
                // afuera, adentro y los dos cantos; las normales un poco abiertas redondean el metal
                for (int e = 0; e < 2; e++) { int o = e * 2; double b = e == 0 ? 1 : -1; dedo(0, p, r, y, t, s, g[o], -w0, g[o + 1], nr * b, -.45, nz * b); dedo(1, p, r, y, t, s, g[o], w0, g[o + 1], nr * b, .45, nz * b); dedo(2, p, r, y, t, s, h[o], w1, h[o + 1], nr * b, .45, nz * b); dedo(3, p, r, y, t, s, h[o], -w1, h[o + 1], nr * b, -.45, nz * b); cara(PULIDO, e == 0 ? tono : tono * .72F); }
                for (int e = -1; e < 2; e += 2) { dedo(0, p, r, y, t, s, g[0], w0 * e, g[1], nr * .4, e, nz * .4); dedo(1, p, r, y, t, s, g[2], w0 * e, g[3], -nr * .4, e, -nz * .4); dedo(2, p, r, y, t, s, h[2], w1 * e, h[3], -nr * .4, e, -nz * .4); dedo(3, p, r, y, t, s, h[0], w1 * e, h[1], nr * .4, e, nz * .4); cara(PULIDO, .85F); } }
            // la palma: un costado y su parte del frente
            Vec u = a.por(Math.cos(w - Math.PI / 3)).mas(c, Math.sin(w - Math.PI / 3)), v = a.por(Math.cos(w + Math.PI / 3)).mas(c, Math.sin(w + Math.PI / 3)); double k = Modelo.PALMA * s, al = Modelo.PALMA_ALTO * s;
            pone(0, p.mas(u, k).mas(t, -.02), r); pone(1, p.mas(v, k).mas(t, -.02), r); pone(2, p.mas(v, k).mas(t, al), r); pone(3, p.mas(u, k).mas(t, al), r); cara(ACERO, .9F);
            Vec me = p.mas(t, al), ma = p.mas(t, -.02); pone(0, me, t); pone(1, me.mas(u, k), t.mas(u, .4).unidad()); pone(2, me.mas(u.mas(v), k * .5), t); pone(3, me.mas(v, k), t.mas(v, .4).unidad()); cara(ACERO, .55F); Vec at = t.por(-1); pone(0, ma, at); pone(1, ma.mas(u, k), at); pone(2, ma.mas(u.mas(v), k * .5), at); pone(3, ma.mas(v, k), at); cara(ACERO, .6F); }
        disco(p.mas(t, Modelo.PALMA_ALTO * s + .006), a, c, t, .036, brillo);
    }
    private void dedo(int k, Vec p, Vec r, Vec y, Vec t, double s, double a, double b, double c, double nr, double ny, double nz) { double l = 1 / Math.sqrt(nr * nr + ny * ny + nz * nz); a *= s; b *= s; c *= s; nr *= l; ny *= l; nz *= l; int o = k * 6;
        q[o] = p.x() + r.x() * a + y.x() * b + t.x() * c; q[o + 1] = p.y() + r.y() * a + y.y() * b + t.y() * c; q[o + 2] = p.z() + r.z() * a + y.z() * b + t.z() * c; q[o + 3] = r.x() * nr + y.x() * ny + t.x() * nz; q[o + 4] = r.y() * nr + y.y() * ny + t.y() * nz; q[o + 5] = r.z() * nr + y.z() * ny + t.z() * nz; }
    /** Luz de redstone: brilla igual de dia que de noche. */
    private void disco(Vec p, Vec a, Vec c, Vec t, double r, double brillo) { int n = 6; float k = (float) Math.max(.25, Math.min(1, brillo)); int col = 0xFF000000 | (int) (255 * k) << 16 | (int) (255 * k) << 8 | (int) (255 * k); Vec[] v = new Vec[n]; for (int i = 0; i < n; i++) { double w = i * Math.PI * 2 / n; v[i] = a.por(Math.cos(w)).mas(c, Math.sin(w)); }
        for (int i = 0; i < n; i += 2) { Vec[] g = {Vec.CERO, v[i], v[(i + 1) % n], v[(i + 2) % n]}; for (Vec w : g) { Vec at = p.mas(w, r); out.v(at.x(), at.y(), at.z(), .75F + (float) w.punto(a) * .22F, .75F + (float) w.punto(c) * .22F, col, -1); } caras++; } }

    /** La mochila: una placa con los cuatro enchufes y dos correas. */
    private void mochila(Marco m, double fold) {
        caja(m, -.205, .84, -.255, .205, 1.42, -.135, ACERO, .82F, .03); caja(m, -.10, .92, -.30, .10, 1.36, -.25, PULIDO, .8F, .02); caja(m, -.262, 1.27, -.142, .262, 1.34, .142, GOMA, 1, 0); caja(m, -.262, .90, -.142, .262, .97, .142, GOMA, 1, 0); caja(m, -.06, 1.245, .135, .06, 1.365, .165, ACERO, .9F, .01); caja(m, -.06, .875, .135, .06, .995, .165, ACERO, .9F, .01);
        for (int i = 0; i < 4; i++) { int l = i % 2 == 0 ? 1 : -1, a = i < 2 ? 1 : -1; Vec e = Brazo.enchufe(m, l, a), u = Brazo.salida(m, l, a), c = m.der().sobre(u).unidad(); pieza(CERCA, e.x(), e.y(), e.z(), c, u.cruz(c), u, 1.22, 1.5, .8F); }
        disco(m.punto(0, 1.13, -.303), m.der(), m.arr(), m.fre().por(-1), .05, .8 - fold * .3); disco(m.punto(0, 1.305, .167), m.der(), m.arr(), m.fre(), .028, .8 - fold * .3);
    }
    private void caja(Marco m, double x0, double y0, double z0, double x1, double y1, double z1, int zona, float tono, double b) {
        double[] lo = {x0, y0, z0}, hi = {x1, y1, z1}; for (int k = 0; k < 3; k++) for (int s = -1; s < 2; s += 2) { int g = (k + 1) % 3, h = (k + 2) % 3; for (int i = 0; i < 4; i++) { double[] p = new double[3], n = new double[3]; p[k] = s < 0 ? lo[k] : hi[k]; int e = i == 1 || i == 2 ? 1 : -1, f = i > 1 ? 1 : -1; p[g] = e < 0 ? lo[g] : hi[g]; p[h] = f < 0 ? lo[h] : hi[h]; n[k] = s; n[g] = e * (b > 0 ? .38 : 0); n[h] = f * (b > 0 ? .38 : 0); pone(i, m.punto(p[0], p[1], p[2]), m.dir(n[0], n[1], n[2]).unidad()); } cara(zona, tono); }
    }
    private void pone(int k, Vec p, Vec n) { int o = k * 6; q[o] = p.x(); q[o + 1] = p.y(); q[o + 2] = p.z(); q[o + 3] = n.x(); q[o + 4] = n.y(); q[o + 5] = n.z(); }

    /** Manda la cara que esta en q, del lado correcto y con su reflejo. */
    private void cara(int zona, float tono) {
        double ax = q[6] - q[0], ay = q[7] - q[1], az = q[8] - q[2], bx = q[12] - q[0], by = q[13] - q[1], bz = q[14] - q[2]; double gx = ay * bz - az * by, gy = az * bx - ax * bz, gz = ax * by - ay * bx; boolean gira = gx * (q[3] + q[15]) + gy * (q[4] + q[16]) + gz * (q[5] + q[17]) < 0;
        float u0 = (zona & 1) * .5F + .25F, v0 = (zona >> 1) * .5F + .25F; int c = Math.max(0, Math.min(255, (int) (255 * tono))), col = 0xFF000000 | c << 16 | c << 8 | c; caras++;
        for (int i = 0; i < 4; i++) { int o = (gira ? 3 - i : i) * 6; double ex = q[o] - cx, ey = q[o + 1] - cy, ez = q[o + 2] - cz, l = 1 / Math.max(.05, Math.sqrt(ex * ex + ey * ey + ez * ez)); ex *= l; ey *= l; ez *= l;
            // ejes de la camara, enderezados hacia este punto
            double r = rx * ex + ry * ey + rz * ez, h = ux * ex + uy * ey + uz * ez, a = (rx - ex * r) * q[o + 3] + (ry - ey * r) * q[o + 4] + (rz - ez * r) * q[o + 5], b = (ux - ex * h) * q[o + 3] + (uy - ey * h) * q[o + 4] + (uz - ez * h) * q[o + 5];
            out.v(q[o], q[o + 1], q[o + 2], u0 + (float) Math.max(-1, Math.min(1, a)) * .235F, v0 - (float) Math.max(-1, Math.min(1, b)) * .235F, col, luz); }
    }
}
