package bufona.core;

/** Cada personaje que puede ser: su malla, cuanto mide y las medidas que usan las animaciones. Todos comparten los mismos huesos. */
public final class Modelo {
    public final String id; /** Alto en bloques. */ public final float alto; /** Bloques por unidad del modelo. */ public final float escala;
    /** Altura del giro de la cadera, y de ahi a lo que toca el colchon. */ final float cadera, asiento; /** De la cadera a la rodilla y de la rodilla a la suela. */ final float muslo, pierna;
    /** Cuanto bajan los brazos para quedar al costado. */ final float brazo; /** Agachada: muslo, rodilla y torso. */ final float dobla, rodilla, torso; /** Cuanto acompania el pie a la pierna sentada. */ final float pie; /** Tiene cola; si no, ese hueso es el pelo. */ final boolean cola;
    /** La primera, mas baja que las demas: sentada le cuelgan los pies. */ final boolean chica;
    /** Para caminar en cuatro patas, alto y fondo (y, z) de cada articulacion: cadera, torso, pecho, hombro; largo del brazo y del antebrazo; muslo, rodilla, tobillo; del tobillo a la punta del pie; de la munieca a la palma; y para los besos: el cuello (y, z), la boca (y, z) y lo ancho del hombro. */ final float[] patas;
    private Modelo(String id, float alto, float escala, float cadera, float asiento, float muslo, float pierna, float brazo, float dobla, float rodilla, float torso, float pie, boolean cola, boolean chica, float... patas) { this.id = id; this.alto = alto; this.escala = escala; this.cadera = cadera; this.asiento = asiento; this.muslo = muslo; this.pierna = pierna; this.brazo = brazo; this.dobla = dobla; this.rodilla = rodilla; this.torso = torso; this.pie = pie; this.cola = cola; this.chica = chica; this.patas = patas; this.voz = switch (id) { case "pomni" -> 1.09F; case "pomni_grande" -> 1.04F; case "fredbear" -> .94F; case "isabelle" -> 1.07F; case "nicole" -> .97F; case "alex" -> 1.02F; case "tech" -> 1.05F; default -> 1; }; }
    private static final float GRANDE = 3 / 126.1F;
    private static final Modelo[] TODOS = {
        new Modelo("nicole", 2.5F, 2.5F / 126.1F, 61, 8.8F, 29, 36.6F, 66, -84, 122, 28, 1, false, false,
            62, 0, 70, 3, 78, 4, 82.3F, 3, 17, 12, 61, 0, 32, -1, 8, -5.5F, 8.5F, 4.6F, 88, 4, 92, 16, 9),
        new Modelo("pomni", 1.9F, .0151F, 60.5F, 7.6F, 26, 37, 72, -92, 136, 36, .9F, false, true,
            62, 1, 69, 1, 81, 0, 91, -2, 16.5F, 13.5F, 60.5F, 1.2F, 37, 1.2F, 10.5F, -2.8F, 5.6F, 2.4F, 95.5F, -1.2F, 100, 8.2F, 9.5F),
        new Modelo("pomni_grande", 3, GRANDE, 58.5F, 7.6F, 26, 37, 66, -92, 136, 36, .9F, false, false,
            60, 0, 66, 1, 74.5F, .5F, 82, -2.2F, 10.9F, 11.5F, 58.5F, 0, 32.5F, 1.2F, 5.5F, -1, 11, 3.8F, 85.5F, 0, 88.6F, 8, 8.6F),
        new Modelo("fredbear", 3, GRANDE, 51.4F, 10.5F, 20, 36, 66, -92, 136, 36, .9F, false, false,
            49.9F, -1.9F, 57.3F, .9F, 72.2F, .9F, 82, -.3F, 17.5F, 16.6F, 51.4F, -1.8F, 31.4F, .9F, .7F, -1.7F, 8, 3.4F, 87.3F, -.5F, 89.5F, 7.6F, 6.9F),
        new Modelo("nami", 3, GRANDE, 67.5F, 7.8F, 28, 44, 71, -84, 122, 28, 1, false, false,
            69.2F, 2, 78.2F, 2, 90.1F, 1.5F, 99.4F, -1.5F, 17.7F, 12, 67.7F, 2, 39.6F, 2.4F, 5, -.8F, 9, 2.2F, 105.6F, .8F, 109, 6.8F, 8.7F),
        new Modelo("isabelle", 3, GRANDE, 54.5F, 10.8F, 25, 34, 60, -84, 122, 28, 1, false, false,
            58.9F, 0, 64.2F, 0, 74.1F, 0, 85.6F, .5F, 14.5F, 15.7F, 54.5F, 0, 29.4F, 0, 3.3F, .1F, 10, 2.8F, 90.9F, 0, 92.6F, 8.8F, 9.1F),
        new Modelo("alex", 1.9F, .0151F, 53.9F, 11, 26.7F, 31.8F, 77.7F, -92, 136, 36, .9F, false, true,
            57.2F, -1.3F, 61.5F, 0, 74, 0, 87, 1.65F, 17.6F, 19, 53.9F, 0, 27.2F, 1.1F, 8.8F, 1.1F, 4, 7, 93.6F, 1.7F, 97, 16.8F, 18.6F),
        new Modelo("tech", 1.94F, 1.94F / 126.1F, 55.5F, 9.5F, 25, 35.1F, 70, -88, 128, 32, 1, false, true,
            57, -.2F, 61, -.2F, 73.7F, -.5F, 86.3F, -2, 17, 14.8F, 55.5F, .1F, 30.5F, 0, 7, -1.5F, 11, 4.5F, 91, -1, 95.2F, 10.8F, 8.3F),
        new Modelo("chunli", 1.73F, 1.73F / 126.1F, 67, 10.5F, 30, 41.6F, 72, -88, 128, 32, 1, false, true,
            69.2F, 1.5F, 72.8F, 1.5F, 83.7F, .5F, 97.6F, -2.2F, 18, 16.2F, 67, 2.3F, 37, 2.3F, 3.2F, 2.3F, 13, 6, 104.1F, -.7F, 107.4F, 7.2F, 9)};
    /** Donde esta la boca con la cabeza derecha: alto y fondo. */ public float[] boca() { return new float[]{patas[20], patas[21]}; }
    /** Usa las animaciones que trae en su archivo. */ public boolean propia() { return id.equals("alex"); }
    /** Con cual de las tres voces habla: 0, 1 o 2. */ public int cualVoz() { return id.equals("alex") || id.equals("fredbear") ? 2 : id.equals("nami") || id.equals("tech") ? 1 : 0; }
    /** Tono de la voz. */ public final float voz; public static final int CUANTOS = TODOS.length;
    /** Cualquier numero sirve: da la vuelta. */ public static Modelo de(int i) { return TODOS[Math.floorMod(i, CUANTOS)]; }
}
