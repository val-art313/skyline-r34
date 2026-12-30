package bufona.core;

/** Cada personaje que puede ser: su malla, cuanto mide y las medidas que usan las animaciones. Todos comparten los mismos huesos. */
public final class Modelo {
    public final String id; /** Alto en bloques. */ public final float alto; /** Bloques por unidad del modelo. */ public final float escala;
    /** Altura del giro de la cadera, y de ahi a lo que toca el colchon. */ final float cadera, asiento; /** De la cadera a la rodilla y de la rodilla a la suela. */ final float muslo, pierna;
    /** Cuanto bajan los brazos para quedar al costado. */ final float brazo; /** Agachada: muslo, rodilla y torso. */ final float dobla, rodilla, torso; /** Cuanto acompania el pie a la pierna sentada. */ final float pie; /** Tiene cola; si no, ese hueso es el pelo. */ final boolean cola;
    /** La primera, mas baja que las demas: sentada le cuelgan los pies. */ final boolean chica; /** Sabe caminar en cuatro patas. */ public final boolean gata;
    private Modelo(String id, float alto, float escala, float cadera, float asiento, float muslo, float pierna, float brazo, float dobla, float rodilla, float torso, float pie, boolean cola, boolean chica, boolean gata) { this.id = id; this.alto = alto; this.escala = escala; this.cadera = cadera; this.asiento = asiento; this.muslo = muslo; this.pierna = pierna; this.brazo = brazo; this.dobla = dobla; this.rodilla = rodilla; this.torso = torso; this.pie = pie; this.cola = cola; this.chica = chica; this.gata = gata; }
    private static final float GRANDE = 3 / 126.1F;
    private static final Modelo[] TODOS = {
        new Modelo("nicole", 2.5F, 2.5F / 126.1F, 61, 8.8F, 29, 36.6F, 66, -84, 122, 28, 1, true, false, true),
        new Modelo("pomni", 1.9F, .0151F, 60.5F, 7.6F, 26, 37, 72, -92, 136, 36, .9F, false, true, false),
        new Modelo("pomni_grande", 3, GRANDE, 58.5F, 7.6F, 26, 37, 66, -92, 136, 36, .9F, false, false, false),
        new Modelo("fredbear", 3, GRANDE, 51.4F, 10.5F, 20, 36, 66, -92, 136, 36, .9F, false, false, false),
        new Modelo("nami", 3, GRANDE, 67.5F, 7.8F, 28, 44, 71, -84, 122, 28, 1, false, false, false),
        new Modelo("isabelle", 3, GRANDE, 54.5F, 10.8F, 25, 34, 60, -84, 122, 28, 1, true, false, false)};
    public static final int CUANTOS = TODOS.length;
    /** Cualquier numero sirve: da la vuelta. */ public static Modelo de(int i) { return TODOS[Math.floorMod(i, CUANTOS)]; }
}
