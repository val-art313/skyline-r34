package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Cuadro.*;
import static cuerpovivo.nucleo.Giro.*;

/** Mueve a un jugador: mezcla lo que hacen las piernas, el torso y los brazos, y le suma peso e inercia. */
public final class Animador {
    /** Pixeles del modelo que entran en un bloque. */
    public static final float PX = 16 / .9375F;

    /** Un gesto en marcha. Los anteriores se van apagando mientras entra el nuevo. */
    public static final class Gesto { public int cual, lado; public float t, entra; public final float[] v = new float[Acciones.COLS]; public float peso; }
    public final Gesto[] gestos = {new Gesto(), new Gesto(), new Gesto()};

    private final Cuadro f = new Cuadro(), g = new Cuadro(), otro = new Cuadro(), tercero = new Cuadro();
    private final Esqueleto hueso = new Esqueleto();
    private float vel, dirX, dirZ = -1, paso, quieto = 1, corre, agacha, aire, sube, tAire, escala, agua, nada, vuela, sienta, monta, borde, trepa, come, escudo, gira;
    private float lleva, suelta, adelanteAntes, derechaAntes, ladoCorre, tiempoIdle, braceo, vyAire, costado;
    private int comeMano = 1, escudoMano = 2; private boolean pisoAntes = true, primero = true, armado;
    /** Cubrirse con los brazos, y romper bloques: que trabajo, en que parte de la vuelta y cuanto pesa. */
    public float guarda, trabajo, vuelta; public int cualTrabajo, trabajoLado, trabajoAntes; private float resta;
    public final float[] tv = new float[Acciones.COLS];
    private final Resorte cae = new Resorte(.075F, .62F), inclina = new Resorte(.06F, .75F), ladea = new Resorte(.06F, .75F), tuerce = new Resorte(.07F, .6F), brazos = new Resorte(.055F, .42F), empuja = new Resorte(.09F, .5F), hombros = new Resorte(.05F, .5F);

    // ---- avisos
    public void gesto(int cual, int lado) {
        Gesto n = gestos[2]; gestos[2] = gestos[1]; gestos[1] = gestos[0]; gestos[0] = n; n.cual = cual; n.lado = lado; n.t = 0; n.entra = 0; n.peso = 0;
    }
    /** Sigue rompiendo: hay que avisar en cada golpe del juego. */
    public void trabaja(int cual, int lado) {
        if (trabajo < .05F) vuelta = .12F;
        else if (cual != cualTrabajo) vuelta = resto(vuelta);
        cualTrabajo = cual; trabajoLado = lado; resta = 9;
    }
    public boolean trabajando() { return resta > 0; }
    /** Recibio un golpe mientras se cubria. */
    public void aguanta(float fuerza) { empuja.vel += fuerza; }
    public void duele() { tuerce.vel += (resto(tiempoIdle * .37F) > .5F ? 5 : -5); empuja.vel += .9F; }
    public float fase() { return paso; } public float rapidez() { return vel; } public float corriendo() { return corre; } public float golpeCaida() { return cae.v; } public float enAire() { return aire; }
    public float deQuieto() { return quieto; } public float agachadoDe() { return agacha; } public float bordeDe() { return borde; }
    /** 0 colgado, 1 ya subio y suelta las manos. */
    public float apoyado() { return suelta; }

    // ---- cada cuadro
    public void calcular(Datos d, float dt, Pose s) {
        if (primero) { primero = false; dt = Math.max(dt, .05F); pisoAntes = d.piso; agacha = d.agachado ? 1 : 0; }
        if (dt > 0) avanzar(d, Math.min(dt, 10));
        f.limpiar(); if (agacha > .001F) suelo(d); if (agacha < .999F) { g.limpiar(); modelos(d); f.hacia(g, 1 - agacha); }
        if (aire > .001F) { g.limpiar(); aire(d); f.hacia(g, aire); }
        if (escala > .001F) { g.limpiar(); escalera(d); f.hacia(g, escala); }
        if (agua > .001F) { g.limpiar(); flota(d); f.hacia(g, agua); }
        if (vuela > .001F) { g.limpiar(); vuela(d); f.hacia(g, vuela); }
        if (nada > .001F) { g.limpiar(); nada(d); f.hacia(g, nada); }
        if (sienta > .001F) { g.limpiar(); sentado(); f.hacia(g, sienta); }
        peso(d);
        arriba(d);
        if (borde <= .001F) suelta = 0; else { g.limpiar(); borde(d); f.hacia(g, borde); }
        hueso.armar(f, mezcla(d.miraX, -45, nada), d.miraY, d.agachado ? PX / 8 : 0, s);
        s.brazo[0] = s.brazo[1] = 1;
    }

