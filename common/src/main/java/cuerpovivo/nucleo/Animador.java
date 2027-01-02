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

    private final Cuadro f = new Cuadro(), g = new Cuadro();
    private final Esqueleto hueso = new Esqueleto(); private final Paquete paquete = new Paquete();
    private float vel, dirX, dirZ = -1, paso, quieto = 1, corre, agacha, aire, sube, tAire, escala, agua, nada, vuela, sienta, monta, borde, trepa, come, escudo, gira;
    private float lleva, suelta, adelanteAntes, derechaAntes, ladoCorre, tiempoIdle, braceo, vyAire, costado;
    private int comeMano = 1, escudoMano = 2; private boolean pisoAntes = true, primero = true, armado;
    /** Cubrirse con los brazos, y romper bloques: que trabajo, en que parte de la vuelta y cuanto pesa. */
    public float guarda, trabajo, vuelta; public int cualTrabajo, trabajoLado, trabajoAntes; private float resta;
    public final float[] tv = new float[Acciones.COLS];
    private final Resorte cae = new Resorte(.075F, .62F), inclina = new Resorte(.06F, .75F), ladea = new Resorte(.06F, .75F), tuerce = new Resorte(.07F, .6F), brazos = new Resorte(.055F, .42F), empuja = new Resorte(.09F, .5F), hombros = new Resorte(.05F, .5F);

    // ---- avisos
    public void gesto(int cual, int lado) {
        if (cual != Acciones.SOLTAR) { golpeLado = lado; golpeT = .01F; }
        Gesto n = gestos[2]; gestos[2] = gestos[1]; gestos[1] = gestos[0]; gestos[0] = n; n.cual = cual; n.lado = lado; n.t = 0; n.entra = 0; n.peso = 0;
    }
    /** Sigue rompiendo: hay que avisar en cada golpe del juego. */
    public void trabaja(int cual, int lado) {
        if (trabajo < .05F) vuelta = .12F;
        else if (cual != cualTrabajo) vuelta = resto(vuelta);
        if (golpeT <= 0) { golpeT = .01F; golpeLado = lado; }
        cualTrabajo = cual; trabajoLado = lado; resta = 9;
    }
    /** El golpe simple, 0 a 1: lo usan los paquetes de animaciones y la mano en primera persona. Al picar da la vuelta entera, sin cortarse por la mitad. */
    private float golpeT; private int golpeLado;
    public float golpe(int lado) { return golpeT > 0 && golpeLado == lado ? Math.min(1, golpeT) : 0; }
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
        float mira = mezcla(d.miraX, -45, nada); d.golpe = Math.min(1, golpeT); d.golpeLado = golpeLado;
        if (paquete.calcular(d, dt > 0 ? Math.min(dt, 10) : 0, mira, d.miraY, f)) delPaquete(d); else {
        f.limpiar(); suelo(d); float parado = quieto * (1 - agacha); if (parado > .001F) { g.limpiar(); quietud(d); f.hacia(g, parado); }
        if (aire > .001F) { g.limpiar(); aire(d); f.hacia(g, aire); }
        if (escala > .001F) { g.limpiar(); escalera(d); f.hacia(g, escala); }
        if (agua > .001F) { g.limpiar(); flota(d); f.hacia(g, agua); }
        if (vuela > .001F) { g.limpiar(); vuela(d); f.hacia(g, vuela); }
        if (nada > .001F) { g.limpiar(); nada(d); f.hacia(g, nada); }
        if (sienta > .001F) { g.limpiar(); sentado(); f.hacia(g, sienta); }
        peso(d); }
        arriba(d);
        if (borde <= .001F) suelta = 0; else { g.limpiar(); borde(d); f.hacia(g, borde); }
        hueso.armar(f, mira, d.miraY, d.agachado ? PX / 8 : 0, s);
        s.brazo[0] = s.brazo[1] = 1;
    }

    /** Lo que se suma a los movimientos del paquete: el golpe recibido, y en primera persona moverse menos cerca de los ojos. */
    private void delPaquete(Datos d) {
        float[] v = f.v; v[PP] -= empuja.v * 9; v[CZ] += empuja.v * 1.6F; if (d.ojos <= 0) return; float k = d.ojos;
        v[PG] *= 1 - .65F * k; if (!d.agachado) v[PP] *= 1 - .5F * k; for (int l = 0; l < 2; l++) { int b = BRAZO + l * POR_BRAZO; if (v[b] > 0) v[b] *= 1 - .7F * k; else if (d.golpe <= 0) v[b] *= 1 - .35F * k; if (d.agachado) v[b] -= 32 * k; v[b + HF] *= 1 - .6F * k; v[b + HX] *= 1 - .6F * k; }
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
        inclina.mover(limitar(aA * 130, -9, 9), dt); ladea.mover(limitar(aD * 130, -9, 9) + limitar(gira * d.adelante * 5, -15, 15), dt);
        tuerce.mover(limitar(-gira * .9F, -16, 16), dt); hombros.mover(limitar(gira * 1.3F, -18, 18), dt);
        cae.mover(0, dt); brazos.mover(limitar(-d.vy * 14, -10, 16) * enPiso(cae1), dt); empuja.mover(0, dt);
        // gestos y trabajo
        if (golpeT > 0) { golpeT += dt / 7; if (golpeT >= 1) golpeT = resta > 4 ? golpeT - 1 + .001F : 0; }
        for (Gesto x : gestos) { if (x.cual == 0) continue; x.t += dt; x.entra = Math.min(1, x.entra + dt / 1.6F); if (x.t >= Acciones.DURA[x.cual]) { x.cual = 0; x.peso = 0; } }
        resta = Math.max(0, resta - dt); trabajo = seguir(trabajo, resta > 0 ? 1 : 0, resta > 0 ? .5F : .3F, dt); if (trabajo > .01F || resta > 0) vuelta += dt / Acciones.VUELTA[cualTrabajo]; else trabajo = 0;
    }
    private static float enPiso(boolean aire) { return aire ? 1 : 0; }

    /** Pixeles que se avanzan en una vuelta completa (dos pasos): lo que barren las piernas, mas lo que vuela al correr. */
    private float zancada() {
        float r = corre * suave(vel, 2.6F, 4.2F); return mezcla(mezcla(mezcla(20, 38, suave(vel, .6F, 3.6F)), 52, r), 29, agacha);
    }

    // ---- quieto: la animacion de los modelos del autor, y cada tanto pasa el peso de una pierna a la otra
    private void quietud(Datos d) {
        float con = lleva, resp = onda(tiempoIdle / 78), cambia = onda(tiempoIdle / 260); float[] v = g.v;
        Clips.sumar(Clips.QUIETO_1, tiempoIdle / 40, 1 - con, d.zurdo, g); Clips.sumar(Clips.QUIETO_2, tiempoIdle / 60, con, d.zurdo, g);
        v[CR] += cambia * 1.6F; v[PR] -= cambia * 2.2F; v[PG] += cambia * 4; v[CX] += cambia * .5F; v[ALTO] += resp * .008F;
        float giro = Math.min(1, Math.abs(gira) * .09F); if (giro > .01F) for (int s = 0; s < 2; s++) v[PIERNA + s * POR_PIERNA] += onda(paso + s * .5F) * giro * 16; // pasitos al girar en el lugar
        for (int s = 0; s < 2; s++) if (s == 0 ? d.llenaD : d.llenaI) v[BRAZO + s * POR_BRAZO + BP] -= 9;
    }

    // ---- caminar, correr, ir de costado y agacharse: el torso gira contra las piernas y el cuerpo rebota
    private void suelo(Datos d) {
        float m = 1 - quieto, a = agacha, giro = Math.min(1, Math.abs(gira) * .09F) * quieto, w = suave(vel, .6F, 3.6F) * (1 - a);
        float l = (float) Math.sqrt(dirX * dirX + dirZ * dirZ), dx = l < .01F ? 0 : dirX / l, dz = l < .01F ? -1 : dirZ / l, atras = Math.max(0, dz), lado = Math.abs(dx), r = corre * suave(vel, 2.6F, 4.2F) * (1 - .7F * atras) * (1 - a);
        float abre = mezcla(mezcla(mezcla(24, 46, w), 60, r), 44 * suave(vel, 0, .9F), a) * m * (1 - .22F * lado - .2F * atras); float[] v = f.v;
        for (int s = 0; s < 2; s++) {
            // apoyada va hacia atras pareja; en el aire vuelve mas rapido y llega frenando
            float u = resto(paso + s * .5F), e = s == 0 ? 1 : -1, dura = mezcla(.54F, .42F, r), av = u < dura ? cos(u / dura * 3.1416F) * .72F + (1 - 2 * u / dura) * .28F : -cos((u - dura) / (1 - dura) * 3.1416F);
            float p = av * abre * dz + (s == 0 ? 3 : -27) * a * quieto + sin(u * 6.2832F) * giro * 13, ab = av * abre * dx * -e * .7F; if (ab < -8) ab = -8 + (ab + 8) * .3F; // de costado cruza un pie por delante, pero sin pasarse
            float cruza = -2.5F * w * lado(av * dz) * (1 - lado); // al ir adelante el pie pisa cerca del medio
            f.pierna(s, p, ab + cruza + 1.5F * a, 3 * a);
        }
        // el pie que mas baja toca el piso; al correr, con las piernas abiertas, los dos se despegan
        float alto = -1; for (int s = 0; s < 2; s++) { int i = PIERNA + s * POR_PIERNA; alto = Math.max(alto, cos(v[i] * RAD) * cos(v[i + LR] * RAD)); }
        float o = onda(paso + .25F), c2 = cos(paso * 4 * (float) Math.PI), vuelo = .5F + .5F * cos((paso - .03F) * 4 * (float) Math.PI), resp = onda(tiempoIdle / 78), resp2 = onda(tiempoIdle / 78 - .12F), tarde = onda(paso + .22F) * -dz;
        v[CY] = 12 * (1 - alto) * mezcla(mezcla(1, .8F, w), .62F, r) - vuelo * mezcla(.9F * w, 3, r) * m * (1 - .6F * d.ojos); v[CX] = -onda(paso) * mezcla(.8F, .4F, r) * m; v[CZ] = 1.6F * a - .6F * r * m; v[BAJA] = 4.2F * a; v[ALTO] = -.14F * a + resp * .008F * quieto + c2 * mezcla(.012F, .03F, r) * m;
        float cadera = mezcla(mezcla(6, 12, w), 17, r) * (1 - .4F * a), pecho = mezcla(mezcla(mezcla(8, 21, w), 28, r), 15, a) * (1 - .65F * d.ojos); // en primera persona gira menos: el hombro no tapa la vista
        v[CG] = -cadera * o * dz * m + dx * 34 * (dz > .2F ? 1 : -1) * -(1 - r * .25F) * m; v[CR] = (onda(paso) * mezcla(2.6F, 4, r) + dx * -mezcla(3, 7, Math.max(w, r)) * (1 - a * .5F)) * m;
        v[PP] = (mezcla(mezcla(3, 9, w), 19, r) * (1 - .55F * d.ojos) * (dz > 0 ? 1 - 1.5F * dz : 1) + 12 * a) * m + 22 * a + resp * .9F * quieto - c2 * mezcla(1.4F, 3, r) * m;
        v[PG] = -v[CG] * (1 - .55F * lado) - pecho * tarde * m; v[PR] = -onda(paso) * mezcla(3.4F, 5, r) * m; v[KR] = -v[CR] * .35F; v[KP] = -2.5F * c2 * r * m;
        for (int s = 0; s < 2; s++) { // el brazo de atras se abre, el de adelante cruza el pecho; los dos rectos
            float e = s == 0 ? 1 : -1, y = tarde * e * (tarde * e > 0 ? 1 - .7F * d.ojos : 1), at = Math.max(0, y), ad = Math.max(0, -y); boolean lleno = s == 0 ? d.llenaD : d.llenaI; float k = (lleno ? .75F : 1) * (1 - .3F * a) * (1 - .3F * lado);
            f.brazo(s, mezcla(mezcla(y * 24, y * 46 - 3, w), y * 60 - 8, r) * k * m - 21 * a * quieto - 6 * a * m - (lleno ? 11 : 0), -ad * mezcla(10 + 10 * w, 30, r) * k * m,
                (3.2F + resp2 * .9F) * quieto + (3 + at * mezcla(6 + 12 * w, 24, r) + ad * 3 + lado * 7) * m + 7 * a, lleno ? 4 : 0);
            f.hombro(s, resp * .2F * quieto, -y * mezcla(.35F, .8F, r) * m * (1 - .6F * d.ojos));
        }
    }
    private static float lado(float x) { return Math.max(0, -x); }

    // ---- saltar y caer
    private void aire(Datos d) {
        float s = suave(sube, -.9F, .7F), larga = suave(tAire, 9, 22), r = suave(vel, 1.5F, 4.5F), dz = dirZ > .3F ? -1 : 1, o = onda(tiempoIdle / 9), o2 = onda(tiempoIdle / 9 + .3F); boolean der = paso < .5F; float[] v = g.v; float e = der ? 1 : -1;
        v[PP] = mezcla(10, mezcla(-2, 14, r), s) + larga * 6; v[ALTO] = .06F * s - .02F * (1 - s); v[PG] = -e * mezcla(6, 22, r) * mezcla(.35F, 1, s) * dz; v[CG] = e * 8 * r * s; v[PR] = o * 4 * larga; v[KP] = mezcla(6, -5, s);
        for (int i = 0; i < 2; i++) {
            boolean ad = i == 0 == der; // una pierna va adelante y la otra empuja atras
            float p = ad ? mezcla(mezcla(-14, -26, r), mezcla(-60, -68, r), s) : mezcla(mezcla(9, 16, r), mezcla(6, 50, r), s);
            g.pierna(i, p * dz + larga * (i == 0 ? o : o2) * 20, 3 + larga * 8 + (1 - s) * 3, 3);
            boolean lleno = i == 0 ? d.llenaD : d.llenaI; float k = lleno ? .6F : 1, h = mezcla(-30, ad ? mezcla(-12, 48, r) : mezcla(-34, -62, r), s), ab = mezcla(48, mezcla(30, ad ? 26 : 8, r), s) + larga * 42;
            g.brazo(i, (h + larga * (i == 0 ? o : o2) * 34) * k, ad ? 0 : -16 * r * s, ab * k, 4); g.hombro(i, .7F - .5F * s, 0);
        }
    }

    // ---- escaleras y enredaderas: una mano sube mientras la otra tira, y la espalda acompana
    private void escalera(Datos d) {
        float f0 = (float) (d.alto * .95), m = suave(Math.abs(d.vy), .005F, .06F); float[] v = g.v; v[CZ] = 1.3F; v[PP] = 6; v[CR] = onda(f0) * 5 * m; v[PR] = -v[CR] * 1.5F; v[PG] = onda(f0) * 15 * m; v[CG] = -onda(f0) * 6 * m; v[CX] = onda(f0) * .7F * m; v[KP] = -6 * m;
        for (int i = 0; i < 2; i++) {
            float o = onda(f0 + i * .5F), suelta = Math.max(0, onda(f0 + i * .5F + .25F)) * m;
            g.brazo(i, -118 - o * 40 + suelta * 10, -8, 6 + suelta * 8, 0); g.pierna(i, -22 + o * 26 + suelta * -8, 5, 4); g.hombro(i, -o * .6F, 0);
        }
    }

    // ---- agua
    private void flota(Datos d) {
        float t = braceo, m = suave(vel, .4F, 2), sb = limitar(sube, 0, 1); float[] v = g.v; v[PP] = 6 + 16 * m; v[CY] = onda(t * 2) * .7F; v[PG] = onda(t) * 13; v[CG] = -onda(t) * 7; v[CR] = onda(t + .2F) * 4; v[PR] = -v[CR] * .6F; v[KP] = -4 * m;
        for (int i = 0; i < 2; i++) {
            float a = onda(t + i * .5F), b = onda(t + i * .5F + .25F); g.pierna(i, a * 29 + 12 * m, 6 + b * 4, 5);
            g.brazo(i, mezcla(-24, -40, m) + a * 26 - sb * 30, -10 + b * 18, 58 + b * 20 - sb * 22, 6); g.hombro(i, .4F, 0);
        }
    }
    private void nada(Datos d) {
        // brazada: estirar, abrir y barrer, y volver a estirar
        float t = d.agua ? resto(tiempoIdle / 23) : paso, patada = d.agua ? tiempoIdle / 8 : paso, p, r; float[] v = g.v; // en el piso: gatea con lo que avanza
        if (t < .22F) { p = -176; r = 3; } else if (t < .66F) { float q = suave((t - .22F) / .44F); p = mezcla(-176, -34, q); r = mezcla(3, 14, q) + 62 * sin(q * 3.1416F); } else { float q = suave((t - .66F) / .34F); p = mezcla(-34, -176, q); r = mezcla(14, 3, q); }
        for (int i = 0; i < 2; i++) { g.brazo(i, p, 0, r, 10); g.pierna(i, onda(patada + i * .5F) * 19, 2, 0); }
        v[PP] = -3 + 5 * onda(t); v[CR] = 5 * onda(patada); v[PR] = -v[CR]; v[PG] = 7 * onda(patada + .2F);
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
        v[BAJA] += flex * .6F; v[ALTO] += -flex * .055F + Math.max(-.03F, -c) * .03F; v[PP] += c * 6 + (inclina.v * 1.1F) * k; v[CR] += ladea.v * .7F * k; v[PR] += ladea.v * .5F * k + tuerce.v * .12F; v[PG] += tuerce.v * k; v[KP] += c * 2; v[CZ] += c * .5F;
        v[PIERNA + LP] -= flex * 9 * quieto; v[PIERNA + POR_PIERNA + LP] += flex * 8 * quieto; if (flex > 0 && quieto > .3F) v[CY] += 12 * (1 - cos(flex * 9 * RAD)) * quieto;
        for (int i = 0; i < 2; i++) { int b = BRAZO + i * POR_BRAZO; float e = i == 0 ? 1 : -1; v[b + BR] += Math.max(-4, brazos.v * .8F) + Math.abs(hombros.v) * .25F; v[b + BP] += c * -9 + hombros.v * e * .5F * k; }
        // un golpe recibido empuja el pecho hacia atras
        v[PP] -= empuja.v * 9; v[CZ] += empuja.v * 1.6F;
    }

    // ---- brazos: romper, pegar, poner, comer, cubrirse
    private void arriba(Datos d) {
        float[] v = f.v; float libre = 1 - borde;
        if (!Paquete.pega()) {
        if (trabajo > .001F) { float w = trabajo * libre; Acciones.trabajo(cualTrabajo, vuelta, tv); aplicar(tv, w, trabajoLado); apuntar(d, w, trabajoLado, .6F); }
        for (int n = 2; n >= 0; n--) {
            Gesto x = gestos[n]; if (x.cual == 0) continue; float sale = 1 - suave(x.t, Acciones.SUELTA[x.cual], Acciones.DURA[x.cual]); x.peso = suave(x.entra) * sale * libre;
            Acciones.gesto(x.cual, x.t, x.v); aplicar(x.v, x.peso, x.lado); apuntar(d, x.peso, x.lado, .75F);
        } }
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
