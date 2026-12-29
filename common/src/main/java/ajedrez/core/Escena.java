package ajedrez.core;

import java.util.ArrayList;
import java.util.List;

/** Que hay sobre el tablero en un momento: piezas en su lugar o en el aire, comidas al costado y marcas. x a la derecha, z hacia las blancas; el 0 es el centro. */
public final class Escena {
    /** Medidas del modelo, en bloques. */ public static final float CASILLA = .0565F * 3 / .5365F, ALTO = .3715F, BORDE = 1.5F; /** Donde se paran las piezas comidas: el escalon de la madera. */ private static final float REPISA = -.193F;
    /** Lo que tarda una pieza en llegar, en ticks. */ public static final float VUELO = 11;
    public static final int LISA = 0, PUNTO = 1, ARO = 2, SOMBRA = 3, FUEGO = 4, MARCO = 5, LETRA = 8;
    public record Ficha(int pieza, float x, float y, float z, float giro, float ladeo, float tam, int tinte) { }
    public record Marca(int dibujo, float x, float z, float medio, float y, int color, boolean vuelta) { }
    public final List<Ficha> fichas = new ArrayList<>(); public final List<Marca> marcas = new ArrayList<>();
    public static float cx(int s) { return ((s & 7) - 3.5F) * CASILLA; } public static float cz(int s) { return (3.5F - (s >> 3)) * CASILLA; }
    /** Casilla que hay en un lugar del tablero, o -1. */ public static int casilla(double x, double z) { int a = (int) Math.floor(x / CASILLA + 4), b = (int) Math.floor(4 - z / CASILLA); return a < 0 || a > 7 || b < 0 || b > 7 ? -1 : b * 8 + a; }

