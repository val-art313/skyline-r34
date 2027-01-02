package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Cuadro.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Usa los movimientos de un paquete de animaciones del jugador (Fresh Animations: Player Extension, de FreshLX) leidos del .zip que el jugador tiene en su carpeta resourcepacks.
 * El mod no trae ni copia nada del paquete. Esta clase le cuenta a las formulas que hace el jugador y pasa el resultado al esqueleto.
 */
public final class Paquete {
    private static final String LUGAR = "assets/minecraft/emf/cem/";
    private static final String[] PARTES = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"}, EJES = {"rx", "ry", "rz", "tx", "ty", "tz"};
    private static volatile Formulas actual; private static String nombre = "", aviso = ""; private static long visto = -1;

    public static boolean hay() { return actual != null; }
    /** El paquete trae su propia manera de pegar y picar. */
    public static boolean pega() { Formulas g = actual; return g != null && g.pega; }
    public static String nombre() { return nombre; }
    /** Que paso la ultima vez que se busco. */
    public static String aviso() { return aviso; }

    /** Busca el paquete en la carpeta. @return true si cambio algo */
    public static boolean buscar(Path carpeta) {
        long v; try { v = Files.isDirectory(carpeta) ? Files.getLastModifiedTime(carpeta).toMillis() : 0; } catch (IOException e) { v = 0; }
        if (v == visto) return false; visto = v; String antes = nombre; List<Path> l = new ArrayList<>();
        if (v != 0) try (var s = Files.list(carpeta)) { s.filter(p -> p.toString().toLowerCase().endsWith(".zip")).sorted(java.util.Comparator.reverseOrder()).forEach(l::add); } catch (IOException | java.io.UncheckedIOException e) { /* no se puede mirar: queda sin paquete */ }
        for (Path p : l) try { Formulas f = abrir(p); if (f != null) { actual = f; nombre = p.getFileName().toString(); aviso = "usando " + nombre; return true; } } catch (IOException | RuntimeException e) { aviso = p.getFileName() + ": " + e.getMessage(); }
        actual = null; nombre = ""; return !antes.isEmpty();
    }
    public static void apagar() { actual = null; nombre = ""; visto = -1; }
    private static Formulas abrir(Path p) throws IOException {
        try (ZipFile z = new ZipFile(p.toFile())) {
            if (z.getEntry(LUGAR + "player.jem") == null) return null; List<String> capas = new ArrayList<>(List.of("")); String meta = leer(z, "pack.mcmeta");
            if (meta != null) { Matcher m = Pattern.compile("\"directory\"\\s*:\\s*\"([^\"]+)\"").matcher(meta); while (m.find()) capas.add(0, m.group(1) + "/"); } // las capas de versiones nuevas van primero
            return new Formulas("player.jem", n -> { for (String c : capas) { String t = leer(z, c + LUGAR + n); if (t != null) return t; } return null; });
        }
    }
    private static String leer(ZipFile z, String n) throws IOException {
        ZipEntry e = z.getEntry(n); if (e == null || e.getSize() > 4_000_000) return null; try (InputStream i = z.getInputStream(e)) { return new String(i.readNBytes(4_000_000), StandardCharsets.UTF_8); }
    }

    // ---- lo que recuerda de cada jugador
    private Formulas f; private double[] v; private int[][] parte; private int[] raiz; private java.util.Map<String, Integer> sitio;
    private double pos, rapidez, giro, giroAntes, cuadro, edad; private final int semilla = System.identityHashCode(this);
    private final Giro r = new Giro(), t = new Giro(), pecho = new Giro(), x = new Giro(), vuelta = new Giro(); private final float[] p = new float[3], a = new float[3], n = new float[3];
    private final Cuadro listo = new Cuadro();

    private void pon(String k, double q) { v[sitio.computeIfAbsent(k, f::lugar)] = q; }
    private void pon(String k, boolean q) { pon(k, q ? 1 : 0); }

    /** Calcula el cuadro y lo deja en o. mira: hacia donde va a mirar la cabeza segun el esqueleto. */
    public boolean calcular(Datos d, float dt, float miraX, float miraY, Cuadro o) {
        Formulas g = actual; if (g == null) { f = null; return false; }
        if (f != g) {
            f = g; sitio = new java.util.HashMap<>(); pos = rapidez = cuadro = edad = 0; giro = giroAntes = d.cuerpo; parte = new int[6][6]; raiz = new int[6];
            for (int i = 0; i < 6; i++) { raiz[i] = f.lugar("root." + EJES[i]); for (int k = 0; k < 6; k++) parte[i][k] = f.lugar(PARTES[i] + "." + EJES[k]); }
            v = new double[f.cuantos() + 80]; correr(d, 1e-3F); armar(d, miraX, miraY);
        }
        if (dt > 0) { correr(d, dt); armar(d, miraX, miraY); }
        System.arraycopy(listo.v, 0, o.v, 0, TOTAL); return true;
    }

