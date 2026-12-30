package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Cuadro.*;

/** Convierte un cuadro en la pose final: arma todo desde la cadera y calcula solo las rodillas y los codos. */
public final class Esqueleto {
    private final Giro cadera = new Giro(), pecho = new Giro(), a = new Giro(), b = new Giro(), c = new Giro();
    private final float[] p = new float[3], q = new float[3];
    private float dobla;

    /**
     * Dobla una pierna (signo 1) o un brazo (signo -1) de mitades l1 y l2 para que la punta llegue a (tx,ty,tz), contado desde el pivote.
     * (px,py,pz) es hacia donde apunta la rodilla o el codo.
     */
    private void llegar(float l1, float l2, int signo, float tx, float ty, float tz, float px, float py, float pz, Giro sal) {
        float d = (float) Math.sqrt(tx * tx + ty * ty + tz * tz), largo = l1 + l2, blando = .06F; if (d < 1e-3F) { ty = d = 1e-3F; }
        float nx = tx / d, ny = ty / d, nz = tz / d;
        if (d > largo - blando) d = largo - blando * (float) Math.exp(-(d - largo + blando) / blando); // no se estira de golpe
        d = Math.max(d, signo > 0 ? 6.5F : 5.2F); // mas doblado la articulacion quedaria en punta
         float th = (float) Math.acos(Giro.limitar((d * d - l1 * l1 - l2 * l2) / (2 * l1 * l2), -1, 1)); dobla = signo * th;
        float y = (l1 + l2 * Giro.cos(th)) / d, z = signo * l2 * Giro.sin(th) / d;
        float hx = signo * (py * nz - pz * ny), hy = signo * (pz * nx - px * nz), hz = signo * (px * ny - py * nx), h = (float) Math.sqrt(hx * hx + hy * hy + hz * hz); // eje de la bisagra
        if (h < 1e-3F) { hx = 1; hy = hz = 0; } else { hx /= h; hy /= h; hz /= h; }
        float kx = hy * nz - hz * ny, ky = hz * nx - hx * nz, kz = hx * ny - hy * nx;
        sal.ejes(hx, hy, hz, nx * y - kx * z, ny * y - ky * z, nz * y - kz * z, nx * z + kx * y, ny * z + ky * y, nz * z + kz * y);
    }

    /** @param miraX, miraY hacia donde mira la cabeza, en grados; @param sube pixeles que se levanta todo */
    public void armar(Cuadro f, float miraX, float miraY, float sube, Pose s) {
        float[] v = f.v; cadera.grados(v[CP], v[CG], v[CR]); pecho.por(cadera, b.grados(v[PP], v[PG], v[PR]));
        float hx = v[CX], hy = 12 + v[CY] - sube, hz = v[CZ];
        pecho.girar(0, 12, 0, p); float nx = hx - p[0], ny = hy - p[1], nz = hz - p[2]; // el cuello, contando desde la cadera
        lugar(s, Pose.TORSO, nx, ny, nz); s.giro[Pose.TORSO].poner(pecho); lugar(s, Pose.CABEZA, nx, ny, nz); s.giro[Pose.CABEZA].grados(miraX + v[KP], miraY + v[KG], v[KR]);
        for (int l = 0; l < 2; l++) {
            int i = PIE + l * POR_PIE, parte = Pose.PIERNA_D + l, lado = l == 0 ? -1 : 1;
            a.grados(v[CP] * .5F, v[CG], v[CR]).girar(1.9F * lado, 0, 0, p); p[0] += hx; p[1] += hy; p[2] += hz;
            float ab = v[i + ABRE] * lado * Giro.RAD; b.grados(0, v[CG] * .6F, 0).girar(Giro.sin(ab), 0, -Giro.cos(ab), q);
            llegar(6, 6, 1, v[i] - p[0], 24 - v[i + Y] - sube - p[1], v[i + Z] - p[2], q[0], q[1], q[2], s.giro[parte]); s.dobla[parte] = dobla; lugar(s, parte, p[0], p[1], p[2]);
        }
        for (int l = 0; l < 2; l++) {
            int i = BRAZO + l * POR_BRAZO, parte = Pose.BRAZO_D + l, lado = l == 0 ? -1 : 1, e = -lado;
            pecho.girar(5 * lado, 2 - v[i + HA], -v[i + HF], p); float x = p[0] + nx, y = p[1] + ny, z = p[2] + nz; lugar(s, parte, x, y, z); s.muneca[l] = v[i + BM];
            c.por(b.grados(v[i], v[i + BG] * e, v[i + BR] * e), a.grados(0, v[i + BT] * e, 0)); Giro g = s.giro[parte].por(pecho, c); float codo = -Math.max(0, v[i + BC]) * Giro.RAD, fija = Giro.limitar(v[i + FIJA], 0, 1);
            if (fija > .001F) {
                float ab = v[i + FCODO] * Giro.RAD; pecho.girar(lado * Giro.sin(ab), Giro.cos(ab), .55F, q); b.poner(g);
                llegar(Pose.CODO, 5.5F, -1, v[i + FX] - x, v[i + FY] - sube - y, v[i + FZ] - z, q[0], q[1], q[2], c); g.entre(b, c, fija); codo += (dobla - codo) * fija;
            }
            s.dobla[parte] = codo;
        }
    }
    private static void lugar(Pose s, int i, float x, float y, float z) { s.lugar[i][0] = x; s.lugar[i][1] = y; s.lugar[i][2] = z; }
}
