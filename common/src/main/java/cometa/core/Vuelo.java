package cometa.core;

/** Como se mueve la tabla. No depende del juego: recibe las teclas y hacia donde se mira, y saca la velocidad de este tick. */
public final class Vuelo {
    public static final class Teclas { public boolean adelante, atras, izquierda, derecha, sube, baja, turbo; public void limpiar() { adelante = atras = izquierda = derecha = sube = baja = turbo = false; } }
    public static final double LENTO = .5, RAPIDO = 1.75 /* bloques por tick: 10 y 35 por segundo */;
    public double vx, vy, vz, vel; public float giro, gira; private float timon;
    /** Lo que hay alrededor: distancia al piso, si toca agua, si hay un escalon que se puede subir y si llego muy arriba. */ public double piso = 99; public boolean moja, escalon, techo;

    public void empezar(float g) { vx = vy = vz = vel = 0; giro = g; gira = timon = 0; }
    public void quieta() { vx = vy = vz = vel = 0; gira = timon = 0; }
    public void tick(Teclas k, float mira, float altura, float tabla) {
        giro = tabla; int lado = (k.derecha ? 1 : 0) - (k.izquierda ? 1 : 0); double rapido = Math.min(1, Math.abs(vel) / RAPIDO);
        // A y D mueven el timon (y con el, la vista); la tabla siempre busca apuntar adonde se mira
        timon += (lado * (4.6F - 1.2F * (float) rapido) - timon) * .3F; if (lado == 0 && Math.abs(timon) < .05F) timon = 0; gira = timon;
        if (k.adelante || lado != 0 || Math.abs(timon) > .1F || Math.abs(vel) > .12) { float f = Pose.envolver(mira + gira - giro), max = 9 - 2.5F * (float) rapido; giro = Pose.envolver(giro + Math.max(-max, Math.min(max, f * .32F))); }
        double quiere = k.adelante && !k.atras ? k.turbo ? RAPIDO : LENTO : k.atras && !k.adelante ? -.18 : 0, a = k.atras && vel > 0 ? .11 : quiere > vel ? k.turbo ? .055 : .045 : quiere == 0 ? .025 : .035; vel += Math.max(-a, Math.min(a, quiere - vel)); if (quiere == 0 && Math.abs(vel) < .012) vel = 0;
        // mirando bien para arriba o para abajo, sube o baja; en el medio va derecho, asi se puede mirar el paisaje
        double p = altura > 24 ? altura - 24 : altura < -14 ? altura + 14 : 0, ang = Math.toRadians(Math.max(-62, Math.min(62, p * 1.15))), avanza = Math.max(0, vel), y = k.adelante ? -Math.sin(ang) * avanza : 0, plano = k.adelante ? Math.cos(ang) : 1; if (k.sube) y += .34 + .16 * rapido; if (k.baja) y -= .34 + .16 * rapido;
        vy += (y - vy) * .2; if (Math.abs(vy) < .003 && y == 0) vy = 0; if (vy <= .02 && piso < .4) vy = Math.max(vy, (.42 - piso) * .4); else if (vy < 0 && piso < 1.4) vy = Math.max(vy, -Math.max(0, piso - .38) * .6); if (escalon && avanza > .05) vy = Math.max(vy, .44); if (moja) vy = Math.max(vy, .22); if (techo) vy = Math.min(vy, -.05);
        double r = Math.toRadians(giro), dx = -Math.sin(r) * vel * plano, dz = Math.cos(r) * vel * plano, agarre = .34 - .12 * rapido; vx += (dx - vx) * agarre; vz += (dz - vz) * agarre; if (vel == 0 && vx * vx + vz * vz < 1e-5) vx = vz = 0;
    }
    /** Lo que de verdad se pudo mover. */
    public void choco(double x, double y, double z) {
        double pedia = Math.sqrt(vx * vx + vz * vz), pudo = Math.sqrt(x * x + z * z); if (pudo < pedia - 1e-4) { vel *= Math.max(escalon ? .75 : .2, pudo / pedia); if (Math.abs(x - vx) > 1e-5) vx = x; if (Math.abs(z - vz) > 1e-5) vz = z; } if (Math.abs(y - vy) > 1e-5) vy = y;
    }
}
