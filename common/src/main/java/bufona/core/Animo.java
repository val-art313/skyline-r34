package bufona.core;

import static bufona.core.Cuerpo.*;

/** Todas las animaciones. No depende del juego: con los mismos datos da siempre la misma pose. */
public final class Animo {
    /** Como esta sentada. */ public static final int PARADA = 0, BORDE = 1, ESTIRADA = 2, PISO = 3;
    /** Lo que dura cada brinco, en ticks, y cuantos hace antes de descansar un ratito. */ public static final float BRINCO = 12.5F; public static final int SERIE = 14, DESCANSO = 3;
    /** Ticks sentada antes del primer brinco. */ public static final int ESPERA = 14;

    /** Lo que se sabe de ella en este instante. */
    public static final class Datos {
        public Modelo m = Modelo.de(0); /** De 0 a 1: en cuatro patas. */ public float gatea;
        /** Ticks desde que empezo el beso; negativo si no hay. */ public float beso = -1; /** Beso tirado con la mano, de lejos. */ public boolean vuela; /** Donde esta el cachete, en bloques desde sus pies: adelante y alto. */ public float cacheteZ = .5F, cacheteY = 1.5F;
        /** De la fisica: cuanto se corre lo que cuelga, en grados, y cuanto dobla las rodillas al caer. */ public float vertical, adelante, costado, amortigua; /** Lo que sube por tick, en bloques. */ public float sube;
        /** Reloj en ticks. */ public float edad; /** Paso y velocidad de la caminata. */ public float paso, vel; /** Giro y altura de la cabeza respecto del cuerpo, en grados. */ public float giro, mira;
        public int modo; /** De 0 (parada) a 1 (sentada). */ public float sentada; /** Ticks desde que se sento. */ public float tiempo; /** Golpe, de 0 a 1. */ public float golpe; /** Ticks desde el saludo; negativo si no saluda. */ public float saludo = -1; /** De 0 a 1: en el aire. */ public float aire; /** De 0 a 1: agachada para pasar por lugares bajos. */ public float agacha; /** De 0 a 1: cuanto puede brincar sin pegar en el techo. */ public float salto = 1;
    }
    private Animo() { }
    static float sen(float g) { return (float) Math.sin(g); } static float cos(float g) { return (float) Math.cos(g); }
    static float suave(float t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }
    static float tramo(float t, float a, float b) { return suave((t - a) / (b - a)); }

    // ---- los brincos
    /** Numero de brinco en el tiempo t: -1 antes de empezar. */ public static int brinco(float t) { return t < 0 ? -1 : (int) (t / BRINCO); }
    /** Cuanto salta en el brinco i, de 0 a 1. Cada SERIE descansa. */
    public static float fuerza(int i) { if (i < 0) return 0; int k = i % (SERIE + DESCANSO); if (k >= SERIE) return 0; float a = Math.min(1, (k + 1) / 3F), v = .82F + .18F * sen(i * 2.4F); return a * v * (k == SERIE - 1 ? .5F : 1); }
    /** Fase en el brinco: primero se hunde (0 a .3) y despues vuela. */ private static final float HUNDE = .3F;
    /** Altura en unidades del modelo: negativa mientras se hunde en el colchon. */
    public static float altura(float t) { int i = brinco(t); if (i < 0) return 0; float f = t / BRINCO - i; if (f < HUNDE) { float a = Math.max(fuerza(i), fuerza(i - 1)); return -2.6F * a * sen(f / HUNDE * (float) Math.PI); } float s = (f - HUNDE) / (1 - HUNDE); return 15F * fuerza(i) * 4 * s * (1 - s); }
    /** 1 en el fondo del colchon, 0 en el aire. */ public static float hundida(float t) { return Math.max(0, -altura(t) / 2.6F); }
    /** Cuanto levanta los brazos: algunas series con las manos en la cama, otras festejando. */
    static float festejo(float t) { float c = t / BRINCO, k = c % (SERIE + DESCANSO); return tramo(k, 4.6F, 5.4F) * (1 - tramo(k, 9.6F, 10.4F)); }

    public static Pose pose(Datos d) {
        Pose p = new Pose(); parada(p, d); if (d.m.propia()) propia(p, d); amortigua(p, d); if (d.agacha > 0) agachada(p, d); float be = besa(d); float ga = suave(d.gatea) * (1 - suave(d.sentada)) * (1 - be); if (ga > 0) { p.hacia(gata(d), ga); p.y += ga * (1 - ga) * 14; } if (d.sentada > 0) { Pose s = new Pose(); sentada(s, d); p.hacia(s, suave(d.sentada)); float arco = d.sentada * (1 - d.sentada) * 4; p.y += arco * 5; }
        golpe(p, d, ga); saludo(p, d, ga); if (be > 0) { if (d.vuela) besoVolador(p, d); else { Pose b = beso(d, p); float i = inclina(d); p.hacia(b, i); p.y += Math.max(0, -b.y) * i * (1 - i); /* a mitad de camino las piernas quedan mas largas: que no se hundan los pies */ } } cabeza(p, d, ga, d.vuela ? 0 : inclina(d)); cuelga(p, d); return p;
    }