    private void avanzar(Datos d, float dt) {
        float v = (float) Math.sqrt(d.adelante * d.adelante + d.derecha * d.derecha) * PX; if (d.quieto) v = 0;
        vel = seguir(vel, v, .35F, dt);
        if (v > .25F) { float k = 1 - (float) Math.pow(.6, dt), x = -d.derecha * PX / v, z = -d.adelante * PX / v; dirX += (x - dirX) * k; dirZ += (z - dirZ) * k; }
        gira = seguir(gira, d.gira, .35F, dt);
        float enPiso = d.piso ? 1 : 0, giro = Math.min(1.3F, Math.abs(gira) * .11F);
        quieto = seguir(quieto, 1 - suave(vel, .15F, 1.5F), .4F, dt);
        corre = seguir(corre, d.corre && !d.agachado ? 1 : 0, .28F, dt); agacha = seguir(agacha, d.agachado ? 1 : 0, .38F, dt);
        // la vuelta del paso avanza con lo que se recorre: los pies no patinan
        float largo = zancada(), antes = paso; paso = resto(paso + dt * (vel / largo + (vel < 1 ? giro / 11 : 0)) * (1 - .72F * aire));
        if (quieto > .9F && giro < .12F) { float a = resto(paso * 2); if (a > .04F && a < .96F) paso = resto(paso + Math.min(.05F * dt, (1 - a) / 2)); } // termina el paso y junta los pies
        braceo = resto(braceo + dt * .03F); tiempoIdle += dt;
        boolean enBorde = d.borde != Datos.LIBRE, cae1 = !d.piso && !d.escalera && !d.agua && !d.vuela && d.asiento == 0 && !enBorde && d.nada < .5F;
        if (cae1) { tAire += dt; vyAire = d.vy; } else if (d.piso && !pisoAntes) { cae.vel += limitar(-vyAire * 2.4F, .25F, 2.6F); brazos.vel += limitar(-vyAire * 16, 0, 14); tAire = 0; vyAire = 0; } else if (!cae1) tAire = 0;
        pisoAntes = d.piso || !cae1;
        aire = seguir(aire, cae1 && (tAire > 1.2F || d.vy > .1F) ? 1 : 0, cae1 ? .42F : .5F, dt); sube = seguir(sube, limitar(d.vy * 2.6F, -1, 1), .3F, dt);
        escala = seguir(escala, d.escalera ? 1 : 0, .35F, dt); agua = seguir(agua, d.agua && !d.piso && d.asiento == 0 ? 1 : 0, .2F, dt); vuela = seguir(vuela, d.vuela ? 1 : 0, .2F, dt); nada = d.nada;
        sienta = seguir(sienta, d.asiento > 0 ? 1 : 0, .45F, dt); if (d.asiento > 0) monta = seguir(monta, d.asiento == Datos.MONTADO ? 1 : 0, sienta < .1F ? 1 : .4F, dt);
        borde = seguir(borde, enBorde ? 1 : 0, enBorde ? .5F : .38F, dt); trepa = seguir(trepa, d.borde == Datos.TREPA ? 1 : 0, .3F, dt); costado = seguir(costado, d.costado, .3F, dt); if (enBorde) ladoCorre = resto(ladoCorre + dt * Math.abs(d.costado) / 14);
        if (d.come > 0) comeMano = d.come; come = seguir(come, d.come > 0 ? 1 : 0, .32F, dt); if (d.escudo > 0) escudoMano = d.escudo; escudo = seguir(escudo, d.escudo > 0 ? 1 : 0, .4F, dt);
        lleva = seguir(lleva, (d.zurdo ? d.llenaI : d.llenaD) ? 1 : 0, .25F, dt);
        guarda = seguir(guarda, d.cubre ? 1 : 0, .42F, dt);
        // inercia: el cuerpo se va para atras al arrancar y para adelante al frenar, y se inclina en las curvas
        float aA = limitar((d.adelante - adelanteAntes) / dt, -.2F, .2F), aD = limitar((d.derecha - derechaAntes) / dt, -.2F, .2F); adelanteAntes = d.adelante; derechaAntes = d.derecha;
        inclina.mover(limitar(aA * 130, -9, 9), dt); ladea.mover(limitar(aD * 130, -8, 8) + limitar(gira * d.adelante * 3.2F, -9, 9), dt);
        tuerce.mover(limitar(-gira * .9F, -16, 16), dt); hombros.mover(limitar(gira * 1.3F, -18, 18), dt);
        cae.mover(0, dt); brazos.mover(limitar(-d.vy * 14, -10, 16) * enPiso(cae1), dt); empuja.mover(0, dt);
        // gestos y trabajo
        for (Gesto x : gestos) { if (x.cual == 0) continue; x.t += dt; x.entra = Math.min(1, x.entra + dt / 1.6F); if (x.t >= Acciones.DURA[x.cual]) { x.cual = 0; x.peso = 0; } }
        resta = Math.max(0, resta - dt); trabajo = seguir(trabajo, resta > 0 ? 1 : 0, resta > 0 ? .5F : .3F, dt); if (trabajo > .01F || resta > 0) vuelta += dt / Acciones.VUELTA[cualTrabajo]; else trabajo = 0;
    }
    private static float enPiso(boolean aire) { return aire ? 1 : 0; }

