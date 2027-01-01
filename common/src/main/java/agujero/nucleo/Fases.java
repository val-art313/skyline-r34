package agujero.nucleo;

/** Los tiempos del evento, en ticks (20 por segundo). Lo usan el servidor y el jugador. */
public final class Fases {
    /** La luna llega hasta el sol. */ public static final int LLEGA = 1200;
    /** Silencio con el sol tapado, y se abre. */ public static final int ABRE = 1300;
    /** Empieza a tragarse el cielo. */ public static final int TRAGA = ABRE + 6000;
    /** Se despierta. */ public static final int FIN = TRAGA + 180;
    private Fases() { }
    public static float suave(float x) { x = Math.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    public static float entre(float t, float a, float b) { return suave((t - a) / (b - a)); }
    /** Cuanto del sol esta tapado. */ public static float tapado(float t) { return entre(t, LLEGA - 260, LLEGA); }
    /** A cuantos grados del sol va la luna. */ public static float separada(float t) { float k = Math.clamp(t / LLEGA, 0, 1); return -78 * (float) Math.pow(1 - k, 1.35); }
    /** Cuanto cambia el cielo: 0 es un dia comun, 1 es todo rojizo. */ public static float cielo(float t) { return .62F * entre(t, 420, LLEGA) + .38F * entre(t, ABRE, ABRE + 70); }
    /** Penumbra mientras el sol esta tapado y todavia no se abrio. */ public static float penumbra(float t) { return entre(t, LLEGA - 260, LLEGA) * (1 - entre(t, ABRE, ABRE + 50)); }
    /** Cuanto se formo el agujero. */ public static float forma(float t) { return entre(t, ABRE, ABRE + 90); }
    /** Medio lado del cuadro donde se dibuja, a 100 bloques del ojo. */
    public static float tamanio(float t) { float f = forma(t), crece = Math.clamp((t - ABRE) / (TRAGA - ABRE), 0, 1), fin = Math.clamp((t - TRAGA) / (FIN - TRAGA), 0, 1); return (10 + 38 * f + 62 * (float) Math.pow(crece, 1.2)) * (1 + 7 * fin * fin * fin); }
    /** Fuerza de la atraccion. */ public static float fuerza(float t) { return t < ABRE ? 0 : entre(t, ABRE, ABRE + 200) * (.7F + .3F * Math.clamp((t - ABRE) / (TRAGA - ABRE), 0, 1)); }
    public static boolean abierto(int t) { return t >= ABRE && t < FIN; }
}