    // ---- las que Alex trae en su archivo
    /** Cada cuanto hace la pose curiosa cuando esta parada, y cuanto tarda, en ticks. */ public static final int CADA = 260, LARGA = 78, AGUANTA = 112;
    /** Camina con su caminata (corriendo se mezcla con la de todas), y quieta cada tanto se inclina, curiosa, con las manos atras. */
    private static void propia(Pose p, Datos d) {
        float v = Math.min(1, d.vel * 1.6F), corre = tramo(d.vel, .55F, 1); if (v > 0) p.hacia(Propia.CAMINA.en((d.paso * .62F / (2 * (float) Math.PI) - .75F) / 2, p), v * (1 - .7F * corre) * (1 - suave(d.aire)) * (1 - suave(d.agacha)));
        float t = curiosa(d); if (t > 0) p.hacia(Propia.CURIOSA.en(t / LARGA, p), tramo(t, 0, 8) * (1 - tramo(t, AGUANTA, AGUANTA + 14)));
    }
    /** Ticks desde que empezo la pose curiosa; 0 si no la esta haciendo. */
    public static float curiosa(Datos d) { if (!d.m.propia() || d.vel > .05F || d.aire > 0 || d.agacha > 0 || d.sentada > 0 || d.gatea > 0 || d.beso >= 0 || d.golpe > 0) return 0; float t = d.edad % CADA - (CADA - AGUANTA - 14); return Math.max(0, t); }

    private static void parada(Pose p, Datos d) {
        float v = Math.min(1, d.vel), w = d.paso * .62F, s = sen(w), c = cos(w), corre = tramo(d.vel, .55F, 1), res = sen(d.edad * .075F), q = 1 - v, a = d.aire;
        float zan = 34 * v + 10 * corre; p.y = Math.abs(c) * 1.6F * v - 1.3F * v;
        p.de(CADERA, 3 * corre, s * 6 * v, c * 2.2F * v); p.x = sen(d.edad * .03F) * .7F * q; p.suma(CADERA, 0, 0, sen(d.edad * .03F) * 1.4F * q);
        p.de(TORSO, 2 * v + 5 * corre + res * .5F, -s * 6 * v, -c * 1.8F * v - sen(d.edad * .03F) * 1.2F * q); p.de(PECHO, 1 + 2 * v + 4 * corre + res * 1.1F, -s * 6 * v, 0);
        // piernas: la que avanza dobla la rodilla
        p.de(MUSLO_D, -s * zan - 3 * v, 0, -1.2F); p.de(MUSLO_I, s * zan - 3 * v, 0, 1.2F); p.de(PIERNA_D, Math.max(0, c) * (44 + 26 * corre) * v + 5 * v, 0, 0); p.de(PIERNA_I, Math.max(0, -c) * (44 + 26 * corre) * v + 5 * v, 0, 0); p.de(PIE_D, s * 12 * v, 0, 0); p.de(PIE_I, -s * 12 * v, 0, 0);
        // brazos al costado, con los codos un poco doblados
        float b = d.m.brazo - 3 * res - 6 * corre; p.de(BRAZO_D, s * (30 + 10 * corre) * v + 2, 0, b); p.de(BRAZO_I, -s * (30 + 10 * corre) * v + 2, 0, -b); float co = 14 + 16 * v + 42 * corre; p.de(ANTEBRAZO_D, 0, co, 0); p.de(ANTEBRAZO_I, 0, -co, 0); p.de(MANO_D, 0, 0, -8); p.de(MANO_I, 0, 0, 8);
        if (a > 0) { Pose o = new Pose(); float ba = tramo(-d.sube, -.25F, .3F), al = 52 - 58 * ba + 4 * ba * sen(d.edad); /* ba: 0 subiendo, 1 cayendo con los brazos arriba */ o.de(TORSO, 8 - 6 * ba, 0, 0); o.de(MUSLO_D, -44 + 22 * ba, 0, -4); o.de(PIERNA_D, 66 - 36 * ba, 0, 0); o.de(MUSLO_I, 14 - 22 * ba, 0, 4); o.de(PIERNA_I, 26, 0, 0); o.de(PIE_D, 30 - 26 * ba, 0, 0); o.de(PIE_I, 36 - 28 * ba, 0, 0); o.de(BRAZO_D, 22 * (1 - ba), 0, al); o.de(BRAZO_I, 22 * (1 - ba), 0, -al); o.de(ANTEBRAZO_D, 0, 16, 0); o.de(ANTEBRAZO_I, 0, -16, 0); p.hacia(o, suave(a)); }
        float bal = Math.abs(c) * 7 * v; gorro(p, sen(d.edad * .06F) * 1.5F + bal, sen(d.edad * .06F + .5F) * 1.5F + bal, s * 5 * v); if (d.m.cola) p.de(PELO, 4 * v + 10 * corre + res * 2, sen(d.edad * .11F) * 9 + s * 8 * v, 0); /* la cola se menea */ else p.de(PELO, -3 * v - 6 * corre, 0, s * 3 * v);
    }
    /** Las puntas del gorro caen (positivo) o se levantan (negativo). */
    private static void gorro(Pose p, float a, float b, float lado) { p.de(GORRO_D, 0, 0, a + lado); p.de(GORRO_I, 0, 0, -a + lado); p.de(PUNTA_D, 0, 0, b * 1.4F + lado); p.de(PUNTA_I, 0, 0, -b * 1.4F + lado); }