    /** Pixeles que se avanzan en una vuelta completa (dos pasos). */
    private float zancada() {
        float c = mezcla(mezcla(38, 32, lleva), 46, corre * suave(vel, 2.6F, 4.2F)); // lo que avanzan los pasos de los modelos
        return mezcla(c, 17 + vel * 3, agacha);
    }

    // ---- quieto, caminar y correr: las animaciones de los dos modelos
    private void modelos(Datos d) {
        float m = 1 - quieto, l = (float) Math.sqrt(dirX * dirX + dirZ * dirZ), dx = l < .01F ? 0 : dirX / l, dz = l < .01F ? -1 : dirZ / l, r = corre * suave(vel, 2.6F, 4.2F) * (1 - Math.max(0, dz)), camina = m * (1 - r), con = lleva; float[] v = g.v;
        // primero lo que se mueve, para poder apuntarlo hacia donde se camina
        float re = suave(dz, .05F, .5F); // para atras es la misma caminata pasada al reves
        Clips.sumar(Clips.CAMINA_1, paso, camina * (1 - con) * (1 - re), d.zurdo, g); Clips.sumar(Clips.CAMINA_2, paso, camina * con * (1 - re), d.zurdo, g);
        Clips.sumar(Clips.CAMINA_1, -paso, camina * (1 - con) * re, d.zurdo, g); Clips.sumar(Clips.CAMINA_2, -paso, camina * con * re, d.zurdo, g); Clips.sumar(Clips.CORRE_2, paso, m * r, d.zurdo, g);
        if (r * m > .001F) { // al correr los brazos van uno y uno: el de la mano principal hace lo mismo que el libre, media vuelta despues
            Cuadro b = otro.limpiar(); Clips.sumar(Clips.CORRE_2, paso, 1, !d.zurdo, b); // el espejo ya trae la media vuelta
             int i = BRAZO + (d.zurdo ? 1 : 0) * POR_BRAZO; Cuadro a = tercero.limpiar(); Clips.sumar(Clips.CORRE_2, paso, 1, d.zurdo, a); for (int j = 0; j < 6; j++) v[i + j] += (b.v[i + j] - a.v[i + j]) * m * r;
        }
        float lado = Math.abs(dx);
        for (int s = 0; s < 2; s++) {
            int i = PIERNA + s * POR_PIERNA, b = BRAZO + s * POR_BRAZO; float e = s == 0 ? 1 : -1, p = v[i], ab = p * dx * e * .5F; if (ab < -3) ab = -3 + (ab + 3) * .25F; // de costado no se cruzan
            float k = Math.abs(dz); v[i] = p * k * (1 - .2F * lado) * (1 - .3F * re); v[i + LR] += ab; v[i + LZ] *= k; v[b] *= .55F + k * .45F - .25F * re; v[b + HF] *= k;
        }
        v[PP] *= 1 - 1.3F * re; v[CG] += dx * 24 * (dz > .2F ? 1 : -1) * -(1 - r * .3F) * m; v[PG] -= v[CG];
        Clips.sumar(Clips.QUIETO_1, tiempoIdle / 40, quieto * (1 - con), d.zurdo, g); Clips.sumar(Clips.QUIETO_2, tiempoIdle / 60, quieto * con, d.zurdo, g);
        float giro = Math.min(1, Math.abs(gira) * .09F) * quieto; if (giro > .01F) for (int s = 0; s < 2; s++) v[PIERNA + s * POR_PIERNA] += onda(paso + s * .5F) * giro * 13; // pasitos al girar en el lugar
        for (int s = 0; s < 2; s++) if (s == 0 ? d.llenaD : d.llenaI) v[BRAZO + s * POR_BRAZO + BP] -= 9 * quieto;
    }

