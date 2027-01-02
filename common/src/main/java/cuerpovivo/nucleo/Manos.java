package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Acciones.*;
import static cuerpovivo.nucleo.Giro.*;

/**
 * La mano en primera persona. Usa los mismos gestos y los mismos tiempos que el cuerpo.
 * Columnas: tiempo | correr la mano: derecha, arriba, hacia uno | girarla desde el hombro: levantar, a la izquierda, volcar | girar lo que lleva: levantar, a la izquierda, volcar.
 */
public final class Manos {
    public static final int COLS = 10;
    /** Corrimiento (0-2), giro del hombro (3-5) y giro de la muneca (6-8) de cada mano. */
    public final float[] derecha = new float[9], izquierda = new float[9];
    private final float[] k = new float[COLS];
    private final Resorte giraY = new Resorte(.07F, .5F), giraX = new Resorte(.07F, .5F), salta = new Resorte(.06F, .5F);
    private float yAntes, xAntes, usa; private boolean primero = true;

    private static final float[][][] G = new float[CUANTAS][][];
    static {
        G[DIRECTO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.2F, .03F, -.03F, .1F, 0, 0, 0, 0, 0, 0}, {2.8F, -.24F, .12F, -.28F, 3, 7, 0, 0, 0, 0}, {3.9F, -.21F, .1F, -.23F, 2, 6, 0, 0, 0, 0}, {6.2F, -.07F, .02F, -.06F, 0, 2, 0, 0, 0, 0}, {9, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[CRUZADO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.4F, .07F, .02F, .04F, 0, -7, 0, 0, 0, 0}, {2.9F, -.2F, .12F, -.24F, 3, 10, 5, 0, 0, 0}, {4, -.3F, .09F, -.22F, 2, 15, 6, 0, 0, 0}, {5.4F, -.28F, .04F, -.14F, 0, 15, 5, 0, 0, 0}, {7.8F, -.1F, 0, -.02F, 0, 5, 2, 0, 0, 0}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[GANCHO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.6F, .02F, -.12F, .06F, -5, 0, 0, 0, 0, 0}, {3.3F, -.2F, .12F, -.22F, 4, 6, 3, 0, 0, 0}, {4.6F, -.24F, .2F, -.18F, 8, 7, 4, 0, 0, 0}, {5.8F, -.22F, .18F, -.15F, 7, 7, 4, 0, 0, 0}, {8.2F, -.07F, .05F, -.04F, 3, 2, 1, 0, 0, 0}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[TAJO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.4F, 0, .1F, .02F, 0, -2, 0, 8, 0, -8}, {2.8F, -.22F, .14F, -.18F, 0, 6, 0, -40, 6, 18}, {4, -.4F, .06F, -.18F, 0, 10, 0, -56, 10, 48}, {5.4F, -.42F, .03F, -.12F, 0, 11, 0, -54, 10, 54}, {7.6F, -.2F, -.01F, -.03F, 0, 5, 0, -26, 4, 24}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[REVES] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.5F, -.34F, .08F, -.06F, 0, 9, 0, -34, 4, 44}, {2.9F, -.2F, .13F, -.2F, 0, 3, 0, -54, 0, 12}, {4.1F, -.08F, .12F, -.18F, 0, -3, 0, -56, -4, -18}, {5.4F, -.05F, .09F, -.12F, 0, -4, 0, -46, -4, -20}, {7.6F, -.02F, .03F, -.03F, 0, -1, 0, -20, -2, -8}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[HACHAZO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {2, -.04F, .15F, .03F, 0, 0, 0, 12, 0, 0}, {3.8F, -.14F, .14F, -.16F, 0, 4, 0, -38, 0, 6}, {5, -.18F, .05F, -.18F, 0, 5, 0, -60, 0, 8}, {6.6F, -.17F, .03F, -.13F, 0, 5, 0, -56, 0, 8}, {9.5F, -.06F, -.01F, -.02F, 0, 2, 0, -22, 0, 3}, {12.5F, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[BARRIDO] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.9F, .01F, .08F, .03F, 0, -3, 0, 2, 0, -12}, {3.5F, -.24F, .13F, -.2F, 0, 7, 0, -48, 8, 20}, {4.8F, -.46F, .08F, -.18F, 0, 12, 0, -60, 12, 54}, {6.6F, -.48F, .05F, -.11F, 0, 13, 0, -58, 12, 60}, {9.2F, -.2F, .01F, -.02F, 0, 5, 0, -26, 4, 24}, {12, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[ESTOCADA] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.4F, -.02F, .01F, .1F, 0, 0, 0, -30, 0, 0}, {2.8F, -.26F, .1F, -.32F, 0, 6, 0, -62, 0, 5}, {4.2F, -.24F, .08F, -.28F, 0, 5, 0, -58, 0, 5}, {7, -.07F, .02F, -.05F, 0, 2, 0, -20, 0, 0}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[PONER] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {.9F, .01F, .03F, .04F, 0, 0, 0, 4, 0, 0}, {2.4F, -.16F, .07F, -.24F, 0, 4, 0, -14, 0, 4}, {3.6F, -.14F, .05F, -.2F, 0, 3, 0, -12, 0, 4}, {8, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[USAR] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {2, -.12F, .06F, -.18F, 0, 3, 0, -11, 0, 3}, {3.2F, -.1F, .05F, -.15F, 0, 3, 0, -9, 0, 2}, {7, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[LANZAR] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {1.6F, .02F, .12F, .08F, 0, -2, 0, 14, 0, -4}, {3.2F, -.18F, .12F, -.28F, 0, 6, 0, -34, 0, 4}, {4.8F, -.24F, .01F, -.2F, 0, 8, 0, -46, 0, 7}, {7.8F, -.08F, -.03F, -.03F, 0, 3, 0, -16, 0, 2}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[SOLTAR] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {2.4F, -.1F, .05F, -.2F, 0, 3, 0, -14, 0, 3}, {8, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    }
    private static final float[][][] T = {null,
        {{0, -.01F, .05F, 0, 0, 0, 0, 2, 0, 0}, {.26F, -.03F, .12F, .02F, 0, 0, 0, 11, 0, -2}, {.36F, -.03F, .115F, .02F, 0, 0, 0, 10, 0, -2}, {.5F, -.14F, .07F, -.18F, 0, 4, 0, -40, 0, 5}, {.6F, -.15F, .04F, -.17F, 0, 4, 0, -45, 0, 5}, {.8F, -.07F, .03F, -.06F, 0, 2, 0, -17, 0, 2}},
        {{0, 0, .04F, .01F, 0, -1, 0, 0, 0, -3}, {.28F, 0, .1F, .02F, 0, -3, 0, 4, 0, -10}, {.37F, 0, .095F, .02F, 0, -3, 0, 3, 0, -10}, {.5F, -.18F, .08F, -.18F, 0, 7, 0, -42, 4, 18}, {.6F, -.2F, .06F, -.17F, 0, 7, 0, -46, 4, 22}, {.8F, -.08F, .03F, -.06F, 0, 2, 0, -18, 2, 6}},
        {{0, 0, 0, .01F, 0, 0, 0, -12, 0, 0}, {.24F, .01F, .02F, .07F, 0, -1, 0, -16, 0, -2}, {.44F, -.11F, -.02F, -.2F, 0, 3, 0, -44, 0, 3}, {.56F, -.11F, -.01F, -.17F, 0, 3, 0, -38, 0, 3}, {.76F, -.14F, .07F, -.04F, 0, 5, 0, -14, 0, 14}},
        {{0, 0, .04F, 0, 0, 0, 0, 0, 0, 0}, {.28F, -.02F, .12F, .03F, 0, 0, 0, 10, 0, -2}, {.5F, -.13F, .04F, -.17F, 0, 4, 0, -42, 0, 4}, {.66F, -.09F, .01F, -.03F, 0, 2, 0, -36, 0, 2}, {.84F, -.04F, .01F, 0, 0, 1, 0, -15, 0, 0}},
        {{0, 0, 0, .02F, 0, 0, 0, 0, 0, 0}, {.24F, .03F, -.02F, .08F, 0, -1, 0, 0, 0, 0}, {.46F, -.22F, .11F, -.25F, 3, 6, 0, 0, 0, 0}, {.58F, -.2F, .1F, -.22F, 2, 5, 0, 0, 0, 0}, {.8F, -.07F, .03F, -.06F, 0, 1, 0, 0, 0, 0}},
        {{0, 0, .02F, 0, 0, 0, 0, -2, 0, -2}, {.26F, .01F, .08F, .02F, 0, -2, 0, 5, 0, -8}, {.48F, -.18F, .06F, -.15F, 0, 6, 0, -38, 3, 16}, {.6F, -.2F, .04F, -.13F, 0, 7, 0, -42, 3, 20}, {.8F, -.07F, .02F, -.03F, 0, 2, 0, -15, 0, 5}}};

    /** @param lado mano principal: 0 derecha, 1 izquierda; vacia: no lleva nada; usando: come, apunta, etc. */
    public void calcular(Animador a, Datos d, float miraGiro, int lado, boolean vacia, boolean usando, float dt) {
        float[] o = lado == 0 ? derecha : izquierda, otra = lado == 0 ? izquierda : derecha;
        if (primero) { primero = false; yAntes = miraGiro; xAntes = d.miraX; }
        if (dt > 0) {
            float vy = resta(miraGiro, yAntes) / dt, vx = (d.miraX - xAntes) / dt; yAntes = miraGiro; xAntes = d.miraX; float h = Math.min(dt, 10);
            giraY.mover(limitar(vy, -30, 30), h); giraX.mover(limitar(vx, -25, 25), h); salta.mover(limitar(d.vy, -1, .5F) * a.enAire(), h); usa = seguir(usa, usando ? 1 : 0, .4F, h);
        }
        java.util.Arrays.fill(o, 0); java.util.Arrays.fill(otra, 0); float q = 1 - .85F * usa;
        float f = a.fase(), m = (1 - a.deQuieto()) * (1 - a.enAire()) * q, r = a.corriendo() * m, v = suave(a.rapidez(), 0, 3.7F) * m, resp = onda(d.tiempo / 78), e = lado == 0 ? 1 : -1;
        // balanceo al respirar, caminar y correr
        sumar(o, .5F * .012F * onda(d.tiempo / 156), resp * .008F * q, 0, resp * .5F, 0, 0, 0, 0, 0);
        float s1 = onda(f) * e, s2 = onda(f + .25F) * e, c2 = cos(f * 4 * (float) Math.PI);
        sumar(o, s1 * .016F * v, c2 * .010F * v, s2 * .022F * v, 0, s1 * 1.2F * v, -s1 * 1.6F * v, s2 * 2 * v, 0, 0);
        if (vacia) sumar(o, -.04F * r + s1 * .02F * r, (.01F + s2 * .05F) * r, -s2 * .09F * r, s2 * 3 * r, 0, 0, 0, 0, 0);
        else sumar(o, (-.03F + s1 * .025F) * r, (-.02F + c2 * .016F) * r, s2 * .035F * r, 0, 2 * r, 0, (-7 + s2 * 3) * r, 0, (8 - s1 * 2.5F) * r);
        sumar(o, 0, -.03F * a.agachadoDe() * q, .02F * a.agachadoDe(), 0, 0, 0, 0, 0, 5 * a.agachadoDe() * q);
        // peso: se atrasa al girar la vista, sube al caer y se hunde al aterrizar
        float c = a.golpeCaida(); sumar(o, -giraY.v * .0022F * e * q, giraX.v * .0022F * q - salta.v * .16F * q - c * .05F, 0, -c * 2, 0, giraY.v * .22F * e * q, giraX.v * .3F * q, giraY.v * -.25F * e * q, 0);
        otra[1] += -salta.v * .16F - c * .05F + c2 * .010F * v; otra[0] += giraY.v * .0022F * e;
        // cubrirse: el brazo recto cruzado adelante de la cara
        float g = a.guarda; if (vacia) sumar(o, -.10F * g, .36F * g, .02F * g, 6 * g, 10 * g, 34 * g, 0, 0, 0); else sumar(o, -.30F * g, .10F * g, -.04F * g, 0, 4 * g, 0, -8 * g, 0, 62 * g);
        // trabajo y gestos, de la mano que corresponda
        if (Paquete.pega()) for (int l = 0; l < 2; l++) { // el arco clasico baja mucho en la segunda mitad: se levanta para que se vea entero
            float g1 = a.golpe(l); if (g1 > 0) (l == 0 ? derecha : izquierda)[1] += (vacia || l != lado ? .30F : .09F) * sin((float) Math.pow(g1, 1.5) * 3.1416F);
        } else {
        if (a.trabajo > .001F) { curva(T[a.cualTrabajo], resto(a.vuelta), true, k); poner(a.trabajoLado == 0 ? derecha : izquierda, k, a.trabajo); }
        for (int n = 2; n >= 0; n--) { Animador.Gesto x = a.gestos[n]; if (x.cual == 0) continue; curva(G[x.cual], x.t, false, k); poner(x.lado == 0 ? derecha : izquierda, k, x.peso); } }
        float b = a.bordeDe() * (1 - a.apoyado()); if (b > 0) for (int i = 0; i < 9; i++) { float w = i == 0 ? -.12F : i == 1 ? .33F : i == 2 ? -.06F : i == 3 ? 4 : 0; o[i] += (w - o[i]) * b; }
    }
    /** Mientras dura el gesto, el balanceo se aquieta. */
    private static void poner(float[] o, float[] k, float w) { for (int i = 0; i < 9; i++) o[i] = o[i] * (1 - w * .7F) + k[i + 1] * w; }
    private static void sumar(float[] o, float... v) { for (int i = 0; i < 9; i++) o[i] += v[i]; }
    private static float resta(float a, float b) { float d = (a - b) % 360; return d > 180 ? d - 360 : d < -180 ? d + 360 : d; }
}
