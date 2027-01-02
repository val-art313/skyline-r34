package novia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Lo que dice. Se puede cambiar sin tocar el mod: config/agostina_frases.txt. */
public final class Frases {
    public enum De { SALUDO, CHARLA, LINDO, RECUERDO, ABRAZO, BESO, FLOR, SIN_FLOR, DA_FLOR, BAILE, ROPA0, ROPA1, ROPA2, ROPA3, ROPA4, ROPA5, TE_ESPERA, TE_SIGUE, MANO, SUELTA, DIA, NOCHE, LLUVIA, ATARDECER, HERIDO, VUELVE, GOLPE, NETHER, END, SIN_LUGAR, TODO_EL_AMOR }
    private static Map<De, List<String>> propias; /** La carpeta del juego. Lo completa el lado del jugador. */ public static Path carpeta;
    private Frases() { }
    /** Lineas "[seccion]" y una frase por linea; lo que empieza con # no cuenta. */
    public static Map<De, List<String>> leer(String t) {
        Map<De, List<String>> m = new EnumMap<>(De.class); De d = null; if (t.startsWith("\uFEFF")) t = t.substring(1);
        for (String l : t.split("\\R")) {
            l = l.trim(); if (l.isEmpty() || l.startsWith("#")) continue;
            if (l.startsWith("[") && l.endsWith("]")) { d = null; for (De x : De.values()) if (x.name().equalsIgnoreCase(l.substring(1, l.length() - 1).trim())) d = x; continue; }
            if (d != null) m.computeIfAbsent(d, k -> new ArrayList<>()).add(l.length() > 220 ? l.substring(0, 220) : l);
        }
        return m;
    }
    private static String deFabrica() throws IOException { try (InputStream e = Frases.class.getResourceAsStream("/assets/agostina/frases.txt")) { if (e == null) throw new IOException("frases.txt"); return new String(e.readAllBytes(), StandardCharsets.UTF_8); } }
    /** Vuelve a leer el archivo: se llama al entrar a un mundo. Lo que falte sale de las frases del mod. */
    public static void cargar() {
        try {
            String f = deFabrica(); Map<De, List<String>> m = leer(f);
            if (carpeta != null) try { Path p = carpeta.resolve("config").resolve("agostina_frases.txt"); if (Files.notExists(p)) { Files.createDirectories(p.getParent()); Files.writeString(p, f); } else m.putAll(leer(texto(Files.readAllBytes(p)))); } catch (IOException x) { System.err.println("[Agostina] no se pudo usar agostina_frases.txt: " + x); }
            propias = m;
        } catch (IOException x) { throw new IllegalStateException("faltan las frases", x); }
    }
    /** El Bloc de notas viejo no guarda en UTF-8: si no lo es, se lee igual. */
    private static String texto(byte[] b) { String s = new String(b, StandardCharsets.UTF_8); return s.indexOf('\uFFFD') < 0 ? s : new String(b, StandardCharsets.ISO_8859_1); }
    public static String decir(De d, int n) { if (propias == null) cargar(); List<String> l = propias.get(d); return l == null || l.isEmpty() ? "..." : l.get(Math.floorMod(n, l.size())); }
}
