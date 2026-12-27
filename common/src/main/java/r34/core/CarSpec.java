package r34.core;

import static r34.core.CarModel.*;

/** Todo lo que cambia de un auto a otro: medidas, motor, materiales, luces y asientos. Metros en ejes del modelo (x izquierda, y arriba, z adelante). */
public abstract class CarSpec {
    /** Carpeta de la malla y las texturas. */ public String dir;
    /** Prefijo de los tres sonidos del motor. */ public String motor;
    // --- piezas moviles
    public double[][] pivot; public double[] steerAxis, wiperAxis;
    /** Escobillas: hacia donde apuntan en reposo (1 = izquierda, -1 = derecha), angulo de reposo, recorrido, largo minimo y maximo barrido. */ public float wiperDir = 1; public float[][] wiperArc;
    /** Cuanto se inclina cada escobilla durante el recorrido para seguir la curva del vidrio; null si es plano. */ public float[][] wiperTilt;
    // --- fisica
    public double mass, izz, ixx, iyy, cgH, cgZ, axleF, axleR, track, wheelR; public double[] gears, torqueX, torqueY; public double reverse, finalDrive, cda, cla, idle, redline, rearBase = .98, shiftTime = .22;
    public double halfWidth, front, rear;
    // --- asientos: altura de los ojos
    public double[][] seats;
    // --- dibujo
    public final String[] tex = new String[23]; public final boolean[] lo = new boolean[23]; public final float[][] col = new float[23][], ref = new float[23][];
    public final boolean[] cab = new boolean[23], dirt = new boolean[23], bead = new boolean[23];
    /** Cuanto miran hacia afuera los faros (0 = derecho al frente). */ public float lampOut; public float beadAlpha = 1, shadowW = 1.25f, shadowL = 2.75f, thirdBrakeY;
    /** Luces: x y z (el lado derecho es el espejo). */ public float[] low, high, tail, tail2, turnF, turnR, back, third; public float glowTail = .34f, glowTail2 = .26f;
    // --- lo que distingue a un vehiculo grande
    /** Alto en bloques. */ public double tall = 2; /** Cuanto se aleja la camara de atras. */ public int camera = 5; /** A cuantos bloques del jugador aparece. */ public double ahead = 3;
    /** Radio de la rueda de atras dividido el de adelante. */ public float frontSpin = 1; /** Opacidad de los vidrios: adelante y atras. */ public float glassFront = .34f, glassRear = .55f;
    /** El tablero iluminado empieza en este y, z. */ public float dashY = .5f, dashZ = .15f; /** Divide las alturas al repartir la suciedad. */ public float dirtY = 1;
    /** Aceleracion lateral maxima (g), freno motor, y si se oye el turbo. */ public double latG = 1, engineBrake = 1, /** Frenada al soltar el acelerador (m/s2). */ coast = 0; public boolean turbo = true;
    /** Boca del escape; null si no humea. */ public double[] exhaust; /** Baliza giratoria. */ public float[] beacon;
    /** Apero de labranza: ancho en bloques, y donde muerden las palas y las azadas (z). */ public boolean tool; public double toolHalf = 5, shovelZ, hoeZ;
    /** Interior de la cabina: ahi no llueve ni se ensucia. */ public abstract boolean cabin(float x, float y, float z);
    /** Zona de una optica: llena o[] con r g b intensidad. */ public abstract void lit(CarFrame f, float x, float y, float z, float u, float v, float[] o);

    protected CarSpec() { for (int i = 0; i < 23; i++) col[i] = new float[]{1, 1, 1}; }
    protected static float sm(float a, float b, float x) { float t = (x - a) / (b - a); t = t < 0 ? 0 : t > 1 ? 1 : t; return t * t * (3 - 2 * t); }
    protected static float[] c(double... v) { float[] o = new float[v.length]; for (int i = 0; i < o.length; i++) o[i] = (float) v[i]; return o; }
    protected static void set(float[] o, float r, float g, float b, float a) { o[0] = r; o[1] = g; o[2] = b; o[3] = a; }
    protected void textures(String... n) { for (int i = 0; i < 23; i++) { String t = n[i]; lo[i] = t.endsWith("+"); tex[i] = t.equals("blanco") ? "auto/blanco" : dir + "/" + (lo[i] ? t.substring(0, t.length() - 1) : t); } }
    protected void flags(boolean[] a, int... mats) { for (int m : mats) a[m] = true; }