    /** t: ticks desde la ultima jugada. elegida y mirada: casillas, o -1. negrasAbajo: el jugador lleva las negras. */
    public static Escena armar(Partida p, float t, int elegida, int mirada, boolean negrasAbajo, boolean ayudas) { return armar(p, t, elegida, mirada, negrasAbajo, ayudas, 0, 0); }
    /** riesgo: casillas (un bit cada una) donde te comerian la pieza elegida. consejo: la jugada recomendada, o 0. */
    public static Escena armar(Partida p, float t, int elegida, int mirada, boolean negrasAbajo, boolean ayudas, long riesgo, int consejo) {
        Escena e = new Escena(); Posicion q = p.pos; int ult = p.jugadas.isEmpty() ? 0 : p.jugadas.get(p.jugadas.size() - 1), n = p.jugadas.size(); float k = n == 0 ? 1 : Math.clamp(t / VUELO, 0, 1); boolean vuela = k < 1; int a = Posicion.desde(ult), b = Posicion.hasta(ult), ti = -1, td = -1;
        if (n > 0) { e.marca(LISA, a, .5F, 0x66E8C33A); e.marca(LISA, b, .5F, 0x88E8C33A); if (Posicion.marca(ult) == Posicion.ENROQUE) { td = b > a ? b + 1 : b - 2; ti = b > a ? b - 1 : b + 1; } }
        if (!vuela && q.jaque()) e.marca(FUEGO, q.rey[q.turnoNegro ? 1 : 0], .5F, 0xE6E02020);
        if (consejo != 0) { e.marca(LISA, Posicion.desde(consejo), .5F, 0xB03F8CFF); e.marca(LISA, Posicion.hasta(consejo), .5F, 0xD03F8CFF); }
        if (elegida >= 0) { e.marca(LISA, elegida, .5F, 0xB05BC46A); if (ayudas) for (int j : p.legales()) if (Posicion.desde(j) == elegida && (Posicion.corona(j) == 0 || Posicion.corona(j) == Posicion.DAMA)) { boolean come = q.comida(j) != 0; boolean mal = (riesgo >> Posicion.hasta(j) & 1) != 0; e.marca(come ? ARO : PUNTO, Posicion.hasta(j), .5F, mal ? 0xF0FF9A1F : come ? 0xE0E0503A : 0xD04FBF63); } }
        if (mirada >= 0) e.marca(MARCO, mirada, .5F, 0xD0FFFFFF);
        for (int s = 0; s < 64; s++) {
            int c = q.t[s]; if (c == 0) continue; float x = cx(s), z = cz(s), y = 0, ladeo = 0;
            if (vuela && (s == b || s == ti)) { int o = s == b ? a : td; float u = k * k * (3 - 2 * k); double lx = cx(s) - cx(o), lz = cz(s) - cz(o), l = Math.hypot(lx, lz); x = cx(o) + (float) lx * u; z = cz(o) + (float) lz * u; boolean salta = (c & 7) == Posicion.CABALLO || s == ti || p.comidas.get(n - 1) != 0; y = (float) Math.sin(Math.PI * k) * (salta ? .42F + .06F * (float) l : .10F); ladeo = (float) Math.sin(2 * Math.PI * k) * .16F; if (s == b && Posicion.corona(ult) != 0) c = Posicion.PEON | c & 8; }
            if (s == elegida) y += .05F + .012F * (float) Math.sin(t * .15F); else if (s == mirada && !vuela) y += .02F;
            boolean cae = p.fin() == Partida.Fin.MATE && !vuela && s == q.rey[q.turnoNegro ? 1 : 0]; if (cae) { float g = Math.clamp((t - VUELO) / 9, 0, 1); ladeo = 1.5F * g * g; y += .085F * g; }
            e.fichas.add(new Ficha(c, x, y, z, c >= 8 ? (float) Math.PI : 0, ladeo, 1, s == elegida ? 0xFFFFFF : 0xF4F4F4)); e.marcas.add(new Marca(SOMBRA, x, z, .5F * (1 - y * .5F), .0115F, (int) (150 * Math.max(.2F, 1 - y * 1.4F)) << 24, false));
        }
        int bl = 0, ne = 0; int m = p.comidas.size(); for (int i = 0; i < m; i++) { // las comidas van al borde, del lado de quien las comio
            int c = p.comidas.get(i); if (c == 0) continue; boolean negra = c >= 8; int o = negra ? ne++ : bl++; float s = negra ? 1 : -1, x = s * 1.392F, z = s * (1.18F - o * .125F), y = REPISA, g = negra ? (float) Math.PI : 0;
            if (vuela && i == m - 1) { int de = Posicion.marca(ult) == Posicion.AL_PASO ? a & 56 | b & 7 : b; float h = Math.clamp(k * 1.5F - .5F, 0, 1), u = h * h * (3 - 2 * h); x = cx(de) + (x - cx(de)) * u; z = cz(de) + (z - cz(de)) * u; y = REPISA * u + (float) Math.sin(Math.PI * h) * .75F; }
            e.fichas.add(new Ficha(c, x, y, z, g, 0, vuela && i == m - 1 ? 1 - .46F * Math.clamp(k * 1.5F - .5F, 0, 1) : .54F, 0xE8E8E8));
        }
        float g = negrasAbajo ? -1 : 1; for (int i = 0; i < 8; i++) { // letras y numeros en la esquina de las casillas del borde, derechos para el jugador
            float f = (i - 3.5F) * CASILLA; int fila = negrasAbajo ? 7 - i : i; boolean osc = (i & 1) == 0; e.marcas.add(new Marca(LETRA + 8 + fila, g * (-4 * CASILLA + .038F), g * (-f - .108F), .10F, .0135F, osc ? 0xFFD8C6A8 : 0xFF5A463A, negrasAbajo)); e.marcas.add(new Marca(LETRA + (negrasAbajo ? 7 - i : i), g * (f + .118F), g * (4 * CASILLA - .042F), .10F, .0135F, osc ? 0xFFD8C6A8 : 0xFF5A463A, negrasAbajo)); }
        return e;
    }
    private void marca(int d, int s, float m, int c) { marcas.add(new Marca(d, cx(s), cz(s), m, .0065F + marcas.size() * .00012F, c, false)); }

