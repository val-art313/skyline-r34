package garras.core;

/** Como se mueve el jugador colgado de sus garras. No usa nada de Minecraft: recibe las teclas y el terreno y devuelve la velocidad. */
public final class Trepador {
    /** Hasta donde llegan los brazos, y a que distancia del cuerpo quedan la pared y el techo. */
    public static final double ALCANCE = 4.2, PARED = .75, TECHO = .85;
    static final double PASO = .175, RAPIDO = .275;

    public static final class Teclas { public double adelante, costado; public boolean salto, soltar, rapido; }

    public boolean activo; public Vec vel = Vec.CERO, normal = Vec.ARRIBA; private int cara = -1, espera; /** Ticks que faltan para olvidar que se pidio agarrarse en el aire. */ private int pide;
    /** Para que apretar el salto muchas veces seguidas no suelte y agarre sin parar: cuanto hace del ultimo toque, y del ultimo salto desde las garras. */
    private int sinTocar = 99, desdeSalto = 99; private Vec dejada = Vec.CERO; static final int PAUSA = 9, FIRME = 12, IMPULSO = 12; /** Se agarro de lejos y los brazos lo estan acercando: hasta llegar no cuenta el piso. */ private boolean acerca; private double hueco = PARED;
    /** Hace cuantos ticks que esta agarrado. */ public int tiempo;

    public void soltar(int esperar) { activo = false; cara = -1; espera = esperar; tiempo = 0; }

    /** En el aire y con algo pendiente: hace falta mirar el terreno. */ public boolean pidiendo() { return espera > 0 || pide > 0; }
    /** Acaba de saltar con las garras y todavia no piso el suelo. */ public boolean saltando() { return desdeSalto < 60; }
    /** Un tick en que no hace falta mirar el terreno. */ public void descansar(boolean salto, boolean suelo) { contar(salto, suelo); if (espera > 0) espera--; pide = 0; }
    private void contar(boolean salto, boolean suelo) { sinTocar = salto ? 0 : Math.min(99, sinTocar + 1); desdeSalto = suelo ? 99 : Math.min(99, desdeSalto + 1); }

    public static Vec mirada(float yaw, float pitch) { double a = Math.toRadians(yaw), b = Math.toRadians(pitch); return new Vec(-Math.sin(a) * Math.cos(b), -Math.sin(b), Math.cos(a) * Math.cos(b)); }
    public static Vec frente(float yaw) { double a = Math.toRadians(yaw); return new Vec(-Math.sin(a), 0, Math.cos(a)); }
    public static Vec derecha(float yaw) { double a = Math.toRadians(yaw); return new Vec(-Math.cos(a), 0, -Math.sin(a)); }
    /** Sobre una pared, "adelante" es para arriba; sobre un techo, para donde mira. */
    static Vec subida(Vec n, Vec frente) { double t = Math.max(0, Math.min(1, (Math.abs(n.y()) - .5) / .35)); t = t * t * (3 - 2 * t); return Vec.ARRIBA.por(1 - t).mas(frente, t).sobre(n).unidad(frente); }