    public static final CarSpec R34 = new Skyline(), NSX = new Nsx(), TRACTOR = new Tractor();
    public static final CarSpec[] ALL = {R34, NSX, TRACTOR};

    // ------------------------------------------------------------------------------------------------ Nissan Skyline GT-R R34
    private static final class Skyline extends CarSpec {
        Skyline() {
            dir = "auto"; motor = "motor";
            pivot = new double[][]{{0, 0, 0}, {-.361, .828, .322}, {-.654, .85, .868}, {.026, .875, 1.007}, {.739, .3118, 1.395}, {-.739, .3118, 1.395}, {.744, .309, -1.274}, {-.744, .309, -1.274}, {.739, .3118, 1.395}, {-.739, .3118, 1.395}, {.744, .309, -1.274}, {-.744, .309, -1.274}};
            steerAxis = new double[]{0, -.29998, .95394}; wiperAxis = new double[]{0, .92213, .38689}; wiperArc = new float[][]{{0, 1.75f, .1f, .63f}, {0, 1.75f, .1f, .63f}};
            // RB26DETT, 392 Nm a 4400; seis marchas; ATTESA
            mass = 1560; izz = 2650; ixx = 520; iyy = 2350; cgH = .48; cgZ = .18; axleF = 1.395; axleR = -1.274; track = .742; wheelR = .325;
            gears = new double[]{3.827, 2.360, 1.685, 1.312, 1.000, 0.793}; reverse = 3.280; finalDrive = 3.545; cda = .34 * 2.08; cla = .35; idle = 950; redline = 8000;
            torqueX = new double[]{900, 2000, 3000, 3600, 4400, 5600, 6800, 7600, 8200}; torqueY = new double[]{165, 245, 320, 375, 392, 375, 325, 255, 60};
            halfWidth = .9; front = 2.28; rear = -2.28; seats = new double[][]{{-.37, 1.03, -.28}, {.37, 1.03, -.28}, {-.33, .98, -.95}, {.33, .98, -.95}};
            textures("pintura+", "blanco", "piezas", "interior+", "tapizado+", "motor+", "insignia+", "carbono+", "rejilla1+", "rejilla2+", "rejilla3+", "rejilla4+", "luces+", "patente+", "calcos+", "rueda+", "blanco", "blanco", "brembo", "blanco", "blanco", "blanco", "blanco");
            col[PAINT] = c(1.16, 1.17, 1.19); ref[PAINT] = c(.20, .92); col[BASE] = c(.075, .075, .078); ref[BASE] = c(.015, .25); ref[COLOURED] = c(.045, .45); ref[CARBON] = c(.07, .8); ref[LIGHT] = c(.10, .5); ref[TIRE] = c(.05, .35);
            col[CAL_GLOSS] = c(.80, .05, .05); ref[CAL_GLOSS] = c(.05, .5); col[CAL_M] = c(.16, .16, .17); col[ENGINE] = c(.75, .75, .75); col[INTERIOR] = c(1.25, 1.25, 1.28); col[TILLING] = c(1.1, 1.1, 1.1); col[LIGHT] = c(.95, .96, .98);
            ref[WINDOW] = c(.10, .95); ref[LENS] = c(.06, .85); ref[RED_GLASS] = c(.06, .8); ref[AMBER_GLASS] = c(.06, .8);
            flags(cab, INTERIOR, TILLING); flags(dirt, PAINT, BASE, COLOURED, CARBON, LIGHT, PLATE, TEXTURED, TIRE, BADGE); flags(bead, PAINT, WINDOW);
            thirdBrakeY = .92f; low = c(.61, .625, 2.24); high = c(.475, .61, 2.26); tail = c(.66, .825, -2.25); tail2 = c(.465, .805, -2.27); turnR = tail2; turnF = c(.62, .42, 2.26); back = c(.5, .55, -2.25); third = c(0, .95, -2.1);
        }
        @Override public boolean cabin(float x, float y, float z) { return Math.abs(x) < .80f - .32f * Math.max(y - .85f, 0) && z < .90f - Math.max(y - .92f, 0) * 2.35f && z > -1.50f + Math.max(y - .95f, 0) * 1.9f && y > .25f && y < 1.225f; }
        @Override public void lit(CarFrame f, float X, float y, float z, float u, float v, float[] o) {
            float ax = Math.abs(X), turn = X > 0 ? f.turnL : f.turnR; set(o, 0, 0, 0, 0);
            if (z > 1.9f && y > .54f) { float lo = sm(.53f, .57f, ax); set(o, 1, .97f, .90f, (f.low ? lo * .95f : 0) + (f.high ? (1 - lo) : f.low ? (1 - lo) * .12f : 0)); }
            else if (z > 1.9f && y > .3f || ax > .8f && z > .8f) set(o, 1, .52f, .08f, turn);
            else if (z < -2 && y > .7f) { boolean out = ax > .55f; float cx = out ? .66f : .465f, cy = out ? .825f : .805f, d = (float) Math.hypot(ax - cx, y - cy) / (out ? .085f : .065f); set(o, 1, .07f, .035f, 0);
                if (y > .92f && ax < .3f) o[3] = f.brake ? 1 : 0; else if (!out && d < .62f && turn > 0) set(o, 1, .5f, .06f, turn); else o[3] = Math.min(1, (f.low ? .42f : 0) + (f.brake ? .8f : 0)) * (out ? sm(.15f, .5f, d) * .8f + .2f : sm(.5f, .75f, d)); }
            else if (z < -2.1f && y > .5f) set(o, 1, .98f, .93f, f.reverse ? 1 : 0);
        }
    }

