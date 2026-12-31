package arsenal.nucleo;

import static arsenal.nucleo.Giro.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** El arma y las manos en primera persona: animaciones del modelo, mira, retroceso, inercia y vainas. Tiempos en ticks. */
public final class Vista {
    /** Lo que hace el jugador en este cuadro. */
    public static final class Entrada { public boolean apunta, corre, piso = true; public float miraX, miraY, vy, paso, vel; }
    /** Una vaina en el aire, vista desde los ojos. */
    public static final class Vaina { public float x, y, z, vx, vy, vz, gx, gy, wx, wy, edad; }

    public Arma arma; public Consumer<String> suena = s -> { };
    private String clip = "quieto"; private float t, vel = 1; private int cartuchos;
    private Tr[] antes; private float mezcla = 1, dura = 1;
    private float apunta, corre, cerrojo, xAntes, yAntes, aire, anda; private boolean primero = true;
    public float fogonazo = 9, traza = 99; public int tiros;
    private final Resorte atras = new Resorte(.13F, .55F), sube = new Resorte(.10F, .5F), lado = new Resorte(.11F, .45F), giraX = new Resorte(.08F, .55F), giraY = new Resorte(.08F, .55F), salta = new Resorte(.07F, .5F), hombro = new Resorte(.10F, .7F);
    public final List<Vaina> vainas = new ArrayList<>(); private int azar = 1;

    // ---- resultado
    /** El cuerpo, las piezas y las manos (derecha e izquierda), desde los ojos. La mano es la punta del brazo; el brazo sale hacia +z. */
    public Tr cuerpo = Tr.NADA; public Tr[] piezas = {}; public Tr manoD = Tr.NADA, manoI = Tr.NADA;

    private float suerte() { azar = azar * 1103515245 + 12345; return ((azar >>> 16) & 0x7fff) / 16384F - 1; }
    public String animacion() { return clip; }
    public float apuntando() { return suave(apunta); }
    /** Ya la tiene bien agarrada: puede tirar. */
    public boolean lista() { return arma != null && !(clip.equals("sacar") && t < arma.modelo().clips.get("sacar").dura * .80F); }
    /** Cargando, mirandola o sacandola: no se apunta. */
    public boolean ocupada() { return clip.startsWith("carga") || clip.startsWith("recarga") || clip.equals("mirar") || clip.equals("sacar"); }
    public boolean cargando() { return clip.startsWith("carga") || clip.startsWith("recarga"); }

    private void poner(String n, float desde, float v, float suave) {
        if (arma == null || !arma.modelo().clips.containsKey(n)) return;
        antes = muestra(); mezcla = 0; dura = suave; clip = n; t = desde; vel = v;
    }
    public void sacar(Arma a) { arma = a; antes = null; mezcla = 1; clip = "sacar"; t = 0; vel = 1.25F; apunta = corre = 0; vainas.clear(); fogonazo = 9; traza = 99; atras.v = sube.v = lado.v = 0; suena.accept("sacar"); }
    public void guardar() { arma = null; }
    public void recargar() { if (arma == null || ocupada() || clip.equals("bomba") || clip.equals("tiro")) return; if (arma == Arma.AK12) poner("recargar", 0, 1.15F, 2); else { cartuchos = 4; poner("carga1", 0, 1.3F, 2); } }
    public void mirar() { if (arma != null && !ocupada() && !clip.equals("bomba") && !clip.equals("tiro")) poner("mirar", 0, 1, 2); }
    public void tiro() {
        tiros++; fogonazo = 0; traza = 0; float a = 1 - .45F * apuntando();
        if (arma == Arma.AK12) {
            if (!clip.equals("quieto")) poner("quieto", 0, 1, 1.5F); cerrojo = 1; atras.vel += .075F * a; sube.vel += 1.5F * a; lado.vel += suerte() * 1.6F * a; vaina();
        } else { poner("tiro", .085F, 1, .6F); atras.vel += .05F * a; sube.vel += 3.4F * a; lado.vel += suerte() * 2 * a; }
    }
    private void vaina() {
        if (vainas.size() > 14) vainas.remove(0); Vaina v = new Vaina(); float[] p = cuerpo.punto(arma.sale[0], arma.sale[1], arma.sale[2]); v.x = p[0]; v.y = p[1]; v.z = p[2];
        v.vx = .075F + suerte() * .012F; v.vy = .055F + suerte() * .012F; v.vz = .012F + suerte() * .01F; v.gy = 70 + suerte() * 20; v.wx = 34 + suerte() * 18; v.wy = 26 + suerte() * 20; vainas.add(v);
    }

    // ---- sonidos: animacion, segundo, nombre
    private static final Object[][] CUANDO = {
        {"recargar", .47F, "cargador_sale"}, {"recargar", 1.56F, "cargador_entra"}, {"recargar", 2.70F, "cerrojo"},
        {"bomba", .22F, "bomba_atras"}, {"bomba", .54F, "bomba_adelante"}, {"sacar", .52F, "@bomba_atras"}, {"sacar", .66F, "@bomba_adelante"},
        {"carga2", .62F, "cartucho"}, {"mirar", .55F, "mover"}, {"mirar", 2.1F, "mover"}};