    private void correr(Datos d, float dt) {
        double l = Math.sqrt(d.adelante * d.adelante + d.derecha * d.derecha), g = (d.cuerpo - giroAntes) % 360; if (d.quieto) l = 0; if (g > 180) g -= 360; else if (g < -180) g += 360; giroAntes = d.cuerpo; giro += g; edad += dt;
        // lo mismo que lleva el juego para mover las piernas
        rapidez = Giro.seguir((float) rapidez, (float) Math.min(1, l * 4), .4F, dt); if (rapidez < 1e-4) rapidez = 0; pos += rapidez * dt;
        double mx = Math.toRadians(d.miraX), my = Math.toRadians(d.miraY), ag = d.agachado ? 1 : 0; boolean agua = d.agua, nadando = d.nada > .5F && agua, gatea = d.nada > .5F && !agua, sube = d.vy > .02F && (!d.piso || agua);
        pon("limb_swing", pos); pon("limb_speed", rapidez); pon("age", edad + 20); pon("frame_time", Math.min(.1, dt / 20)); pon("frame_counter", ++cuadro); pon("is_paused", false); pon("id", semilla); pon("rule_index", d.pared);
        pon("head_pitch", d.miraX); pon("head_yaw", d.miraY); pon("rot_x", mx); pon("rot_y", Math.toRadians(giro)); pon("pos_y", d.alto);
        pon("move_forward", l < 5e-3 ? 0 : d.adelante / l); pon("move_strafing", l < 5e-3 ? 0 : d.derecha / l);
        pon("is_on_ground", d.piso); pon("is_jumping", sube && !d.vuela && !d.escalera); pon("is_in_water", agua); pon("is_wet", agua); pon("fluid_depth_up", d.hondo); pon("is_in_lava", d.lava); pon("is_swimming", nadando); pon("is_crawling", gatea); pon("is_climbing", d.escalera);
        pon("is_sprinting", d.corre || nadando); pon("is_sneaking", d.agachado); pon("is_riding", d.asiento > 0); pon("is_right_handed", !d.zurdo); pon("is_holding_item_right", d.llenaD); pon("is_holding_item_left", d.llenaI); pon("is_alive", true); pon("vivo.vuela", d.vuela);
        boolean pega = d.golpe > 0; double tuerce = pega ? Math.sin(Math.sqrt(d.golpe) * Math.PI * 2) * .2 * (d.golpeLado == 0 ? 1 : -1) : 0; pon("swing_progress", d.golpe); pon("is_swinging_right_arm", pega && d.golpeLado == 0); pon("is_swinging_left_arm", pega && d.golpeLado == 1);
        // como deja el juego las partes antes de que el paquete las toque
        for (int[] q : parte) for (int k : q) v[k] = 0; for (int k : raiz) v[k] = 0;
        v[parte[0][0]] = Giro.mezcla((float) mx, (float) -Math.PI / 4, agua ? d.nada : 0); v[parte[0][1]] = my; v[parte[0][4]] = 4.2 * ag; v[parte[1][0]] = .5 * ag; v[parte[1][1]] = tuerce; v[parte[1][4]] = 3.2 * ag;
        for (int i = 2; i < 4; i++) { v[parte[i][0]] = .4 * ag; v[parte[i][3]] = i == 2 ? -5 : 5; v[parte[i][4]] = 2 + 3.2 * ag; } for (int i = 4; i < 6; i++) { v[parte[i][3]] = i == 4 ? -1.9 : 1.9; v[parte[i][4]] = 12; }
        f.calcular(v);
    }

    /** Pasa las seis partes sueltas al cuadro, donde todo cuelga de la cadera. */
    private void armar(Datos d, float miraX, float miraY) {
        float[] o = listo.limpiar().v; r.euler((float) v[raiz[0]], (float) v[raiz[1]], (float) v[raiz[2]]); float sube = d.agachado ? Animador.PX / 8 : 0;
        lugar(1); n[0] = p[0]; n[1] = p[1]; n[2] = p[2]; pecho.poner(gira(1)); pecho.angulos(a); o[PP] = a[0] / Giro.RAD; o[PG] = a[1] / Giro.RAD; o[PR] = a[2] / Giro.RAD;
        pecho.girar(0, 12, 0, p); float hx = n[0] + p[0], hy = n[1] + p[1], hz = n[2] + p[2]; o[CX] = hx; o[CY] = hy - 12 + sube; o[CZ] = hz;
        gira(0).angulos(a); o[KP] = cerca(a[0] / Giro.RAD - miraX); o[KG] = cerca(a[1] / Giro.RAD - miraY); o[KR] = a[2] / Giro.RAD;
        for (int l = 0; l < 2; l++) {
            int i = PIERNA + l * POR_PIERNA; float e = l == 0 ? 1 : -1; lugar(4 + l); gira(4 + l).angulos(a); o[i + LP] = a[0] / Giro.RAD; o[i + LG] = a[1] / Giro.RAD * e; o[i + LR] = a[2] / Giro.RAD * e; o[i + LX] = p[0] - hx + 1.9F * e; o[i + LY] = p[1] - hy; o[i + LZ] = p[2] - hz;
            int b = BRAZO + l * POR_BRAZO; lugar(2 + l); vuelta.inverso(pecho); vuelta.girar(p[0] - n[0], p[1] - n[1], p[2] - n[2], p); o[b + HX] = p[0] + 5 * e; o[b + HA] = 2 - p[1]; o[b + HF] = -p[2];
            x.poner(gira(2 + l)); t.por(vuelta, x).angulos(a); o[b + BP] = a[0] / Giro.RAD; o[b + BG] = a[1] / Giro.RAD * e; o[b + BR] = a[2] / Giro.RAD * e; o[b + BM] = (l == 0 ? d.llenaD : d.llenaI) ? 4 : 0;
        }
    }
    private static float cerca(float g) { g %= 360; return g > 180 ? g - 360 : g < -180 ? g + 360 : g; }
    private final Giro propia = new Giro(), total = new Giro();
    private Giro gira(int i) { propia.euler((float) v[parte[i][0]], (float) v[parte[i][1]], (float) v[parte[i][2]]); return total.por(r, propia); }
    private void lugar(int i) { r.girar((float) v[parte[i][3]], (float) v[parte[i][4]], (float) v[parte[i][5]], p); for (int k = 0; k < 3; k++) p[k] += (float) v[raiz[3 + k]]; }
}
