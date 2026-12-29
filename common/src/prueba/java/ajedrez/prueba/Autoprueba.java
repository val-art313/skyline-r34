package ajedrez.prueba;

import ajedrez.*;
import ajedrez.client.*;
import ajedrez.core.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal;
    private static void ok(String q, boolean v) { System.out.println("[Ajedrez] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static TableroEntity srv(Minecraft m) { var l = j(m).level().getEntitiesOfClass(TableroEntity.class, j(m).getBoundingBox().inflate(12)); return l.isEmpty() ? null : l.get(0); }
    private static TableroEntity cli(Minecraft m) { var l = m.level.getEntitiesOfClass(TableroEntity.class, m.player.getBoundingBox().inflate(12)); return l.isEmpty() ? null : l.get(0); }
    private static void mira(Minecraft m, Vec3 v) { Vec3 d = v.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) Math.toDegrees(-Math.atan2(d.y, Math.hypot(d.x, d.z)))); }
    private static void clic(Minecraft m, String c) { TableroEntity e = cli(m); if (e == null) { ok("no hay tablero", false); return; } int k = Posicion.casilla(c); boolean hay = false; int q = e.mirada.partida.pos.t[k]; double a = q == 0 ? 0 : Malla.pieza(q & 7, true).alto; for (double h : new double[]{a * .5, a * .85, 0}) for (double x : new double[]{0, .06, -.06, .12, -.12}) { if (hay) break; mira(m, e.punto(Escena.cx(k) + x, Escena.ALTO + h, Escena.cz(k), e.lado())); var r = AjedrezClient.mirar(m); hay = r != null && r.casilla() == k; } if (!hay) ok("apunta a " + c, false); usar(); }
    private static void usar() { KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "time set 3000"); cmd(m, "gamemode survival @a"); cmd(m, "tp @p 0.5 -60 3.2 180 40"); cmd(m, "give @p ajedrez_pelusa:tablero"); }
            case 100 -> { mira(m, new Vec3(.5, -60, .5)); }
            case 104 -> usar();
            case 120 -> { ok("se apoya", srv(m) != null && cli(m) != null); cmd(m, "tp @p 0.5 -60 2.75 180 30"); }
            case 140 -> clic(m, "d4");
            case 150 -> { boolean hay = false; if (m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof AbstractButton b && b.getMessage().getString().equals(AjedrezClient.texto("nivel.2").getString())) { hay = true; b.onPress(null); break; } ok("pregunta la dificultad", hay); }
            case 170 -> { ok("arranca", srv(m).jugando() && srv(m).nivel() == 2); clic(m, "e2"); }
            case 174 -> clic(m, "e4");
            case 184 -> ok("juega e4", srv(m).texto().startsWith("e2e4"));
            case 290 -> { ok("Pelusa contesta", srv(m).partida().jugadas.size() == 2 && cli(m).mirada.partida.jugadas.size() == 2); clic(m, "g1"); System.out.println("[Ajedrez] FOTO"); }
            case 340 -> { TableroEntity e = srv(m); m.getSingleplayerServer().execute(() -> e.cargar("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6")); }
            case 370 -> clic(m, "h5");
            case 374 -> clic(m, "f7");
            case 400 -> { ok("mate", srv(m).partida().fin() == Partida.Fin.MATE && !srv(m).jugando()); System.out.println("[Ajedrez] FOTO2"); }
            case 470 -> { System.out.println("[Ajedrez] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
