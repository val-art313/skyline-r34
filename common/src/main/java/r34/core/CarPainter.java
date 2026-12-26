package r34.core;

import static r34.core.CarModel.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Convierte el modelo en capas de quads con la iluminacion ya resuelta por vertice.
 * Los reflejos son una segunda pasada con un mapa de entorno: asi el horizonte se refleja por pixel sin shaders propios.
 */
public final class CarPainter {
    /** Recibe vertices en ejes del mundo, relativos al auto. Cada 4 forman un quad. */
    public interface Sink { void vertex(float x, float y, float z, int argb, float u, float v, int light); }
    public interface Emitter { void emit(Sink s); }
    public static final class Layer { public final String texture; public final boolean translucent; public final Emitter emitter; Layer(String t, boolean tr, Emitter e) { texture = t; translucent = tr; emitter = e; } }

    private static final String[] TEX = {"pintura", "blanco", "piezas", "interior", "tapizado", "motor", "insignia", "carbono", "rejilla1", "rejilla2", "rejilla3", "rejilla4", "luces", "patente", "calcos", "rueda", "blanco", "blanco", "brembo", "blanco", "blanco", "blanco", "blanco"};
    private static final boolean[] HAS_LO = {true, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true, false, false, false, false, false, false, false};
    /** color base lineal*255 */ private static final float[][] COL = new float[23][];
    /** reflejo minimo, reflejo maximo (rasante) */ private static final float[][] REF = new float[23][];
    static {
        for (int i = 0; i < 23; i++) { COL[i] = new float[]{1, 1, 1}; REF[i] = null; }
        COL[PAINT] = new float[]{1.16f, 1.17f, 1.19f}; REF[PAINT] = new float[]{.20f, .92f}; COL[BASE] = new float[]{.075f, .075f, .078f}; REF[BASE] = new float[]{.015f, .25f};
        REF[COLOURED] = new float[]{.045f, .45f}; REF[CARBON] = new float[]{.07f, .8f}; REF[LIGHT] = new float[]{.10f, .5f}; REF[TIRE] = new float[]{.05f, .35f}; REF[BADGE] = null;
        COL[CAL_GLOSS] = new float[]{.80f, .05f, .05f}; REF[CAL_GLOSS] = new float[]{.05f, .5f}; COL[CAL_M] = new float[]{.16f, .16f, .17f};
        COL[ENGINE] = new float[]{.75f, .75f, .75f}; COL[INTERIOR] = new float[]{1.25f, 1.25f, 1.28f}; COL[TILLING] = new float[]{1.1f, 1.1f, 1.1f}; COL[LIGHT] = new float[]{.95f, .96f, .98f};
        REF[WINDOW] = new float[]{.10f, .95f}; REF[LENS] = new float[]{.06f, .85f}; REF[RED_GLASS] = new float[]{.06f, .8f}; REF[AMBER_GLASS] = new float[]{.06f, .8f};
    }
    private final CarModel model; private final float[][] m = new float[12][12]; private float[] tmp = new float[70000 * 6];
    public CarPainter(CarModel model) { this.model = model; }

    // ---------------------------------------------------------------- matrices (3 filas x 4)
    private static float[] axis(double[] a, double t) { double c = Math.cos(t), s = Math.sin(t), k = 1 - c, x = a[0], y = a[1], z = a[2];
        return new float[]{(float) (c + x * x * k), (float) (x * y * k - z * s), (float) (x * z * k + y * s), 0, (float) (x * y * k + z * s), (float) (c + y * y * k), (float) (y * z * k - x * s), 0, (float) (x * z * k - y * s), (float) (y * z * k + x * s), (float) (c + z * z * k), 0}; }
    private static float[] mul(float[] a, float[] b) { float[] o = new float[12]; for (int r = 0; r < 3; r++) for (int c = 0; c < 4; c++) o[r * 4 + c] = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + (c == 3 ? a[r * 4 + 3] : 0); return o; }
    static float[] carMatrix(double yaw, double pitch, double roll) { return mul(mul(axis(new double[]{0, 1, 0}, yaw), axis(new double[]{1, 0, 0}, pitch)), axis(new double[]{0, 0, 1}, roll)); }
    private void matrices(CarFrame f) {
        float[] car = carMatrix(f.yaw, f.pitch, f.roll); double[] Y = {0, 1, 0}, X = {1, 0, 0};
        for (int p = 0; p < 12; p++) {
            float[] l = p == STEERING ? axis(STEER_AXIS, -f.steer * 9) : p == WIPER_L || p == WIPER_R ? axis(WIPER_AXIS, f.wipe * 1.75) : axis(Y, 0);
            if (p >= WHEEL) { int w = (p - WHEEL) & 3; l = w < 2 ? axis(Y, f.steer) : l; if (p < HUB) l = mul(l, axis(X, f.spin[w])); }
            for (int k = 0; k < 3; k++) l[k * 4 + 3] = (float) PIVOT[p][k]; if (p >= WHEEL) l[7] += f.susp[(p - WHEEL) & 3];
            m[p] = mul(car, l);
        }
    }
    /** Punto del auto (metros, ejes del modelo) a ejes del mundo relativo al auto. */
    public static double[] toWorld(CarFrame f, double x, double y, double z) { float[] c = carMatrix(f.yaw, f.pitch, f.roll); return new double[]{c[0] * x + c[1] * y + c[2] * z, c[4] * x + c[5] * y + c[6] * z, c[8] * x + c[9] * y + c[10] * z}; }