    public void avanzar(Entrada e, float dt) {
        if (arma == null) return; dt = limitar(dt, 0, 10);
        if (primero) { primero = false; xAntes = e.miraX; yAntes = e.miraY; }
        if (dt <= 0) return;
        float s = dt / 20 * vel, a = t; t += s; Modelo.Clip c = arma.modelo().clips.get(clip);
        for (Object[] k : CUANDO) if (clip.equals(k[0]) && a < (Float) k[1] && t >= (Float) k[1]) { String n = (String) k[2]; if (!n.startsWith("@")) suena.accept(n); else if (arma == Arma.ESCOPETA) suena.accept(n.substring(1)); }
        if (t >= c.dura) switch (clip) {
            case "quieto" -> t = resto(t / c.dura) * c.dura;
            case "tiro" -> poner("bomba", .10F, 1.22F, 1.2F);
            case "carga1" -> poner("carga2", 0, 1.35F, .5F);
            case "carga2" -> { if (--cartuchos > 0) poner("carga3", 0, 1.35F, .5F); else poner("carga4", 0, 1.1F, 1); }
            case "carga3" -> poner("carga2", .21F, 1.35F, .8F);
            default -> poner("quieto", 0, 1, 2);
        }
        mezcla = Math.min(1, mezcla + dt / dura);
        boolean ap = e.apunta && !ocupada(); apunta = limitar(apunta + (ap ? dt / 4.2F : -dt / 4.5F), 0, 1);
        corre = seguir(corre, e.corre && !ap && !ocupada() && !clip.equals("tiro") && !clip.equals("bomba") && fogonazo > 6 ? 1 : 0, .28F, dt);
        cerrojo = Math.max(0, cerrojo - dt / 1.7F); fogonazo += dt; traza += dt;
        float dx = vuelta(e.miraX - xAntes) / dt, dy = vuelta(e.miraY - yAntes) / dt; xAntes = e.miraX; yAntes = e.miraY;
        giraX.mover(limitar(dx, -22, 22), dt); giraY.mover(limitar(dy, -26, 26), dt); aire = seguir(aire, e.piso ? 0 : 1, .4F, dt); salta.mover(limitar(e.vy, -1, .5F) * aire, dt); anda = seguir(anda, e.piso ? limitar(e.vel / .21F, 0, 1.35F) : 0, .3F, dt);
        atras.mover(0, dt); sube.mover(0, dt); lado.mover(0, dt); hombro.mover(ap ? 1 : 0, dt);
        for (int i = vainas.size() - 1; i >= 0; i--) { Vaina v = vainas.get(i); v.edad += dt; if (v.edad > 14) { vainas.remove(i); continue; } v.x += v.vx * dt; v.y += v.vy * dt; v.z += v.vz * dt; v.vy -= .017F * dt; v.gx += v.wx * dt; v.gy += v.wy * dt; }
        calcular(e);
    }
    private static float vuelta(float d) { d %= 360; return d > 180 ? d - 360 : d < -180 ? d + 360 : d; }

    private Tr[] muestra() {
        Modelo m = arma.modelo(); Tr[] o = new Tr[m.pistas()]; m.clips.get(clip).en(t, o);
        if (antes != null && antes.length == o.length && mezcla < 1) { float w = suave(mezcla); for (int i = 0; i < o.length; i++) o[i] = antes[i].hacia(o[i], w); }
        return o;
    }
    private void calcular(Entrada e) {
        Modelo m = arma.modelo(); Tr[] o = muestra(); float a = suave(apunta), k = 1 - a; Tr cu = o[0], quieto = new Tr(0, 0, 0, new Giro(), m.tam());
        cu = cu.hacia(quieto, a * (clip.equals("quieto") ? .9F : .62F));
        if (corre > .001F) { Tr[] q = new Tr[o.length]; Modelo.Clip r = m.clips.get("correr"); r.en(r.dura, q); cu = cu.hacia(q[0], suave(corre) * (arma == Arma.AK12 ? 1 : .62F)); }
        // balanceo al caminar: un ocho, casi nada con la mira
        float w = anda * (.18F + .82F * k), p = e.paso * 3.1416F, bx = sin(p) * .011F * w * (1 + corre * 1.6F), by = -Math.abs(cos(p)) * .012F * w * (1 + corre), br = sin(p) * 1.5F * w;
        float iner = .35F + .65F * k; Tr l = arma.cadera.hacia(arma.mira, a);
        // al subir la mira el arma hace un arco chico, no una linea recta
        float arco = sin(apunta * 3.1416F) * .018F;
        l = l.mover(bx - giraY.v * .0016F * iner, by + giraX.v * .0016F * iner - salta.v * .10F * iner - arco, atras.v + arco);
        Tr g = Tr.giro(sube.v * (k * .6F + .4F) - giraX.v * .20F * iner + salta.v * 5 * iner, lado.v * .5F + giraY.v * .22F * iner - corre * 4 * sin(p) * .4F, br + lado.v * .9F - giraY.v * .22F * iner + arco * 260);
        cuerpo = l.por(g).por(Tr.tam(arma.escala)).por(cu);
        int n = m.piezas.length; if (piezas.length != n) piezas = new Tr[n]; for (int i = 0; i < n; i++) piezas[i] = cuerpo.por(o[1 + i]);
        if (cerrojo > 0) { int c = m.pieza("cerrojo"); if (c >= 0) piezas[c] = cuerpo.por(o[1 + c].mover(0, 0, .36F * sin(cerrojo * 3.1416F))); }
        manoD = cuerpo.por(o[1 + n]); manoI = cuerpo.por(o[2 + n]);
    }
    /** El cartucho que se lleva en la mano solo se ve mientras se carga; la vaina que salta, mientras salta. */
    public boolean seVe(String pieza) { return switch (pieza) { case "cartucho2" -> clip.equals("carga2") && t < .80F; case "cartucho" -> !clip.equals("bomba") || t < .54F; default -> true; }; }
}
