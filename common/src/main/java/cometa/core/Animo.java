package cometa.core;

/** Decide en cada tick que pose toca y como se inclina la tabla. Una por tabla; no depende del juego. */
public final class Animo {
    public static final int VOLTERETA = 1, REMOLINO = 2, PINO = 3, TONEL_IZQ = 4, TONEL_DER = 5; private static final int[] DURA = {0, 20, 18, 56, 16, 16};
    /** Alto de la cubierta sobre el centro de la tabla, en bloques. */ public static final float CUBIERTA = .052F; private static final float PX = 16 / .9375F;
    public static int dura(int truco) { return truco > 0 && truco < DURA.length ? DURA[truco] : 0; }

    /** Lo que pasa en este tick: velocidades en bloques por tick, giro en grados por tick (positivo = derecha). */
    public static final class Datos { public float avance, sube, giro; public boolean turbo, freno, sentado, alguien, acelera; public int truco, desdeTruco; }
    private final float[][] pose = {Pose.QUIETO.clone(), Pose.QUIETO.clone()}; private final float[] rolido = new float[2], cabeceo = new float[2], reloj = new float[2]; private final int[] arriba = {99, 99}; private float velO, turboO, vel, curva, sube, freno, turbo; private int truco, t, quieto; private boolean habia;
    /** Cuanto de rapido va, de 0 a 1; lo usan la estela y los sonidos. */ public float fuerza() { return Math.min(1, Math.max(0, (vel - .35F) / 1.3F)); }
    public float vel() { return vel; } /** Lo mismo entre dos ticks, para que no cambie a saltos. */ public float vel(float p) { return velO + (vel - velO) * p; } public float fuerza(float p) { return Math.min(1, Math.max(0, (vel(p) - .35F) / 1.3F)); } public float curva() { return curva; } public float frena() { return freno; }

    public void tick(Datos d) {
        pose[0] = pose[1]; rolido[0] = rolido[1]; cabeceo[0] = cabeceo[1]; reloj[0] = reloj[1]; reloj[1]++; arriba[0] = arriba[1];
        if (d.alguien && !habia) arriba[0] = arriba[1] = 0; else if (arriba[1] < 99) arriba[1]++; habia = d.alguien; truco = d.truco; t = d.desdeTruco;
        velO = vel; turboO = turbo; vel += (Math.abs(d.avance) - vel) * .3F; curva += (Math.max(-1, Math.min(1, d.giro / 6.5F)) - curva) * .28F; sube += (Math.max(-1, Math.min(1, d.sube / .55F)) - sube) * .25F; freno += ((d.freno && vel > .25F ? 1 : 0) - freno) * (d.freno ? .35F : .22F); turbo += ((d.turbo && vel > .9F ? 1 : 0) - turbo) * .16F;
        boolean para = vel < .04F && Math.abs(sube) < .08F && Math.abs(curva) < .1F && truco == 0; quieto = para ? quieto + 1 : 0;
        float[] q; if (d.sentado && vel < .5F) q = Pose.SENTADO; else if (vel < .5F) q = Pose.mezcla(quieto > 140 && (quieto / 220) % 2 == 0 ? Pose.CRUZADO : Pose.QUIETO, Pose.LENTO, suave(vel / .32F)); else q = Pose.mezcla(Pose.mezcla(Pose.LENTO, Pose.RAPIDO, suave((vel - .5F) / .55F)), Pose.TURBO, turbo);
        q = q.clone(); boolean sentado = d.sentado && vel < .5F; if (freno > .02F && !sentado) q = Pose.mezcla(q, Pose.FRENO, freno);
        // al doblar compensa con el torso y los brazos: a la derecha se tira para adelante, a la izquierda para atras
        if (!sentado) { float c = curva * Math.min(1, .35F + vel), der = Math.max(0, c), izq = Math.max(0, -c); Pose.suma(q, Pose.TORSO, der * 20 - izq * 20, 0, 0); Pose.suma(q, Pose.BRAZO_D, -der * 34 + izq * 10, 0, der * 6 + izq * 22); Pose.suma(q, Pose.BRAZO_I, -der * 48 - izq * 22, 0, -der * 4 - izq * 12); q[Pose.CADERA_Z] += der * 1.6F - izq * 1.8F; Pose.suma(q, Pose.TORSO, 0, 0, -sube * 13); Pose.suma(q, Pose.BRAZO_I, 0, 0, -Math.max(0, sube) * 22); Pose.suma(q, Pose.BRAZO_D, 0, 0, Math.max(0, -sube) * 26); }
        float mezcla = truco == PINO ? .24F : truco != 0 ? .42F : arriba[1] < 14 ? .5F : .2F; float f = truco == 0 ? 0 : t / (float) dura(truco);
        if (truco == VOLTERETA) q = (f < .12F || f > .86F ? Pose.AGACHADO : Pose.mezcla(Pose.AGACHADO, Pose.TONEL, .35F)).clone(); else if (truco == TONEL_IZQ || truco == TONEL_DER) q = Pose.TONEL.clone(); else if (truco == REMOLINO) q = (f < .1F || f > .84F ? Pose.AGACHADO : Pose.AIRE).clone(); else if (truco == PINO && f > .06F && f < .8F) q = Pose.PINO.clone();
        if (arriba[1] < 7) q = Pose.AIRE.clone(); else if (arriba[1] < 13) q = Pose.mezcla(Pose.AGACHADO, Pose.LENTO, .35F);
        pose[1] = Pose.mezcla(pose[0], q, mezcla);
        rolido[1] += (curva * (14 + 30 * Math.min(1, vel / 1.1F)) - rolido[1]) * .4F; cabeceo[1] += (sube * 26 + freno * 21 * Math.min(1, vel) - turbo * 2 - cabeceo[1]) * .3F;
    }
    private static float suave(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }
    private static float entre(float[] v, float p) { return v[0] + (v[1] - v[0]) * p; }

