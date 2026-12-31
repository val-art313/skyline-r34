package arsenal.cliente;

import arsenal.nucleo.Arma;
import arsenal.nucleo.Postura;
import arsenal.nucleo.Tr;

/** El arma que lleva un jugador en este cuadro. */
public final class Porte {
    public final Postura.Datos d = new Postura.Datos(); public Arma arma;
    /** La lleva colgando de una mano (true: la izquierda). */
    public boolean colgada, izquierda;
    /** Las manos estan ocupadas: va en la espalda. */
    public boolean espalda;
    public float fogonazo = 9, traza = 99, lejos = 40;
    // ---- lo completa la pose: donde quedo el arma en el modelo, cuanto giro el torso, y si se ve
    public Tr donde; public float perfil; public boolean visible = true;
}
