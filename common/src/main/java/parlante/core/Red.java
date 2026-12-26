package parlante.core;

import java.net.InetAddress;
import java.net.URI;

/** Control de los links: solo http y https, y nada de la red de la casa cuando el link lo puso otro. */
public final class Red {
    private Red() { }
    /** Arregla lo que el jugador pego; null si no es un link. */
    public static String limpiar(String t) {
        if (t == null) return null; t = t.strip(); if (t.isEmpty() || t.length() > 2000) return null;
        for (int i = 0; i < t.length(); i++) if (t.charAt(i) <= ' ' || t.charAt(i) == '"' || t.charAt(i) == 127) return null;
        if (!t.contains("://")) { int b = t.indexOf('/'); String h = b < 0 ? t : t.substring(0, b); if (!h.matches("[\\w.-]+\\.[a-zA-Z]{2,}(:\\d+)?")) return null; t = "https://" + t; }
        String low = t.toLowerCase(java.util.Locale.ROOT); if (!low.startsWith("http://") && !low.startsWith("https://")) return null;
        try { String h = uri(t).getHost(); return h == null || h.isEmpty() ? null : t; } catch (IllegalArgumentException e) { return null; }
    }
    /** Acepta tambien links con letras o signos sin codificar. */
    public static URI uri(String t) {
        try { return URI.create(t); } catch (IllegalArgumentException e) {
            StringBuilder b = new StringBuilder(); for (byte c : t.getBytes(java.nio.charset.StandardCharsets.UTF_8)) { int v = c & 255; if (v <= 32 || v >= 127 || "\"<>\\^`{|}".indexOf(v) >= 0) b.append(String.format("%%%02X", v)); else b.append((char) v); }
            return URI.create(b.toString());
        }
    }
    public static boolean privada(String url) {
        try { for (InetAddress a : InetAddress.getAllByName(uri(url).getHost())) if (privada(a)) return true; return false; } catch (java.io.IOException | RuntimeException e) { return false; } // si no existe, falla despues con su propio aviso
    }
    static boolean privada(InetAddress a) {
        byte[] b = a.getAddress(); return a.isLoopbackAddress() || a.isAnyLocalAddress() || a.isLinkLocalAddress() || a.isSiteLocalAddress() || a.isMulticastAddress() || b.length == 16 && (b[0] & 0xFE) == 0xFC || b.length == 4 && ((b[0] & 255) == 100 && (b[1] & 0xC0) == 64 || b[0] == 0);
    }
}
