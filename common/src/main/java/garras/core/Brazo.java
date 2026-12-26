package garras.core;

/** Un brazo mecanico: nace en la espalda y termina en una garra. Se agarra, da pasos y se mueve con peso propio. */
public final class Brazo {
    public enum Modo { LIBRE, PASO, AGARRE }
    /** Largo que ocupa la garra apoyada, desde la muneca hasta la pared. */ static final double APOYO = alcance(ABRE_AGARRE(), CIERRA_AGARRE());
    static final double MAX = 4.7;
    private static double ABRE_AGARRE() { return .30; } private static double CIERRA_AGARRE() { return .34; }

    public final int i; /** lado: 1 derecha, -1 izquierda; alto: 1 de arriba, -1 de abajo. */ final int lado, alto;
    public Modo modo = Modo.LIBRE; Vec ancla, anclaN; int quieto;
    private Vec desde, desdeN, hasta, hastaN; private double t, dura, salto; private boolean sale;
    /** Muneca y direccion en que apunta la garra; ap es cuanto se abren los dedos y pu cuanto se endereza la punta. */
    Vec p, pO, v = Vec.CERO, eje, ejeO, onda = Vec.CERO, ondaO = Vec.CERO; private Vec ondaV = Vec.CERO, medio; double ap, apO, pu, puO, apV, brillo, brilloO;
    /** Un costado de la garra: no gira mientras esta clavada. */ Vec lat = new Vec(1, 0, 0), latO = lat; /** Lo que va torcido el brazo de punta a punta; lo lleva el dibujo. */ double torcion;

    Brazo(int i) { this.i = i; lado = i % 2 == 0 ? 1 : -1; alto = i < 2 ? 1 : -1; }

    /** Donde se enchufa en la espalda. */ static Vec enchufe(Marco m, int lado, int alto) { return m.punto(lado * .135, alto > 0 ? 1.26 : 1.0, -.27); }
    static Vec salida(Marco m, int lado, int alto) { return m.dir(lado * .62, alto > 0 ? .5 : -.12, -.62).unidad(); }
    /** El enchufe gira un poco hacia donde va la garra, asi el brazo no se quiebra al salir. */
    static Vec sale(Marco m, int lado, int alto, Vec e, Vec p) { Vec d = p.menos(e).unidad(); double h = d.punto(m.arr()), s = d.punto(m.der()); return salida(m, lado, alto).mas(m.arr(), h * (h > 0 ? 1.1 : .7)).mas(m.der(), s * .5).unidad(); }

    void nacer(Marco m) { p = pO = enchufe(m, lado, alto).mas(salida(m, lado, alto), .2); eje = ejeO = salida(m, lado, alto); lat = latO = eje.costado(); medio = null; v = onda = ondaO = ondaV = Vec.CERO; modo = Modo.LIBRE; ancla = null; ap = apO = -.2; pu = puO = -.1; }
    void guardar() { pO = p; ejeO = eje; latO = lat; apO = ap; puO = pu; ondaO = onda; brilloO = brillo; }

    void paso(Vec a, Vec n, double rapidez) {
        desde = p; desdeN = eje.por(-1); hasta = a.mas(n, APOYO); hastaN = n; ancla = a; anclaN = n; double d = desde.hasta(hasta); sale = modo == Modo.AGARRE; modo = Modo.PASO; t = 0;
        dura = Math.max(4, Math.min(11, 3.2 + d * 1.7)) / rapidez; salto = Math.min(.75, .22 + d * .14);
    }
    void soltar() { if (modo != Modo.LIBRE) { v = modo == Modo.AGARRE ? anclaN.por(.12) : v; modo = Modo.LIBRE; ancla = null; } }