    // ---- agachado
    private void suelo(Datos d) {
        float m = 1 - quieto, r = corre * suave(vel, 2, 4), a = agacha, giro = Math.min(1, Math.abs(gira) * .09F) * quieto;
        float l = (float) Math.sqrt(dirX * dirX + dirZ * dirZ), dx = l < .01F ? 0 : dirX / l, dz = l < .01F ? -1 : dirZ / l, atras = Math.max(0, dz), lado = Math.abs(dx); r *= 1 - .7F * atras;
        float abre = mezcla(mezcla(suave(vel, 0, 3.7F) * 33, 47, r), 24 * suave(vel, 0, 1), a) * m * (1 - .3F * lado - .15F * atras); float[] v = f.v;
        for (int s = 0; s < 2; s++) {
            // apoyada va hacia atras pareja; en el aire vuelve mas rapido y llega frenando
            float u = resto(paso + s * .5F), e = s == 0 ? 1 : -1, dura = mezcla(.54F, .44F, r), av = u < dura ? cos(u / dura * 3.1416F) * .72F + (1 - 2 * u / dura) * .28F : -cos((u - dura) / (1 - dura) * 3.1416F);
            float p = av * abre * dz + (s == 0 ? 2.2F : -2.6F) * quieto * (1 - a) + (s == 0 ? 3 : -27) * a * quieto + sin(u * 6.2832F) * giro * 13, ab = av * abre * dx * -e * .62F;
            if (ab < -3) ab = -3 - (ab + 3) * -.25F; // de costado no se cruzan
            f.pierna(s, p, ab + mezcla(1.6F, 0, m) + 1.5F * a, mezcla(4, 0, m) + 3 * a);
        }
        // el pie que mas baja toca el piso: el cuerpo sube y baja como un pendulo
        float alto = -1; for (int s = 0; s < 2; s++) { int i = PIERNA + s * POR_PIERNA; alto = Math.max(alto, cos(v[i] * RAD) * cos(v[i + LR] * RAD)); }
        float o = onda(paso + .25F), c2 = cos(paso * 4 * (float) Math.PI), resp = onda(tiempoIdle / 78), resp2 = onda(tiempoIdle / 78 - .12F), cambia = onda(tiempoIdle / 260) * quieto;
        v[CY] = 12 * (1 - alto) * mezcla(1, .8F, r) - r * m * 1.1F * (.5F + .5F * c2); v[CX] = -onda(paso) * mezcla(.6F, .3F, r) * m + cambia * .5F; v[CZ] = 1.6F * a - .4F * r * m; v[BAJA] = 4.2F * a; v[ALTO] = -.14F * a + resp * .008F * quieto + c2 * mezcla(.006F, .022F, r) * m;
        v[CG] = mezcla(6, 11, r) * o * dz * -1 * m + dx * 24 * (dz > .2F ? 1 : -1) * -(1 - r * .3F) * m; v[CR] = onda(paso) * mezcla(2.2F, 3, r) * m + cambia * 1.2F;
        v[CP] = 0; v[PP] = mezcla(3.5F, 15, r) * m * (dz > 0 ? -.6F : 1) + 22 * a + (.8F + resp * .9F) * quieto - c2 * mezcla(.8F, 2, r) * m; v[PG] = -v[CG] - mezcla(4.5F, 10, r) * onda(paso + .22F) * -dz * m; v[PR] = -v[CR] * 1.3F; v[KR] = -v[CR] * .2F;
        for (int s = 0; s < 2; s++) { // cada brazo acompana a la pierna contraria, un poquito despues
            float e = s == 0 ? 1 : -1, y = onda(paso + .22F) * e * -dz; boolean lleno = s == 0 ? d.llenaD : d.llenaI; float k = (lleno ? .6F : 1) * (1 - .55F * a) * (1 - .35F * lado);
            f.brazo(s, mezcla(y * 34 * suave(vel, 0, 3.7F) - 2, y * 56 - 6, r) * k * m - (resp2 * 1.4F + 1) * quieto - 21 * a - (lleno ? 13 : 0), mezcla(-2, -7, r) * m, (3.2F + resp2 * .9F) * quieto + mezcla(3.5F, 7, r) * m + 7 * a, lleno ? 4 : 0);
            f.hombro(s, resp * .2F * quieto, -y * mezcla(.25F, .6F, r) * m);
        }
    }

