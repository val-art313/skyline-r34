package ajedrez;

import ajedrez.core.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Lo que el cliente recuerda de un tablero para dibujarlo: la partida ya leida, la animacion y los gestos de Pelusa. */
public final class Mirada {
    private final TableroEntity t; private String leida; public Partida partida = new Partida(); /** Tick de la ultima jugada. */ public float cuando = -200; public int elegida = -1, mirada = -1; private boolean primera = true, dePelusa;
    public String frase = ""; public float fraseDesde = -999; private String ultima = "";
    public float giro, giroO, sube, subeO, contenta, contentaO, triste, tristeO, pata = -1; public boolean echada = true; public float cambio = 99, desde; private int animo;
    private int riesgoDe = -1, riesgoEn = -1; private long riesgo;
    /** Casillas donde te comerian la pieza elegida; se calcula una vez por pieza. */
    public long riesgo() { if (elegida < 0) { riesgoDe = -1; return 0; } if (riesgoDe != elegida || riesgoEn != partida.jugadas.size()) { riesgoDe = elegida; riesgoEn = partida.jugadas.size(); riesgo = 0; for (int j : partida.legales()) if (Posicion.desde(j) == elegida && partida.riesgosa(j)) riesgo |= 1L << Posicion.hasta(j); } return riesgo; }
    public int consejo() { String s = t.consejo(); return s.length() < 4 ? 0 : partida.buscar(Posicion.casilla(s), Posicion.casilla(s.substring(2)), 0); }
    Mirada(TableroEntity t) { this.t = t; }
    /** Ticks desde que la pieza salio: las de Pelusa esperan a que estire la pata. */ public float vuelo(float pt) { return t.tickCount + pt - cuando - (dePelusa ? 5 : 0); }
    public boolean miTurno(Player p) { return t.jugando() && !partida.termino() && t.esDe(p) && partida.pos.turnoNegro == t.negras(); }

    void tick() {
        String s = t.texto(); if (!s.equals(leida)) {
            Partida n = Partida.leer(s); boolean mas = !primera && n.jugadas.size() == partida.jugadas.size() + 1; if (mas) { cuando = t.tickCount; dePelusa = n.pos.turnoNegro == t.negras(); if (dePelusa) pata = 0; } else if (n.jugadas.size() != partida.jugadas.size()) cuando = -200; if (n.termino() && !primera) animo = 160; partida = n; leida = s; elegida = -1; }
        String f = t.frase(); if (!f.equals(ultima)) { ultima = f; int k = f.indexOf('|'); if (k > 0 && !primera) { frase = f.substring(k + 1); fraseDesde = t.tickCount; if (frase.startsWith("mimo")) animo = 60; } } primera = false; if (animo > 0) animo--;
        boolean e = !t.jugando() && t.tickCount - fraseDesde > 240; if (e != echada && (cambio > 12 || t.tickCount < 3)) { cambio = 0; desde = t.tickCount; if (t.tickCount < 3) { echada = e; cambio = 99; } } if (cambio < 90) { if (cambio == 5) echada = e; cambio++; }
        if (pata >= 0) { pata += 1 / 18F; if (pata > 1) pata = -1; }
        // hacia donde mira: la casilla que importa, o al jugador
        Player p = t.level().getNearestPlayer(t, 9); boolean fin = partida.termino() && animo > 0; boolean gano = partida.gano() >= 0 && partida.gano() == 1 != t.negras(), perdio = partida.gano() >= 0 && !gano; double x = 0, y = .4, z = 0; boolean aJugador = p != null && (!t.jugando() || fin || t.tickCount - fraseDesde < 50 || t.tickCount / 90 % 3 == 2 && !t.piensa());
        if (aJugador) { Vec3 o = p.getEyePosition(); double r = -t.lado() * Math.PI / 2, a = o.x - t.getX(), b = o.z - t.getZ(), k = Math.cos(r), q = Math.sin(r); x = k * a + q * b; z = -q * a + k * b; y = o.y - t.getY(); }
        else if (t.jugando()) { int c = -1; if (t.piensa()) c = (int) (Math.abs(Math.sin(t.tickCount / 16 * 7.31)) * 63.9); else if (mirada >= 0) c = mirada; else if (!partida.jugadas.isEmpty()) c = Posicion.hasta(partida.jugadas.get(partida.jugadas.size() - 1)); if (c >= 0) { double g = t.negras() ? -1 : 1; x = Escena.cx(c) * g; z = Escena.cz(c) * g; } }
        double h = echada ? .75 : 1.15, dz = z + TableroEntity.PELUSA, l = Math.hypot(x, dz); float g = (float) Math.atan2(x, Math.max(.2, dz)), u = (float) Math.atan2(y - h, l); giroO = giro; subeO = sube; giro += (g - giro) * .16F; sube += (u - sube) * .16F;
        contentaO = contenta; tristeO = triste; contenta = Mth.approach(contenta, animo > 0 && (!partida.termino() || gano || t.frase().contains("mimo")) ? 1 : 0, .08F); triste = Mth.approach(triste, fin && perdio && !t.frase().contains("mimo") ? 1 : 0, .06F);
    }
    public Gata.Animo animo(float pt) {
        Gata.Animo a = new Gata.Animo(); a.edad = t.tickCount + pt + (t.getId() & 63) * 17; a.giro = Mth.lerp(pt, giroO, giro); a.sube = Mth.lerp(pt, subeO, sube); a.contenta = Mth.lerp(pt, contentaO, contenta); a.triste = Mth.lerp(pt, tristeO, triste); a.echada = echada; a.piensa = t.piensa(); a.pata = pata < 0 ? -1 : Math.min(1, pata + pt / 18); float h = t.tickCount + pt - fraseDesde; a.habla = h < 34 ? Math.min(1, (34 - h) / 8) : 0; return a;
    }
    /** Cuanto se aplasta al pasar de echado a sentado. */ public float aplasta(float pt) { float c = cambio + pt; return c > 10 ? 1 : 1 - .32F * (float) Math.sin(Math.PI * c / 10); }
    public boolean habla() { return !frase.isEmpty() && t.tickCount - fraseDesde < 130; }
}
