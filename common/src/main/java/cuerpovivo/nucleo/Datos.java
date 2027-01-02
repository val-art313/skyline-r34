package cuerpovivo.nucleo;

/** Lo que hace el jugador en este cuadro. Velocidades en bloques por tick. */
public final class Datos {
    public static final int LIBRE = 0, CUELGA = 1, TREPA = 2;
    /** Tipo de asiento: silla/bote, o montado a caballo. */
    public static final int PARADO = 0, SENTADO = 1, MONTADO = 2;
    public float tiempo, miraX, miraY, adelante, derecha, vy, gira;
    public double alto;
    public boolean piso, agachado, corre, escalera, agua, vuela, zurdo, cubre, llenaD, llenaI, pesada, quieto;
    public int asiento, borde;
    public float nada;
    /** Alto del borde (mismo sistema que alto) y para que lado se corre colgado, -1 a 1. */
    public double bordeAlto; public float costado;
    /** Usa algo: come o toma con una mano (0 nada, 1 derecha, 2 izquierda) o se cubre con el escudo (igual). */
    public int come, escudo;
    /** Para los paquetes de animaciones: hacia donde apunta el cuerpo en grados, bloques de agua por encima de los pies, si es lava, y de que lado esta la escalera (1 norte, 2 sur, 3 este, 4 oeste). */
    public float cuerpo, hondo; public boolean lava; public int pared;
    /** Mirandose el cuerpo en primera persona, 0 a 1: se mueve menos lo que queda pegado a los ojos. */
    public float ojos;
    /** El golpe en marcha, 0 a 1, y con que mano. Lo llena el animador. */
    public float golpe; public int golpeLado;
}