    // ---------------------------------------------------------------- capas
    public static int lodFor(CarFrame f) { double d = Math.sqrt(f.cx * f.cx + f.cy * f.cy + f.cz * f.cz); return d < 13 ? 0 : d < 34 ? 1 : 2; }
    public List<Layer> layers(CarFrame f) {
        List<Layer> o = new ArrayList<>(); int lod = lodFor(f); boolean lo = lod > 0; double dist = Math.sqrt(f.cx * f.cx + f.cy * f.cy + f.cz * f.cz);
        o.add(new Layer("sombra", true, s -> shadow(f, s)));
        for (int k = 0; k < WINDOW; k++) { int mat = k; if (has(lod, mat)) o.add(new Layer(TEX[mat] + (lo && HAS_LO[mat] ? "_lo" : ""), false, s -> solid(f, lod, mat, s))); }
        String env = f.wet > .35f ? "entorno_lluvia" : "entorno";
        o.add(new Layer(env, true, s -> { for (int mat : new int[]{PAINT, BASE, COLOURED, CARBON, TIRE, LIGHT, CAL_GLOSS}) reflect(f, lod, mat, s); }));
        if (dirty(f)) dirtLayers(f, lod, false, o);
        if ((f.low || f.high || f.brake || f.reverse || f.turnL + f.turnR > 0)) o.add(new Layer("luz_encendida", true, s -> lit(f, lod, s)));
        if (lod == 0 && f.low) o.add(new Layer("tablero", true, s -> dash(f, s)));
        o.add(new Layer("blanco", true, s -> glassTint(f, lod, s)));
        o.add(new Layer(env, true, s -> { for (int mat : new int[]{WINDOW, LENS, RED_GLASS, AMBER_GLASS}) reflect(f, lod, mat, s); }));
        if (dirty(f)) dirtLayers(f, lod, true, o);
        if (f.wet > .02f && lod == 0) o.add(new Layer("gotitas_a", true, s -> beads(f, s)));
        if (f.wet > .02f && dist < 11) { o.add(new Layer("rastro", true, s -> trails(f, s))); o.add(new Layer(f.inside ? "gota_vidrio" : "gota", true, s -> drops(f, s))); }
        o.add(new Layer("brillo", true, s -> glows(f, s))); // antes que el haz, que si no lo tapa
        if (f.low || f.high) o.add(new Layer("blanco", true, s -> beams(f, s)));
        return o;
    }
    private boolean has(int lod, int mat) { for (Mesh x : model.lods[lod]) if (x.mat == mat) return true; return false; }
    private boolean skip(CarFrame f, Mesh x) { return x.inner && !f.inside && Math.sqrt(f.cx * f.cx + f.cz * f.cz) > 7; }

    /** Transforma posiciones y normales a tmp[6*i]. */
    private float[] xform(Mesh x) {
        float[] a = m[x.part], p = x.pos, n = x.nor; int c = x.ao.length; if (tmp.length < c * 6) tmp = new float[c * 6]; float[] t = tmp;
        for (int i = 0, k = 0, o = 0; i < c; i++, k += 3, o += 6) { float px = p[k], py = p[k + 1], pz = p[k + 2], nx = n[k], ny = n[k + 1], nz = n[k + 2];
            t[o] = a[0] * px + a[1] * py + a[2] * pz + a[3]; t[o + 1] = a[4] * px + a[5] * py + a[6] * pz + a[7]; t[o + 2] = a[8] * px + a[9] * py + a[10] * pz + a[11];
            t[o + 3] = a[0] * nx + a[1] * ny + a[2] * nz; t[o + 4] = a[4] * nx + a[5] * ny + a[6] * nz; t[o + 5] = a[8] * nx + a[9] * ny + a[10] * nz; }
        return t;
    }
    private int[] col = new int[70000]; private float[] tu = new float[140000];
    private void out(Mesh x, float[] t, float[] uv, int light, Sink s) { for (int q : x.quads) s.vertex(t[q * 6], t[q * 6 + 1], t[q * 6 + 2], col[q], uv[q * 2], uv[q * 2 + 1], light); }

    // sol fijo para dar volumen, igual que el sombreado por cara de los bloques
    private static final float SX = .41f, SY = .78f, SZ = .47f;
    private void solid(CarFrame f, int lod, int mat, Sink s) {
        matrices(f); float[] c = COL[mat]; boolean cab = mat == INTERIOR || mat == TILLING; float direct = (cab ? .22f : .42f) * (1 - f.wet * .75f); float wetK = mat == PAINT || mat == BASE || mat == COLOURED || mat == TIRE ? 1 - .10f * f.wet : 1;
        for (Mesh x : model.lods[lod]) { if (x.mat != mat || skip(f, x)) continue; float[] t = xform(x);
            for (int i = 0, o = 0; i < x.ao.length; i++, o += 6) { float nx = t[o + 3], ny = t[o + 4], nz = t[o + 5], vx = f.cx - t[o], vy = f.cy - t[o + 1], vz = f.cz - t[o + 2]; if (nx * vx + ny * vy + nz * vz < 0) { nx = -nx; ny = -ny; nz = -nz; }
                float ao = x.ao[i]; ao = cab || x.inner ? .50f + .50f * ao : .16f + .84f * ao; float amb = .46f + .30f * ny + .06f; float sun = Math.max(0, nx * SX + ny * SY + nz * SZ) * direct * Math.min(1, x.ao[i] * 1.4f + (cab ? .1f : 0));
                float l = (amb * ao + sun) * wetK * 1.12f; col[i] = rgb(c[0] * l, c[1] * l, c[2] * l, 1); }
            out(x, t, x.uv, f.light, s); }
    }
    private static int rgb(float r, float g, float b, float a) { return c8(a) << 24 | c8(r) << 16 | c8(g) << 8 | c8(b); }
    private static int c8(float v) { return v <= 0 ? 0 : v >= 1 ? 255 : (int) (v * 255 + .5f); }