    // ------------------------------------------------------------------------------------------------ Acura NSX NC1 con kit Aimgain GT
    private static final class Nsx extends CarSpec {
        Nsx() {
            dir = "nsx"; motor = "nsx";
            pivot = new double[][]{{0, 0, 0}, {.3597, .6818, .3450}, {.125, .69, 1.283}, {.585, .705, 1.150}, {.88, .324, 1.2939}, {-.88, .324, 1.2939}, {.877, .343, -1.344}, {-.877, .343, -1.344}, {.88, .324, 1.2939}, {-.88, .324, 1.2939}, {.877, .343, -1.344}, {-.877, .343, -1.344}};
            steerAxis = new double[]{0, -.27481, .96150}; wiperAxis = new double[]{0, .88720, .46135}; wiperDir = -1; wiperArc = new float[][]{{.37f, 1.62f, .30f, .93f}, {-.11f, 1.50f, .10f, .76f}};
            wiperTilt = new float[][]{c(.005, -.01, -.03, -.04, -.055, -.06, -.065, -.065, -.07, -.07, -.06, -.05, -.04), c(.005, .005, .02, .02, .02, .02, .025, .03, .035, .045, .06, .07, .085)};
            // V6 biturbo hibrido: 573 cv y 645 Nm en total; nueve marchas; traccion en las cuatro; motor central
            mass = 1690; izz = 2350; ixx = 560; iyy = 2150; cgH = .43; cgZ = -.20; axleF = 1.2939; axleR = -1.344; track = .85; wheelR = .334;
            gears = new double[]{3.838, 2.433, 1.778, 1.427, 1.211, 1.038, .880, .747, .633}; reverse = 2.394; finalDrive = 3.583; cda = .33 * 2.12; cla = .75; idle = 900; redline = 7600; rearBase = .78; shiftTime = .06;
            torqueX = new double[]{900, 1600, 2200, 3000, 4500, 6000, 6800, 7300, 7800}; torqueY = new double[]{330, 480, 590, 640, 645, 610, 560, 470, 80};
            halfWidth = .98; front = 2.34; rear = -2.20; seats = new double[][]{{.37, .92, -.33}, {-.37, .92, -.33}};
            textures("blanco", "blanco", "piezas", "interior+", "blanco", "motor+", "calcos+", "carbono+", "rejilla1+", "rejilla2+", "rejilla3+", "rejilla4+", "luces+", "patente+", "rejilla6+", "rueda+", "blanco", "blanco", "rejilla5+", "blanco", "blanco", "blanco", "blanco");
            col[PAINT] = c(.200, .205, .215); ref[PAINT] = c(.13, .95); col[BASE] = c(.075, .075, .078); ref[BASE] = c(.015, .25); ref[COLOURED] = c(.05, .5); ref[CARBON] = c(.10, .9); ref[LIGHT] = c(.10, .5); ref[TIRE] = c(.03, .25);
            col[TILLING] = c(.17, .17, .18); ref[TILLING] = c(.10, .7); col[CAL_GLOSS] = c(.80, .05, .05); ref[CAL_GLOSS] = c(.05, .5); col[CAL_M] = c(.16, .16, .17); col[INTERIOR] = c(1.6, 1.6, 1.63); col[LIGHT] = c(.95, .96, .98);
            ref[WINDOW] = c(.10, .95); ref[LENS] = c(.06, .85); ref[RED_GLASS] = c(.06, .8);
            flags(cab, INTERIOR); flags(dirt, PAINT, BASE, COLOURED, CARBON, LIGHT, PLATE, TIRE, TILLING); flags(bead, PAINT, WINDOW, CARBON);
            shadowW = 1.45f; lampOut = .5f; beadAlpha = .55f; thirdBrakeY = 1.05f; low = c(.80, .535, 1.85); high = c(.58, .475, 2.02); tail = c(.70, .75, -1.95); tail2 = c(.25, .80, -2.09); turnF = c(.91, .56, 1.64); turnR = c(.63, .738, -1.94); back = c(.45, .738, -2.02); third = c(0, 1.115, -.56);
        }
        @Override public boolean cabin(float x, float y, float z) { return Math.abs(x) < .80f - .70f * Math.max(y - .72f, 0) && y < 1.095f && y > .2f && y < .725f + (1.13f - z) * .39f && y < .745f + (z + 1.36f) * .395f && z < 1.05f && z > -1.36f; }
        @Override public void lit(CarFrame f, float X, float y, float z, float u, float v, float[] o) {
            float ax = Math.abs(X), turn = X > 0 ? f.turnL : f.turnR; set(o, 0, 0, 0, 0);
            if (z > 1.2f) { // seis lamparas (las cuatro de afuera bajas, las dos de adentro altas), tira diurna y punta de giro
                if (v > .66f && u < .36f) { float lo = sm(.62f, .66f, ax); set(o, 1, .97f, .92f, (f.low ? lo : 0) + (f.high ? 1 - lo : f.low ? (1 - lo) * .10f : 0)); }
                else if (turn > 0) set(o, 1, .52f, .08f, turn); else if (v < .55f) set(o, 1, .98f, .95f, f.low ? .85f : 0); }
            else if (z > 0) set(o, 1, .52f, .08f, turn);
            else if (y > 1.05f) set(o, 1, .07f, .035f, f.brake ? 1 : 0);
            else if (v > .24f && y > .69f && ax > .37f && ax < .75f && z > -2.03f) { if (ax > .5f) set(o, 1, .5f, .06f, turn); else set(o, 1, .98f, .93f, f.reverse ? 1 : 0); }
            else set(o, 1, .07f, .035f, Math.min(1, (f.low ? .45f : 0) + (f.brake ? .8f : 0)));
        }
    }

