package novia.core;

import static novia.core.Figura.*;

/** Arma la pose de cada momento. No depende del juego. */
public final class Animo {
    /** Todo lo que hace falta saber. gesto: ticks desde que empezo; negativo = ninguno. */
    public static final class Datos { public float edad, paso, vel, giro, mira, aire, sienta, mano, agacha, t = -1, habla, vertical, adelante, costado, amortigua; public Gesto gesto = Gesto.NADA; public float acerca; }
    private static final float PI = (float) Math.PI;
    private Animo() { }
    private static float sen(float a) { return (float) Math.sin(a); } private static float cos(float a) { return (float) Math.cos(a); }
    public static float suave(float k) { k = Math.max(0, Math.min(1, k)); return k * k * (3 - 2 * k); }
    /** Sube al principio y baja al final. */ private static float dura(float t, float d, float entra, float sale) { return suave(Math.min(t / entra, (d - t) / sale)); }

    public static Pose pose(Datos d) {
        Pose p = parada(d); if (d.sienta > 0) p.hacia(sentada(d), suave(d.sienta)); if (d.aire > 0 && d.sienta <= 0) p.hacia(enElAire(d), suave(d.aire) * .8F);
        if (d.mano > 0 && d.sienta <= 0) { float k = suave(d.mano); p.pon(BRAZO_D, mezcla(p.r[BRAZO_D][0], -.12F + sen(d.paso * .6662F) * .12F * d.vel, k), 0, mezcla(p.r[BRAZO_D][2], -.38F, k)); p.pon(ANTEBRAZO_D, mezcla(p.r[ANTEBRAZO_D][0], -.1F, k), 0, 0); }
        if (d.gesto != Gesto.NADA && d.t >= 0 && d.t < d.gesto.dura) { float k = d.gesto == Gesto.GIRA || d.gesto == Gesto.SALTITO ? dura(d.t, d.gesto.dura, 5, 7) : dura(d.t, d.gesto.dura, 9, 10); Pose g = gesto(d, p); if (d.gesto == Gesto.GIRA || d.gesto == Gesto.SALTITO) { float gi = g.giro, al = g.y; p.hacia(g, k); p.giro = gi; p.y = al; } else p.hacia(g, k); }
        // la cabeza mira siempre a quien tiene que mirar
        float mi = d.gesto == Gesto.NADA || d.t < 0 ? 1 : d.gesto == Gesto.GIRA || d.gesto == Gesto.RECIBE_FLOR || d.gesto == Gesto.TIMIDA || d.gesto == Gesto.ABRAZO ? .25F : .8F; p.mas(CABEZA, tope(d.mira * PI / 180, .9F) * mi, -tope(d.giro * PI / 180, 1.25F) * mi, 0);
        if (d.agacha > 0 && d.sienta <= 0) { float k = suave(d.agacha); rodillas(p, k); p.mas(TORSO, .58F * k, 0, 0).mas(CABEZA, -.4F * k, 0, 0); }
        if (d.amortigua > .02F && d.sienta <= 0) { float k = Math.min(1, d.amortigua); p.y -= 2.4F * k; p.mas(PIERNA_D, -.65F * k, 0, 0).mas(PIERNA_I, -.65F * k, 0, 0).mas(CANILLA_D, 1.2F * k, 0, 0).mas(CANILLA_I, 1.2F * k, 0, 0).mas(TORSO, .2F * k, 0, 0); }
        pelo(d, p); rostro(d, p); return p;
    }
    /** Dobla las rodillas sin que los pies se despeguen del piso. 1: bien agachada. */
    private static void rodillas(Pose p, float k) { float a = 1.15F * k, b = 1.7F * k; p.y -= 15.6F - (7.15F * cos(a) + 8.45F * cos(b - a)); p.mas(PIERNA_D, -a, 0, 0).mas(PIERNA_I, -a, 0, 0).mas(CANILLA_D, b, 0, 0).mas(CANILLA_I, b, 0, 0); }
    private static float mezcla(float a, float b, float k) { return a + (b - a) * k; } private static float tope(float a, float m) { return Math.max(-m, Math.min(m, a)); }

