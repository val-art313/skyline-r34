package parlante.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lector de JSON minimo: Map, List, String, Double, Boolean o null. */
public final class Json {
    private final String s; private int i, deep;
    private Json(String s) { this.s = s; }

    public static Object leer(String texto) {
        Json j = new Json(texto); j.blancos(); Object o = j.valor(); return o;
    }
    @SuppressWarnings("unchecked") public static Map<String, Object> mapa(Object o) { return o instanceof Map ? (Map<String, Object>) o : Map.of(); }
    @SuppressWarnings("unchecked") public static List<Object> lista(Object o) { return o instanceof List ? (List<Object>) o : List.of(); }
    public static String texto(Object o) { return o instanceof String t ? t : null; }
    public static double numero(Object o, double si) { return o instanceof Double d ? d : si; }

    private RuntimeException mal() { return new IllegalArgumentException("JSON invalido en " + i); }
    private void blancos() { while (i < s.length() && s.charAt(i) <= ' ') i++; }
    private char ver() { if (i >= s.length()) throw mal(); return s.charAt(i); }

    private Object valor() {
        if (++deep > 200) throw mal();
        try {
            char c = ver();
            if (c == '{') {
                Map<String, Object> m = new LinkedHashMap<>(); i++; blancos();
                if (ver() == '}') { i++; return m; }
                while (true) {
                    blancos(); if (ver() != '"') throw mal(); String k = cadena(); blancos(); if (ver() != ':') throw mal(); i++; blancos(); m.put(k, valor()); blancos();
                    char d = ver(); i++; if (d == '}') return m; if (d != ',') throw mal();
                }
            }
            if (c == '[') {
                List<Object> l = new ArrayList<>(); i++; blancos();
                if (ver() == ']') { i++; return l; }
                while (true) { blancos(); l.add(valor()); blancos(); char d = ver(); i++; if (d == ']') return l; if (d != ',') throw mal(); }
            }
            if (c == '"') return cadena();
            if (s.startsWith("true", i)) { i += 4; return true; }
            if (s.startsWith("false", i)) { i += 5; return false; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            int a = i; while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            if (a == i) throw mal(); return Double.valueOf(s.substring(a, i));
        } finally { deep--; }
    }
    private String cadena() {
        StringBuilder b = new StringBuilder(); i++;
        while (true) {
            char c = ver(); i++;
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            char e = ver(); i++;
            switch (e) {
                case 'n' -> b.append('\n'); case 't' -> b.append('\t'); case 'r' -> b.append('\r'); case 'b' -> b.append('\b'); case 'f' -> b.append('\f');
                case 'u' -> { if (i + 4 > s.length()) throw mal(); b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                default -> b.append(e);
            }
        }
    }
}
