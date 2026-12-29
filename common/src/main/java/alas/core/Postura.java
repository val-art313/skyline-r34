package alas.core;

/** Como esta un ala en un instante. Los angulos van en grados. */
public final class Postura {
    /** Hombro: lleva el ala hacia atras, le levanta la punta y separa lo de abajo de la espalda. */ public float atras, alza, inclina;
    /** Abre las plumas en abanico desde el codo, y dobla la punta hacia atras. */ public float abanico, dobla; /** Cuanto se alarga hacia afuera al desplegarse, en bloques. */ public float estira;
    /** Cuanto se arquean las plumas y cuanto tiemblan con el aire. */ public float pluma, temblor, tiempo;

    /** Quieta, segun lo abiertas que esten: 0 plegadas, 1 desplegadas para volar. */
    public static Postura de(float abre, float edad) {
        Postura q = new Postura(); float a = Math.max(0, Math.min(1, abre)), s = a * a * (3 - 2 * a), r = (float) Math.sin(edad * .055);
        q.atras = mezcla(74, 14, s) + r * 1.6F * (1 - a); q.alza = mezcla(-4, 12, s); q.inclina = mezcla(6, 0, s) + r * .5F; q.abanico = mezcla(-14, 38, s) + r * 1.1F; q.dobla = mezcla(6, -4, s) + r * 1.2F; q.estira = .30F * s;
        q.temblor = .05F + .10F * s; q.tiempo = edad * .16F; return q;
    }
    static float mezcla(float a, float b, float t) { return a + (b - a) * t; }
}