    // ------------------------------------------------------------------------------------------------ Lamborghini R6.125 DCR con apero de palas y azadas
    private static final class Tractor extends CarSpec {
        Tractor() {
            dir = "tractor"; motor = "tractor";
            double u = .662; double[] fl = {.9334, .7107, 1.5663}, fr = {-.9334, .7107, 1.5663}, rl = {.9165, .9871, -1.1599}, rr = {-.9165, .9871, -1.1599};
            pivot = new double[][]{{0, 0, 0}, {.001, 2.2875, -.198}, {-.549, 2.140, .352}, {0, 0, 0}, fl, fr, rl, rr, fl, fr, rl, rr,
                {0, .58, -1.70}, {0, 1.35, -1.62}, {0, 0, 0}, {0, .565, -2.455}, {u, .88, -3.35}, {-u, .88, -3.35}, {0, 1.42, -1.79}, {.10, 1.02, -3.35}, {-.10, 1.02, -3.35}, {u + .45, .98, -3.35}, {-u - .45, .98, -3.35}};
            steerAxis = new double[]{0, -.7460, .6660}; wiperAxis = new double[]{0, .3495, .9369}; wiperArc = new float[][]{{.03f, 1.50f, .15f, .52f}, {0, 0, 9, 9}};
            // Seis cilindros diesel. La fisica usa el mismo peso de referencia que un auto (solo importan las proporciones) y vueltas por 3,2: 2350 reales = 7520
            mass = 1560; izz = 2900; ixx = 900; iyy = 2700; cgH = .82; cgZ = -.02; axleF = 1.5663; axleR = -1.1599; track = .925; wheelR = .987;
            gears = new double[]{5.0, 3.55, 2.55, 1.85, 1.36, 1.0}; reverse = 2.3; finalDrive = 55.5; cda = 4.2; cla = 0; idle = 2560; redline = 7520; rearBase = .60; shiftTime = .16;
            torqueX = new double[]{900, 2400, 3500, 4600, 5800, 6800, 7300, 7700}; torqueY = new double[]{20, 27, 31.5, 32, 29.5, 26, 21, 3};
            halfWidth = 1.24; front = 2.45; rear = -4.02; seats = new double[][]{{0, 2.50, -.50}};
            tall = 5; camera = 11; ahead = 8.5; frontSpin = 1.389f; glassFront = .10f; glassRear = .12f; dashY = 1.95f; dashZ = -.55f; dirtY = 1.75f; latG = .42; engineBrake = .3; coast = 2.4; turbo = false; exhaust = new double[]{-.845, 3.05, .36}; beacon = new float[]{.784f, 3.23f, -.692f};
            tool = true; shovelZ = -2.82; hoeZ = -3.68;
            textures("cuerpo+", "blanco", "cuerpo+", "interior+", "apero+", "apero+", "calcos+", "blanco", "apero+", "apero+", "blanco", "blanco", "cuerpo+", "blanco", "blanco", "rueda+", "blanco", "blanco", "blanco", "blanco", "blanco", "blanco", "blanco");
            col[PAINT] = c(1.22, 1.23, 1.25); ref[PAINT] = c(.08, .8); col[BASE] = c(.30, .32, .34); ref[BASE] = c(.75, 1); col[COLOURED] = c(1.25, 1.25, 1.27); ref[COLOURED] = c(.03, .35); col[INTERIOR] = c(1.15, 1.15, 1.17); col[TILLING] = c(1.05, 1.05, 1.05); ref[TILLING] = c(.05, .55); ref[ENGINE] = c(.10, .6);
            ref[8] = c(.06, .5); ref[9] = c(.015, .2); ref[LIGHT] = c(.08, .5); col[TIRE] = c(1.15, 1.14, 1.12); ref[TIRE] = c(.015, .2); ref[WINDOW] = c(.07, .9);
            flags(cab, INTERIOR); flags(dirt, PAINT, COLOURED, LIGHT, TIRE, TILLING, ENGINE, 8, 9); flags(bead, PAINT, WINDOW);
            shadowW = 1.75f; shadowL = 3.0f; beadAlpha = .55f; thirdBrakeY = 9; low = c(.165, 1.47, 2.06); high = c(.265, 2.906, .33); tail = c(.95, 1.955, -1.87); tail2 = c(.722, 2.158, -1.44); turnR = c(.722, 2.218, -1.44); turnF = c(.895, 2.115, .70); back = c(.95, 1.855, -1.95);
        }
        @Override public boolean cabin(float x, float y, float z) { return Math.abs(x) < .64f && y > 1.42f && y < 3.03f && z < .40f - Math.max(y - 2.07f, 0) * .30f && z > -1.33f + Math.max(y - 2.2f, 0) * .33f; }
        @Override public void lit(CarFrame f, float X, float y, float z, float u, float v, float[] o) {
            float ax = Math.abs(X), turn = X > 0 ? f.turnL : f.turnR; set(o, 0, 0, 0, 0); boolean work = f.tool > .9f && f.low;
            if (y > 3.1f) set(o, 1, .55f, .10f, beacon(f) * .95f); // baliza
            else if (z > 1.8f) set(o, 1, .97f, .90f, y > 1.38f ? (f.low ? .95f : 0) : (f.high ? .95f : f.low ? .25f : 0));
            else if (z > .2f) { if (y > 2.8f || y > 2.2f) set(o, 1, .98f, .94f, f.high ? .95f : 0); else set(o, 1, .52f, .08f, turn); }
            else if (y > 2.3f) set(o, 1, .98f, .94f, work || f.reverse && f.low ? .95f : 0); // faros de trabajo de atras
            else if (y > 2.19f) set(o, 1, .5f, .06f, turn);
            else if (y > 1.80f && y < 1.90f) { if (ax > .99f) set(o, 1, .5f, .06f, turn); else if (ax > .91f) set(o, 1, .98f, .93f, f.reverse ? 1 : 0); else set(o, 1, .07f, .035f, tailLight(f)); }
            else set(o, 1, .07f, .035f, tailLight(f));
        }
        private static float tailLight(CarFrame f) { return Math.min(1, (f.low ? .42f : 0) + (f.brake ? .8f : 0)); }
    }
    /** Destello de la baliza giratoria: gira mientras el apero no esta plegado. */
    static float beacon(CarFrame f) { if (f.tool < .01f) return 0; float s = (float) Math.sin(f.time * 9.5); return s > 0 ? .12f + .88f * s * s * s : .12f; }
}