    /** Como estan la tabla y el jugador en un instante, vistos desde el centro de la tabla (X izquierda, Y arriba, Z adelante). */
    public static final class Cuadro {
        public Giro tabla = Giro.NADA, cuerpo = Giro.NADA; /** Corrimiento de la tabla y de los pies, en bloques. */ public float tx, ty, tz, cx, cy, cz; public final float[] pose = new float[Pose.N]; private float alza;
        /** Las piezas del modelo del jugador. */ public void figura(float mirada, float altura, float[] o) { float a = pose[Pose.ALZA]; pose[Pose.ALZA] = a + alza; Pose.armar(pose, mirada, altura, cuerpo.alModelo(), cx * PX, -cy * PX, -cz * PX, o); pose[Pose.ALZA] = a; }
    }
    /** Cuanto se separan de la espalda las alas de la elytra (radianes): casi nada, salvo que la punta choque con la tabla (sentado, por ejemplo), y ahi se apoyan. */
    public static float alas(Cuadro c, float[] o, float viento) {
        Giro cuerpo = Giro.zyx((float) Math.toDegrees(o[9]), (float) Math.toDegrees(o[10]), (float) Math.toDegrees(o[11])), piso = c.cuerpo.alModelo(); float nx = piso.px(0, -1, 0), ny = piso.py(0, -1, 0), nz = piso.pz(0, -1, 0), a = .09F + viento;
        for (; a < 1.45F; a += .01F) { boolean libre = true; for (int s = -1; s <= 1 && libre; s += 2) { float y = 20.5F * (float) Math.cos(a), z = 2 + 20.5F * (float) Math.sin(a), x = s * 5; float px = o[6] + cuerpo.px(x, y, z) - c.cx * PX, py = o[7] + cuerpo.py(x, y, z) - 24 + c.cy * PX, pz = o[8] + cuerpo.pz(x, y, z) + c.cz * PX; if (px * nx + py * ny + pz * nz < .7F) libre = false; } if (libre) break; }
        return a;
    }
    public void cuadro(float pt, Cuadro c) {
        for (int k = 0; k < Pose.N; k++) c.pose[k] = pose[0][k] + (pose[1][k] - pose[0][k]) * pt; float r = entre(reloj, pt), calma = 1 - Math.min(1, vel(pt) / .8F), brio = turboO + (turbo - turboO) * pt;
        float flota = (float) Math.sin(r * .09F) * (.022F + .03F * calma), tiembla = brio * (float) Math.sin(r * 2.7F) * .006F, balanceo = (float) Math.sin(r * .063F) * 2.6F * calma;
        // respira y se balancea apenas
        float s = (float) Math.sin(r * .09F + .8F), viento = (float) Math.sin(r * 1.25F) * fuerza(pt); if (c.pose[Pose.FIJA] < .5F) { c.pose[Pose.TORSO] += s * 1.6F * calma + viento * .7F; c.pose[Pose.BRAZO_D + 2] += s * 2.6F * calma + viento * 2.4F; c.pose[Pose.BRAZO_I + 2] -= s * 2.6F * calma + viento * 1.8F; } else if (c.pose[Pose.ALTURA] > 15) { float pat = (float) Math.sin(r * .11F) * 2.2F; c.pose[Pose.IZQ + 2] += pat; c.pose[Pose.DER + 2] -= pat; }
        Giro inclina = Giro.x(-entre(cabeceo, pt)).por(Giro.z(entre(rolido, pt) + balanceo)); float x = 0, y = flota + tiembla, z = 0; Giro g = inclina; Giro propia = Giro.NADA; c.alza = 0;
        if (truco != 0) { float f = Math.max(0, Math.min(1, (t - 1 + pt) / dura(truco))), k = suave(f), h = .8F; Giro v = null;
            if (truco == VOLTERETA) v = Giro.x(-360 * k); else if (truco == TONEL_IZQ) v = Giro.z(-360 * k); else if (truco == TONEL_DER) v = Giro.z(360 * k); else if (truco == REMOLINO) { float j = Math.max(0, Math.min(1, (f - .08F) / .8F)); propia = Giro.y(360 * suave(j)); c.alza = 15 * 4 * j * (1 - j); } else if (truco == PINO) y += .03F * (float) Math.sin(f * 40);
            if (v != null) { float qx = x, qy = y - h, qz = z; x = v.px(qx, qy, qz); y = v.py(qx, qy, qz) + h + .55F * 4 * k * (1 - k); z = v.pz(qx, qy, qz); g = v.por(g); } }
        float sub = entre(new float[]{arriba[0], arriba[1]}, pt); if (sub < 9 && habia) { float j = sub / 9; c.alza += 17 * 4 * Math.min(1, .28F + j * .72F) * (1 - Math.min(1, .28F + j * .72F)); float u = 1 - suave(j); propia = Giro.y(-150 * u); z -= 1.5F * u; }
        // al subirse, la tabla llega desde atras y los pies la esperan en su lugar
        c.tabla = g.por(propia); c.tx = x; c.ty = y; c.tz = z; if (sub < 9 && habia) z += 1.5F * (1 - suave(sub / 9)); c.cuerpo = g; c.cx = x + g.px(0, CUBIERTA, 0); c.cy = y + g.py(0, CUBIERTA, 0) - CUBIERTA; c.cz = z + g.pz(0, CUBIERTA, 0);
    }
}
