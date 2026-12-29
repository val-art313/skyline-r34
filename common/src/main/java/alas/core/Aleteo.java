package alas.core;

/** El movimiento de las alas de un jugador. Se actualiza en cada cuadro, sin depender de cuantos cuadros por segundo haya. */
public final class Aleteo {
    /** Lo que hace el jugador en este instante. */
    public static final class Datos { public boolean vuela, piso, agua, agachado; public float sube, vel, camina; }
    private float antes = Float.NaN, fase, fuerza, aire, sube, vel, velLenta, paso, tiempo; private boolean volaba;
    public float fuerza() { return fuerza; } public float fase() { return fase; }

    public Postura cuadro(float edad, float abre, Datos d) {
        float dt = Float.isNaN(antes) ? 0 : edad - antes; if (dt < 0 || dt > 40) dt = 0; antes = edad;
        sube += (d.sube - sube) * k(.35F, dt); vel += (d.vel - vel) * k(.5F, dt); velLenta += (d.vel - velLenta) * k(.10F, dt); paso += (Math.min(1, d.camina) - paso) * k(.2F, dt);
        if (d.vuela && !volaba) { fuerza = 1; fase = 1.2F; } volaba = d.vuela; // al despegar, un aletazo fuerte
        float quiere = 0; if (d.vuela) { quiere = .13F + Math.max(0, sube) * 1.5F + Math.max(0, vel - velLenta) * 1.6F + Math.max(0, .55F - vel) * 1.1F; if (sube < -.45F) quiere *= Math.max(0, 1 - (-sube - .45F) * 2.5F); quiere = Math.min(1, quiere); }
        fuerza += (quiere - fuerza) * k(quiere > fuerza ? .22F : .07F, dt); aire += ((!d.vuela && !d.piso && !d.agua && d.sube < .1F ? Math.min(1, .35F + Math.max(0, -d.sube)) : 0) - aire) * k(.22F, dt);
        fase += dt * (.20F + .27F * fuerza); if (fase > 6283.185F) fase -= 6283.185F; tiempo += dt * (.16F + Math.min(1.2F, (d.vuela ? vel * .55F : aire * .8F)));
        Postura q = Postura.de(Math.max(abre, aire * .5F), edad); q.tiempo = tiempo;
        float f = fuerza, s = (float) Math.sin(fase), tarde = (float) Math.sin(fase - .95F), baja = (float) Math.cos(fase);
        q.atras += (34 * s + 5) * f; q.dobla += 30 * tarde * f; q.abanico -= Math.max(0, baja) * 13 * f; q.alza += (4 - 7 * Math.max(0, baja)) * f; q.inclina += 7 * (float) Math.cos(fase - .4F) * f; q.pluma += -.55F * (float) Math.cos(fase - .7F) * f;
        if (d.vuela) q.temblor += Math.min(.22F, vel * .10F); // el aire hace vibrar las plumas
        q.temblor += aire * .2F; q.atras += (float) Math.sin(tiempo * 1.3F) * 5 * aire; float c = (float) Math.sin(edad * .62F) * paso * (1 - Math.min(1, abre)); q.atras += c * 1.8F - paso * 3; q.dobla += c * 2.2F; q.inclina += paso * 5; q.temblor += paso * .06F;
        return q;
    }
    private static float k(float v, float dt) { return 1 - (float) Math.pow(1 - v, dt); }
}
