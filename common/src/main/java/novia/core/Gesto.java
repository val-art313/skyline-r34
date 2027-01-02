package novia.core;

/** Lo que puede hacer, y cuantos ticks dura. */
public enum Gesto {
    NADA(0), SALUDA(44), CHARLA(46), ABRAZO(84), BESO(44), BESO_VOLADOR(44), BAILE(300), RECIBE_FLOR(80), DA_FLOR(64), RIE(44), GIRA(50), CORAZON(60), RECEPCION(92), SALTITO(34), TIMIDA(60);
    public final int dura; /** En que momento toca los labios, o entrega la flor. */ public static final int TOCA = 17;
    Gesto(int d) { dura = d; }
    public static Gesto de(int i) { return values()[Math.floorMod(i, values().length)]; }
    public boolean pegada() { return this == ABRAZO || this == BESO || this == BAILE; }
}
