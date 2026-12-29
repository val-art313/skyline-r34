package ajedrez.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Una partida entera: las jugadas en orden y como termina segun el reglamento. */
public final class Partida {
    public enum Fin { SIGUE, MATE, AHOGADO, MATERIAL, REPETICION, REPETICION5, MOV50, MOV75, ACUERDO, ABANDONO }
    public final Posicion pos = new Posicion(); public final List<Integer> jugadas = new ArrayList<>(); public final List<String> notas = new ArrayList<>(); public final List<Integer> comidas = new ArrayList<>();
    private final Map<Long, Integer> veces = new HashMap<>(); private Fin fin = Fin.SIGUE; /** Quien gano: 0 blancas, 1 negras, -1 nadie. */ private int gano = -1; private int[] legales;
    public Partida() { veces.put(pos.claveRepeticion(), 1); legales = pos.legales(); }

    public Fin fin() { return fin; } public int gano() { return gano; } public boolean termino() { return fin != Fin.SIGUE; } public int[] legales() { return termino() ? new int[0] : legales; }
    public int repeticiones() { return veces.getOrDefault(pos.claveRepeticion(), 1); }
    /** Se puede reclamar tablas: la misma posicion por tercera vez, o 50 movimientos de cada uno sin comer ni mover peones. */
    public Fin reclamo() { return termino() ? null : repeticiones() >= 3 ? Fin.REPETICION : pos.reloj >= 100 ? Fin.MOV50 : null; }
    public boolean reclamar() { Fin f = reclamo(); if (f == null) return false; fin = f; return true; }
    public void acuerdo() { if (!termino()) fin = Fin.ACUERDO; }
    public void abandona(boolean negras) { if (!termino()) { fin = Fin.ABANDONO; gano = negras ? 0 : 1; } }

    /** Busca la jugada permitida entre dos casillas; corona = 0 si no importa. Devuelve 0 si no se puede. */
    public int buscar(int desde, int hasta, int corona) { for (int j : legales()) if (Posicion.desde(j) == desde && Posicion.hasta(j) == hasta && (Posicion.corona(j) == corona || corona == 0 && Posicion.corona(j) == Posicion.DAMA)) return j; return 0; }
    public boolean permitida(int j) { for (int k : legales()) if (k == j) return true; return false; }
    public boolean corona(int desde, int hasta) { for (int j : legales()) if (Posicion.desde(j) == desde && Posicion.hasta(j) == hasta && Posicion.corona(j) != 0) return true; return false; }

    public boolean jugar(int j) {
        if (!permitida(j)) return false; String n = nota(j); comidas.add(pos.comida(j)); jugadas.add(j); pos.jugar(j); veces.merge(pos.claveRepeticion(), 1, Integer::sum); legales = pos.legales(); boolean jaque = pos.jaque();
        if (legales.length == 0) { if (jaque) { fin = Fin.MATE; gano = pos.turnoNegro ? 0 : 1; } else fin = Fin.AHOGADO; } else if (pos.sinMaterial()) fin = Fin.MATERIAL; else if (repeticiones() >= 5) fin = Fin.REPETICION5; else if (pos.reloj >= 150) fin = Fin.MOV75;
        notas.add(n + (fin == Fin.MATE ? "#" : jaque ? "+" : "")); return true;
    }
    /** Anotacion en castellano: C = caballo, A = alfil, T = torre, D = dama, R = rey. */
    public static final String LETRAS = " PCATDR";
    private String nota(int j) {
        int a = Posicion.desde(j), b = Posicion.hasta(j), q = pos.t[a] & 7; if (Posicion.marca(j) == Posicion.ENROQUE) return b > a ? "O-O" : "O-O-O"; boolean come = pos.comida(j) != 0;
        if (q == Posicion.PEON) return (come ? (char) ('a' + (a & 7)) + "x" : "") + Posicion.nombre(b) + (Posicion.corona(j) != 0 ? "=" + LETRAS.charAt(Posicion.corona(j)) : "");
        boolean otra = false, col = false, fila = false; for (int k : legales) { int o = Posicion.desde(k); if (o != a && Posicion.hasta(k) == b && pos.t[o] == pos.t[a]) { otra = true; if ((o & 7) == (a & 7)) col = true; if (o >> 3 == a >> 3) fila = true; } }
        String s = Posicion.nombre(a), d = !otra ? "" : !col ? s.substring(0, 1) : !fila ? s.substring(1) : s; return LETRAS.charAt(q) + d + (come ? "x" : "") + Posicion.nombre(b);
    }

    /** La partida como texto: e2e4 e7e5 ... y al final como termino si no fue en el tablero. */
    public String texto() {
        StringBuilder s = new StringBuilder(); for (int j : jugadas) { if (s.length() > 0) s.append(' '); s.append(codigo(j)); }
        String f = switch (fin) { case REPETICION, MOV50 -> "reclamo"; case ACUERDO -> "acuerdo"; case ABANDONO -> gano == 0 ? "abandonan" : "abandonab"; default -> null; }; if (f != null) s.append(s.length() > 0 ? " " : "").append(f); return s.toString();
    }
    public static String codigo(int j) { int c = Posicion.corona(j); return Posicion.nombre(Posicion.desde(j)) + Posicion.nombre(Posicion.hasta(j)) + (c == 0 ? "" : "?pnbrqk".charAt(c)); }
    public static Partida leer(String s) {
        Partida p = new Partida(); for (String k : s.trim().split("\\s+")) { if (k.isEmpty()) continue; switch (k) { case "reclamo" -> p.reclamar(); case "acuerdo" -> p.acuerdo(); case "abandonan" -> p.abandona(true); case "abandonab" -> p.abandona(false);
            default -> { if (k.length() < 4) return p; int j = 0, c = k.length() > 4 ? "?pnbrqk".indexOf(k.charAt(4)) : 0; for (int l : p.legales()) if (Posicion.desde(l) == Posicion.casilla(k) && Posicion.hasta(l) == Posicion.casilla(k.substring(2)) && Posicion.corona(l) == c) j = l; if (j == 0 || !p.jugar(j)) return p; } } }
        return p;
    }
    /** Vuelve atras n jugadas. */ public Partida sin(int n) { Partida p = new Partida(); for (int i = 0; i < jugadas.size() - n; i++) p.jugar(jugadas.get(i)); return p; }
    private static final int[] VALE = {0, 1, 3, 3, 5, 9, 99};
    /** Una jugada en la que te pueden comer la pieza y perdes en el cambio. */
    public boolean riesgosa(int j) {
        Posicion q = new Posicion(pos); int gana = VALE[q.comida(j) & 7]; q.jugar(j); int b = Posicion.hasta(j), v = VALE[q.t[b] & 7]; if (gana >= v) return false;
        for (int c : q.legales()) { if (Posicion.hasta(c) != b) continue; int a = VALE[q.t[Posicion.desde(c)] & 7]; Posicion s = new Posicion(q); s.jugar(c); boolean vuelve = false; for (int k : s.legales()) if (Posicion.hasta(k) == b) { vuelve = true; break; } if (!vuelve || gana + a < v) return true; } return false;
    }
    /** Las posiciones anteriores, para que el bot sepa que repite. */ long[] claves() { long[] r = new long[veces.size()]; int n = 0; for (long k : veces.keySet()) r[n++] = k; return r; }
}