    /**
     * Un tick. suelo: esta parado en el piso; choca: esta empujando contra algo; puedeAire: se puede agarrar en el aire con la tecla de salto.
     * Devuelve la velocidad que tiene que llevar el cuerpo, o null si no esta agarrado.
     */
    public Vec tick(Terreno t, Vec pies, Vec ahora, float yaw, float pitch, Teclas k, boolean suelo, boolean choca, boolean puedeAire) {
        boolean aparte = sinTocar >= PAUSA, firme = sinTocar >= FIRME; contar(k.salto, suelo); if (espera > 0) espera--;
        // en el aire alcanza con un toque; si viene de saltar desde el piso, tiene que ser un toque aparte y no parte de una rafaga
        if (pide > 0) pide--; if (k.salto && !activo && !suelo && (aparte || saltando() || ahora.y() < -.6)) pide = 10; if (suelo || k.soltar) pide = 0; Vec frente = frente(yaw), mira = mirada(yaw, pitch);
        if (!activo) {
            if (espera > 0 || k.soltar) return null; Terreno.Contactos c = t.contactos(pies, ALCANCE);
            // recien saltado no vuelve a la pared que acaba de dejar: el toque queda anotado hasta que termina el impulso
            if (desdeSalto < IMPULSO) { for (int i = 0; i < 6; i++) if (c.dir[i] != null && c.dir[i].punto(dejada) > .6) c.dir[i] = null; if (pide > 0) pide = 10; }
            int m = c.mejor(false); if (m < 0) return null;
            boolean camina = k.adelante > 0 && choca && alta(t, pies, frente); // un escalon de un bloque se salta como siempre
            boolean aire = puedeAire && !suelo && pide > 0;
            if (!camina && !aire) return null;
            if (camina) { double b = 9; for (int i = 0; i < 6; i++) if (i != 2 && i != 3 && c.dir[i] != null && c.d[i] < .4 && c.dir[i].punto(frente) < b) { b = c.dir[i].punto(frente); m = i; } }
            activo = true; pide = 0; acerca = c.d[m] > 1.2; tiempo = 0; cara = m; normal = c.dir[m]; vel = ahora.tope(2); hueco = gap(normal); k.salto = false;
        }
        tiempo++; if (k.soltar) { soltar(4); return vel.por(.5); }
        Terreno.Contactos c = t.contactos(pies, ALCANCE + .6); int m = c.mejor(false);
        // arriba de la pared ya no queda de donde colgarse: el piso de arriba pasa a ser lo mas cercano
        if (acerca && (cara < 0 || cara == 2 || c.dir[cara] == null || c.d[cara] < 1.2 || tiempo > 60)) acerca = false; if (acerca) m = cara;
        else if (m < 0 || c.d[m] > 1.6 && c.dir[2] != null && c.d[2] < c.d[m]) m = 2;
        if (c.dir[m] == null) { soltar(3); return vel; }
        if (!acerca && cara >= 0 && cara != m && c.dir[cara] != null && (cara != 2 || m == 2)) {
            // no salta de una cara a otra por un pelo, ni deja la pared por el techo mientras sigue empujando contra ella
            Vec w = deseo(k, c.dir[m], frente, mira, yaw); if (cara != 2 && m != 2 && (c.d[m] > c.d[cara] - .1 || c.d[cara] < 1.3 && w.punto(c.dir[cara]) < -.5)) m = cara;
        }
        Vec n = c.dir[m]; if (cara != m) hueco = Math.max(.3, Math.min(hueco, c.d[m])); cara = m; normal = normal.punto(n) < -.3 ? n : normal.hacia(n, .35).unidad(n); Vec w = deseo(k, normal, frente, mira, yaw);
        if (m == 2 && n.y() > .97) { double alto = c.d[2]; if (alto < 1.4 || suelo) { Vec v = w.por(k.rapido ? .26 : .2); soltar(5); return new Vec(v.x(), Math.min(0, vel.y()), v.z()); } }
        if (suelo && w.y() <= .3 && tiempo > 6) { soltar(5); return new Vec(w.x() * .1, 0, w.z() * .1); }
        if (k.salto && firme && tiempo > 6) { dejada = n.y() < -.6 ? Vec.CERO : n; desdeSalto = 0; Vec v = normal.y() < -.6 ? new Vec(mira.x() * .4, Math.min(-.12, mira.y() * .4), mira.z() * .4) : mira.por(.45).mas(normal, .32).mas(0, .26, 0); soltar(6); return v; }
        // de espaldas a la pared, avanzar estira los brazos y aleja el cuerpo: asi se cruza de una pared a la otra
        double lejos = k.adelante > 0 ? Math.max(0, n.punto(mira) - .35) / .65 : 0; double quiere = gap(normal) + lejos * 2.2; hueco += (quiere - hueco) * .12;
        for (int i = 0; i < 6; i++) if (i != 2 && c.dir[i] != null && w.punto(c.dir[i]) < 0) w = w.mas(c.dir[i], -w.punto(c.dir[i]) * Math.max(0, Math.min(1, (.5 - c.d[i]) / .25)));
        double e = hueco - c.d[m], tira = c.d[m] > 1.6 ? .5 : .2; Vec v = w.por(k.rapido ? RAPIDO : PASO).mas(n, Math.max(-tira, Math.min(.2, e * .3)));
        for (int i = 0; i < 6; i++) if (i != m && i != 2 && c.dir[i] != null && c.d[i] < .3) v = v.mas(c.dir[i], (.3 - c.d[i]) * .4);
        vel = vel.hacia(v, tiempo < 5 ? .5 : .35); return vel;
    }
    private static double gap(Vec n) { double t = Math.max(0, -n.y()); return PARED + (TECHO - PARED) * t; }
    private static Vec deseo(Teclas k, Vec n, Vec frente, Vec mira, float yaw) {
        double dentro = Math.max(0, -mira.punto(n)); Vec f = mira.sobre(n).mas(subida(n, frente), dentro); double l = f.largo(); f = l < .15 ? Vec.CERO : l < .6 ? f.por(1 / .6) : f.por(1 / l);
        Vec d = derecha(yaw).sobre(n); d = d.largo() < .3 ? Vec.CERO : d.unidad(); return f.por(k.adelante).mas(d, k.costado).tope(1);
    }
    /** La pared de adelante es mas alta que un escalon. */
    private static boolean alta(Terreno t, Vec pies, Vec frente) { return t.rayo(pies.mas(0, 1.3, 0), frente, .75) != null && t.rayo(pies.mas(0, .3, 0), frente, .75) != null || t.rayo(pies.mas(0, 1.7, 0), frente, .75) != null && t.rayo(pies.mas(0, .9, 0), frente, .75) != null; }
}