    private static Pose parada(Datos d) {
        Pose p = new Pose(); float v = Math.min(1, d.vel), q = 1 - v, a = d.paso * .6662F, e = d.edad; float corre = suave((d.vel - .75F) * 2.4F);
        // quieta: respira, se hamaca apenas y cambia el peso de pierna
        float peso = sen(e * .021F); p.pon(TORSO, .012F * sen(e * .09F) * q + .06F * v + .14F * corre, sen(a) * .1F * v, peso * .025F * q); p.x = peso * .35F * q; p.pon(CABEZA, .02F * sen(e * .09F + .6F), 0, peso * .05F * q + sen(e * .013F) * .03F);
        float s = sen(a + PI / 2), am = .62F * v + .35F * corre; p.pon(PIERNA_D, s * am - .05F * corre, 0, -.015F - peso * .025F * q); p.pon(PIERNA_I, -s * am - .05F * corre, 0, .015F - peso * .025F * q);
        p.pon(CANILLA_D, v * (.12F + Math.max(0, sen(a + PI)) * (.75F + .7F * corre)), 0, 0); p.pon(CANILLA_I, v * (.12F + Math.max(0, sen(a)) * (.75F + .7F * corre)), 0, 0); p.y = v * (Math.abs(cos(a + PI / 2)) * .7F - .55F);
        p.pon(BRAZO_D, -s * (.5F * v + .3F * corre) + .03F * sen(e * .07F) * q, 0, -.07F - .03F * sen(e * .09F) * q - .06F * corre); p.pon(BRAZO_I, s * (.5F * v + .3F * corre) - .03F * sen(e * .07F) * q, 0, .07F + .03F * sen(e * .09F) * q + .06F * corre);
        p.pon(ANTEBRAZO_D, -.14F - .12F * v - .95F * corre, 0, 0); p.pon(ANTEBRAZO_I, -.14F - .12F * v - .95F * corre, 0, 0); return p;
    }
    private static Pose enElAire(Datos d) { Pose p = new Pose(); p.pon(TORSO, .1F, 0, 0).pon(BRAZO_D, -.5F, 0, -1.0F).pon(BRAZO_I, -.5F, 0, 1.0F).pon(ANTEBRAZO_D, -.5F, 0, 0).pon(ANTEBRAZO_I, -.5F, 0, 0).pon(PIERNA_D, -.55F, 0, -.05F).pon(PIERNA_I, .1F, 0, .05F).pon(CANILLA_D, .9F, 0, 0).pon(CANILLA_I, .6F, 0, 0); return p; }
    /** En el piso, con las piernas cruzadas. */
    private static Pose sentada(Datos d) {
        Pose p = new Pose(); float e = d.edad, b = sen(e * .05F); p.y = -12.3F; p.pon(TORSO, .05F + .012F * sen(e * .09F), 0, b * .03F).pon(CABEZA, 0, 0, b * .05F + .04F);
        p.pon(PIERNA_D, -1.5F, -.72F, 0).pon(PIERNA_I, -1.5F, .72F, 0).pon(CANILLA_D, .12F, 0, 1.95F).pon(CANILLA_I, .3F, 0, -1.95F); p.r[CANILLA_I][0] = -.18F;
        p.pon(BRAZO_D, -.5F, 0, -.1F).pon(BRAZO_I, -.5F, 0, .1F).pon(ANTEBRAZO_D, -.62F, 0, .35F).pon(ANTEBRAZO_I, -.62F, 0, -.35F); return p;
    }

