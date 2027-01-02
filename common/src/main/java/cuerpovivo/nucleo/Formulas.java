package cuerpovivo.nucleo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lee y calcula animaciones escritas como formulas en archivos .jem y .jpm (el formato de los paquetes de modelos). No trae ninguna: las pone el paquete que tenga el jugador. */
public final class Formulas {
    interface Nodo { double de(double[] v); }
    interface Archivos { String leer(String nombre) throws java.io.IOException; }
    private static final Pattern LINEA = Pattern.compile("\"model\"\\s*:\\s*\"([^\"]+)\"|\"(\\w+\\.[\\w.]+)\"\\s*:\\s*\"([^\"]*)\"");

    private final Map<String, Integer> lugares = new HashMap<>();
    private final List<Integer> destinos = new ArrayList<>(); private final List<Nodo> cuentas = new ArrayList<>();
    private String s; private int i;
    /** Si mira el golpe del juego, sabe pegar. */
    public final boolean pega;

    public Formulas(String archivo, Archivos a) throws java.io.IOException {
        String t = a.leer(archivo); if (t == null) throw new java.io.IOException("falta " + archivo); juntar(t, a, 0);
        if (cuentas.isEmpty()) throw new java.io.IOException("sin animaciones"); pega = lugares.containsKey("swing_progress");
    }
    private void juntar(String t, Archivos a, int hondo) throws java.io.IOException {
        Matcher m = LINEA.matcher(t);
        while (m.find()) {
            if (m.group(1) != null) { String o = hondo > 3 ? null : a.leer(m.group(1)); if (o != null) juntar(o, a, hondo + 1); continue; }
            s = m.group(3); i = 0; Nodo n = o(); saltar(); if (i < s.length()) throw new java.io.IOException("no se entiende " + m.group(2) + " en " + i);
            destinos.add(lugar(m.group(2))); cuentas.add(n);
        }
    }
    public int lugar(String nombre) { return lugares.computeIfAbsent(nombre, k -> lugares.size()); }
    public int cuantos() { return lugares.size(); }
    /** Calcula todo en orden: cada renglon puede usar lo que dejaron los anteriores, tambien los del cuadro pasado. */
    public void calcular(double[] v) { for (int k = 0; k < cuentas.size(); k++) { double r = cuentas.get(k).de(v); v[destinos.get(k)] = r == r && Math.abs(r) < 1e9 ? r : 0; } }