    /** Rodillas dobladas y el cuerpo para adelante: entra en 2 bloques. Los pies siguen en el piso. */
    private static void agachada(Pose p, Datos d) {
        float a = suave(d.agacha), v = Math.min(1, d.vel), s = sen(d.paso * .62F) * 16 * v, m = d.m.dobla * a, k = d.m.rodilla * a; for (int h : new int[]{MUSLO_D, MUSLO_I, PIERNA_D, PIERNA_I, PIE_D, PIE_I, BRAZO_D, BRAZO_I}) p.g[h][0] *= 1 - a;
        p.suma(MUSLO_D, m - s * a, 0, -4 * a); p.suma(MUSLO_I, m + s * a, 0, 4 * a); p.suma(PIERNA_D, k, 0, 0); p.suma(PIERNA_I, k, 0, 0); p.suma(PIE_D, -(m + k), 0, 0); p.suma(PIE_I, -(m + k), 0, 0);
        p.suma(TORSO, d.m.torso * a, 0, 0); p.suma(PECHO, 24 * a, 0, 0); p.suma(CABEZA, -8 * a, 0, 0); p.suma(BRAZO_D, -40 * a, 0, 0); p.suma(BRAZO_I, -40 * a, 0, 0); p.suma(ANTEBRAZO_D, 0, 25 * a, 0); p.suma(ANTEBRAZO_I, 0, -25 * a, 0);
        double x = Math.toRadians(m), y = Math.toRadians(m + k); p.y -= (float) (d.m.muslo * (1 - Math.cos(x)) + d.m.pierna * (1 - Math.cos(y))); p.z += (float) (d.m.muslo * Math.sin(x) + d.m.pierna * Math.sin(y));
    }

