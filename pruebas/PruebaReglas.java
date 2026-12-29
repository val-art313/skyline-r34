import ajedrez.core.*;
import java.util.*;
/** Reglas contra numeros conocidos, finales de partida y el bot contra si mismo. */
public class PruebaReglas {
    static int mal; static void ok(String q, boolean v) { System.out.println((v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    static void perft(String n, String f, long... r) { for (int d = 1; d <= r.length; d++) { long x = new Posicion(f).contar(d); ok(n + " profundidad " + d + ": " + x, x == r[d - 1]); } }
    static Partida g(String s) { return Partida.leer(s); }
    public static void main(String[] a) {
        perft("inicio", "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", 20, 400, 8902, 197281, 4865609);
        perft("kiwipete", "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", 48, 2039, 97862, 4085603);
        perft("tercera", "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", 14, 191, 2812, 43238, 674624);
        perft("cuarta", "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1", 6, 264, 9467, 422333);
        perft("quinta", "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8", 44, 1486, 62379, 2103487);
        perft("sexta", "r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w - - 0 10", 46, 2079, 89890, 3894594);
        Partida p = g("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6 h5f7"); ok("mate del pastor " + p.notas, p.fin() == Partida.Fin.MATE && p.gano() == 0 && p.notas.get(6).equals("Dxf7#"));
        ok("mate del loco", g("f2f3 e7e5 g2g4 d8h4").gano() == 1);
        p = g("e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 h2h4 a6h6 a5c7 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6"); ok("ahogado", p.fin() == Partida.Fin.AHOGADO && p.gano() == -1);
        p = g("g1f3 g8f6 f3g1 f6g8 g1f3 g8f6 f3g1"); ok("todavia no se repite", p.reclamo() == null); p.jugar(p.buscar(Posicion.casilla("f6"), Posicion.casilla("g8"), 0)); ok("triple repeticion se puede reclamar", p.reclamo() == Partida.Fin.REPETICION && !p.termino()); String s = p.texto(); ok("se guarda igual", g(s).texto().equals(s)); ok("reclamo", p.reclamar() && g(p.texto()).fin() == Partida.Fin.REPETICION);
        p = g("g1f3 g8f6 f3g1 f6g8 g1f3 g8f6 f3g1 f6g8 g1f3 g8f6 f3g1 f6g8 g1f3 g8f6 f3g1 f6g8"); ok("quinta repeticion termina sola", p.fin() == Partida.Fin.REPETICION5);
        p = g("e2e4 a7a6 e4e5 d7d5"); int j = p.buscar(Posicion.casilla("e5"), Posicion.casilla("d6"), 0); ok("al paso", j != 0 && Posicion.marca(j) == Posicion.AL_PASO); Partida q = g("e2e4 a7a6 e4e5 d7d5 a2a3 a6a5"); ok("al paso solo en el momento", q.buscar(Posicion.casilla("e5"), Posicion.casilla("d6"), 0) == 0);
        ok("no enroca pasando por jaque", new Partida().legales().length == 20 && Arrays.stream(new Posicion("4k3/8/8/8/8/5r2/8/4K2R w K - 0 1").legales()).noneMatch(x -> Posicion.marca(x) == Posicion.ENROQUE)); ok("enroca", Arrays.stream(new Posicion("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1").legales()).filter(x -> Posicion.marca(x) == Posicion.ENROQUE).count() == 2); ok("largo con b1 atacada si", Arrays.stream(new Posicion("4k3/8/8/8/8/1r6/8/R3K3 w Q - 0 1").legales()).anyMatch(x -> Posicion.marca(x) == Posicion.ENROQUE));
        ok("sin material", new Posicion("4k3/8/8/8/8/8/8/4K1N1 w - - 0 1").sinMaterial() && new Posicion("4kb2/8/8/8/8/8/8/2B1K3 w - - 0 1").sinMaterial() && !new Posicion("4k3/8/8/8/8/8/P7/4K3 w - - 0 1").sinMaterial() && !new Posicion("2b1k3/8/8/8/8/8/8/2B1K3 w - - 0 1").sinMaterial());
        System.out.println(g("e2e4 e7e5 g1f3 b8c6 f1b5 a7a6 b5c6 d7c6 e1g1 g8f6 f3e5 d8d4 d1f3 d4e5").notas);
        // el bot
        ok("ve el mate en 1", mateEn("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6", 1) && mateEn("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6", 2));
        p = g("e2e4 e7e5 g1f3 b8c6"); ok("avisa jugadas peligrosas", p.riesgosa(p.buscar(Posicion.casilla("f3"), Posicion.casilla("e5"), 0)) && !p.riesgosa(p.buscar(Posicion.casilla("f1"), Posicion.casilla("c4"), 0))); ok("deshace", p.sin(2).texto().equals("e2e4 e7e5")); ok("aconseja el mate", Partida.codigo(new Motor(1).consejo(g("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6"))).equals("h5f7"));
        Motor m = new Motor(5); p = g("e2e4 e7e5 g1f3 b8c6 f1c4 g8f6 f3g5 d7d5 e4d5 f6d5 g5f7"); long t = System.nanoTime(); j = m.pensar(p, 2); System.out.println("dificil: " + Partida.codigo(j) + " prof " + m.profundidad + " nodos " + m.nodos() + " puntos " + m.puntos + " en " + (System.nanoTime() - t) / 1000000 + " ms"); ok("come el caballo", Partida.codigo(j).equals("e8f7"));
        if (a.length == 0) { System.out.println("fallas: " + mal); System.exit(mal); }
        int n = Integer.parseInt(a[0]); torneo(1, 0, n, 0); torneo(2, 1, n, 250); System.out.println("fallas: " + mal);
    }
    static boolean mateEn(String s, int nivel) { Partida p = g(s); return p.jugar(new Motor(3).pensar(p, nivel)) && p.fin() == Partida.Fin.MATE; }
    static void torneo(int x, int y, int n, int ms) {
        int[] r = new int[3]; Map<String, Integer> como = new TreeMap<>(); long peor = 0; int plies = 0;
        for (int k = 0; k < n; k++) { Partida p = new Partida(); Motor a = new Motor(k), b = new Motor(k + 999); boolean xb = k % 2 == 0; while (!p.termino()) { boolean toca = p.pos.turnoNegro != xb; long t = System.nanoTime(); int niv = toca ? x : y, j = (toca ? a : b).pensar(p, niv, niv == 2 ? ms : 4000); peor = Math.max(peor, niv < 2 ? System.nanoTime() - t : 0); if (!p.jugar(j)) { ok("jugada prohibida " + p.texto() + " / " + Partida.codigo(j), false); break; } plies++; if (p.jugadas.size() % 40 == 0 && !g(p.texto()).pos.fen().equals(p.pos.fen())) ok("no se guarda bien", false); }
            como.merge(p.fin().name(), 1, Integer::sum); if (p.gano() < 0) r[1]++; else if ((p.gano() == 0) == xb) r[0]++; else r[2]++; }
        System.out.println("nivel " + x + " contra " + y + ": gana " + r[0] + ", tablas " + r[1] + ", pierde " + r[2] + " " + como + " jugadas " + plies + " peor tiempo " + peor / 1000000 + " ms"); ok("el nivel mas alto gana mas", r[0] > r[2] * 2);
    }
}
