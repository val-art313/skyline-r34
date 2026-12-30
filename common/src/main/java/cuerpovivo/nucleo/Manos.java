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
        G[DIRECTO] = new float[][]{{0, .02F, -.02F, .06F, 0, 0, 0, 0, 0, 0}, {1.2F, .07F, -.06F, .26F, 0, -4, 0, 0, 0, 0}, {2.7F, -.34F, .20F, -.52F, 4, 10, 0, 0, 0, 0}, {3.8F, -.30F, .16F, -.44F, 3, 8, 0, 0, 0, 0}, {6.2F, -.08F, .02F, -.08F, 0, 2, 0, 0, 0, 0}, {9, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[CRUZADO] = new float[][]{{0, .08F, .04F, .04F, 0, -8, 0, 0, 0, 0}, {1.3F, .24F, .10F, .10F, 0, -24, 0, 0, 0, 0}, {2.8F, -.22F, .20F, -.40F, 4, 14, 8, 0, 0, 0}, {3.9F, -.46F, .14F, -.38F, 3, 26, 10, 0, 0, 0}, {5.2F, -.46F, .02F, -.24F, 0, 28, 8, 0, 0, 0}, {7.6F, -.22F, -.06F, 0, 0, 14, 4, 0, 0, 0}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[GANCHO] = new float[][]{{0, .02F, -.12F, .06F, -4, 0, 0, 0, 0, 0}, {1.6F, .04F, -.42F, .16F, -14, 0, 0, 0, 0, 0}, {3.2F, -.28F, .16F, -.40F, 6, 8, 4, 0, 0, 0}, {4.6F, -.36F, .32F, -.34F, 12, 10, 6, 0, 0, 0}, {5.8F, -.34F, .30F, -.26F, 12, 10, 6, 0, 0, 0}, {8.2F, -.10F, .08F, -.06F, 4, 3, 2, 0, 0, 0}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[TAJO] = new float[][]{{0, .06F, .08F, .03F, 0, 0, 0, 6, 0, -8}, {1.3F, .14F, .22F, .10F, 0, -6, 0, 22, 0, -32}, {2.5F, -.30F, .12F, -.26F, 0, 12, 0, -54, 10, 26}, {3.6F, -.78F, -.16F, -.20F, 0, 34, 0, -86, 16, 62}, {5, -.86F, -.34F, -.04F, 0, 40, 0, -84, 14, 66}, {7.5F, -.34F, -.26F, .02F, 0, 14, 0, -34, 4, 26}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[REVES] = new float[][]{{0, -.44F, -.10F, .02F, 0, 20, 0, -24, 0, 36}, {1.3F, -.66F, .06F, .06F, 0, 34, 0, -14, 0, 62}, {2.6F, -.20F, .12F, -.28F, 0, 6, 0, -66, -8, 0}, {3.7F, .32F, .14F, -.16F, 0, -24, 0, -72, -14, -52}, {5.1F, .44F, .04F, 0, 0, -30, 0, -58, -12, -58}, {7.5F, .20F, -.06F, .02F, 0, -12, 0, -22, -4, -22}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[HACHAZO] = new float[][]{{0, 0, .14F, .06F, 0, 0, 0, 14, 0, 0}, {2, -.06F, .46F, .18F, 0, 0, 0, 46, 0, 4}, {3.6F, -.20F, .16F, -.34F, 0, 6, 0, -62, 0, 8}, {4.8F, -.26F, -.36F, -.26F, 0, 8, 0, -108, 0, 12}, {6.4F, -.25F, -.40F, -.16F, 0, 8, 0, -100, 0, 12}, {9.5F, -.10F, -.20F, 0, 0, 2, 0, -34, 0, 4}, {12.5F, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[BARRIDO] = new float[][]{{0, .14F, .06F, .05F, 0, -6, 0, 0, 0, -22}, {1.9F, .32F, .12F, .10F, 0, -20, 0, 4, 0, -56}, {3.4F, -.26F, .10F, -.30F, 0, 14, 0, -64, 10, 20}, {4.7F, -.84F, -.02F, -.14F, 0, 44, 0, -78, 16, 58}, {6.4F, -.92F, -.16F, 0, 0, 50, 0, -72, 14, 60}, {9.2F, -.34F, -.18F, .02F, 0, 16, 0, -26, 4, 20}, {12, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[ESTOCADA] = new float[][]{{0, 0, -.02F, .08F, 0, 0, 0, -26, 0, 0}, {1.3F, -.02F, -.04F, .26F, 0, 0, 0, -58, 0, 0}, {2.8F, -.34F, .18F, -.62F, 0, 8, 0, -82, 0, 6}, {4.2F, -.31F, .14F, -.52F, 0, 7, 0, -78, 0, 6}, {7, -.08F, 0, -.08F, 0, 2, 0, -26, 0, 0}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[PONER] = new float[][]{{0, 0, .01F, .02F, 0, 0, 0, 0, 0, 0}, {.9F, .02F, .05F, .09F, 0, 0, 0, 6, 0, 0}, {2.4F, -.20F, .08F, -.34F, 0, 5, 0, -20, 0, 6}, {3.6F, -.17F, .05F, -.27F, 0, 4, 0, -16, 0, 5}, {8, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[USAR] = new float[][]{{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {2, -.14F, .07F, -.24F, 0, 4, 0, -14, 0, 4}, {3.2F, -.12F, .05F, -.18F, 0, 3, 0, -11, 0, 3}, {7, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[LANZAR] = new float[][]{{0, .04F, .12F, .08F, 0, 0, 0, 14, 0, -4}, {1.6F, .10F, .28F, .28F, 0, -4, 0, 40, 0, -10}, {3.2F, -.22F, .16F, -.48F, 0, 8, 0, -48, 0, 6}, {4.8F, -.42F, -.28F, -.30F, 0, 16, 0, -78, 0, 14}, {7.8F, -.14F, -.18F, -.04F, 0, 5, 0, -26, 0, 4}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
        G[SOLTAR] = new float[][]{{0, 0, 0, .02F, 0, 0, 0, 0, 0, 0}, {2.4F, -.10F, .05F, -.24F, 0, 4, 0, -18, 0, 4}, {8, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    }
    private static final float[][][] T = {null,
        {{0, 0, .10F, .02F, 0, 0, 0, 6, 0, 0}, {.26F, .05F, .34F, .13F, 0, -2, 0, 38, 0, -8}, {.36F, .05F, .33F, .13F, 0, -2, 0, 36, 0, -8}, {.50F, -.18F, .06F, -.32F, 0, 6, 0, -54, 0, 6}, {.60F, -.18F, .01F, -.30F, 0, 6, 0, -60, 0, 6}, {.80F, -.08F, .04F, -.10F, 0, 2, 0, -20, 0, 2}},
        {{0, .08F, .05F, .02F, 0, -4, 0, 0, 0, -10}, {.28F, .26F, .16F, .09F, 0, -14, 0, 8, 0, -46}, {.37F, .26F, .15F, .09F, 0, -14, 0, 6, 0, -45}, {.50F, -.24F, .06F, -.32F, 0, 12, 0, -60, 6, 28}, {.60F, -.27F, .03F, -.30F, 0, 13, 0, -62, 6, 32}, {.80F, -.10F, .02F, -.10F, 0, 4, 0, -24, 2, 8}},
        {{0, 0, -.04F, .02F, 0, 0, 0, -24, 0, 0}, {.24F, .05F, -.02F, .18F, 0, -2, 0, -30, 0, -4}, {.44F, -.14F, -.18F, -.36F, 0, 5, 0, -72, 0, 4}, {.56F, -.14F, -.16F, -.32F, 0, 5, 0, -60, 0, 4}, {.76F, -.30F, .10F, -.06F, 0, 12, 0, -20, 0, 42}},
        {{0, 0, .08F, .02F, 0, 0, 0, 0, 0, 0}, {.28F, .03F, .26F, .10F, 0, 0, 0, 24, 0, -4}, {.50F, -.16F, -.08F, -.30F, 0, 5, 0, -66, 0, 4}, {.66F, -.10F, -.14F, .02F, 0, 3, 0, -58, 0, 2}, {.84F, -.04F, -.02F, .02F, 0, 1, 0, -24, 0, 0}},
        {{0, .01F, 0, .04F, 0, 0, 0, 0, 0, 0}, {.24F, .05F, -.02F, .17F, 0, -2, 0, 0, 0, 0}, {.46F, -.30F, .20F, -.42F, 4, 9, 0, 0, 0, 0}, {.58F, -.28F, .18F, -.38F, 3, 8, 0, 0, 0, 0}, {.80F, -.09F, .05F, -.09F, 0, 2, 0, 0, 0, 0}},
        {{0, .02F, .04F, .01F, 0, 0, 0, -4, 0, -4}, {.26F, .10F, .16F, .07F, 0, -4, 0, 14, 0, -22}, {.48F, -.24F, .06F, -.24F, 0, 10, 0, -56, 4, 24}, {.60F, -.30F, -.02F, -.20F, 0, 13, 0, -60, 4, 32}, {.80F, -.10F, 0, -.05F, 0, 3, 0, -22, 0, 8}}};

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
        if (vacia) sumar(o, -.05F * r + s1 * .02F * r, (.01F + s2 * .085F) * r, -s2 * .17F * r, s2 * 5 * r, 0, 0, 0, 0, 0);
        else sumar(o, (-.05F + s1 * .035F) * r, (-.05F + c2 * .028F) * r, s2 * .07F * r, 0, 4 * r, 0, (-12 + s2 * 5) * r, 0, (16 - s1 * 4) * r);
        sumar(o, 0, -.03F * a.agachadoDe() * q, .02F * a.agachadoDe(), 0, 0, 0, 0, 0, 5 * a.agachadoDe() * q);
        // peso: se atrasa al girar la vista, sube al caer y se hunde al aterrizar
        float c = a.golpeCaida(); sumar(o, -giraY.v * .0022F * e * q, giraX.v * .0022F * q - salta.v * .16F * q - c * .05F, 0, -c * 2, 0, giraY.v * .22F * e * q, giraX.v * .3F * q, giraY.v * -.25F * e * q, 0);
        otra[1] += -salta.v * .16F - c * .05F + c2 * .010F * v; otra[0] += giraY.v * .0022F * e;
        // cubrirse: el brazo recto cruzado adelante de la cara
        float g = a.guarda; if (vacia) sumar(o, -.10F * g, .36F * g, .02F * g, 6 * g, 10 * g, 34 * g, 0, 0, 0); else sumar(o, -.30F * g, .10F * g, -.04F * g, 0, 4 * g, 0, -8 * g, 0, 62 * g);
        // trabajo y gestos, de la mano que corresponda
        if (a.trabajo > .001F) { curva(T[a.cualTrabajo], resto(a.vuelta), true, k); poner(a.trabajoLado == 0 ? derecha : izquierda, k, a.trabajo); }
        for (int n = 2; n >= 0; n--) { Animador.Gesto x = a.gestos[n]; if (x.cual == 0) continue; curva(G[x.cual], x.t, false, k); poner(x.lado == 0 ? derecha : izquierda, k, x.peso); }
        float b = a.bordeDe() * (1 - a.apoyado()); if (b > 0) for (int i = 0; i < 9; i++) { float w = i == 0 ? -.12F : i == 1 ? .33F : i == 2 ? -.06F : i == 3 ? 4 : 0; o[i] += (w - o[i]) * b; }
    }
    /** Mientras dura el gesto, el balanceo se aquieta. */
    private static void poner(float[] o, float[] k, float w) { for (int i = 0; i < 9; i++) o[i] = o[i] * (1 - w * .7F) + k[i + 1] * w; }
    private static void sumar(float[] o, float... v) { for (int i = 0; i < 9; i++) o[i] += v[i]; }
    private static float resta(float a, float b) { float d = (a - b) % 360; return d > 180 ? d - 360 : d < -180 ? d + 360 : d; }
}