    private static void sentada(Pose p, Datos d) {
        float t = d.modo == PISO ? -1 : d.tiempo - ESPERA, h = altura(t) * (altura(t) > 0 ? d.salto : 1), hun = hundida(t), sube = Math.max(0, h) / 15, res = sen(d.edad * .075F), fes = t < 0 ? 0 : festejo(t); int i = brinco(t); float act = t < 0 ? 0 : Math.max(fuerza(i), fuerza(i - 1)), quieta = 1 - Math.min(1, act * 3); float vaiven = sen(t / BRINCO * (float) Math.PI) * act;
        p.y = d.m.asiento - d.m.cadera + h; p.de(CADERA, -3 + 5 * hun, 0, vaiven * 3); p.de(TORSO, 3 + 7 * hun - 5 * sube + res, vaiven * 3, -vaiven * 2.5F); p.de(PECHO, 2 + 6 * hun - 6 * sube + res, vaiven * 4, -vaiven * 2.5F);
        if (d.modo == BORDE && d.m.chica) {
            float ha = sen(d.edad * .16F) * 11 * quieta; p.de(MUSLO_D, -84 - 7 * sube + 4 * hun, 0, -5); p.de(MUSLO_I, -84 - 7 * sube + 4 * hun, 0, 5); p.de(PIERNA_D, 82 - 30 * sube * (1 + .3F * vaiven) + ha - 6 * hun, 0, 0); p.de(PIERNA_I, 82 - 30 * sube * (1 - .3F * vaiven) - ha - 6 * hun, 0, 0); p.de(PIE_D, 8 + 14 * sube, 0, 0); p.de(PIE_I, 8 + 14 * sube, 0, 0);
        } else if (d.modo == BORDE) {
            // los pies llegan justo al piso: la cama mide .5625 bloques y las piernas son mas largas
            float m = -94 - 5 * sube + 3 * hun, alto = .5625F / d.m.escala + d.m.asiento + h - d.m.muslo * (float) Math.cos(Math.toRadians(m)), q = (float) -Math.toDegrees(Math.acos(Math.max(0, Math.min(1, alto / d.m.pierna)))); p.z = 0;
            for (int l = 0; l < 2; l++) { float e = l == 0 ? 1 : -1, ha = Math.max(0, sen(d.edad * .16F) * e) * 16 * quieta, k = q - 22 * sube * (1 + .3F * vaiven * e) - ha; p.de(l == 0 ? MUSLO_D : MUSLO_I, m, 0, -5 * e); p.de(l == 0 ? PIERNA_D : PIERNA_I, k - m, 0, 0); p.de(l == 0 ? PIE_D : PIE_I, -k * d.m.pie + (d.m.pie == 1 ? 10 : 12) * sube, 0, 0); }
        } else {
            float ha = sen(d.edad * .13F) * 8; p.de(MUSLO_D, -85 - 6 * sube, 0, -7); p.de(MUSLO_I, -85 - 6 * sube, 0, 7); p.de(PIERNA_D, 3 + 16 * sube, 0, 0); p.de(PIERNA_I, 3 + 16 * sube, 0, 0); p.de(PIE_D, 6, 0, ha * quieta); p.de(PIE_I, 6, 0, -ha * quieta);
        }
        // manos apoyadas al costado: empujan el colchon, y en el aire se despegan un poco
        Pose a = new Pose(); float em = 10 * hun; a.de(BRAZO_D, 20 - em, 0, 62 - 20 * sube + 6 * hun); a.de(BRAZO_I, 20 - em, 0, -62 + 20 * sube - 6 * hun); a.de(ANTEBRAZO_D, 0, 18 + 12 * hun + 10 * sube, 14); a.de(ANTEBRAZO_I, 0, -18 - 12 * hun - 10 * sube, -14); a.de(MANO_D, 0, 0, -50 + 20 * sube); a.de(MANO_I, 0, 0, 50 - 20 * sube);
        // festejo: brazos arriba
        Pose b = new Pose(); float ag = sen(d.edad * .9F) * 6, fr = d.m.chica ? -14 : -38; b.de(BRAZO_D, fr, 0, -50 - 12 * sube + 16 * hun + ag); b.de(BRAZO_I, fr, 0, 50 + 12 * sube - 16 * hun + ag); b.de(ANTEBRAZO_D, 0, 22, -14 + ag); b.de(ANTEBRAZO_I, 0, -22, 14 + ag); b.de(MANO_D, 0, 0, ag); b.de(MANO_I, 0, 0, ag);
        for (int k = BRAZO_D; k <= MANO_I; k++) for (int e = 0; e < 3; e++) p.g[k][e] = a.g[k][e] + (b.g[k][e] - a.g[k][e]) * fes;
        // el gorro y el pelo llegan tarde
        float r1 = (altura(t - .4F) - altura(t - 2.2F)) * 2.1F, r2 = (altura(t - 1.6F) - altura(t - 3.4F)) * 2.6F; gorro(p, r1 + res * 1.5F, r2 + res * 1.5F, vaiven * 3); if (d.m.cola) p.de(PELO, (d.m.id.equals("nicole") ? 18 : 40) - r1 * .5F, sen(d.edad * .22F) * 12, 0); /* la cola levantada, sobre el colchon */ else p.de(PELO, 0, 0, -vaiven * 4);
        p.de(CABEZA, -3 * sube + 5 * hun, 0, -vaiven * 5 + sen(d.edad * .05F) * 3 * quieta);
    }

