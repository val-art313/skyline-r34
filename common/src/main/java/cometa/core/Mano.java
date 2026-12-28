package cometa.core;

/** La tabla cuando se la lleva a pie: parada en el piso al lado del jugador si esta quieto, abajo del brazo si camina. */
public final class Mano {
    private float planta, plantaO, saca = 1, sacaO = 1, paso, pasoO; private int quieto;
    /** Se llama en cada tick mientras la tiene en la mano. */
    public void tick(boolean camina, boolean agachado, float vel) { plantaO = planta; sacaO = saca; pasoO = paso; quieto = camina || agachado ? 0 : quieto + 1; planta += ((quieto > 6 ? 1 : 0) - planta) * (quieto > 6 ? .2F : .45F); if (saca > 0) saca = Math.max(0, saca - 1 / 11F); paso += (Math.min(1, vel * 5) - paso) * .3F; }
    /** Recien la agarra: hace un giro antes de acomodarse. */ public void agarrar() { saca = sacaO = 1; planta = plantaO = 0; quieto = 0; }
    private static float suave(float x) { return x * x * (3 - 2 * x); }
    /** Lo que se corrige del brazo que la lleva: angulos en radianes (para el derecho) y cuanto pesa. */
    public void brazo(float pt, float ciclo, float[] o) {
        float p = suave(plantaO + (planta - plantaO) * pt), s = suave(sacaO + (saca - sacaO) * pt), c = pasoO + (paso - pasoO) * pt; o[0] = -.10F * (1 - p) - .30F * p - 1.9F * s * (1 - p) + (float) Math.cos(ciclo) * .09F * c * (1 - p); o[1] = -.10F * p; o[2] = .36F * (1 - p) + .92F * p + .3F * s;
    }
    /** Lugar (pixeles, respecto del cuerpo) y rotacion de la tabla, para la mano derecha. */
    public Giro lugar(float pt, float ciclo, float[] o) {
        float p = suave(plantaO + (planta - plantaO) * pt), s = suave(sacaO + (saca - sacaO) * pt), c = pasoO + (paso - pasoO) * pt, v = (float) Math.cos(ciclo) * c * (1 - p);
        o[0] = -6.7F * (1 - p) - 13.2F * p - 4 * s; o[1] = 10.6F * (1 - p) - 2 * p - 9 * s; o[2] = 1.2F * (1 - p) - 1.6F * p - 3 * s;
        // la nariz queda para arriba cuando esta parada
        return Giro.y(-20 * p).por(Giro.x(-7 * (1 - p) - 86 * p + v * 3 - 360 * s)).por(Giro.z(74 * (1 - p)));
    }
}