    // ---- saltar y caer
    private void aire(Datos d) {
        float s = suave(sube, -.9F, .7F), larga = suave(tAire, 9, 22), r = suave(vel, 1.5F, 4.5F), dz = dirZ > .3F ? -1 : 1, o = onda(tiempoIdle / 9), o2 = onda(tiempoIdle / 9 + .3F); boolean der = paso < .5F; float[] v = g.v;
        v[PP] = mezcla(8, mezcla(2, 12, r), s) + larga * 6; v[ALTO] = .045F * s;
        for (int i = 0; i < 2; i++) {
            boolean ad = i == 0 == der; // una pierna va adelante y la otra empuja atras
            float p = ad ? mezcla(-9, mezcla(-16, -44, r), s) : mezcla(7, mezcla(9, 38, r), s);
            g.pierna(i, p * dz + larga * (i == 0 ? o : o2) * 15, 2.5F + larga * 7, 3);
            boolean lleno = i == 0 ? d.llenaD : d.llenaI; float k = lleno ? .55F : 1, h = mezcla(-22, ad ? 30 : -46, s * mezcla(.4F, 1, r)), ab = mezcla(34, 15, s) + larga * 52;
            g.brazo(i, (h + larga * (i == 0 ? o : o2) * 26) * k, 0, ab * k, 4); g.hombro(i, .5F, 0);
        }
    }

    // ---- escaleras y enredaderas
    private void escalera(Datos d) {
        float f0 = (float) (d.alto * 1.05), m = suave(Math.abs(d.vy), .005F, .06F); float[] v = g.v; v[CZ] = 1; v[PP] = 5; v[CR] = onda(f0) * 3 * m; v[PR] = -v[CR] * 1.6F; v[PG] = onda(f0) * 6 * m;
        for (int i = 0; i < 2; i++) {
            float o = onda(f0 + i * .5F), suelta = Math.max(0, onda(f0 + i * .5F + .25F)) * m;
            g.brazo(i, -112 - o * 34 + suelta * 8, -10, 5, 0); g.pierna(i, -20 + o * 17 + suelta * -6, 4, 4);
        }
    }

    // ---- agua
    private void flota(Datos d) {
        float t = braceo, m = suave(vel, .4F, 2); float[] v = g.v; v[PP] = 7 + 14 * m; v[CY] = onda(t) * .5F;
        for (int i = 0; i < 2; i++) { float a = onda(t + i * .5F), b = onda(t + i * .5F + .25F); g.pierna(i, a * 17 + 14 * m, 7 + b * 3, 5); g.brazo(i, -40 + a * 14, b * 26, 36 + b * 14, 4); }
    }
    private void nada(Datos d) {
        // brazada: estirar, abrir y barrer, y volver a estirar
        float t = d.agua ? resto(tiempoIdle / 23) : paso, patada = d.agua ? tiempoIdle / 8 : paso, p, r; float[] v = g.v; // en el piso: gatea con lo que avanza
        if (t < .22F) { p = -176; r = 3; } else if (t < .66F) { float q = suave((t - .22F) / .44F); p = mezcla(-176, -34, q); r = mezcla(3, 14, q) + 62 * sin(q * 3.1416F); } else { float q = suave((t - .66F) / .34F); p = mezcla(-34, -176, q); r = mezcla(14, 3, q); }
        for (int i = 0; i < 2; i++) { g.brazo(i, p, 0, r, 10); g.pierna(i, onda(patada + i * .5F) * 19, 2, 0); }
        v[PP] = -3 + 4 * onda(t); v[CR] = 3 * onda(patada); v[PR] = -v[CR];
    }
    private void vuela(Datos d) {
        float ad = -dirZ * suave(vel, .5F, 6), o = onda(tiempoIdle / 46), o2 = onda(tiempoIdle / 46 + .3F); float[] v = g.v; v[PP] = 4 + 30 * ad; v[CY] = o * .4F;
        for (int i = 0; i < 2; i++) { g.pierna(i, 7 + 32 * ad + (i == 0 ? -5 : 5) + (i == 0 ? o : o2) * 3, 3, 3); g.brazo(i, -6 + 26 * Math.max(0, ad) + o2 * 3, 0, 15 + o * 3, 4); }
    }
    private void sentado() {
        float o = onda(tiempoIdle / 78); float[] v = g.v; v[PP] = 3 + o;
        for (int i = 0; i < 2; i++) { g.pierna(i, mezcla(-82, -58, monta), 2, mezcla(17, 34, monta)); g.brazo(i, mezcla(-38, -46, monta) - o, -5, 5, 4); }
    }