    /** La pose del gesto. Si esta sentada, las piernas quedan como estaban. */
    private static Pose gesto(Datos d, Pose de) {
        Pose p = new Pose().hacia(de, 1); float t = d.t, e = d.edad; boolean pie = d.sienta <= .5F; float k;
        switch (d.gesto) {
            case SALUDA -> { k = sen(t * .55F); p.pon(BRAZO_D, 0, 0, -2.45F).pon(ANTEBRAZO_D, 0, 0, -.35F + k * .45F).mas(CABEZA, 0, 0, .12F).mas(TORSO, 0, 0, .05F); p.cara = Pose.FELIZ; }
            case CHARLA -> { k = sen(t * .22F); p.pon(BRAZO_D, -.55F - .15F * k, .1F, -.15F).pon(ANTEBRAZO_D, -1.25F + .25F * k, 0, .1F).pon(BRAZO_I, -.35F + .12F * k, 0, .12F).pon(ANTEBRAZO_I, -1.0F - .3F * k, 0, -.15F).mas(CABEZA, .04F * sen(t * .4F), 0, .07F * sen(t * .15F)); }
            case ABRAZO -> { k = sen(t * .11F) * .05F; if (pie) { p.z = d.acerca; p.x = 2.6F; p.pon(PIERNA_D, .12F, 0, -.03F).pon(PIERNA_I, .02F, 0, .03F).pon(CANILLA_D, .1F, 0, 0).pon(CANILLA_I, 0, 0, 0); p.ladea = k; rodillas(p, .8F); } p.pon(TORSO, pie ? .3F : .16F, 0, 0).pon(CABEZA, pie ? 0 : .12F, 0, .3F).pon(BRAZO_D, pie ? -1.28F : -1.5F, -.26F, 0).pon(BRAZO_I, pie ? -1.18F : -1.25F, .26F, 0).pon(ANTEBRAZO_D, -.08F, 0, .85F).pon(ANTEBRAZO_I, -.08F, 0, -.85F); p.cara = Pose.FELIZ; }
            case BESO -> { k = suave((t - 6) / 9F) * suave((36 - t) / 8F); if (pie) { p.z = d.acerca * k; p.y = .5F * k; p.pon(PIERNA_D, 0, 0, 0).pon(CANILLA_D, 0, 0, 0).pon(PIERNA_I, 0, 0, 0).pon(CANILLA_I, 0, 0, 0); rodillas(p, .98F * k); p.mas(PIERNA_D, 1.0F * k, 0, 0).mas(CANILLA_D, .1F * k, 0, 0); } p.pon(TORSO, (pie ? .36F : .2F) * k, 0, 0).pon(CABEZA, .02F - (pie ? .32F : .12F) * k, 0, .16F * k).pon(BRAZO_D, -1.5F * k, .1F, -.14F).pon(BRAZO_I, -1.5F * k, -.1F, .14F).pon(ANTEBRAZO_D, -.35F, 0, .3F * k).pon(ANTEBRAZO_I, -.35F, 0, -.3F * k); p.cara = t > 7 && t < 30 ? Pose.BESO : Pose.TIERNA; }
            case BESO_VOLADOR -> { k = suave((t - Gesto.TOCA) / 6F); p.pon(BRAZO_D, -.72F - .75F * k, .1F * (1 - k), -.05F).pon(ANTEBRAZO_D, -2.15F * (1 - k) - .1F, 0, -1.0F * (1 - k)).mas(CABEZA, -.06F + .12F * k, 0, .1F).pon(TORSO, .12F * k, 0, 0); p.cara = t > 5 && t < 22 ? Pose.BESO : Pose.FELIZ; }
            case BAILE -> { float a = t * 2 * PI / 30, s = sen(a), c = sen(a * 2); if (pie) { p.x = s * 1.5F; p.y = -.3F + .35F * Math.abs(c); p.pon(PIERNA_D, -.22F * Math.max(0, c), 0, -.06F - s * .09F).pon(PIERNA_I, -.22F * Math.max(0, -c), 0, .06F - s * .09F).pon(CANILLA_D, .4F * Math.max(0, c), 0, 0).pon(CANILLA_I, .4F * Math.max(0, -c), 0, 0); } if (pie) rodillas(p, .5F); p.ladea = s * .05F; p.pon(TORSO, .12F, s * .07F, -s * .04F).pon(CABEZA, .03F, 0, .13F + s * .07F).pon(BRAZO_I, -.95F, -.1F, .12F).pon(ANTEBRAZO_I, -.75F, -.25F, 0).pon(BRAZO_D, -.5F, 0, -1.25F + c * .05F).pon(ANTEBRAZO_D, -.55F, 0, 0); p.cara = t % 120 < 70 ? Pose.TIERNA : Pose.FELIZ; }
            case RECIBE_FLOR -> { k = suave((t - 14) / 10F) * suave((58 - t) / 8F); p.pon(BRAZO_D, -.62F - .12F * k, .42F, 0).pon(ANTEBRAZO_D, -.95F - .2F * k, 0, .35F).pon(BRAZO_I, -.55F - .12F * k, -.42F, 0).pon(ANTEBRAZO_I, -.9F - .2F * k, 0, -.55F).pon(FLOR, .9F, 0, 0).mas(CABEZA, .32F * k, 0, .1F).mas(TORSO, .04F * k, 0, 0); p.flor = true; p.cara = k > .4F ? Pose.FELIZ : Pose.TIERNA; }
            case DA_FLOR -> { k = suave((t - 4) / 10F); p.pon(BRAZO_D, -.8F * k, -.1F, 0).pon(ANTEBRAZO_D, -.5F * k, 0, 0).pon(FLOR, .1F, 0, 0).pon(BRAZO_I, .45F, 0, -.1F).pon(ANTEBRAZO_I, -.5F, 0, -.9F).mas(CABEZA, .05F, 0, .15F).mas(TORSO, .05F * k, 0, 0); p.flor = t < 40; p.cara = Pose.TIERNA; }
            case RIE -> { k = Math.abs(sen(t * .6F)); p.pon(BRAZO_D, -.72F, .1F, -.03F).pon(ANTEBRAZO_D, -2.12F, 0, -1.0F).pon(BRAZO_I, -.45F, -.35F, .05F).pon(ANTEBRAZO_I, -1.2F, 0, -.6F).mas(TORSO, .1F + .06F * k, 0, 0).mas(CABEZA, .06F - .12F * k, 0, .08F); p.y += -.25F * k; p.cara = Pose.FELIZ; }
            case GIRA -> { k = suave((t - 3) / 24F); p.giro = pie ? k * 2 * PI : 0; float b = suave(t / 8F) * suave((34 - t) / 8F); p.y += .5F * b; p.pon(BRAZO_D, -.1F, 0, -.35F - .75F * b).pon(BRAZO_I, -.1F, 0, .35F + .75F * b).pon(ANTEBRAZO_D, -.2F, 0, 0).pon(ANTEBRAZO_I, -.2F, 0, 0); if (t > 27) { float h = suave((t - 27) / 7F); p.pon(ANTEBRAZO_D, -.2F - .3F * h, 0, 1.45F * h).pon(BRAZO_D, 0, 0, -.35F - .4F * h).mas(CABEZA, 0, 0, .12F * h); if (pie) p.pon(PIERNA_I, 0, 0, .1F * h); } p.cara = Pose.FELIZ; }
            case CORAZON -> { k = sen(t * .2F) * .05F; p.pon(BRAZO_D, -.55F, 0, -.12F).pon(ANTEBRAZO_D, -1.3F, 1.1F, 0).pon(BRAZO_I, -.55F, 0, .12F).pon(ANTEBRAZO_I, -1.3F, -1.1F, 0).mas(TORSO, 0, 0, k).mas(CABEZA, 0, 0, k * 1.4F); p.cara = Pose.FELIZ; }
            case RECEPCION -> { float b = suave((t - 4) / 9F) * suave((34 - t) / 8F), c = suave((t - 38) / 8F); p.pon(TORSO, .55F * b, 0, 0).mas(CABEZA, .15F * b, 0, .08F * c).pon(BRAZO_D, -.55F, .55F, 0).pon(ANTEBRAZO_D, -1.1F, 0, .9F).pon(BRAZO_I, -.35F * c, 0, .12F + .95F * c).pon(ANTEBRAZO_I, -.7F * c - .1F, 0, 0); if (pie) { p.mas(PIERNA_D, -.0F, 0, 0); p.z = -1.4F * b; } p.cara = t < 34 ? Pose.TIERNA : Pose.FELIZ; }
            case SALTITO -> { k = Math.abs(sen(t * PI / 15)); if (pie) { p.y = 4.2F * k; p.pon(CANILLA_D, .8F * k, 0, 0).pon(CANILLA_I, .8F * k, 0, 0).pon(PIERNA_D, -.3F * k, 0, 0).pon(PIERNA_I, -.1F * k, 0, 0); } p.pon(BRAZO_D, -.3F, 0, -2.3F - .4F * k).pon(BRAZO_I, -.3F, 0, 2.3F + .4F * k).pon(ANTEBRAZO_D, -.5F, 0, 0).pon(ANTEBRAZO_I, -.5F, 0, 0); p.cara = Pose.FELIZ; }
            case TIMIDA -> { k = sen(t * .16F); p.pon(BRAZO_D, .5F, 0, .12F).pon(ANTEBRAZO_D, -.25F, 0, .85F).pon(BRAZO_I, .5F, 0, -.12F).pon(ANTEBRAZO_I, -.25F, 0, -.85F).pon(TORSO, .05F, k * .16F, 0).pon(CABEZA, .2F, k * .12F, .12F); if (pie) p.pon(PIERNA_D, -.1F, .3F + k * .2F, 0); p.cara = Pose.TIERNA; }
            default -> { }
        }
        return p;
    }
    /** El pelo y los aros llegan tarde: se levantan al caer, quedan atras al correr. */
    private static void pelo(Datos d, Pose p) {
        float v = d.vertical / 70, a = d.adelante / 46, c = d.costado / 46, s = d.edad * .11F, baja = -p.r[CABEZA][0]; p.mas(MECHON_D, a * .5F + baja * .45F + .02F * sen(s), 0, c * .35F - Math.max(0, -v) * .9F - .02F); p.mas(MECHON_I, a * .5F + baja * .45F + .02F * sen(s + 1), 0, c * .35F + Math.max(0, -v) * .9F + .02F); p.mas(PELO_ATRAS, Math.max(-.04F, a * .75F + Math.max(0, -v) * 1.0F + .015F * sen(s + 2) + Math.max(0, baja) * .2F), 0, c * .25F);
    }
    private static void rostro(Datos d, Pose p) { boolean libre = p.cara == Pose.NORMAL || p.cara == Pose.TIERNA; if (libre && d.habla > 0 && sen(d.edad * .9F) + sen(d.edad * .53F) > .1F) { p.cara = Pose.HABLA; return; } float q = d.edad % 83; if (libre && (q < 3 || d.edad % 249 > 8 && d.edad % 249 < 11)) p.cara = Pose.CERRADOS; }
}
