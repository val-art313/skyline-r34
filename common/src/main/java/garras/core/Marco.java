package garras.core;

/** Donde esta el cuerpo y para donde apuntan su derecha, su arriba y su frente. */
public record Marco(Vec o, Vec der, Vec arr, Vec fre) {
    /** parado; agachado de 0 a 1 inclina el torso como lo hace el juego. */
    public static Marco parado(Vec pies, float yaw, double agachado) {
        Vec d = Trepador.derecha(yaw), f = Trepador.frente(yaw); if (agachado <= 0) return new Marco(pies, d, Vec.ARRIBA, f);
        double a = .5 * agachado, c = Math.cos(a), s = Math.sin(a); Vec arr = Vec.ARRIBA.por(c).mas(f, s), fre = f.por(c).mas(Vec.ARRIBA, -s), cadera = pies.mas(0, .72 - .12 * agachado, 0);
        return new Marco(cadera.mas(arr, -.72).mas(f, -.12 * agachado), d, arr, fre);
    }
    /** Acostado: nadando, arrastrandose o planeando. */
    public static Marco acostado(Vec pies, float yaw, float pitch) { Vec d = Trepador.derecha(yaw), f = Trepador.mirada(yaw, pitch), a = d.cruz(f).unidad(); return new Marco(pies.mas(0, .3, 0).mas(f, -.9), d, f, a.por(-1)); }
    public Vec punto(double x, double y, double z) { return o.mas(der, x).mas(arr, y).mas(fre, z); }
    public Vec dir(double x, double y, double z) { return Vec.CERO.mas(der, x).mas(arr, y).mas(fre, z); }
}