    // ---- peso: aterrizar, frenar, girar
    private void peso(Datos d) {
        float[] v = f.v; float k = (1 - nada) * (1 - sienta * .8F), c = limitar(cae.v, -1, 5) * k, flex = Math.max(0, c);
        // al caer separa las piernas y baja el torso: asi amortigua sin doblar nada
        v[BAJA] += flex * .6F; v[ALTO] += -flex * .055F + Math.max(-.03F, -c) * .03F; v[PP] += c * 6 + (inclina.v * 1.1F) * k; v[CR] += ladea.v * .35F * k; v[PR] += ladea.v * .6F * k + tuerce.v * .12F; v[PG] += tuerce.v * k; v[KP] += c * 2; v[CZ] += c * .5F;
        v[PIERNA + LP] -= flex * 9 * quieto; v[PIERNA + POR_PIERNA + LP] += flex * 8 * quieto; if (flex > 0 && quieto > .3F) v[CY] += 12 * (1 - cos(flex * 9 * RAD)) * quieto;
        for (int i = 0; i < 2; i++) { int b = BRAZO + i * POR_BRAZO; float e = i == 0 ? 1 : -1; v[b + BR] += Math.max(-4, brazos.v * .8F) + Math.abs(hombros.v) * .25F; v[b + BP] += c * -9 + hombros.v * e * .5F * k; }
        // un golpe recibido empuja el pecho hacia atras
        v[PP] -= empuja.v * 9; v[CZ] += empuja.v * 1.6F;
    }