    // ---- en cuatro patas, al trote, como un perro. Cada personaje usa sus propias medidas
    /** Ticks de camino que dura un paso de las cuatro patas. */ private static final float CICLO = 6.4F; /** Que parte del paso tiene la pata en el piso. */ private static final float APOYO = .54F;
    /** Lo mas adelante que llega el muslo, en grados. */ private static final float TOPE = -58;
    /** Donde va la pata en su paso (t de 0 a 1): {adelante, levanta}, de -1 a 1 y de 0 a 1. */
    private static float[] pata(float t) { t -= (float) Math.floor(t); if (t < APOYO) return new float[]{1 - 2 * t / APOYO, 0}; float s = (t - APOYO) / (1 - APOYO); return new float[]{-1 + 2 * suave(s), sen(s * (float) Math.PI)}; }
    /** Dos huesos de largo a y b que tienen que llegar de un punto a otro: los giros de cada uno, en grados (0 = para abajo, positivo = para atras). */
    private static float[] alcanza(float dy, float dz, float a, float b, boolean rodillaAdelante) { double l = Math.min(Math.sqrt(dy * dy + dz * dz), (a + b) * .998), r = Math.atan2(-dz, -dy), q = Math.acos(Math.max(-1, Math.min(1, (a * a + l * l - b * b) / (2 * a * l)))), w = Math.acos(Math.max(-1, Math.min(1, (b * b + l * l - a * a) / (2 * b * l)))), e = rodillaAdelante ? -1 : 1; return new float[]{(float) Math.toDegrees(r + e * q), (float) Math.toDegrees(r - e * w)}; }
    private static float[] rota(float[] o, float g, float y, float z) { double a = Math.toRadians(g); return new float[]{(float) (o[0] + y * Math.cos(a) - z * Math.sin(a)), (float) (o[1] + y * Math.sin(a) + z * Math.cos(a))}; }
    private static Pose gata(Datos d) {
        Pose p = new Pose(); float[] m = d.m.patas; float v = Math.min(1, d.vel * 1.6F), corre = tramo(d.vel, .55F, 1), f = d.paso / CICLO, w = f * 2 * (float) Math.PI, res = sen(d.edad * .075F), aire = suave(d.aire), q = 1 - v;
        float re = (m[10] - m[12]) / (m[8] + m[9]); boolean corta = re < .88F; float A = (corta ? 74 : d.m.propia() ? 80 : 84 + Math.max(0, Math.min(6, (re - 1) * 40))) + 2 * sen(w * 2) * v, T = corta ? 12 : 14, P = 2 + res * .8F, S = A + T + P, brazo = m[8] + m[9];
        // la espalda va a la altura que alcanzan los brazos
        float[] ho = rota(rota(rota(new float[]{0, 0}, A, m[2] - m[0], m[3] - m[1]), A + T, m[4] - m[2], m[5] - m[3]), S, m[6] - m[4], m[7] - m[5]), an = rota(new float[]{0, 0}, A, m[10] - m[0], m[11] - m[1]);
        float alto = m[17] + brazo * .95F - ho[0] + (Math.abs(sen(w + .5F)) * 3.2F - 1.6F) * (1 + .5F * corre) * v + res * .25F - Math.max(-.4F, d.amortigua) * 9, z = -(ho[1] + an[1]) / 2 - 3; ho[0] += alto; ho[1] += z; an[0] += alto; an[1] += z;
        p.y = alto + SUELO - m[0]; p.z = z - m[1]; float me = sen(d.edad * (.32F + .3F * v)) * (3 + 3 * v); /* menea la cadera */ p.x = sen(w) * .5F * v; p.de(CADERA, A, me, 0); p.de(TORSO, T, -me, 0); p.de(PECHO, P, 0, 0); p.de(CABEZA, -S - 6 + 5 * sen(w * 2 + 1) * v, 0, sen(d.edad * .05F) * 5 * q);
        float mu = (float) Math.hypot(m[12] - m[10], m[13] - m[11]), pi = (float) Math.hypot(m[14] - m[12], m[15] - m[13]), rm = (float) Math.toDegrees(Math.atan2(m[11] - m[13], m[10] - m[12])), rp = (float) Math.toDegrees(Math.atan2(m[13] - m[15], m[12] - m[14])), tob = m[14] - SUELO - 2, atras = 9 + Math.max(0, mu + pi - 54) * (d.m.id.equals("chunli") ? 1.6F : .9F); // piernas mas largas: los pies mas atras
        for (int l = 0; l < 2; l++) {
            float e = l == 0 ? 1 : -1, k = l * .5F, zan = 12 + 3 * corre; float[] h = pata(f + k), a = pata(f + k + .5F); // al trote: cada pata de atras va junto con la de adelante del otro lado
            // atras: apoya la punta del pie, con el talon levantado
            float talon = 38 + 26 * h[1] * v + 14 * Math.max(0, -h[0]) * v, zp = an[1] - atras + h[0] * zan * v + e * 2.5F * q, yp = 2 + h[1] * 10 * v + aire * 6; float[] to = rota(new float[]{yp, zp}, talon, tob, -m[16]), g = alcanza(to[0] - an[0], to[1] - an[1], mu, pi, true); for (int n = 0; n < 80 && g[0] < TOPE; n++) { to[1] -= .3F; g = alcanza(to[0] - an[0], to[1] - an[1], mu, pi, true); } /* la rodilla nunca pasa el lomo: antes, el pie mas atras */ float m1 = g[0] - rm + aire * 12, m2 = g[1] - rp + aire * 18;
            p.de(l == 0 ? MUSLO_D : MUSLO_I, m1 - A, 0, -5 * e); p.de(l == 0 ? PIERNA_D : PIERNA_I, m2 - m1, 0, 0); p.de(l == 0 ? PIE_D : PIE_I, talon - m2, 0, 0);
            // adelante: la mano apoyada, los dedos para adelante
            float zm = ho[1] + 1.5F + a[0] * brazo * .3F * v - e * 1.5F * q, ym = m[17] + a[1] * brazo * .3F * v + aire * 5; float[] b = alcanza(ym - ho[0], zm - ho[1], m[8], m[9], false); float gx = 90 + b[0] - S - aire * 25, co = b[1] - b[0], ma = -(90 + b[1]) + 42 * a[1] * v + 4;
            p.de(l == 0 ? BRAZO_D : BRAZO_I, gx, 86 * e, 0); p.de(l == 0 ? ANTEBRAZO_D : ANTEBRAZO_I, 0, 0, co * e); p.de(l == 0 ? MANO_D : MANO_I, 0, 0, ma * e);
        }
        float bal = sen(d.edad * .06F) * 1.5F - Math.abs(sen(w + .5F)) * 11 * v; gorro(p, bal, bal, sen(w) * 3 * v); if (d.m.cola) p.de(PELO, -34 + res * 4 - 14 * corre, sen(d.edad * .09F) * 16 + sen(w) * 9 * v, 0); else p.de(PELO, 0, 0, sen(w) * 3 * v); return p; // la cola para arriba, meneandose
    }

