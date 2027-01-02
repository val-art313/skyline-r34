import cuerpovivo.nucleo.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.function.*;

/** Dibuja las animaciones sin abrir el juego: hojas de cuadros y secuencias para video. java Vista salida escena angulo desde hasta cada [ancho] */
public class Vista {
    static int W = 220, H = 260; static float[] zb; static BufferedImage im; static float yaw, pitch = 12, zoom = 6.4F, cx = 0, cy = 11;
    static final int PIEL = 0xD9A07A, PELO = 0x6B4226, REMERA = 0x2FA7A0, PANTA = 0x3B4A8C, ZAPA = 0x4A4A4A, OJO = 0x222244, MADERA = 0x7A5230, METAL = 0x9FE8E4;
    /** Desde los ojos: OJOS=inclinacion. ex, ey, ez: donde estan los ojos en el modelo. */
    static final float OJOS = System.getenv("OJOS") == null ? -1 : Float.parseFloat(System.getenv("OJOS")); static float ey, ez, ex; static boolean cubrePantalla;
    static float[] cam(float x, float y, float z) {
        if (OJOS >= 0) { double a = Math.toRadians(OJOS); float dx = -(x - ex), dy = y - ey, dz = -(z - ez), ad = (float) (dz * Math.cos(a) + dy * Math.sin(a)), ab = (float) (dy * Math.cos(a) - dz * Math.sin(a)), f = H / 2F / .7F; if (ad < .85F) return new float[]{0, 0, -1}; return new float[]{W / 2F + dx * f / ad, H / 2F + ab * f / ad, ad}; }
        double a = Math.toRadians(yaw), b = Math.toRadians(pitch); y -= cy; float x1 = (float) (x * Math.cos(a) - z * Math.sin(a)), z1 = (float) (x * Math.sin(a) + z * Math.cos(a));
        float y2 = (float) (y * Math.cos(b) - z1 * Math.sin(b)), z2 = (float) (y * Math.sin(b) + z1 * Math.cos(b)); float p = 90 / (90 + z2); return new float[]{W / 2F + (x1 - cx) * zoom * p, H / 2F + y2 * zoom * p, z2};
    }
    static void tri(float[] a, float[] b, float[] c, int col) {
        float ar = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]); if (Math.abs(ar) < 1e-6) return;
        int x0 = (int) Math.max(0, Math.min(a[0], Math.min(b[0], c[0]))), x1 = (int) Math.min(W - 1, Math.max(a[0], Math.max(b[0], c[0])) + 1), y0 = (int) Math.max(0, Math.min(a[1], Math.min(b[1], c[1]))), y1 = (int) Math.min(H - 1, Math.max(a[1], Math.max(b[1], c[1])) + 1);
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) { float px = x + .5F, py = y + .5F, u = ((b[0] - px) * (c[1] - py) - (b[1] - py) * (c[0] - px)) / ar, v = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) / ar, w = 1 - u - v; if (u < -1e-4 || v < -1e-4 || w < -1e-4) continue; float z = u * a[2] + v * b[2] + w * c[2]; if (z < zb[y * W + x]) { zb[y * W + x] = z; im.setRGB(x, y, col); } }
    }
    static void quad(float[][] p, int col) {
        float ux = p[1][0] - p[0][0], uy = p[1][1] - p[0][1], uz = p[1][2] - p[0][2], vx = p[2][0] - p[0][0], vy = p[2][1] - p[0][1], vz = p[2][2] - p[0][2], nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, n = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-6F;
        float l = Math.min(1, .62F + .38F * Math.abs(ny / n) + .2F * Math.abs(nz / n) + .0F); float[][] q = new float[4][]; for (int i = 0; i < 4; i++) { q[i] = cam(p[i][0], p[i][1], p[i][2]); if (OJOS >= 0 && q[i][2] < 0) return; }
        int r = (int) ((col >> 16 & 255) * l), g = (int) ((col >> 8 & 255) * l), b = (int) ((col & 255) * l); int c = 0xFF000000 | r << 16 | g << 8 | b; tri(q[0], q[1], q[2], c); tri(q[0], q[2], q[3], c);
    }
    interface Color { int de(float x, float y, float z, int cara); }
    /** Caja de a pixeles, para que se vea como el juego. */
    static void caja(Pose s, int parte, float x0, float y0, float z0, float w, float h, float d, Color c) {
        for (int cara = 0; cara < 6; cara++) { int eje = cara / 2; float[] t = {w, h, d}, o = {x0, y0, z0}; int a = eje == 0 ? 1 : 0, b = eje == 2 ? 1 : 2;
            for (int i = 0; i < t[a]; i++) for (int j = 0; j < t[b]; j++) { float[][] p = new float[4][3]; for (int k = 0; k < 4; k++) { float[] q = new float[3]; q[eje] = o[eje] + (cara % 2 == 0 ? 0 : t[eje]); q[a] = o[a] + i + (k == 1 || k == 2 ? 1 : 0); q[b] = o[b] + j + (k >= 2 ? 1 : 0); s.punto(parte, q[0], q[1], q[2], p[k]); }
                float[] m = new float[3]; m[eje] = o[eje] + (cara % 2 == 0 ? 0 : t[eje]); m[a] = o[a] + i + .5F; m[b] = o[b] + j + .5F; quad(p, c.de(m[0], m[1], m[2], cara)); } }
    }
    static void objeto(Pose s, int lado, float largo, boolean pico) {
        int parte = Pose.BRAZO_D + lado; float m = (float) Math.toRadians(s.muneca[lado]), e = lado == 0 ? -1 : 1; Giro g = new Giro().euler(m, 0, 0); float[] o = new float[3];
        BiConsumer<float[], float[][]> pon = (v, sal) -> { g.girar(v[0], v[1], v[2], o); s.punto(parte, o[0], o[1] + 9.5F, o[2], sal[0]); };
        for (int i = -5; i < largo; i++) barra(pon, -.5F, -.5F, -i - 1, 1, 1, i < 0 || pico ? MADERA : i == 0 ? 0x336666 : METAL, i > 0 && !pico ? 1.6F : 0);
        if (pico) for (int i = -5; i <= 5; i++) barra(pon, -.5F, i - .5F, -largo + 1 + Math.abs(i) * .35F, 1, 1, METAL, 0);
    }
    static void barra(BiConsumer<float[], float[][]> pon, float x, float y, float z, float w, float l, int col, float alto) {
        float[] a = {x, y - alto / 2, z}, b = {x + w, y + 1 + alto / 2, z + l}; for (int cara = 0; cara < 6; cara++) { int eje = cara / 2, u = eje == 0 ? 1 : 0, v = eje == 2 ? 1 : 2; float[][] p = new float[4][3]; for (int k = 0; k < 4; k++) { float[] q = new float[3]; q[eje] = cara % 2 == 0 ? a[eje] : b[eje]; q[u] = k == 1 || k == 2 ? b[u] : a[u]; q[v] = k >= 2 ? b[v] : a[v]; float[][] r = {new float[3]}; pon.accept(q, r); p[k] = r[0]; } quad(p, col); }
    }
    static BufferedImage dibujar(Pose s, Datos d, float corre, float piso, boolean pico) {
        if (d.nada > .5F) { Giro q = new Giro().grados(90, 0, 0), t = new Giro(); float[] o = new float[3]; Pose n = new Pose().copiar(s); for (int i = 0; i < 6; i++) { q.girar(s.lugar[i][0], s.lugar[i][1] - 24 + Animador.PX, s.lugar[i][2] + .3F * Animador.PX, o); n.lugar[i][0] = o[0]; n.lugar[i][1] = o[1] + 24; n.lugar[i][2] = o[2]; n.giro[i].poner(t.por(q, s.giro[i])); } s = n; } // el juego acuesta al que nada
        if (OJOS >= 0) { Pose n = new Pose().copiar(s); Giro g = new Giro().grados(Pose.brazosAdelante(OJOS), 0, 0), h = new Giro(); for (int i = 2; i < 4; i++) n.giro[i].poner(h.por(g, n.giro[i])); float[] c = s.lugar[1]; ex = c[0]; ez = c[2] - Pose.atras(OJOS) * Animador.PX; ey = 24 - 1.62F * Animador.PX; float baja = Math.max(0, ey + .19F * Animador.PX - c[1]); for (float[] q : n.lugar) q[1] += baja; s = n; }
        im = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB); zb = new float[W * H]; Arrays.fill(zb, 1e9F); for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) im.setRGB(x, y, 0xBFD6EA);
        for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) { float x = i * 8 - 4, z = j * 8 - 4 + (float) (((corre % 16) + 16) % 16) - 8; quad(new float[][]{{x, piso, z}, {x + 8, piso, z}, {x + 8, piso, z + 8}, {x, piso, z + 8}}, (i + j & 1) == 0 ? 0x7FA860 : 0x739B56); }
        if (d.borde > 0 || d.escalera) { float t = d.borde > 0 ? 24 - (float) (d.bordeAlto - d.alto) * Animador.PX : -20; for (int i = -2; i < 2; i++) for (int k = 0; k < 6; k++) { float y = t + k * 6; quad(new float[][]{{i * 6, y, -5.1F}, {i * 6 + 6, y, -5.1F}, {i * 6 + 6, y + 6, -5.1F}, {i * 6, y + 6, -5.1F}}, (i + k & 1) == 0 ? 0x9A9A9A : 0x8A8A8A); if (k < 2) quad(new float[][]{{i * 6, t, -5.1F - k * 6}, {i * 6 + 6, t, -5.1F - k * 6}, {i * 6 + 6, t, -11.1F - k * 6}, {i * 6, t, -11.1F - k * 6}}, (i + k & 1) == 0 ? 0xAAAAAA : 0x9C9C9C); } }
        if (OJOS < 0) caja(s, 0, -4, -8, -4, 8, 8, 8, (x, y, z, c) -> c == 4 && y > -5 && y < -3 && (Math.abs(x) > 1 && Math.abs(x) < 3) ? OJO : y < -6 || c != 4 && (y < -4 || z > 0) ? PELO : PIEL);
        caja(s, 1, -4, 0, -2, 8, 12, 4, (x, y, z, c) -> y > 11 ? 0x33333A : ((int) Math.floor(y) % 4 == 0) ? 0x2B9A94 : REMERA);
        for (int l = 0; l < 2; l++) { int col = l == 0 ? REMERA : 0x2B9A94; caja(s, 2 + l, l == 0 ? -3 : -1, -2, -2, 4, 12, 4, (x, y, z, c) -> y < 2 ? col : y > 9 ? 0xC98F6B : PIEL); int cp = l == 0 ? PANTA : 0x33407A; caja(s, 4 + l, -2, 0, -2, 4, 12, 4, (x, y, z, c) -> y > 9 ? ZAPA : cp); }
        if (d.llenaD) objeto(s, 0, pico ? 11 : 15, pico); if (d.llenaI) objeto(s, 1, 15, false); return im;
    }
    // ---- escenas: t en ticks
    record Esc(BiConsumer<Float, Datos> d, BiConsumer<Integer, Animador> a, boolean pico) { }
    static Map<String, Esc> E = new TreeMap<>();
    static void e(String n, BiConsumer<Float, Datos> d, BiConsumer<Integer, Animador> a, boolean pico) { E.put(n, new Esc(d, a, pico)); }
    static void nada(int t, Animador a) { }
    static float salto(float t, Datos d) { double y = 0, v = .42; for (int i = 0; i < (int) t; i++) { y += v; v = (v - .08) * .98; if (y <= 0) return -1; } double y2 = y + v * (t - (int) t); d.vy = (float) v; return (float) Math.max(0, y2); }
    static {
        e("parado", (t, d) -> { }, Vista::nada, false);
        e("camina", (t, d) -> d.adelante = .216F, Vista::nada, false); e("corre", (t, d) -> { d.adelante = .281F; d.corre = true; }, Vista::nada, false); e("correespada", (t, d) -> { d.adelante = .281F; d.corre = true; d.llenaD = true; }, Vista::nada, false);
        e("atras", (t, d) -> d.adelante = -.2F, Vista::nada, false); e("costado", (t, d) -> d.derecha = .2F, Vista::nada, false); e("diagonal", (t, d) -> { d.derecha = .14F; d.adelante = .15F; }, Vista::nada, false);
        e("caminaespada", (t, d) -> { d.adelante = .216F; d.llenaD = true; }, Vista::nada, false); e("paradoespada", (t, d) -> d.llenaD = true, Vista::nada, false); e("agachado", (t, d) -> d.agachado = t > 2, Vista::nada, false); e("agachacamina", (t, d) -> { d.agachado = true; d.adelante = .065F; }, Vista::nada, false);
        e("arranca", (t, d) -> { d.adelante = t < 20 ? 0 : t < 45 ? .281F * Math.min(1, (t - 20) / 5) : 0; d.corre = d.adelante > .22; }, Vista::nada, false);
        e("salta", (t, d) -> { if (t >= 20) { float y = salto(t - 20, d); d.piso = y < 0; d.alto = Math.max(0, y); if (y < 0) d.vy = 0; } }, Vista::nada, false);
        e("saltacorre", (t, d) -> { d.adelante = .28F; d.corre = true; if (t >= 20) { float y = salto(t - 20, d); d.piso = y < 0; d.alto = Math.max(0, y); if (y < 0) d.vy = 0; } }, Vista::nada, false);
        e("caelejos", (t, d) -> { d.piso = t > 60; d.vy = d.piso ? 0 : -1; d.alto = Math.max(0, 40 - t); }, Vista::nada, false);
        String[] n = {"", "directo", "cruzado", "gancho", "tajo", "reves", "hachazo", "barrido", "estocada", "pone", "usa", "lanza"}; for (int i = 1; i < n.length; i++) { int q = i; e(n[i], (t, d) -> d.llenaD = q >= 4 && q <= 8, (t, a) -> { if (t == 20) a.gesto(q, 0); }, false); }
        e("combo", (t, d) -> d.llenaD = true, (t, a) -> { if (t == 20) a.gesto(4, 0); if (t == 27) a.gesto(5, 0); if (t == 34) a.gesto(6, 0); }, false); e("pinas", (t, d) -> { }, (t, a) -> { if (t == 20) a.gesto(1, 0); if (t == 26) a.gesto(2, 0); if (t == 32) a.gesto(3, 0); }, false);
        e("correpega", (t, d) -> { d.llenaD = true; d.adelante = .281F; d.corre = true; }, (t, a) -> { if (t == 20) a.gesto(4, 0); if (t == 28) a.gesto(5, 0); }, false);
        String[] w = {"", "pico", "hacha", "pala", "azada", "manos", "filo"}; for (int i = 1; i < w.length; i++) { int q = i; e(w[i], (t, d) -> { d.llenaD = q != 5; d.miraX = q == 3 ? 45 : 10; }, (t, a) -> { if (t >= 20 && t < 50 && t % 4 == 0) a.trabaja(q, 0); }, q != 6); }
        e("cubre", (t, d) -> d.cubre = t > 20 && t < 40, (t, a) -> { if (t == 32) a.aguanta(.5F); }, false); e("escudo", (t, d) -> { d.escudo = t > 20 ? 2 : 0; d.llenaD = true; }, Vista::nada, false); e("come", (t, d) -> d.come = t > 20 ? 1 : 0, Vista::nada, false);
        e("cuelga", (t, d) -> { d.borde = 1; d.piso = false; d.alto = 0; d.bordeAlto = 1.75; d.costado = t > 40 ? 1 : 0; }, Vista::nada, false);
        e("trepa", (t, d) -> { d.piso = t > 34; d.borde = t < 20 ? 1 : t < 34 ? 2 : 0; float q = Math.max(0, Math.min(1, (t - 20) / 13)); d.alto = 1.75 * q * q * (3 - 2 * q); d.bordeAlto = 1.75; }, Vista::nada, false);
        e("escalera", (t, d) -> { d.piso = false; d.escalera = true; d.vy = .12F; d.alto = t * .12; }, Vista::nada, false); e("agua", (t, d) -> { d.agua = true; d.piso = false; }, Vista::nada, false); e("nadar", (t, d) -> { d.agua = true; d.piso = false; d.nada = 1; d.adelante = .15F; }, Vista::nada, false);
        e("vuela", (t, d) -> { d.vuela = true; d.piso = false; d.adelante = t > 25 ? .5F : 0; }, Vista::nada, false); e("sentado", (t, d) -> d.asiento = 1, Vista::nada, false); e("montado", (t, d) -> d.asiento = 2, Vista::nada, false);
        e("gira", (t, d) -> d.gira = t > 20 && t < 40 ? 12 : 0, Vista::nada, false);
    }
    static List<BufferedImage> cuadros(String esc, float ang, float desde, float hasta, float cada) {
        Esc s = E.get(esc); Animador a = new Animador(); Pose p = new Pose(); List<BufferedImage> l = new ArrayList<>(); float h = 1 / 3F, sig = desde, corre = 0; int ult = -1; yaw = ang;
        float giro = 0;
        for (int k = 0; k * h <= hasta + 1e-3; k++) { float t = k * h; Datos d = new Datos(); d.piso = true; d.tiempo = t; s.d.accept(t, d); if (d.agua) d.hondo = 3; if (d.escalera) d.pared = 1; giro += d.gira * h; d.cuerpo = giro; if (OJOS >= 0) { d.ojos = Giro.suave(OJOS, 33, 40); d.miraX = OJOS; } if ((int) t != ult) { ult = (int) t; s.a.accept(ult, a); } a.calcular(d, k == 0 ? 0 : h, p); corre += d.adelante * h * Animador.PX; if (t >= sig - 1e-3) { sig += cada; float piso = 24 + (d.borde > 0 && d.borde < 3 || !d.piso ? (float) d.alto * Animador.PX : 0); l.add(dibujar(p, d, corre, d.escalera ? 60 : d.borde > 0 ? 40 : piso, s.pico)); } }
        return l;
    }
    public static void main(String[] x) throws Exception { if (OJOS >= 0) { W = 320; H = 180; } if (System.getenv("PAQUETE") != null) { cuerpovivo.nucleo.Paquete.buscar(java.nio.file.Path.of(System.getenv("PAQUETE"))); System.out.println(cuerpovivo.nucleo.Paquete.aviso()); }
        String sal = x[0]; if (sal.endsWith("/")) { // video: escena:angulo:desde:hasta ...
            new File(sal).mkdirs(); int n = 0; int cols = Integer.parseInt(x[1]); List<List<BufferedImage>> v = new ArrayList<>(); int m = 0; for (int i = 2; i < x.length; i++) { String[] q = x[i].split(":"); v.add(cuadros(q[0], Float.parseFloat(q[1]), Float.parseFloat(q[2]), Float.parseFloat(q[3]), 2 / 3F)); m = Math.max(m, v.get(i - 2).size()); }
            int r = -(-v.size() / cols); r = (v.size() + cols - 1) / cols; for (int f = 0; f < m; f++) { BufferedImage o = new BufferedImage(cols * W, r * H, 1); for (int i = 0; i < v.size(); i++) { var l = v.get(i); o.getGraphics().drawImage(l.get(f % l.size()), i % cols * W, i / cols * H, null); } javax.imageio.ImageIO.write(o, "png", new File(sal, String.format("%04d.png", f))); } return; }
        int cols = Integer.parseInt(x[1]); List<BufferedImage> t = new ArrayList<>(); List<String> nom = new ArrayList<>(); int filas = 0;
        for (int i = 2; i < x.length; i++) { String[] q = x[i].split(":"); float a = Float.parseFloat(q[2]), b = Float.parseFloat(q[3]); var l = cuadros(q[0], Float.parseFloat(q[1]), a, b, (b - a) / (cols - 1)); while (l.size() < cols) l.add(l.get(l.size() - 1)); for (int j = 0; j < cols; j++) { t.add(l.get(j)); nom.add(j == 0 ? q[0] : ""); } }
        filas = t.size() / cols; BufferedImage o = new BufferedImage(cols * W, filas * H, 1); var g = o.getGraphics(); for (int i = 0; i < t.size(); i++) { g.drawImage(t.get(i), i % cols * W, i / cols * H, null); g.setColor(java.awt.Color.BLACK); g.drawString(nom.get(i), i % cols * W + 6, i / cols * H + 16); } javax.imageio.ImageIO.write(o, "png", new File(sal));
    }
}