    // ---- brazos: romper, pegar, poner, comer, cubrirse
    private void arriba(Datos d) {
        float[] v = f.v; float libre = 1 - borde;
        if (trabajo > .001F) { float w = trabajo * libre; Acciones.trabajo(cualTrabajo, vuelta, tv); aplicar(tv, w, trabajoLado); apuntar(d, w, trabajoLado, .6F); }
        for (int n = 2; n >= 0; n--) {
            Gesto x = gestos[n]; if (x.cual == 0) continue; float sale = 1 - suave(x.t, Acciones.SUELTA[x.cual], Acciones.DURA[x.cual]); x.peso = suave(x.entra) * sale * libre;
            Acciones.gesto(x.cual, x.t, x.v); aplicar(x.v, x.peso, x.lado); apuntar(d, x.peso, x.lado, .75F);
        }
        if (come > .001F) { float m = onda(tiempoIdle / 4), w = come * libre; brazo(comeMano - 1, -108 + d.miraX * .7F + m * 6, -38 + d.miraY * (comeMano == 1 ? .5F : -.5F), 0, 24, w); v[KP] += (m * 2.5F - 3) * w; v[PP] += 2 * w; }
        if (guarda > .001F) { // los dos brazos rectos cruzados adelante de la cara
            float w = guarda * libre; v[PP] += 9 * w; v[KP] += 5 * w; v[CZ] += .8F * w; v[BAJA] += .8F * w; v[PIERNA + LP] += -13 * w * quieto; v[PIERNA + POR_PIERNA + LP] += 13 * w * quieto; v[CY] += .3F * w * quieto;
            for (int l = 0; l < 2; l++) brazo(l, (l == 0 ? -118 : -106) + d.miraX * .5F + onda(tiempoIdle / 50 + l * .3F) * 1.5F + empuja.v * 16, l == 0 ? -34 : -40, 0, 20, w);
        }
        if (escudo > .001F) { float w = escudo * libre, e = escudoMano == 2 ? 1 : -1; v[PP] += 6 * w; v[PG] += 18 * e * w; v[BAJA] += .6F * w; v[PIERNA + LP] += 13 * e * w * quieto; v[PIERNA + POR_PIERNA + LP] -= 13 * e * w * quieto; v[CY] += .3F * w * quieto; brazo(escudoMano - 1, -62 + d.miraX * .5F, -26, 0, 0, w); }
    }
    private void brazo(int lado, float p, float g, float r, float m, float w) { float[] v = f.v; int i = BRAZO + lado * POR_BRAZO; v[i] += (p - v[i]) * w; v[i + BG] += (g - v[i + BG]) * w; v[i + BR] += (r - v[i + BR]) * w; v[i + BM] += (m - v[i + BM]) * w; }
    /** El golpe va hacia donde se mira. */
    private void apuntar(Datos d, float w, int lado, float cuanto) { int i = BRAZO + lado * POR_BRAZO; float x = limitar(d.miraX, -70, 75), y = limitar(d.miraY, -45, 45); f.v[i] += x * cuanto * w; f.v[i + BG] += y * (lado == 0 ? 1 : -1) * .5F * w; f.v[PP] += x * (x > 0 ? .26F : .12F) * w; f.v[PG] += y * .35F * w; }
    /** Suma un gesto escrito para la derecha. El otro brazo sigue con lo suyo. */
    private void aplicar(float[] o, float w, int lado) {
        if (w <= 0) return; float[] v = f.v; int i = BRAZO + lado * POR_BRAZO; float e = lado == 0 ? 1 : -1, pisa = (1 - nada) * (1 - sienta);
        for (int j = 0; j < 4; j++) v[i + j] += (o[1 + j] - v[i + j]) * w;
        v[i + HF] += -o[6] * .03F * w; v[PG] += (o[6] * e - v[PG] * .5F) * w; v[PP] += o[5] * w; v[PR] += o[7] * e * w; v[BAJA] += Math.max(0, o[8]) * w * pisa; v[CY] += Math.min(0, o[8]) * w * pisa; v[CZ] += o[9] * w * pisa;
        // da un paso con el golpe: la cadera avanza y los pies se quedan donde estaban
        float k = w * quieto * pisa, z = (float) Math.toDegrees(Math.asin(limitar(o[9] / 12, -.5F, .5F))); v[PIERNA + (1 - lado) * POR_PIERNA] += (-6 - z * .3F) * k; v[PIERNA + lado * POR_PIERNA] += (7 - z) * k;
    }

    // ---- agarrado de un borde
    private void borde(Datos d) {
        float bordeY = 24 - (float) (d.bordeAlto - d.alto) * PX, o = onda(tiempoIdle / 60), q = suave(bordeY, -4, 14) * trepa, cos = Math.abs(costado), s1 = suave(bordeY, 9, 18) * trepa; float[] v = g.v; suelta = s1;
        // bordeY: donde quedan las manos vistas desde el cuerpo; al trepar el cuerpo sube y ellas se quedan
        v[CZ] = mezcla(1.4F, .6F, q); v[PP] = mezcla(1, 30 * sin(suave(bordeY, -6, 24) * 3.1416F), trepa); v[CR] = -costado * 5; v[PR] = costado * 3;
        for (int i = 0; i < 2; i++) {
            float e = i == 0 ? -1 : 1, w = resto(ladoCorre + i * .5F), mueve = cos * (w < .5F ? 0 : sin((w - .5F) * 6.2832F)), corr = cos * (w < .5F ? 1 - w * 4 : -1 + suave((w - .5F) * 2) * 2) * -Math.signum(costado) * 2.2F;
            // el brazo es recto: la mano se apoya sobre el borde tan lejos como le de el largo
            float dy = bordeY - 3, z = -Math.max(5.6F, (float) Math.sqrt(Math.max(0, 9.5F * 9.5F - dy * dy)));
            g.mano(i, 1 - s1, e * 4.8F + corr, bordeY - mueve * 1.6F, z); g.brazo(i, -18, 0, 10, 0);
            float sub = i == 0 ? sin(suave(bordeY, -2, 17) * 3.1416F) : sin(suave(bordeY, 8, 23) * 3.1416F);
            g.pierna(i, mezcla((i == 0 ? -7 : 4) + o * 2 * -e, 6 - sub * 78, trepa), 3 + corr * e * 2 + mueve * 4 + sub * trepa * 12, 4);
        }
    }
}
