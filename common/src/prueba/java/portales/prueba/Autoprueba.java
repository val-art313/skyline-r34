package portales.prueba;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import portales.*;
import portales.client.*;

/** Prueba corta para NeoForge y Forge: usa el anillo en un mundo de verdad y escribe en el registro como fue. No va en el mod. */
public final class Autoprueba {
    private static int t, bad;
    private static void ok(String what, boolean v) { System.out.println("[Portales] " + (v ? "BIEN  " : "MAL   ") + what); if (!v) bad++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 4 0 0"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2000"); cmd(m, "give @p portales_arcanos:anillo_arcano"); cmd(m, "fill -7 -60 9 7 -55 9 stone_bricks"); }
            case 100 -> { ok("tiene el anillo", m.player.getMainHandItem().is(Portales.ring.get())); m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND); }
            case 125 -> { ok("salio del cuerpo", PortalesClient.state.active() && m.player.isSpectator()); cmd(m, "tp @p 0.5 -60 6.5 0 0"); }
            case 135 -> Portales.toServer.accept(new Mensajes.Accion(0));
            case 150 -> { ok("primer portal", PortalesClient.state.stage() == 1); cmd(m, "tp @p 2000.5 -60 -9 0 0"); }
            case 210 -> { cmd(m, "fill 1996 -61 2 2004 -61 9 gold_block"); cmd(m, "fill 1997 -60 8 2003 -58 8 purpur_block"); cmd(m, "summon sheep 2001 -60 5 {NoAI:1b,Color:10b}"); }
            case 240 -> Portales.toServer.accept(new Mensajes.Accion(0));
            case 300 -> { ok("volvio al cuerpo", !m.player.isSpectator() && m.player.getX() < 100); cmd(m, "tp @p 0.5 -60 5 0 0"); }
            case 320 -> { int id = -1; for (var e : m.level.entitiesForRendering()) if (e instanceof PortalEntity) id = e.getId(); ok("llego la vista", PortalesClient.ready(id)); ok("se dibuja el otro lado (" + PortalRenderer.lastQuads + " caras)", PortalRenderer.lastQuads > 50); System.out.println("[Portales] FOTO"); }
            case 380 -> m.options.keyUp.setDown(true);
            case 410 -> { m.options.keyUp.setDown(false); ok("cruzo caminando", m.player.getX() > 1000); System.out.println("[Portales] FOTO2"); }
            case 450 -> { System.out.println("[Portales] TERMINO con " + bad + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
