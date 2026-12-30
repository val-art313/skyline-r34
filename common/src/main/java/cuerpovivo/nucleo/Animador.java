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
    private final Esqueleto hueso = new Esqueleto();
    private float vel, dirX, dirZ = -1, paso, quieto = 1, corre, agacha, aire, sube, tAire, escala, agua, nada, vuela, sienta, monta, borde, trepa, come, escudo, gira;
    private float suelta, adelanteAntes, derechaAntes, ladoCorre, tiempoIdle, braceo, vyAire, costado;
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
        f.limpiar(); suelo(d);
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
        float c = vel < 1.1F ? mezcla(9, 15, vel / 1.1F) : vel < 3.7F ? mezcla(15, 34, (vel - 1.1F) / 2.6F) : mezcla(34, 46, Math.min(2, (vel - 3.7F) / 1.1F));
        return mezcla(c, 17 + vel * 3, agacha);
    }

    // ---- las piernas y el balanceo
    private void suelo(Datos d) {
        float m = 1 - quieto, r = corre * suave(vel, 2, 4), a = agacha, giro = Math.min(1, Math.abs(gira) * .09F) * quieto;
        float dura = mezcla(mezcla(.56F, .5F, suave(vel, 1, 3.7F)), .36F, r), amp = Math.min(zancada() * dura / 2, mezcla(mezcla(6.4F, 8.4F, r), 4.6F, a)) * m;
        float l = (float) Math.sqrt(dirX * dirX + dirZ * dirZ), dx = l < .01F ? 0 : dirX / l, dz = l < .01F ? -1 : dirZ / l, atras = Math.max(0, dz), lado = Math.abs(dx);
        amp *= 1 - .35F * lado - .15F * atras; r *= 1 - .7F * atras; float alza = mezcla(mezcla(2.6F, 6.2F, r), 2, a) * m + giro * 1.8F; float[] v = f.v;
        for (int s = 0; s < 2; s++) {
            float u = resto(paso + s * .5F), e = s == 0 ? -1 : 1, av, alto = 0, ab = mezcla(mezcla(2.2F, 1.6F, r), 2.8F, a);
            if (u < dura) av = 1 - 2 * u / dura; // apoyado va hacia atras a la velocidad del piso: no patina
            else { // en el aire sale y llega con la misma velocidad que tenia apoyado
                float t = (u - dura) / (1 - dura), n = -2 * (1 - dura) / dura, t2 = t * t, t3 = t2 * t; av = limitar(-(2 * t3 - 3 * t2 + 1) + (t3 - 2 * t2 + t) * n + (-2 * t3 + 3 * t2) + (t3 - t2) * n, -1.25F, 1.3F);
                alto = sin((float) Math.pow(t, .8) * 3.1416F); alto *= alto * .35F + .65F;
            }
            float x = e * ab + dx * av * amp, z = dz * av * amp + (s == 0 ? .5F : -.6F) * quieto * (1 - .6F * a) + 1.3F * a * quieto * -e;
            if (lado > .3F && x * e < .9F) x = e * .9F; // de costado no se cruzan
            float talon = u >= dura ? r * (1 - (u - dura) / (1 - dura)) * 3.2F * alto : 0; // al correr el talon sube atras
            f.pie(s, x * e, alto * alza + talon, z + talon * .5F, mezcla(mezcla(6, 3, r), 14, a));
        }
        float o = onda(paso + .25F), c2 = cos((paso - dura / 2) * 4 * (float) Math.PI), resp = onda(tiempoIdle / 78), resp2 = onda(tiempoIdle / 78 - .12F), cambia = onda(tiempoIdle / 260) * quieto;
        // al caminar la cadera sube cuando la pierna pasa por abajo; al correr es al reves: ahi amortigua y despues vuela
        v[CY] = m * (mezcla(1, 1.5F, r) + c2 * mezcla(-.55F, 1.2F, r)) + 4 * a; v[CX] = onda(paso + .25F - dura / 2) * mezcla(.7F, .35F, r) * m + cambia * .6F; v[CZ] = 3.4F * a - .5F * r * m;
        v[CP] = mezcla(1, 5, r) * m * -dz + 12 * a; v[CG] = (mezcla(6, 12, r) * o * -dz + dx * 26 * (dz > .2F ? 1 : -1) * -(1 - r * .3F)) * m; v[CR] = onda(paso + .25F - dura / 2) * mezcla(2.5F, 3.5F, r) * m + cambia * 1.4F;
        v[PP] = mezcla(3, 11, r) * m * (dz > 0 ? -.4F : 1) + 18 * a + (.8F + resp) * quieto + c2 * mezcla(.8F, 2.2F, r) * m; v[PG] = -v[CG] - mezcla(5, 11, r) * onda(paso + .22F) * -dz * m; v[PR] = -v[CR] * 1.25F; v[KR] = -v[CR] * .2F;
        for (int s = 0; s < 2; s++) { // cada brazo acompana a la pierna contraria, y el codo llega un poquito despues
            float e = s == 0 ? 1 : -1, y = o * e * -dz, y2 = onda(paso + .25F - .07F) * e * -dz; boolean lleno = s == 0 ? d.llenaD : d.llenaI; float k = (lleno ? .62F : 1) * (1 - .55F * a) * (1 - .35F * lado);
            float hom = mezcla(y * 30 - 2, y * 42 - 2, r) * k * m - (resp2 * 1.2F + 1) * quieto - 14 * a, codo = mezcla(16 - y2 * 11, 78 - y2 * 14, r) * m + (7 + resp2) * quieto + 22 * a;
            if (lleno) { hom -= 9 + 4 * quieto; codo += mezcla(18, -8, r); }
            f.brazo(s, hom, mezcla(-3, -8 + y * 6, r) * m, (4 + resp2 * .8F) * quieto + mezcla(4.5F, 9, r) * m + 5 * a, codo, mezcla(-5, -20, r) * m - 5 * quieto, lleno ? 4 : 0);
            f.hombro(s, resp * .2F * quieto + r * m * .4F, -y * mezcla(.25F, .7F, r) * m);
        }
    }

    // ---- saltar y caer
    private void aire(Datos d) {
        float s = suave(sube, -.9F, .7F), larga = suave(tAire, 9, 22), r = suave(vel, 1.5F, 4.5F), dz = dirZ > .3F ? 1 : -1, o = onda(tiempoIdle / 9), o2 = onda(tiempoIdle / 9 + .3F); boolean der = paso < .5F; float[] v = g.v;
        v[CP] = mezcla(mezcla(1, 4, r), 1, 1 - s); v[PP] = mezcla(8, mezcla(2, 9, r), s) + larga * 6;
        for (int i = 0; i < 2; i++) {
            boolean ad = i == 0 == der; // la rodilla de adelante sube, la otra empuja atras
            float ya = mezcla(ad ? 2.4F : 1, ad ? 4.8F : 1, s), za = mezcla(ad ? -2.2F : 1.2F, ad ? mezcla(-1.6F, -4.6F, r) : mezcla(1.6F, 6.4F, r), s) * (dz < 0 ? 1 : -.7F);
            g.pie(i, 2.3F + larga * 1.2F, ya + larga * (i == 0 ? o : o2) * 1.2F, za + larga * (i == 0 ? o2 : o) * 2.2F, 8);
            boolean lleno = i == 0 ? d.llenaD : d.llenaI; float k = lleno ? .55F : 1, h = mezcla(-26, ad ? 26 : -50, s * mezcla(.35F, 1, r)), ab = mezcla(34, 14, s) + larga * 48;
            g.brazo(i, (h + larga * (i == 0 ? o : o2) * 26) * k, 0, ab * k, mezcla(28, 38, s) - larga * 10, -8, 4); g.hombro(i, .5F, 0);
        }
    }

    // ---- escaleras y enredaderas
    private void escalera(Datos d) {
        float f0 = (float) (d.alto * 1.05), m = suave(Math.abs(d.vy), .005F, .06F); float[] v = g.v; v[CZ] = .8F; v[CP] = 3; v[PP] = 4; v[CR] = onda(f0) * 4 * m; v[PR] = -v[CR] * 1.6F; v[PG] = onda(f0) * 6 * m;
        for (int i = 0; i < 2; i++) {
            float u = resto(f0 + i * .5F), t = u < .6F ? 1 - u / .6F : suave((u - .6F) / .4F), suelta = u < .6F ? 0 : sin((u - .6F) / .4F * 3.1416F), e = i == 0 ? -1 : 1;
            g.mano(i, 1, e * 3.8F, 5 - 9 * t, -6.2F + suelta * 1.6F, 25); g.brazo(i, -110, 0, 8, 60, 0, 0);
            float w = resto(f0 + i * .5F + .5F), tp = w < .6F ? 1 - w / .6F : suave((w - .6F) / .4F), sp = w < .6F ? 0 : sin((w - .6F) / .4F * 3.1416F); g.pie(i, 2.4F, .3F + 5.6F * tp, -3.4F + sp * 1.8F, 12);
        }
    }

    // ---- agua
    private void flota(Datos d) {
        float t = braceo, m = suave(vel, .4F, 2); float[] v = g.v; v[CP] = 4 + 10 * m; v[PP] = 4 + 4 * m; v[CY] = onda(t) * .5F;
        for (int i = 0; i < 2; i++) { float a = onda(t + i * .5F), b = onda(t + i * .5F + .25F); g.pie(i, 2.8F + b * .8F, 1.8F + a * 1.2F, .8F + b * 2.6F + 3 * m, 14); g.brazo(i, -34 + a * 10, b * 24, 34 + b * 12, 36 + a * 14, 0, 4); }
    }
    private void nada(Datos d) {
        // brazada: estirar, abrir y barrer, juntar en el pecho y volver a estirar
        float t = d.agua ? resto(tiempoIdle / 23) : paso, patada = d.agua ? tiempoIdle / 8 : paso, p, r, c, y = 0; float[] v = g.v; // en el piso: gatea con lo que avanza
        if (t < .25F) { p = -174; r = 4; c = 4; } else if (t < .6F) { float q = suave((t - .25F) / .35F); p = mezcla(-174, -92, q); r = mezcla(4, 62, sin(q * 2.2F)); c = mezcla(4, 34, q); }
        else if (t < .78F) { float q = suave((t - .6F) / .18F); p = mezcla(-92, -62, q); r = mezcla(50, 6, q); c = mezcla(34, 112, q); y = -8 * q; } else { float q = suave((t - .78F) / .22F); p = mezcla(-62, -174, q); r = mezcla(6, 4, q); c = mezcla(112, 4, q); y = -8 * (1 - q); }
        for (int i = 0; i < 2; i++) { g.brazo(i, p, y, r, c, 0, 10); float k = onda(patada + i * .5F); g.pie(i, 2, .3F + Math.max(0, k) * .6F, k * 3, 4); }
        v[PP] = -4 + 4 * onda(t); v[CR] = 3 * onda(patada); v[PR] = -v[CR];
    }
    private void vuela(Datos d) {
        float ad = -dirZ * suave(vel, .5F, 6), o = onda(tiempoIdle / 46), o2 = onda(tiempoIdle / 46 + .3F); float[] v = g.v; v[CP] = 4 + 16 * ad; v[PP] = 3 + 13 * ad; v[CY] = o * .4F;
        for (int i = 0; i < 2; i++) { float e = i == 0 ? 1 : .55F; g.pie(i, 2.2F, 1.1F + 1.6F * e * (1 - e) * 4 + (i == 0 ? o : o2) * .4F, 1.5F + 5.5F * ad + e * 1.8F, 6); g.brazo(i, -10 + 28 * Math.max(0, ad) + o2 * 3, 0, 18 + o * 3 + (i == 0 ? 0 : 3), 24, -8, 4); }
    }
    /** Sentado como en un escalon: rodillas al frente y las piernas colgando. */
    private void sentado() {
        float o = onda(tiempoIdle / 78); float[] v = g.v; v[PP] = 3 + o;
        for (int i = 0; i < 2; i++) { g.pie(i, mezcla(3.2F, 6.8F, monta), mezcla(i == 0 ? 5.6F : 6.6F, 3, monta), mezcla(i == 0 ? -7.6F : -8.6F, -3.8F, monta), mezcla(10, 38, monta)); g.brazo(i, mezcla(-24, -44, monta) - o, -4, 5, mezcla(24, 40, monta), -8, 4); }
    }

    // ---- peso: aterrizar, frenar, girar
    private void peso(Datos d) {
        float[] v = f.v; float k = (1 - nada) * (1 - sienta * .8F), c = limitar(cae.v, -1.2F, 6) * k;
        v[CY] += c; v[PP] += c * 4.4F + inclina.v * .55F * k; v[CP] += inclina.v * .6F * k; v[CR] += ladea.v * .5F * k; v[PR] += ladea.v * .45F * k + tuerce.v * .12F; v[PG] += tuerce.v * k; v[KP] += c * 2; v[CZ] += c * .55F;
        for (int i = 0; i < 2; i++) { int b = BRAZO + i * POR_BRAZO; float e = i == 0 ? 1 : -1; v[b + BR] += Math.max(-4, brazos.v * .8F) + Math.abs(hombros.v) * .25F; v[b + BP] += c * -5 + hombros.v * e * .5F * k; v[b + BC] += Math.max(-4, c * 7); }
        // un golpe recibido empuja el pecho hacia atras
        v[PP] -= empuja.v * 9; v[CZ] += empuja.v * 1.6F;
    }

    // ---- brazos: romper, pegar, poner, comer, cubrirse
    private void arriba(Datos d) {
        float[] v = f.v; float libre = 1 - borde;
        if (trabajo > .001F) { float w = trabajo * libre; Acciones.trabajo(cualTrabajo, vuelta, tv); aplicar(tv, w, trabajoLado); apuntar(d, w, trabajoLado, .55F); }
        for (int n = 2; n >= 0; n--) {
            Gesto x = gestos[n]; if (x.cual == 0) continue; float sale = 1 - suave(x.t, Acciones.SUELTA[x.cual], Acciones.DURA[x.cual]); x.peso = suave(x.entra) * sale * libre;
            Acciones.gesto(x.cual, x.t, x.v); aplicar(x.v, x.peso, x.lado); apuntar(d, x.peso, x.lado, .7F);
        }
        if (come > .001F) { float m = onda(tiempoIdle / 4), w = come * libre; brazo(comeMano - 1, -92 + d.miraX * .5F + m * 5, -34 + d.miraY * (comeMano == 1 ? .5F : -.5F), 6, 66 + m * 6, -10, 10, w); v[KP] += (m * 2.5F - 4) * w; v[PP] += 3 * w; }
        if (guarda > .001F) { // los dos antebrazos levantados adelante de la cara, rodillas flojas
            float w = guarda * libre; v[CY] += 1.5F * w; v[PP] += 12 * w; v[CP] += 2 * w; v[KP] += 6 * w; v[CZ] += .6F * w; v[PIE] -= .9F * w; v[PIE + POR_PIE] += .9F * w; v[PIE + Z] += 1.6F * w * quieto; v[PIE + POR_PIE + Z] -= 1.6F * w * quieto;
            for (int l = 0; l < 2; l++) { float q = l == 0 ? 0 : 6; brazo(l, -78 - q + onda(tiempoIdle / 50 + l * .3F) * 1.5F + empuja.v * 16, -12, 5, 104 + q + empuja.v * 10, -16, 20, w); }
        }
        if (escudo > .001F) { float w = escudo * libre, e = escudoMano == 2 ? 1 : -1; v[CY] += 1.2F * w; v[PP] += 6 * w; v[PG] += 18 * e * w; v[CG] += 8 * e * w; v[PIE + Z] += 1.8F * w * e * quieto; v[PIE + POR_PIE + Z] -= 1.8F * w * e * quieto; brazo(escudoMano - 1, -72 + d.miraX * .5F, -8, 4, 58, -30, 0, w); }
    }
    private void brazo(int lado, float p, float g, float r, float c, float t, float m, float w) { float[] v = f.v; int i = BRAZO + lado * POR_BRAZO; v[i] += (p - v[i]) * w; v[i + BG] += (g - v[i + BG]) * w; v[i + BR] += (r - v[i + BR]) * w; v[i + BC] += (c - v[i + BC]) * w; v[i + BT] += (t - v[i + BT]) * w; v[i + BM] += (m - v[i + BM]) * w; }
    /** El golpe va hacia donde se mira. */
    private void apuntar(Datos d, float w, int lado, float cuanto) { int i = BRAZO + lado * POR_BRAZO; float x = limitar(d.miraX, -70, 75), y = limitar(d.miraY, -45, 45); f.v[i] += x * cuanto * w; f.v[i + BG] += y * (lado == 0 ? 1 : -1) * .5F * w; f.v[PP] += x * (x > 0 ? .26F : .13F) * w; f.v[PG] += y * .35F * w; if (x > 0) f.v[CY] += x * .025F * w; }
    /** Suma un gesto escrito para la derecha. El otro brazo sigue con lo suyo. */
    private void aplicar(float[] o, float w, int lado) {
        if (w <= 0) return; float[] v = f.v; int i = BRAZO + lado * POR_BRAZO; float e = lado == 0 ? 1 : -1, pisa = (1 - nada) * (1 - sienta);
        for (int j = 0; j < 6; j++) v[i + j] += (o[1 + j] - v[i + j]) * w;
        v[i + HF] += -o[8] * .03F * w; v[PG] += (o[8] * e * .72F - v[PG] * .5F) * w; v[CG] += o[8] * e * .28F * w * pisa; v[PP] += o[7] * w * .8F; v[CP] += o[7] * w * .2F * pisa; v[PR] += o[9] * e * w; v[CY] += Math.max(-.4F, o[10]) * w * pisa; v[CZ] += o[11] * w * pisa;
        // da un pasito con el golpe
        int p = PIE + (1 - lado) * POR_PIE, q = PIE + lado * POR_PIE; float k = w * quieto * pisa; v[p + Z] += (Math.min(0, o[11]) * 1.1F - .8F) * k; v[q + Z] += 1.3F * k;
    }

    // ---- agarrado de un borde
    private void borde(Datos d) {
        float bordeY = 24 - (float) (d.bordeAlto - d.alto) * PX, u = ladoCorre, o = onda(tiempoIdle / 60), q = suave(bordeY, -9, 14) * trepa, cos = Math.abs(costado), s1 = suave(bordeY, 10, 19) * trepa; float[] v = g.v; suelta = s1;
        // bordeY: donde quedan las manos vistas desde el cuerpo; al trepar el cuerpo sube y ellas se quedan
        v[CZ] = mezcla(1.5F, 1.1F, q); v[CP] = mezcla(-3, 10, q); v[PP] = mezcla(4, 24 * (1 - suave(bordeY, 14, 24)), trepa); v[CY] = mezcla(.2F + o * .15F, 1.5F * sin(q * 3.1416F), trepa); v[CR] = -costado * 6; v[PR] = costado * 3; v[KP] = 6 * trepa;
        for (int i = 0; i < 2; i++) {
            float e = i == 0 ? -1 : 1, w = resto(u + i * .5F), mueve = cos * (w < .5F ? 0 : sin((w - .5F) * 6.2832F)), corr = cos * (w < .5F ? 1 - w * 4 : -1 + suave((w - .5F) * 2) * 2) * -Math.signum(costado) * 2.2F;
            g.mano(i, 1 - s1, e * 4.6F + corr, bordeY - mueve * 1.6F + .6F, -5.6F, mezcla(20, 62, q)); g.brazo(i, -24, 0, 8, 26, 0, 0);
            // pies contra la pared; al trepar primero sube una rodilla y despues la otra
            float sub = i == 0 ? suave(bordeY, 2, 13) : suave(bordeY, 9, 21), alto = mezcla(-.4F + (i == 0 ? 2.6F : 0) + mueve * 1.6F, Math.max(0, 24 - bordeY) + 1.2F * sin(sub * 3.1416F), sub * trepa), z = mezcla(-2.6F, mezcla(-3.2F, -.5F, sub), trepa); g.pie(i, 2.6F + corr * e * .5F, alto, z, 12);
        }
    }
}