    /** Pasada de reflejo: la coordenada de textura es la direccion reflejada en un mapa angular (centro = cielo, borde = piso). */
    private void reflect(CarFrame f, int lod, int mat, Sink s) {
        matrices(f); float[] r = REF[mat]; if (r == null) return; boolean glass = mat >= WINDOW; float base = r[0] + (glass ? 0 : f.wet * .10f), top = r[1];
        for (Mesh x : model.lods[lod]) { if (x.mat != mat || x.inner && !glass || mat == TIRE && x.part < WHEEL) continue; if (f.inside && !glass && mat != PAINT) continue; float[] t = xform(x);
            for (int i = 0, o = 0; i < x.ao.length; i++, o += 6) { float nx = t[o + 3], ny = t[o + 4], nz = t[o + 5], vx = f.cx - t[o], vy = f.cy - t[o + 1], vz = f.cz - t[o + 2]; float il = 1f / (float) Math.sqrt(vx * vx + vy * vy + vz * vz + 1e-9f); vx *= il; vy *= il; vz *= il;
                float d = nx * vx + ny * vy + nz * vz; if (d < 0) { d = -d; nx = -nx; ny = -ny; nz = -nz; }
                float rx = 2 * d * nx - vx, ry = 2 * d * ny - vy, rz = 2 * d * nz - vz; float h = (float) Math.sqrt(rx * rx + rz * rz) + 1e-6f, th = (float) (Math.atan2(h, ry) / Math.PI) * .5f / h; tu[i * 2] = .5f + rx * th; tu[i * 2 + 1] = .5f + rz * th;
                float k = 1 - d; k = k * k; k = k * k * (1 - d); float ao = x.ao[i], a = base + (top - base) * k; a *= glass ? 1 : Math.min(1, .12f + ao * 1.15f); if (f.inside && glass) a *= .16f; if (ry < -.93f) a *= Math.max(0, (ry + 1) / .07f);
                float g = glass ? 1 : .45f + .55f * ao; col[i] = rgb(g, g, g, a); }
            out(x, t, tu, f.light, s); }
    }
    private void glassTint(CarFrame f, int lod, Sink s) {
        matrices(f);
        for (Mesh x : model.lods[lod]) { if (x.mat < WINDOW) continue; float[] t = xform(x); int c; float on = 0;
            for (int i = 0, o = 0; i < x.ao.length; i++) { float px = x.pos[i * 3], py = x.pos[i * 3 + 1], pz = x.pos[i * 3 + 2]; on = 0;
                if (x.mat == WINDOW) col[i] = rgb(.03f, .045f, .042f, f.inside ? .06f : pz < -.35f ? .55f : .34f);
                else if (x.mat == LENS) col[i] = rgb(.9f, .95f, 1, .03f);
                else if (x.mat == RED_GLASS) { on = py > .92f ? (f.brake ? 1 : 0) : (f.low ? .28f : 0) + (f.brake ? .8f : 0); on = Math.min(1, on); col[i] = rgb(.46f + .54f * on, .015f + .10f * on, .015f + .05f * on, .62f + .2f * on); }
                else { on = px > 0 ? f.turnL : f.turnR; col[i] = rgb(.62f + .38f * on, .26f + .26f * on, .02f + .06f * on, .60f + .25f * on); } }
            // las zonas prendidas no dependen de la luz del mundo
            for (int q = 0; q < x.quads.length; q += 4) { int a = x.quads[q]; float py = x.pos[a * 3 + 1], px = x.pos[a * 3]; boolean e = x.mat == RED_GLASS ? (py > .92f ? f.brake : f.low || f.brake) : x.mat == AMBER_GLASS && (px > 0 ? f.turnL : f.turnR) > .1f; int li = e ? CarFrame.FULL : f.light;
                for (int k = 0; k < 4; k++) { int v = x.quads[q + k]; s.vertex(t[v * 6], t[v * 6 + 1], t[v * 6 + 2], col[v], .5f, .5f, li); } } }
    }
    private static float sm(float a, float b, float x) { float t = (x - a) / (b - a); t = t < 0 ? 0 : t > 1 ? 1 : t; return t * t * (3 - 2 * t); }
    /** Opticas encendidas: cada zona del modelo segun su funcion real (baja, alta, giro, posicion, freno, marcha atras). */
    private void lit(CarFrame f, int lod, Sink s) {
        matrices(f);
        for (Mesh x : model.lods[lod]) { if (x.mat != LIGHT) continue; float[] t = xform(x);
            for (int i = 0; i < x.ao.length; i++) { float X = x.pos[i * 3], y = x.pos[i * 3 + 1], z = x.pos[i * 3 + 2], ax = Math.abs(X), r = 0, g = 0, b = 0, a = 0; float turn = X > 0 ? f.turnL : f.turnR;
                if (z > 1.9f && y > .54f) { float lo = sm(.53f, .57f, ax); a = (f.low ? lo * .95f : 0) + (f.high ? (1 - lo) : f.low ? (1 - lo) * .12f : 0); r = 1; g = .97f; b = .90f; }
                else if (z > 1.9f && y > .3f || ax > .8f && z > .8f) { a = turn; r = 1; g = .52f; b = .08f; }
                else if (z < -2 && y > .7f) { boolean out = ax > .55f; float cx = out ? .66f : .465f, cy = out ? .825f : .805f, d = (float) Math.hypot(ax - cx, y - cy) / (out ? .085f : .065f); r = 1; g = .07f; b = .035f;
                    if (y > .92f && ax < .3f) a = f.brake ? 1 : 0; else if (!out && d < .62f && turn > 0) { a = turn; g = .5f; b = .06f; } else a = Math.min(1, (f.low ? .42f : 0) + (f.brake ? .8f : 0)) * (out ? sm(.15f, .5f, d) * .8f + .2f : sm(.5f, .75f, d)); }
                else if (z < -2.1f && y > .5f) { a = f.reverse ? 1 : 0; r = 1; g = .98f; b = .93f; }
                col[i] = rgb(r, g, b, a); }
            for (int q = 0; q < x.quads.length; q += 4) { int al = 0; for (int k = 0; k < 4; k++) al |= col[x.quads[q + k]] >>> 24; if (al == 0) continue; for (int k = 0; k < 4; k++) { int v = x.quads[q + k]; s.vertex(t[v * 6], t[v * 6 + 1], t[v * 6 + 2], col[v], x.uv[v * 2], x.uv[v * 2 + 1], CarFrame.FULL); } } }
    }
    private void dash(CarFrame f, Sink s) { matrices(f); for (Mesh x : model.lods[0]) { if (x.mat != INTERIOR || skip(f, x)) continue; float[] t = xform(x); int c = rgb(.86f, .93f, 1, .15f + .60f * f.dark); if (x.part == STEERING) continue; // solo relojes y botones del tablero
            for (int q = 0; q < x.quads.length; q += 4) { int v = x.quads[q] * 3; if (x.pos[v + 2] < .15f || x.pos[v + 1] < .5f) continue; for (int k = 0; k < 4; k++) { int u = x.quads[q + k]; s.vertex(t[u * 6], t[u * 6 + 1], t[u * 6 + 2], c, x.uv[u * 2], x.uv[u * 2 + 1], CarFrame.FULL); } } } }

