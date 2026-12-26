package parlante.core;

/** Un problema para contarle al jugador: clave de traduccion y detalle. */
public class Falla extends Exception {
    private static final long serialVersionUID = 1;
    public final String clave, detalle;
    public Falla(String clave, String detalle) { super(clave + ": " + detalle); this.clave = clave; this.detalle = detalle == null ? "" : detalle; }
}