    /** m: del tablero (con el 0 en el piso) a la vista. */
    public void piezas(Lienzo l, Mat m, boolean lejos) { for (Ficha f : fichas) { Malla q = Malla.pieza(f.pieza & 7, lejos); Mat w = new Mat(m).mover(f.x, ALTO + .004F + f.y, f.z).giraX(f.ladeo).giraY(f.giro).escala(f.tam); q.pulido(l, w, f.pieza >= 8 ? Malla.NEGRO : Malla.BLANCO, f.tinte); } }
    public static void casillas(Lienzo l, Mat m) {
        float s = 1 / (float) Math.sqrt(m.a * m.a + m.d * m.d + m.g * m.g), nx = m.b * s, ny = m.e * s, nz = m.h * s, h = CASILLA / 2 - .003F, y = ALTO + .004F, r = 4 * CASILLA + .004F, b = ALTO + .0004F; q(l, m, -r, b, -r, nx, ny, nz, Malla.CASILLA_BLANCA, 0xFF3C2417); q(l, m, -r, b, r, nx, ny, nz, Malla.CASILLA_BLANCA, 0xFF3C2417); q(l, m, r, b, r, nx, ny, nz, Malla.CASILLA_BLANCA, 0xFF3C2417); q(l, m, r, b, -r, nx, ny, nz, Malla.CASILLA_BLANCA, 0xFF3C2417); for (int c = 0; c < 64; c++) { boolean osc = ((c & 7) + (c >> 3) & 1) == 0; float x = cx(c), z = cz(c); for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { float x0 = x - h + i * h, z0 = z - h + j * h; int cel = osc ? Malla.CASILLA_NEGRA : Malla.CASILLA_BLANCA, co = -1; q(l, m, x0, y, z0, nx, ny, nz, cel, co); q(l, m, x0, y, z0 + h, nx, ny, nz, cel, co); q(l, m, x0 + h, y, z0 + h, nx, ny, nz, cel, co); q(l, m, x0 + h, y, z0, nx, ny, nz, cel, co); } }
        Malla.de("mesa").pulido(l, m2(m), -1, 0xFFFFFF);
    }
    private static Mat m2(Mat m) { return new Mat(m).mover(0, ALTO, 0); }
    public static void mueble(Lienzo l, Mat m) { Malla.de("mesa").madera(l, m2(m)); }
    private static void q(Lienzo l, Mat m, float x, float y, float z, float nx, float ny, float nz, int cel, int c) { Malla.brillo(l, m.a * x + m.b * y + m.c * z + m.x, m.d * x + m.e * y + m.f * z + m.y, m.g * x + m.h * y + m.i * z + m.z, nx, ny, nz, cel, c); }
    public void marcas(Lienzo l, Mat m) {
        for (Marca k : marcas) { float h = k.medio * CASILLA * (k.dibujo == SOMBRA ? 1.25F : .985F), y = ALTO + k.y, u = k.dibujo % 8 / 8F, v = k.dibujo / 8 / 4F, d = .001F, U = u + .125F - d, V = v + .25F - d; u += d; v += d; if (k.vuelta) { float r = u; u = U; U = r; r = v; v = V; V = r; } w(l, m, k.x - h, y, k.z - h, u, v, k.color); w(l, m, k.x - h, y, k.z + h, u, V, k.color); w(l, m, k.x + h, y, k.z + h, U, V, k.color); w(l, m, k.x + h, y, k.z - h, U, v, k.color); }
    }
    private static void w(Lienzo l, Mat m, float x, float y, float z, float u, float v, int c) { l.punto(m.a * x + m.b * y + m.c * z + m.x, m.d * x + m.e * y + m.f * z + m.y, m.g * x + m.h * y + m.i * z + m.z, c, u, v, 0, 1, 0); }
}
