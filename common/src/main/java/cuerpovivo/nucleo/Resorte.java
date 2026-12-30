package cuerpovivo.nucleo;

/** Un resorte con freno: da peso y rebote a lo que lo sigue. */
public final class Resorte {
    public float v, vel;
    private final float fuerza, freno;
    /** @param veces vueltas por tick si no tuviera freno; @param amortigua 1 = sin rebote */
    public Resorte(float veces, float amortigua) { float o = (float) (veces * Math.PI * 2); fuerza = o * o; freno = 2 * amortigua * o; }
    public float mover(float meta, float dt) {
        while (dt > 0) { float h = Math.min(dt, .2F); vel += (fuerza * (meta - v) - freno * vel) * h; v += vel * h; dt -= h; }
        if (!(Math.abs(v) < 1e4F)) { v = meta; vel = 0; }
        return v;
    }
}
