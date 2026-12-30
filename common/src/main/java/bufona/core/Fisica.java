package bufona.core;

/** Resortes: lo que cuelga (cola, orejas, gorro, pelo) llega tarde y se pasa de largo, y las rodillas amortiguan al caer. Un paso por tick; no depende del juego. */
public final class Fisica {
    /** Posicion, velocidad y posicion del tick anterior de cada resorte: vertical, adelante, costado y amortiguacion. */ private final float[] x = new float[4], v = new float[4], o = new float[4]; private boolean piso = true; private float caida;
    private static float tope(float a, float m) { return Math.max(-m, Math.min(m, a)); }
    private void resorte(int i, float meta, float k, float freno, float max) { o[i] = x[i]; v[i] += (meta - x[i]) * k - v[i] * freno; x[i] = tope(x[i] + v[i], max); }
    /** Lo que se movio en este tick, en bloques (sube, adelante, a su derecha), y cuanto giro, en grados. */
    public void paso(float sube, float adelante, float derecha, float giro, boolean enPiso) {
        if (Math.abs(sube) > 3 || Math.abs(adelante) > 3 || Math.abs(derecha) > 3) { sube = adelante = derecha = giro = 0; caida = 0; } // aparecio en otro lado: no es un golpe
        if (enPiso && !piso && caida < -.12F) v[3] += tope(-caida * 1.3F, 1); else if (!enPiso && piso && sube > .1F) v[3] -= .14F; piso = enPiso; caida = enPiso ? 0 : sube;
        resorte(0, tope(sube * 95, 60), .24F, .2F, 70); resorte(1, tope(adelante * 80, 34), .2F, .22F, 46); resorte(2, tope(derecha * 60 + giro * 1.1F, 34), .2F, .2F, 46); resorte(3, 0, .26F, .36F, 1);
    }
    public void quieta() { for (int i = 0; i < 4; i++) x[i] = v[i] = o[i] = 0; piso = true; caida = 0; }
    private float en(int i, float pt) { return o[i] + (x[i] - o[i]) * pt; }
    /** Positivo cuando sube: lo que cuelga queda abajo. */ public float vertical(float pt) { return en(0, pt); }
    public float adelante(float pt) { return en(1, pt); } public float costado(float pt) { return en(2, pt); }
    /** De -1 (estirada) a 1 (rodillas bien dobladas). */ public float amortigua(float pt) { return en(3, pt); }
}
