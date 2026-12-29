package ajedrez.client;

import ajedrez.*;
import ajedrez.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Que esta mirando el jugador sobre el tablero, y que hacen los clics. */
public final class AjedrezClient {
    private static final double ALCANCE = 6.5; /** Muestra a donde puede ir la pieza elegida. */ public static boolean ayudas = true;
    /** casilla: 0 a 63, -1 = el borde, -2 = Pelusa. */ public record Punto(TableroEntity tablero, int casilla, double lejos) { }
    private AjedrezClient() { }
    public static Component texto(String k, Object... a) { return Component.translatable("ajedrez_pelusa." + k, a); }

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return; Punto p = mc.gui.screen() == null ? mirar(mc) : null;
        for (TableroEntity t : mc.level.getEntitiesOfClass(TableroEntity.class, mc.player.getBoundingBox().inflate(16))) { Mirada m = t.mirada; boolean mio = m.miTurno(mc.player); if (!mio) m.elegida = -1; m.mirada = p != null && p.tablero == t && p.casilla >= 0 && mio ? p.casilla : -1; if (mio && ayudas && m.elegida < 0 && m.partida.pos.jaque() && t.esDe(mc.player) && t.tickCount % 50 == 0 && mc.player.distanceToSqr(t) < 64) avisa(mc, "jaque_ayuda"); }
    }
    /** Busca el tablero, la pieza o a Pelusa donde apunta la mira. Nulo si no hay o si un bloque lo tapa. */
    public static Punto mirar(Minecraft mc) {
        LocalPlayer j = mc.player; if (j == null || mc.level == null || j.isSpectator() || j.isPassenger() && false) return null; Vec3 o = j.getEyePosition(), d = j.getViewVector(1); Punto r = null;
        for (TableroEntity t : mc.level.getEntitiesOfClass(TableroEntity.class, j.getBoundingBox().inflate(ALCANCE + 2.6))) { Punto p = mirar(t, o, d); if (p != null && (r == null || p.lejos < r.lejos)) r = p; }
        if (r != null) { HitResult h = mc.level.clip(new net.minecraft.world.level.ClipContext(o, o.add(d.scale(r.lejos)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, j)); if (h.getType() != HitResult.Type.MISS && h.getLocation().distanceTo(o) < r.lejos - .05) return null; }
        return r;
    }
    private static Punto mirar(TableroEntity t, Vec3 o, Vec3 d) {
        double r = -(t.lado() * Math.PI / 2 + (t.negras() ? Math.PI : 0)), s = Math.sin(r), k = Math.cos(r), ax = o.x - t.getX(), az = o.z - t.getZ(), ox = k * ax + s * az, oy = o.y - t.getY(), oz = -s * ax + k * az, dx = k * d.x + s * d.z, dy = d.y, dz = -s * d.x + k * d.z, mejor = ALCANCE; int c = -9; Posicion q = t.mirada.partida.pos;
        for (int i = 0; i < 64; i++) { if (q.t[i] == 0) continue; double x = Escena.cx(i), z = Escena.cz(i), h = Malla.pieza(q.t[i] & 7, true).alto; AABB b = new AABB(x - .085, Escena.ALTO, z - .085, x + .085, Escena.ALTO + h, z + .085); double l = golpe(b, ox, oy, oz, dx, dy, dz); if (l < mejor) { mejor = l; c = i; } }
        if (dy < 0) { double l = (Escena.ALTO - oy) / dy; int i = l > 0 && l < ALCANCE ? Escena.casilla(ox + dx * l, oz + dz * l) : -1;
            // con una pieza elegida, una pieza alta que esta adelante no tapa la casilla a la que se quiere ir
            int e = t.mirada.elegida; boolean tapa = i >= 0 && c >= 0 && i != c && e >= 0 && t.mirada.partida.buscar(e, i, 0) != 0 && t.mirada.partida.buscar(e, c, 0) == 0 && oy + dy * mejor > Escena.ALTO + .12; if (i >= 0 && (l < mejor || tapa)) { mejor = l; c = i; } }
        double l = golpe(new AABB(-1.5, 0, -1.5, 1.5, Escena.ALTO - .01, 1.5), ox, oy, oz, dx, dy, dz); if (l < mejor - .02) { mejor = l; c = -1; }
        double g = t.negras() ? 1 : -1, z = g * TableroEntity.PELUSA; double alto = t.mirada.echada ? .95 : 1.45; l = golpe(new AABB(-.36, 0, z - .42, .36, alto, z + .36), ox, oy, oz, dx, dy, dz); if (l < mejor) { mejor = l; c = -2; } return c == -9 ? null : new Punto(t, c, mejor);
    }
    private static double golpe(AABB b, double ox, double oy, double oz, double dx, double dy, double dz) { if (b.contains(ox, oy, oz)) return 0; var v = b.clip(new Vec3(ox, oy, oz), new Vec3(ox + dx * ALCANCE, oy + dy * ALCANCE, oz + dz * ALCANCE)); return v.isEmpty() ? 99 : v.get().distanceTo(new Vec3(ox, oy, oz)); }

    private static void mandar(TableroEntity t, int que, int a, int b) { Ajedrez.alServidor.accept(new Accion(t.getId(), que, a, b)); }
    /** Clic derecho. Verdadero si era para el tablero. */
    public static boolean usar(Minecraft mc) {
        Punto p = mirar(mc); if (p == null) return false; TableroEntity t = p.tablero; Mirada m = t.mirada; mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getInteractAnimation(), false);
        if (p.casilla == -2 && mc.player.isShiftKeyDown()) { mandar(t, Accion.ACARICIAR, 0, 0); return true; } if (p.casilla == -2 || !t.jugando() || mc.player.isShiftKeyDown()) { mc.gui.setScreen(new PelusaScreen(t)); return true; }
        if (!t.esDe(mc.player)) { avisa(mc, "no.ajena"); return true; } if (!m.miTurno(mc.player)) { avisa(mc, "turno_pelusa"); return true; } if (p.casilla < 0) { m.elegida = -1; return true; }
        int q = m.partida.pos.t[p.casilla]; if (m.elegida >= 0 && m.elegida != p.casilla) {
            int j = m.partida.buscar(m.elegida, p.casilla, 0); if (j != 0) { if (m.partida.corona(m.elegida, p.casilla)) mc.gui.setScreen(new CoronaScreen(t, m.elegida, p.casilla)); else { mandar(t, Accion.MOVER, j, 0); m.elegida = -1; } return true; } }
        if (q != 0 && q >= 8 == t.negras()) { if (m.elegida == p.casilla) m.elegida = -1; else { m.elegida = p.casilla; boolean hay = false; for (int j : m.partida.legales()) hay |= Posicion.desde(j) == p.casilla; if (!hay) avisa(mc, m.partida.pos.jaque() ? "no.jaque" : "no.quieta"); else if (ayudas) avisa(mc, m.riesgo() != 0 ? "mueve_ojo." + (q & 7) : "mueve." + (q & 7)); } }
        else { if (m.elegida >= 0) avisa(mc, m.partida.pos.jaque() ? "no.jaque" : "no.jugada"); m.elegida = -1; } return true;
    }
    static void corona(TableroEntity t, int a, int b, int pieza) { int j = t.mirada.partida.buscar(a, b, pieza); if (j != 0) mandar(t, Accion.MOVER, j, 0); t.mirada.elegida = -1; }
    static void pedir(TableroEntity t, int que, int a, int b) { mandar(t, que, a, b); }
    private static void avisa(Minecraft mc, String k) { mc.player.sendOverlayMessage(texto(k)); }
    /** Clic izquierdo sobre el tablero: levantarlo. */
    public static boolean golpear(Minecraft mc) { Punto p = mirar(mc); if (p == null) return false; mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getInteractAnimation(), false); if (p.casilla == -2) return true; if (p.tablero.jugando() && !p.tablero.mirada.partida.jugadas.isEmpty() && !mc.player.isShiftKeyDown()) avisa(mc, "no.guardar"); else mandar(p.tablero, Accion.GUARDAR, 0, 0); return true; }
    public static boolean sobre(Minecraft mc) { return mirar(mc) != null; }
}
