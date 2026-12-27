package taladro;

/** Tamano del corte: ancho x alto. */
public record Modo(int ancho, int alto) {
    public static final Modo[] TODOS = {new Modo(5, 5), new Modo(4, 4), new Modo(3, 3), new Modo(2, 2), new Modo(1, 1), new Modo(1, 2), new Modo(2, 1), new Modo(1, 3), new Modo(3, 1), new Modo(1, 5), new Modo(5, 1), new Modo(3, 5), new Modo(5, 3), new Modo(Pista.ANCHO, 1)};
    /** El ultimo no rompe tuneles: cambia el piso por el bloque elegido. */ public static final int PONER = TODOS.length - 1;
    public boolean pone() { return this == TODOS[PONER]; }
    public static Modo de(int i) { return TODOS[i >= 0 && i < TODOS.length ? i : 0]; }
    /** La maquina se achica para entrar en su propio tunel: 1 = tamano completo (8 bloques de largo). */
    public double escala() { return pone() ? 1 : Math.max(.28, Math.min(ancho, alto) / 5.0); }
    /** Cuanto queda el eje de la broca por encima del piso, con la broca apagada y prendida. */
    public double eje(boolean prendida) { return prendida ? alto / 2.0 : 2.5 * escala(); }
    /** Altura de los ojos de quien maneja respecto del eje: nunca adentro del techo. */
    public double ojos(boolean prendida) { double s = escala(); return Math.min(1.25 * s + .75, prendida ? alto / 2.0 - .3 : Math.max(2.5 * s - .3, .75)); }
    @Override public String toString() { return pone() ? "" + ancho : ancho + "x" + alto; }
}