    /** Avanza un tick. Devuelve true justo cuando la garra se clava. */
    boolean tick(Vec quiere, Vec mira, double abre, double doblada, Vec cuerpoV, double rigidez) { boolean r = mover(quiere, mira, abre, doblada, cuerpoV, rigidez); lat = lat.sobre(eje).unidad(eje.costado()); return r; }
    private boolean mover(Vec quiere, Vec mira, double abre, double doblada, Vec cuerpoV, double rigidez) {
        brillo += ((modo == Modo.AGARRE ? 1 : modo == Modo.PASO ? .75 : .35) - brillo) * .25;
        if (modo == Modo.AGARRE) { quieto++; p = ancla.mas(anclaN, APOYO); eje = anclaN.por(-1); v = Vec.CERO; dedos(ABRE_AGARRE(), CIERRA_AGARRE(), .5); return false; }
        if (modo == Modo.PASO) {
            t += 1 / dura; double k = Math.min(1, t); Vec a = p;
            // se despega de golpe, viaja en arco y acelera al final para clavarse
            double s = k * k * (3 - 2 * k); s = s * .55 + k * k * k * .45 + (1 - Math.abs(2 * k - 1)) * .02; s = Math.min(1, s); double arco = Math.sin(Math.PI * Math.pow(k, .72));
            Vec lift = desdeN.por((1 - k) * (sale ? 1 : .2)).mas(hastaN, .35 + .65 * k); p = desde.hacia(hasta, s).mas(lift.unidad(hastaN), arco * salto); v = p.menos(a);
            double g = Math.min(1, k * 1.25); g = g * g * (3 - 2 * g); Vec viaje = v.largo() > .02 ? v.unidad() : eje; Vec e = desdeN.por(-1).hacia(hastaN.por(-1), g).mas(viaje, .8 * Math.sin(Math.PI * Math.min(1, k * 1.1))); eje = e.unidad(eje);
            double abierta = Math.sin(Math.PI * Math.min(1, k * 1.05)); dedos(ABRE_AGARRE() + .42 * abierta, CIERRA_AGARRE() + .45 * abierta, .55);
            if (k >= 1) { modo = Modo.AGARRE; quieto = 0; p = hasta; eje = hastaN.por(-1); apV = -.2; v = Vec.CERO; return true; }
            return false;
        }
        // libre: la garra flota con inercia hacia donde quiere estar
        Vec f = quiere.menos(p).por(rigidez).mas(v.menos(cuerpoV), -.36); v = v.mas(f).tope(2.6); p = p.mas(v); if (p.hasta(quiere) > 6) { p = quiere; v = cuerpoV; }
        eje = eje.hacia(mira, .22).unidad(mira); dedos(abre, doblada, .16); return false;
    }
    private void dedos(double a, double b, double k) { apV = apV * .55 + (a - ap) * k * .6; ap += apV; pu += (b - pu) * k; }

    /** El medio del brazo llega tarde: es lo que le da peso. */
    void ondular(Marco m, Terreno t, boolean chocar, double largo) {
        Curva c = new Curva(); Vec e = enchufe(m, lado, alto); c.armar(e, sale(m, lado, alto, e, p), p, eje, Vec.CERO, largo); Vec ideal = c.en(.5); if (medio == null) medio = ideal;
        Vec empuja = Vec.CERO; if (chocar) for (double k = .3; k < .85; k += .18) empuja = empuja.mas(t.sacar(c.en(k)));
        ideal = ideal.mas(empuja.tope(.8)); Vec cur = medio.mas(ondaV); ondaV = ondaV.por(.70).mas(ideal.menos(cur), .20); medio = cur; onda = medio.menos(c.en(.5)).tope(Math.min(.9, largo * .25)); if (medio.hasta(ideal) > 2.5) { medio = ideal; ondaV = Vec.CERO; }
    }

    /** Hasta donde llegan las puntas de los dedos, a lo largo de la garra. */
    static double alcance(double abre, double endereza) {
        double pr = Modelo.CODO_R - Modelo.BASE_R, pz = Modelo.CODO_Z - Modelo.BASE_Z, qr = Modelo.PUNTA_R - Modelo.CODO_R, qz = Modelo.PUNTA_Z - Modelo.CODO_Z, a = abre, b = abre + endereza;
        return (Modelo.BASE_Z + pz * Math.cos(a) - pr * Math.sin(a) + qz * Math.cos(b) - qr * Math.sin(b)) * Figura.GARRA;
    }
}