    // ---- de menor a mayor prioridad: || && comparar sumar multiplicar
    private void saltar() { while (i < s.length() && s.charAt(i) <= ' ') i++; }
    private boolean toma(String t) { saltar(); if (!s.startsWith(t, i)) return false; i += t.length(); return true; }
    private static double si(boolean b) { return b ? 1 : 0; }
    private Nodo o() { Nodo a = y(); while (toma("||")) { Nodo p = a, q = y(); a = v -> si(p.de(v) != 0 || q.de(v) != 0); } return a; }
    private Nodo y() { Nodo a = compara(); while (toma("&&")) { Nodo p = a, q = compara(); a = v -> si(p.de(v) != 0 && q.de(v) != 0); } return a; }
    private Nodo compara() {
        Nodo p = suma();
        if (toma("==")) { Nodo q = suma(); return v -> si(Math.abs(p.de(v) - q.de(v)) < 1e-9); } if (toma("!=")) { Nodo q = suma(); return v -> si(Math.abs(p.de(v) - q.de(v)) >= 1e-9); }
        if (toma("<=")) { Nodo q = suma(); return v -> si(p.de(v) <= q.de(v)); } if (toma(">=")) { Nodo q = suma(); return v -> si(p.de(v) >= q.de(v)); }
        if (toma("<")) { Nodo q = suma(); return v -> si(p.de(v) < q.de(v)); } if (toma(">")) { Nodo q = suma(); return v -> si(p.de(v) > q.de(v)); }
        return p;
    }
    private Nodo suma() { Nodo a = por(); while (true) { Nodo p = a; if (toma("+")) { Nodo q = por(); a = v -> p.de(v) + q.de(v); } else if (toma("-")) { Nodo q = por(); a = v -> p.de(v) - q.de(v); } else return a; } }
    private Nodo por() {
        Nodo a = solo();
        while (true) { Nodo p = a; if (toma("*")) { Nodo q = solo(); a = v -> { double x = p.de(v); return x == 0 ? 0 : x * q.de(v); }; } else if (toma("/")) { Nodo q = solo(); a = v -> p.de(v) / q.de(v); } else if (toma("%")) { Nodo q = solo(); a = v -> p.de(v) % q.de(v); } else return a; }
    }
    private Nodo solo() {
        if (toma("-")) { Nodo p = solo(); return v -> -p.de(v); } if (toma("+")) return solo(); saltar();
        if (i < s.length() && s.charAt(i) == '!') { i++; Nodo p = solo(); return v -> si(p.de(v) == 0); }
        if (toma("(")) { Nodo p = o(); cierra(); return p; }
        int a = i; while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '_' || s.charAt(i) == '.')) i++;
        if (a == i) throw new IllegalArgumentException("formula cortada en " + a + ": " + s);
        String n = s.substring(a, i); if (Character.isDigit(n.charAt(0)) || n.charAt(0) == '.') { double d = Double.parseDouble(n); return v -> d; }
        if (toma("(")) { if (n.equals("nbt")) return datos(); List<Nodo> l = new ArrayList<>(); if (!toma(")")) { do l.add(o()); while (toma(",")); cierra(); } return funcion(n, l.toArray(new Nodo[0])); }
        switch (n) { case "pi": return v -> Math.PI; case "true": return v -> 1; case "false": return v -> 0; default: int k = lugar(n); return v -> v[k]; }
    }
    private void cierra() { if (!toma(")")) throw new IllegalArgumentException("falta cerrar en " + i + ": " + s); }
    /** Preguntas sobre los datos guardados del jugador: solo se contesta si vuela. */
    private Nodo datos() {
        int a = i, h = 1; while (i < s.length() && h > 0) { char c = s.charAt(i++); if (c == '(') h++; else if (c == ')') h--; }
        String q = s.substring(a, i - 1).replace(" ", ""); if (!q.startsWith("abilities.flying,")) return v -> 0; int k = lugar("vivo.vuela"); double quiere = q.endsWith("1") ? 1 : 0; return v -> si(v[k] == quiere);
    }
    private static double vuelta(double a) { a = (a + Math.PI) % (2 * Math.PI); return a < 0 ? a + Math.PI : a - Math.PI; }
    private static Nodo funcion(String n, Nodo[] l) {
        Nodo a = l.length > 0 ? l[0] : v -> 0, b = l.length > 1 ? l[1] : a, c = l.length > 2 ? l[2] : b;
        return switch (n) {
            case "sin" -> v -> Math.sin(a.de(v)); case "cos" -> v -> Math.cos(a.de(v)); case "tan" -> v -> Math.tan(a.de(v)); case "asin" -> v -> Math.asin(a.de(v)); case "acos" -> v -> Math.acos(a.de(v)); case "atan" -> v -> Math.atan(a.de(v)); case "atan2" -> v -> Math.atan2(a.de(v), b.de(v));
            case "torad" -> v -> Math.toRadians(a.de(v)); case "todeg" -> v -> Math.toDegrees(a.de(v)); case "wraprad" -> v -> vuelta(a.de(v)); case "wrapdeg" -> v -> Math.toDegrees(vuelta(Math.toRadians(a.de(v))));
            case "abs" -> v -> Math.abs(a.de(v)); case "floor" -> v -> Math.floor(a.de(v)); case "ceil" -> v -> Math.ceil(a.de(v)); case "round" -> v -> Math.round(a.de(v)); case "frac" -> v -> { double x = a.de(v); return x - Math.floor(x); }; case "signum" -> v -> Math.signum(a.de(v));
            case "exp" -> v -> Math.exp(a.de(v)); case "log" -> v -> Math.log(a.de(v)); case "sqrt" -> v -> Math.sqrt(Math.max(0, a.de(v))); case "pow" -> v -> Math.pow(a.de(v), b.de(v)); case "fmod" -> v -> { double y = b.de(v), x = a.de(v) % y; return x < 0 ? x + y : x; };
            case "min" -> v -> { double r = a.de(v); for (int k = 1; k < l.length; k++) r = Math.min(r, l[k].de(v)); return r; }; case "max" -> v -> { double r = a.de(v); for (int k = 1; k < l.length; k++) r = Math.max(r, l[k].de(v)); return r; };
            case "clamp" -> v -> Math.max(b.de(v), Math.min(c.de(v), a.de(v))); case "lerp" -> v -> { double p = b.de(v); return p + (c.de(v) - p) * a.de(v); };
            case "between" -> v -> { double x = a.de(v); return si(x >= b.de(v) && x <= c.de(v)); }; case "equals" -> v -> si(Math.abs(a.de(v) - b.de(v)) <= (l.length > 2 ? c.de(v) : 1e-9));
            case "in" -> v -> { double x = a.de(v); for (int k = 1; k < l.length; k++) if (Math.abs(x - l[k].de(v)) < 1e-9) return 1; return 0; };
            case "if" -> v -> { int k = 0; for (; k + 1 < l.length; k += 2) if (l[k].de(v) != 0) return l[k + 1].de(v); return k < l.length ? l[k].de(v) : 0; };
            case "random" -> v -> { long x = Double.doubleToLongBits(a.de(v)) * 0x9E3779B97F4A7C15L; x ^= x >>> 32; return (x * 0xD6E8FEB86659FD93L >>> 11) / (double) (1L << 53); };
            default -> throw new IllegalArgumentException("funcion desconocida: " + n);
        };
    }
}