    // ---------------------------------------------------------------- piezas sueltas
    private static void quad(Sink s, float[] a, float[] b, float[] c, float[] d, int ca, int cb, int cc, int cd, int light) { s.vertex(a[0], a[1], a[2], ca, 0, 0, light); s.vertex(b[0], b[1], b[2], cb, 1, 0, light); s.vertex(c[0], c[1], c[2], cc, 1, 1, light); s.vertex(d[0], d[1], d[2], cd, 0, 1, light); }
    private float[] pt(int part, float x, float y, float z) { float[] a = m[part]; return new float[]{a[0] * x + a[1] * y + a[2] * z + a[3], a[4] * x + a[5] * y + a[6] * z + a[7], a[8] * x + a[9] * y + a[10] * z + a[11]}; }
    private void shadow(CarFrame f, Sink s) { matrices(f); int w = -1; float y = .012f, q = 1.25f, l = 2.75f; quad(s, pt(0, -q, y, l), pt(0, q, y, l), pt(0, q, y, -l), pt(0, -q, y, -l), w, w, w, w, f.light); }

    /** Interior de la cabina: ahi no llueve. */
    static boolean cabin(float x, float y, float z) { return Math.abs(x) < .80f - .32f * Math.max(y - .85f, 0) && z < .90f - Math.max(y - .92f, 0) * 2.35f && z > -1.50f + Math.max(y - .95f, 0) * 1.9f && y > .25f && y < 1.225f; }
    private static float hash(int a, int b) { int h = a * 374761393 + b * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFFFF) / 16777216f; }
    /** 0 = recien barrido por la escobilla, 1 = parte de afuera. */
    private static float wiped(float x, float y, float z, float wipe) { float k = 1;
        for (int i = 0; i < 2; i++) { double[] p = PIVOT[i == 0 ? WIPER_R : WIPER_L]; float dx = x - (float) p[0], dy = y - (float) p[1], dz = z - (float) p[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), a = (float) Math.atan2(dy * .386 - dz * .92, dx); if (l > .1f && l < .63f && a > 0 && a < 1.75f) k = Math.min(k, .10f + .5f * sm(0, 1.6f, Math.abs(a - wipe * 1.75f))); }
        return k; }
    /** Gotas grandes: nacen, crecen, se secan y vuelven a salir en otro lugar. */
    private void drops(CarFrame f, Sink s) {
        matrices(f); float[] d = model.still; int n = (int) (model.stillCount * Math.min(1, f.wet * 1.05f));
        for (int i = 0; i < n; i++) { float rate = .025f + .05f * hash(i, 1), life = f.time * rate * (.3f + f.rain) + hash(i, 2) * 9, cy = (float) Math.floor(life), fr = life - cy; float r = hash(i, (int) cy + 77);
            float env = Math.min(1, fr / .06f) * Math.min(1, (1 - fr) / .15f); float R = (.0022f + .0072f * r * r * r) * env; int k = i * 7; boolean glass = d[k + 6] > .5f; float al = 1; if (!glass && cabin(d[k], d[k + 1], d[k + 2])) continue;
            if (glass && d[k + 2] > .1f && d[k + 5] > .1f && f.wipe >= 0) { float w = wiped(d[k], d[k + 1], d[k + 2], f.wipe); if (hash(i, 5) > w) continue; }
            drop(f, s, d, k, R, R * (1.05f + .35f * hash(i, 9) * (1 - Math.abs(d[k + 4]))), al, 0); }
        // gotas que resbalan
        for (int i = 0; i < model.pathCount; i++) { float a = slide(f, i); if (a < 0) continue; float R = .0042f + .0030f * hash(i, 31); float[] p = at(i, a); drop(f, s, p, 0, R, R * 1.45f, 1, 0); }
    }
    /** avance 0..1 del recorrido i, o -1 si esta esperando. Avanza a tirones, como el agua real. */
    private float slide(CarFrame f, int i) { float sp = .10f + .22f * hash(i, 41), t = f.time * sp * (.4f + .6f * f.rain) + hash(i, 42) * 7, k = (float) Math.floor(t), u = t - k; if (hash(i, (int) k + 100) > .72f * f.wet) return -1; return Math.min(.999f, u + .035f * (float) Math.sin(u * 40 + i)) * .999f < 0 ? 0 : Math.max(0, Math.min(.999f, u + .02f * (float) Math.sin(u * 40 + i))); }
    private final float[] ap = new float[7];
    private float[] at(int i, float a) { float q = a * (model.pathLen - 1); int k = (int) q; q -= k; int o = (i * model.pathLen + k) * 6; for (int j = 0; j < 6; j++) ap[j] = model.paths[o + j] * (1 - q) + model.paths[o + 6 + j] * q; return ap; }
    private void drop(CarFrame f, Sink s, float[] d, int k, float w, float h, float al, float v0) {
        float[] a = m[0]; float px = d[k], py = d[k + 1], pz = d[k + 2], nx = d[k + 3], ny = d[k + 4], nz = d[k + 5]; float o = .0022f; px += nx * o; py += ny * o; pz += nz * o;
        float x = a[0] * px + a[1] * py + a[2] * pz, y = a[4] * px + a[5] * py + a[6] * pz, z = a[8] * px + a[9] * py + a[10] * pz, X = a[0] * nx + a[1] * ny + a[2] * nz, Y = a[4] * nx + a[5] * ny + a[6] * nz, Z = a[8] * nx + a[9] * ny + a[10] * nz;
        float vx = f.cx - x, vy = f.cy - y, vz = f.cz - z; if (vx * X + vy * Y + vz * Z < 0 && !f.inside) return;
        // "arriba" de la gota sobre la superficie; en superficies planas se orienta a la camara
        float ux = -X * Y, uy = 1 - Y * Y, uz = -Z * Y, l = ux * ux + uy * uy + uz * uz; if (l < .06f) { float q = vx * X + vy * Y + vz * Z; ux = -(vx - X * q); uy = -(vy - Y * q); uz = -(vz - Z * q); l = ux * ux + uy * uy + uz * uz; } l = 1 / (float) Math.sqrt(l + 1e-12f); ux *= l; uy *= l; uz *= l;
        float rx = uy * Z - uz * Y, ry = uz * X - ux * Z, rz = ux * Y - uy * X; int c = rgb(1, 1, 1, al);
        s.vertex(x - rx * w + ux * h, y - ry * w + uy * h, z - rz * w + uz * h, c, 0, 0, f.light); s.vertex(x + rx * w + ux * h, y + ry * w + uy * h, z + rz * w + uz * h, c, 1, 0, f.light);
        s.vertex(x + rx * w - ux * h, y + ry * w - uy * h, z + rz * w - uz * h, c, 1, 1, f.light); s.vertex(x - rx * w - ux * h, y - ry * w - uy * h, z - rz * w - uz * h, c, 0, 1, f.light);
    }
    private void trails(CarFrame f, Sink s) {
        matrices(f); float[] a = m[0];
        for (int i = 0; i < model.pathCount; i++) { float e = slide(f, i); if (e < .02f) continue; float w = (.0042f + .0030f * hash(i, 31)) * .62f, st = Math.max(0, e - .55f); int n = 5; float[] pr = null;
            for (int j = 0; j <= n; j++) { float[] p = at(i, st + (e - st) * j / n); float nx = p[3], ny = p[4], nz = p[5], px = p[0] + nx * .0016f, py = p[1] + ny * .0016f, pz = p[2] + nz * .0016f; float ux = -nx * ny, uy = 1 - ny * ny, uz = -nz * ny, l = 1 / (float) Math.sqrt(ux * ux + uy * uy + uz * uz + 1e-9f); ux *= l; uy *= l; uz *= l; float rx = (uy * nz - uz * ny) * w, ry = (uz * nx - ux * nz) * w, rz = (ux * ny - uy * nx) * w;
                float[] c = {px - rx, py - ry, pz - rz, px + rx, py + ry, pz + rz}; if (pr != null) { int A = rgb(1, 1, 1, .9f); float v0 = (j - 1f) / n, v1 = (float) j / n; tv(s, a, pr[0], pr[1], pr[2], A, 0, v0, f.light); tv(s, a, pr[3], pr[4], pr[5], A, 1, v0, f.light); tv(s, a, c[3], c[4], c[5], A, 1, v1, f.light); tv(s, a, c[0], c[1], c[2], A, 0, v1, f.light); } pr = c; } }
    }
    private static void tv(Sink s, float[] a, float x, float y, float z, int c, float u, float v, int l) { s.vertex(a[0] * x + a[1] * y + a[2] * z, a[4] * x + a[5] * y + a[6] * z, a[8] * x + a[9] * y + a[10] * z, c, u, v, l); }
    /** Rocio fino: textura de gotitas proyectada por cara (2,3 mm por pixel). */
    private void beads(CarFrame f, Sink s) {
        matrices(f); float D = (float) Math.sqrt(f.cx * f.cx + f.cy * f.cy + f.cz * f.cz), fade = 1 - sm(3.2f, 7.5f, D); if (fade <= 0) return;
        for (Mesh x : model.lods[0]) { if (x.mat != PAINT && x.mat != WINDOW || x.part != BODY || x.inner) continue; float[] t = xform(x); float[] n = x.nor, p = x.pos;
            for (int q = 0; q < x.quads.length; q += 4) { int i0 = x.quads[q]; float nx = 0, ny = 0, nz = 0, ao = 0; for (int k = 0; k < 4; k++) { int v = x.quads[q + k]; nx += Math.abs(n[v * 3]); ny += n[v * 3 + 1]; nz += Math.abs(n[v * 3 + 2]); ao += x.ao[v]; } if (x.mat == PAINT && cabin(p[i0 * 3], p[i0 * 3 + 1], p[i0 * 3 + 2])) continue; if (ny < -1.2f && x.mat == PAINT || ao < .6f) continue; int ax = nx > nz && nx > Math.abs(ny) * .8f ? 0 : Math.abs(ny) > nz * .8f ? 1 : 2;
                for (int k = 0; k < 4; k++) { int v = x.quads[q + k], o = v * 6; float X = p[v * 3], Y = p[v * 3 + 1], Z = p[v * 3 + 2], u, w; if (ax == 1) { u = (Z + 2.4f) / 4.8f; w = (X + 1) / 4.8f; } else if (ax == 0) { u = (Z + 2.4f) / 4.8f; w = .44f + (1.4f - Y) / 4.8f; } else { u = (X + 1) / 4.8f; w = .74f + (1.35f - Y) / 5.6f; }
                    float al = fade * f.wet * Math.min(1, x.ao[v] * 1.6f) * .80f; if (x.mat == WINDOW && f.inside) al *= .30f; if (x.mat == WINDOW && Z > .1f) al *= wiped(X, Y, Z, f.wipe); float N = .0012f; float dx = f.cx - t[o], dy = f.cy - t[o + 1], dz = f.cz - t[o + 2], sg = dx * t[o + 3] + dy * t[o + 4] + dz * t[o + 5] < 0 ? -1 : 1;
                    s.vertex(t[o] + t[o + 3] * N * sg, t[o + 1] + t[o + 4] * N * sg, t[o + 2] + t[o + 5] * N * sg, rgb(1, 1, 1, al), u, w, f.light); } } }
    }
    // ---------------------------------------------------------------- suciedad
    private static boolean dirty(CarFrame f) { return f.snow > .01f || f.cover > .01f || f.sand > .01f; }
    private void dirtLayers(CarFrame f, int lod, boolean glass, List<Layer> o) {
        if (f.sand > .01f) o.add(new Layer("arena", true, s -> dirt(f, lod, glass, 0, f.sand, s)));
        if (f.snow > .01f) o.add(new Layer("nieve", true, s -> dirt(f, lod, glass, 1, f.snow, s)));
        if (f.cover > .01f) o.add(new Layer("nieve_capa", true, s -> dirt(f, lod, glass, 2, f.cover, s)));
    }
    private static boolean takesDirt(int mat, boolean glass) { return glass ? mat >= WINDOW : mat == PAINT || mat == BASE || mat == COLOURED || mat == CARBON || mat == LIGHT || mat == PLATE || mat == TEXTURED || mat == TIRE || mat == BADGE; }
    /** Cuanto junta cada parte del auto: abajo, detras de las ruedas y en la cola, que es donde salpica. */
    private static float spray(float x, float y, float z, float ny) {
        float ax = Math.abs(x), low = 1 - sm(.22f, .95f, y), a = 0; for (int i = 0; i < 2; i++) { float d = (i == 0 ? 1.395f : -1.274f) - z - .42f; a = Math.max(a, (float) Math.exp(-d * d * 4.5f)); } a *= (1 - sm(.35f, 1.05f, y)) * sm(.45f, .8f, ax);
        float rear = z < -1.75f ? (1 - sm(.75f, 1.40f, y)) * .72f : 0, front = z > 1.9f ? (1 - sm(.35f, .85f, y)) * .5f : 0;
        return .20f + .10f * Math.max(0, ny) + .55f * low + .55f * a + rear + front; }
    /** kind: 0 arena, 1 nieve que tiran las ruedas, 2 nieve que cae encima. Se va extendiendo desde donde mas salpica. */
    private void dirt(CarFrame f, int lod, boolean glass, int kind, float amount, Sink s) {
        matrices(f); float D = (float) Math.sqrt(f.cx * f.cx + f.cy * f.cy + f.cz * f.cz), N = .0016f + D * .00035f, direct = .42f * (1 - f.wet * .75f), cr = kind == 0 ? .88f - .16f * f.red : .97f, cg = kind == 0 ? .80f - .40f * f.red : .985f, cb = kind == 0 ? .60f - .47f * f.red : 1f;
        for (Mesh x : model.lods[lod]) { if (!takesDirt(x.mat, glass) || x.inner && !glass || x.mat == TIRE && x.part < WHEEL || x.part == STEERING || f.inside && !glass && (x.part != BODY || x.mat != PAINT) || kind == 2 && x.part >= WHEEL) continue; float[] t = xform(x), p = x.pos, n = x.nor, base = x.spray != null ? x.spray : prepare(x);
            for (int i = 0, o = 0, k = 0; i < x.ao.length; i++, o += 6, k += 3) { float X = p[k], Y = p[k + 1], Z = p[k + 2], ny = t[o + 4], a;
                if (x.part >= WHEEL) { float rr = (float) Math.hypot(Y, Z); a = amount * (.30f + .75f * sm(.17f, .33f, rr)); }
                else if (kind == 2) a = sm(.30f, .85f, n[k + 1]) * (n[k + 1] > 0 ? 1 : 0) * Math.min(1, amount * 1.5f);
                else { float e = base[i]; a = Math.max(0, Math.min(1, e * (.35f + 1.05f * amount) - .55f * (1 - amount))) * (.55f + .45f * amount); }
                if (x.mat == WINDOW) { if (Z > .1f) a *= x.swept[i] ? .05f : .75f; if (f.inside) a *= .55f; else if (kind != 2) a *= .8f; }
                if ((x.mat == LIGHT || x.mat == LENS || x.mat == RED_GLASS) && (f.low || f.high)) a *= .45f; // el calor de las luces las limpia
                float vx = f.cx - t[o], vy = f.cy - t[o + 1], vz = f.cz - t[o + 2], nx = t[o + 3], nz = t[o + 5], sg = nx * vx + ny * vy + nz * vz < 0 ? -1 : 1; nx *= sg; ny *= sg; nz *= sg; float ao = .35f + .65f * x.ao[i], l = Math.min(1.05f, ((.60f + .26f * ny) * ao + Math.max(0, nx * SX + ny * SY + nz * SZ) * direct * Math.min(1, x.ao[i] * 1.4f)) * 1.05f); if (glass && f.inside) l = .98f; // a contraluz
                col[i] = rgb(cr * l, cg * l, cb * l, a); float h = kind == 2 && sg > 0 ? N + .012f * a : N; t[o] += nx * h; t[o + 1] += ny * h; t[o + 2] += nz * h; }
            for (int q = 0; q < x.quads.length; q += 4) { int al = 0; float nx = 0, ny = 0, nz = 0; for (int k = 0; k < 4; k++) { int v = x.quads[q + k]; al = Math.max(al, col[v] >>> 24); nx += Math.abs(n[v * 3]); ny += Math.abs(n[v * 3 + 1]); nz += Math.abs(n[v * 3 + 2]); } int i0 = x.quads[q] * 3; if (al < 6 || !glass && x.part == BODY && cabin(p[i0], p[i0 + 1], p[i0 + 2])) continue; int ax = nx > nz && nx > ny * .8f ? 0 : ny > nz * .8f ? 1 : 2;
                for (int k = 0; k < 4; k++) { int v = x.quads[q + k], o = v * 6; float X = p[v * 3], Y = p[v * 3 + 1], Z = p[v * 3 + 2], u, w; if (ax == 1) { u = (Z + 2.4f) / 4.8f; w = (X + 1) / 4.8f; } else if (ax == 0) { u = (Z + 2.4f) / 4.8f; w = .44f + (1.4f - Y) / 4.8f; } else { u = (X + 1) / 4.8f; w = .74f + (1.35f - Y) / 5.6f; }
                    s.vertex(t[o], t[o + 1], t[o + 2], col[v], u, w, f.light); } } }
    }
    /** No cambia nunca: se calcula una sola vez por malla. */
    private static float[] prepare(Mesh x) { float[] a = new float[x.ao.length]; x.swept = new boolean[a.length]; for (int i = 0; i < a.length; i++) { float X = x.pos[i * 3], Y = x.pos[i * 3 + 1], Z = x.pos[i * 3 + 2]; a[i] = spray(X, Y, Z, x.nor[i * 3 + 1]); x.swept[i] = x.mat == WINDOW && Z > .1f && arc(X, Y, Z); } return x.spray = a; }
    /** Zona del parabrisas que barren las escobillas. */
    private static boolean arc(float x, float y, float z) { for (int i = 0; i < 2; i++) { double[] p = PIVOT[i == 0 ? WIPER_R : WIPER_L]; float dx = x - (float) p[0], dy = y - (float) p[1], dz = z - (float) p[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), a = (float) Math.atan2(dy * .386 - dz * .92, dx); if (l > .1f && l < .63f && a > 0 && a < 1.75f) return true; } return false; }
    private void glow(CarFrame f, Sink s, float x, float y, float z, float dz, float size, float r, float g, float b, float a) {
        float[] p = pt(0, x, y, z), q = m[0]; float vx = f.cx - p[0], vy = f.cy - p[1], vz = f.cz - p[2], l = (float) Math.sqrt(vx * vx + vy * vy + vz * vz); vx /= l; vy /= l; vz /= l; float face = (q[2] * vx + q[6] * vy + q[10] * vz) * dz; if (face <= .02f || l < .3f) return; a *= Math.min(1, face * 1.6f); size *= .55f + .45f * face + l * .012f;
        float o = Math.min(.12f, l * .5f); float cx = p[0] + vx * o, cy = p[1] + vy * o, cz = p[2] + vz * o; float rx = vz, rz = -vx, rl = 1 / (float) Math.sqrt(rx * rx + rz * rz + 1e-9f); rx *= rl; rz *= rl; float ux = vy * rz, uy = vz * rx - vx * rz, uz = -vy * rx; int c = rgb(r, g, b, a);
        s.vertex(cx - rx * size + ux * size, cy + uy * size, cz - rz * size + uz * size, c, 0, 0, CarFrame.FULL); s.vertex(cx + rx * size + ux * size, cy + uy * size, cz + rz * size + uz * size, c, 1, 0, CarFrame.FULL); s.vertex(cx + rx * size - ux * size, cy - uy * size, cz + rz * size - uz * size, c, 1, 1, CarFrame.FULL); s.vertex(cx - rx * size - ux * size, cy - uy * size, cz - rz * size - uz * size, c, 0, 1, CarFrame.FULL);
    }
    private void glows(CarFrame f, Sink s) { matrices(f); if (f.inside) return; float k = .35f + .65f * f.dark;
        for (int i = -1; i <= 1; i += 2) { if (f.low) { glow(f, s, .61f * i, .625f, 2.24f, 1, .60f, 1, .95f, .84f, .85f * k); glow(f, s, .61f * i, .625f, 2.24f, 1, .13f, 1, 1, .97f, 1); } if (f.high) { glow(f, s, .475f * i, .61f, 2.26f, 1, .85f, .96f, .97f, 1, .9f * k); glow(f, s, .475f * i, .61f, 2.26f, 1, .15f, 1, 1, 1, 1); }
            float t = (f.low ? .28f : 0) + (f.brake ? .72f : 0); if (t > 0) { glow(f, s, .66f * i, .825f, -2.25f, -1, .34f, 1, .06f, .03f, t * k); glow(f, s, .465f * i, .805f, -2.27f, -1, .26f, 1, .06f, .03f, t * k * .8f); }
            float w = i > 0 ? f.turnL : f.turnR; if (w > 0) { glow(f, s, .465f * i, .805f, -2.27f, -1, .26f, 1, .5f, .08f, w * k); glow(f, s, .62f * i, .42f, 2.26f, 1, .24f, 1, .5f, .08f, w * k); } if (f.reverse) glow(f, s, .5f * i, .55f, -2.25f, -1, .26f, 1, .97f, .9f, .7f * k); }
        if (f.brake) glow(f, s, 0, .95f, -2.1f, -1, .20f, 1, .06f, .03f, .7f * k); }
    /** Haz en el aire: casi invisible con aire limpio, marcado con lluvia. */
    private void beams(CarFrame f, Sink s) { matrices(f); float a0 = (.022f + .060f * f.wet) * f.dark; if (a0 < .004f) return; int n = 18;
        for (int i = -1; i <= 1; i += 2) for (int h = 0; h < 2; h++) { if (h == 0 ? !f.low : !f.high) continue; float X = (h == 0 ? .61f : .475f) * i, L = h == 0 ? 8.5f : 14; for (int sh = 1; sh <= 3; sh++) { float[][] A = new float[n + 1][], B = new float[n + 1][]; float r0 = .05f, r1 = (h == 0 ? .75f : .8f) * sh * .8f, r2 = (h == 0 ? .20f : .55f) * sh * .8f, dy = h == 0 ? -.42f : -.10f;
            for (int k = 0; k <= n; k++) { double t = Math.PI * 2 * k / n; A[k] = pt(0, X + r0 * (float) Math.cos(t), .625f + r0 * (float) Math.sin(t) * .8f, 2.28f); B[k] = pt(0, X * 1.35f + r1 * (float) Math.cos(t), .625f + dy + r2 * (float) Math.sin(t), 2.28f + L); }
            for (int k = 0; k < n; k++) { int j = k + 1; quad(s, A[k], A[j], B[j], B[k], edge(f, A, B, k, n, a0), edge(f, A, B, j, n, a0), 0x00FFF2D8, 0x00FFF2D8, CarFrame.FULL); } } } }
    /** El borde del cono se desvanece: alfa segun cuanto mira a la camara la superficie. */
    private int edge(CarFrame f, float[][] A, float[][] B, int k, int n, float al) { k %= n; float[] a = A[k], b = B[k], l = B[(k + 1) % n], r = B[(k + n - 1) % n]; float tx = l[0] - r[0], ty = l[1] - r[1], tz = l[2] - r[2], ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2]; float nx = ty * uz - tz * uy, ny = tz * ux - tx * uz, nz = tx * uy - ty * ux;
        float mx = a[0] + ux * .3f, my = a[1] + uy * .3f, mz = a[2] + uz * .3f, vx = f.cx - mx, vy = f.cy - my, vz = f.cz - mz; float c = Math.abs(nx * vx + ny * vy + nz * vz) / (float) (Math.sqrt(nx * nx + ny * ny + nz * nz) * Math.sqrt(vx * vx + vy * vy + vz * vz) + 1e-9); c = Math.min(1, c * 1.25f); return rgb(1, .95f, .85f, al * c * c * c); }
}
