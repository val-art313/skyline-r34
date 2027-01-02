package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Cuadro.*;

/** Convierte un cuadro en la pose final. Brazos y piernas van siempre rectos: todo cuelga de la cadera. */
public final class Esqueleto {
    private final Giro cadera = new Giro(), pecho = new Giro(), a = new Giro(), b = new Giro();
    private final float[] p = new float[3];

    /** @param miraX, miraY hacia donde mira la cabeza, en grados; @param sube pixeles que se levanta todo */
    public void armar(Cuadro f, float miraX, float miraY, float sube, Pose s) {
        float[] v = f.v; cadera.grados(v[CP], v[CG], v[CR]); pecho.por(cadera, b.grados(v[PP], v[PG], v[PR]));
        float hx = v[CX], hy = 12 + v[CY] - sube, hz = v[CZ];
        float alto = s.torso = Giro.limitar(1 + v[ALTO], .6F, 1.25F); pecho.girar(0, 12 * alto, 0, p); float nx = hx - p[0], ny = hy + v[BAJA] - p[1], nz = hz + v[BAJA] * .75F - p[2]; // el cuello, contando desde la cadera
        lugar(s, Pose.TORSO, nx, ny, nz); s.giro[Pose.TORSO].poner(pecho);
        lugar(s, Pose.CABEZA, nx, ny, nz); s.giro[Pose.CABEZA].grados(miraX + v[KP], miraY + v[KG], v[KR]);
        for (int l = 0; l < 2; l++) {
            int i = PIERNA + l * POR_PIERNA, parte = Pose.PIERNA_D + l, e = l == 0 ? 1 : -1;
            a.grados(0, v[CG], v[CR] * .5F).girar(-1.9F * e, 0, 0, p); lugar(s, parte, p[0] + hx + v[i + LX], p[1] + hy + v[i + LY], p[2] + hz + v[i + LZ]);
            s.giro[parte].grados(v[i], (v[i + LG]) * e + v[CG] * .4F, v[i + LR] * e);
        }
        for (int l = 0; l < 2; l++) {
            int i = BRAZO + l * POR_BRAZO, parte = Pose.BRAZO_D + l, e = l == 0 ? 1 : -1;
            pecho.girar(-5 * e + v[i + HX], 2 * alto - v[i + HA], -v[i + HF], p); float x = p[0] + nx, y = p[1] + ny, z = p[2] + nz; lugar(s, parte, x, y, z);
            Giro g = s.giro[parte].por(pecho, b.grados(v[i], v[i + BG] * e, v[i + BR] * e)); s.muneca[l] = v[i + BM]; float fija = v[i + FIJA];
            if (fija > .001F) { // apunta el brazo recto a un lugar
                float tx = v[i + FX] - x, ty = v[i + FY] - sube - y, tz = v[i + FZ] - z, d = (float) Math.sqrt(tx * tx + ty * ty + tz * tz) + 1e-4F;
                b.euler((float) Math.atan2(tz, ty), 0, -(float) Math.asin(limitar(tx / d))); a.poner(g); g.entre(a, b, Giro.limitar(fija, 0, 1));
            }
        }
    }
    private static float limitar(float v) { return Giro.limitar(v, -1, 1); }
    private static void lugar(Pose s, int i, float x, float y, float z) { s.lugar[i][0] = x; s.lugar[i][1] = y; s.lugar[i][2] = z; }
}