    // ---- fisica
    /** Al caer dobla las rodillas y se inclina; los pies siguen en el piso. */
    private static void amortigua(Pose p, Datos d) {
        float a = d.amortigua * (1 - suave(d.sentada)) * (1 - suave(d.agacha)); if (a < 0) { p.suma(TORSO, 7 * a, 0, 0); return; } if (a < .01F) return; float t = 50 * a; p.suma(MUSLO_D, -t, 0, -5 * a); p.suma(MUSLO_I, -t, 0, 5 * a); p.suma(PIERNA_D, 2 * t, 0, 0); p.suma(PIERNA_I, 2 * t, 0, 0); p.suma(PIE_D, -t, 0, 0); p.suma(PIE_I, -t, 0, 0);
        float r = (float) Math.toRadians(t); p.y -= (d.m.muslo + d.m.pierna) * (1 - cos(r)); p.z += (d.m.pierna - d.m.muslo) * sen(r); p.suma(TORSO, 16 * a, 0, 0); p.suma(PECHO, 9 * a, 0, 0); p.suma(CABEZA, 6 * a, 0, 0); p.suma(BRAZO_D, -14 * a, 0, -26 * a); p.suma(BRAZO_I, -14 * a, 0, 26 * a);
    }
    /** Cola, orejas, gorro y pelo: se quedan atras y despues se pasan. */
    private static void cuelga(Pose p, Datos d) {
        float q = 1 - .7F * suave(d.sentada), v = d.vertical * q, a = d.adelante * q, l = d.costado * q; p.suma(GORRO_D, -a * .35F, 0, v * .55F - l * .4F); p.suma(GORRO_I, -a * .35F, 0, -v * .55F - l * .4F); p.suma(PUNTA_D, -a * .45F, 0, v * .8F - l * .6F); p.suma(PUNTA_I, -a * .45F, 0, -v * .8F - l * .6F);
        if (d.m.cola) p.suma(PELO, -v * .75F - a * .3F, l * 1.1F, 0); else p.suma(PELO, a * .55F + Math.max(-6, -v * .6F), 0, -l * .55F);
    }

