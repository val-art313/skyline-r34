package movi.prueba;

import movi.client.*;
import movi.core.Animo;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static float antes; private static boolean colgo; private static double alto = -99;
    private static void ok(String que, boolean v) { System.out.println("[Movi] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static void golpe(Minecraft m) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> { ServerPlayer p = v.getPlayerList().getPlayers().get(0); p.setHealth(20); var z = new net.minecraft.world.entity.monster.zombie.Husk(net.minecraft.world.entity.EntityTypes.HUSK, v.overworld()); double r = Math.toRadians(p.getYRot()); z.setPos(p.getX() - Math.sin(r) * 2, p.getY(), p.getZ() + Math.cos(r) * 2); p.hurtServer(v.overworld(), v.overworld().damageSources().mobAttack(z), 8); antes = 20 - p.getHealth(); }); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++; if (Acrobacia.cuerpo == Animo.CUELGA) colgo = true; if (m.player.onGround()) alto = Math.max(alto, m.player.getY());
        switch (t) {
            case 60 -> { cmd(m, "difficulty normal"); cmd(m, "gamemode survival @a"); cmd(m, "tp @p 0.5 -60 0.5 0 5"); cmd(m, "time set 2500"); cmd(m, "fill -2 -60 12 2 -58 16 stone_bricks"); m.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 100 -> { ok("se dobla el cuerpo", Dibujo.cajas > 0); m.options.keyUp.setDown(true); m.options.keySprint.setDown(true); }
            case 118 -> System.out.println("[Movi] FOTO");
            case 150 -> m.options.keyJump.setDown(true);
            case 230 -> { m.options.keyUp.setDown(false); m.options.keySprint.setDown(false); m.options.keyJump.setDown(false); ok("se colgo del borde", colgo); ok("trepo", alto > -57.1); golpe(m); }
            case 236 -> { ok("sin cubrirse duele " + antes, antes > 5); }
            case 270 -> Cliente.cubrirse.setDown(true);
            case 290 -> { ok("se cubre", Cliente.cubierto()); golpe(m); }
            case 296 -> { ok("cubierto duele la mitad: " + antes, antes > 2.5 && antes < 4.5); ok("llega el aviso del servidor", Cliente.avisos > 0); System.out.println("[Movi] FOTO2"); }
            case 350 -> { ok("sigue vivo", m.player.isAlive()); System.out.println("[Movi] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