    // ---- los besos
    /** Lo que dura cada beso, y en que tick la boca llega al cachete o la mano lo tira. */ public static final int BESO = 42, VOLADOR = 48, TOCA = 14, TIRA = 21;
    /** De 0 a 1: esta en medio de un beso. */ private static float besa(Datos d) { int n = d.vuela ? VOLADOR : BESO; return d.beso < 0 || d.beso > n ? 0 : tramo(d.beso, 0, 7) * (1 - tramo(d.beso, n - 8, n)); }
    /** De 0 a 1: cuanto se inclina hacia el cachete. */ private static float inclina(Datos d) { return d.beso < 0 || d.beso > BESO ? 0 : tramo(d.beso, 0, 11) * (1 - tramo(d.beso, 26, 40)); }
    /** Se agacha y se estira hasta que la boca llega justo al cachete; los pies no se mueven. */
    private static Pose beso(Datos d, Pose antes) {
        Pose p = new Pose(); float[] m = d.m.patas; float t = d.beso, toca = tramo(t, TOCA - 5, TOCA) * (1 - tramo(t, 21, 25)), z = d.cacheteZ / d.m.escala - 3.5F * (1 - toca), y = d.cacheteY / d.m.escala + SUELO; // z e y: donde tiene que ir la boca
        float L = Math.max(13, Math.min(72, (m[20] - y) * 1.6F)), c = L * .45F, a = c + L * .32F, s = L, cab = Math.max(-14, Math.min(14, (m[20] - y) * .4F));
        float[] b = rota(rota(rota(rota(new float[]{0, 0}, c, m[2] - m[0], m[3] - m[1]), a, m[4] - m[2], m[5] - m[3]), s, m[18] - m[4], m[19] - m[5]), cab, m[20] - m[18], m[21] - m[19]); // de la cadera a la boca
        float alto = Math.max(m[14] + 16, Math.min(m[0] + 4.5F, y - b[0])), ade = Math.max(-20, Math.min(15, z - b[1])); p.y = alto - m[0]; p.z = ade - m[1];
        p.de(CADERA, c, 0, 0); p.de(TORSO, a - c, 0, 0); p.de(PECHO, s - a, 0, 0); p.de(CABEZA, cab - s, 0, 9);
        float mu = (float) Math.hypot(m[12] - m[10], m[13] - m[11]), pi = (float) Math.hypot(m[14] - m[12], m[15] - m[13]), rm = (float) Math.toDegrees(Math.atan2(m[11] - m[13], m[10] - m[12])), rp = (float) Math.toDegrees(Math.atan2(m[13] - m[15], m[12] - m[14])); float[] an = rota(new float[]{alto, ade}, c, m[10] - m[0], m[11] - m[1]);
        float punta = Math.max(0, Math.min(1, (alto - m[0]) / 4.5F)) * 32, dedo = m[16]; float[] to = rota(new float[]{SUELO + 2, m[15] + dedo}, punta, m[14] - SUELO - 2, -dedo), g = alcanza(to[0] - an[0], to[1] - an[1], mu, pi, true); float m1 = g[0] - rm, m2 = g[1] - rp; // si es mas baja que el jugador, en puntas de pie
        p.de(MUSLO_D, m1 - c, 0, -2); p.de(PIERNA_D, m2 - m1, 0, 0); p.de(PIE_D, punta - m2, 0, 0); p.de(MUSLO_I, m1 - c, 0, 2); p.de(PIERNA_I, m2 - m1, 0, 0); p.de(PIE_I, punta - m2, 0, 0);
        if (alto > m[0] - 14) { p.suma(MUSLO_I, 8 * toca, 0, 0); p.suma(PIERNA_I, 62 * toca, 0, 0); p.suma(PIE_I, 25 * toca, 0, 0); } // un piecito para atras
        float bz = d.m.brazo - 8; p.de(BRAZO_D, 30 - L * .55F, 0, bz); p.de(BRAZO_I, 30 - L * .55F, 0, -bz); p.de(ANTEBRAZO_D, 0, -12, 0); p.de(ANTEBRAZO_I, 0, 12, 0); p.de(MANO_D, 0, 0, -14); p.de(MANO_I, 0, 0, 14);
        for (int h : new int[]{GORRO_D, GORRO_I, PUNTA_D, PUNTA_I}) p.g[h] = antes.g[h].clone(); if (d.m.cola) p.de(PELO, 14 * toca, sen(t * .5F) * 22, 0); else p.g[PELO] = antes.g[PELO].clone(); return p;
    }
    /** Lleva la mano derecha a la boca y tira el beso. Sirve parada, sentada o en la cama. */
    private static void besoVolador(Pose p, Datos d) {
        float[] m = d.m.patas; float t = d.beso, boca = tramo(t, 0, 9) * (1 - tramo(t, TIRA - 5, TIRA + 1)), tira = tramo(t, TIRA - 5, TIRA + 1) * (1 - tramo(t, 36, VOLADOR)), mua = tramo(t, 9, 12) * (1 - tramo(t, 14, 17)), largo = m[8] + m[9];
        float[] bo = {m[22] - 3.5F, m[20] - m[6] - (d.m.id.equals("chunli") ? 13 : 6.5F) /* manos mas largas */, m[21] - m[7] + 3.5F}, ti = {largo * .1F, largo * .22F, largo * .9F};
        if (boca > 0) mano(p, m, bo, new float[]{.45F, .85F, -.3F}, boca); if (tira > 0) mano(p, m, ti, new float[]{0, .45F, .9F}, tira);
        p.suma(CABEZA, 7 * mua - 6 * tira, 0, 8 * boca - 6 * tira); p.suma(PECHO, 4 * boca - 3 * tira, 0, 0); p.suma(BRAZO_I, 0, 0, 0);
    }
    /** Pone la munieca derecha en un lugar (desde el hombro; x para adentro) con los dedos hacia dedos. a: cuanto, de 0 a 1. */
    private static void mano(Pose p, float[] m, float[] q, float[] dedos, float a) {
        float l1 = m[8], l2 = m[9], l = (float) Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2]), lc = Math.max(Math.abs(l1 - l2) + .5F, Math.min(l, (l1 + l2) * .995F)); float[] n = {q[0] / l, q[1] / l, q[2] / l}, co = {-.6F, -.8F, .1F}; float k = n[0] * co[0] + n[1] * co[1] + n[2] * co[2], h = 0; for (int i = 0; i < 3; i++) { co[i] -= n[i] * k; h += co[i] * co[i]; } h = (float) Math.sqrt(h); // el codo, para abajo y afuera
        float x = (l1 * l1 - l2 * l2 + lc * lc) / (2 * lc), al = (float) Math.sqrt(Math.max(0, l1 * l1 - x * x)); float[] u = new float[3], v = new float[3]; for (int i = 0; i < 3; i++) { float e = n[i] * x + co[i] / h * al; u[i] = e / l1; v[i] = (n[i] * lc - e) / l2; }
        float[][] r = {u, v, dedos.clone()}; for (int i = 0; i < 3; i++) {
            float[] w = r[i]; float lw = (float) Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]), gz = (float) -Math.asin(Math.max(-1, Math.min(1, w[1] / lw))), gy = (float) Math.atan2(w[2], -w[0]); int b = BRAZO_D + i; p.g[b][0] *= 1 - a; p.g[b][1] += ((float) Math.toDegrees(gy) - p.g[b][1]) * a; p.g[b][2] += ((float) Math.toDegrees(gz) - p.g[b][2]) * a;
            for (int j = i + 1; j < 3; j++) { float[] o = r[j]; float cy = cos(gy), sy = sen(gy), cz = cos(gz), sz = sen(gz), X = cy * o[0] - sy * o[2], Z = sy * o[0] + cy * o[2]; o[2] = Z; float Y = o[1]; o[0] = cz * X + sz * Y; o[1] = -sz * X + cz * Y; } // lo que sigue, visto desde este hueso
        }
    }

    private static void golpe(Pose p, Datos d, float ga) { if (d.golpe <= 0) return; float g = d.golpe, k = sen((float) Math.sqrt(g) * (float) Math.PI), a = tramo(g, 0, .2F) * (1 - tramo(g, .55F, 1)); boolean q = ga > .5F; if (!q) { p.suma(TORSO, 5 * a, 16 * k, 0); p.suma(PECHO, 3 * a, 18 * k, 0); } Pose o = new Pose(); if (q) { o.de(BRAZO_D, -95 + 60 * k, 82, 0); o.de(ANTEBRAZO_D, 0, 0, -30 + 25 * k); } else { o.de(BRAZO_D, -4, 78, 4); o.de(ANTEBRAZO_D, 0, 60 - 58 * k, 0); } o.de(MANO_D, 0, 0, 0); for (int h = BRAZO_D; h <= MANO_D; h++) for (int e = 0; e < 3; e++) p.g[h][e] += (o.g[h][e] - p.g[h][e]) * a; if (q) return; p.suma(MUSLO_I, -14 * a, 0, 0); p.suma(PIERNA_I, 16 * a, 0, 0); }
    /** Mano derecha arriba, saludando, y un saltito. */
    private static void saludo(Pose p, Datos d, float ga) { float t = d.saludo; if (t < 0 || t > 40) return; float a = tramo(t, 0, 6) * (1 - tramo(t, 32, 40)), v = sen(t * .75F) * 20; Pose o = new Pose(); if (d.m.chica) o.de(BRAZO_D, -8, 14, -18); else o.de(BRAZO_D, -30, 20, 6); o.de(ANTEBRAZO_D, 0, 12, -62 + v); o.de(MANO_D, 0, 0, v * .5F); if (ga > .5F) { o.de(BRAZO_D, -62, 80, 0); o.de(ANTEBRAZO_D, 0, 0, -50 + v); o.de(MANO_D, 0, 0, 20 + v * .6F); } /* en cuatro patas, saluda con la mano */ for (int h = BRAZO_D; h <= MANO_D; h++) for (int e = 0; e < 3; e++) p.g[h][e] += (o.g[h][e] - p.g[h][e]) * a; p.suma(CABEZA, 0, 0, 7 * a); }
    private static void cabeza(Pose p, Datos d, float ga, float be) { float g = Math.max(-75, Math.min(75, d.giro)) * (1 - be), m = Math.max(-45, Math.min(45, d.mira)) * (1 - be), r = (1 - ga) * (1 - be); p.suma(PECHO, 0, -g * .18F * r, 0); p.suma(CABEZA, m * .85F - (p.g[TORSO][0] * .4F + p.g[PECHO][0] * .4F) * r, -g * .8F, 0); }
}
