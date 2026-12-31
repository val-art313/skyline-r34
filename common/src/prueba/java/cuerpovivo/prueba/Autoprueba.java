package cuerpovivo.prueba;

import cuerpovivo.cliente.*;
import cuerpovivo.nucleo.Datos;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Husk;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal, veces; private static float quito; private static boolean colgo, acepto; private static double alto = -99;
    private static void ok(String que, boolean v) { System.out.println("[Vivo] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static void golpe(Minecraft m) {
        IntegratedServer v = m.getSingleplayerServer();
        v.execute(() -> { ServerPlayer p = v.getPlayerList().getPlayers().get(0); p.setHealth(20); Husk z = new Husk(EntityTypes.HUSK, v.overworld()); double r = Math.toRadians(p.getYRot()); z.setPos(p.getX() - Math.sin(r) * 2, p.getY(), p.getZ() + Math.cos(r) * 2); p.hurtServer(v.overworld(), v.overworld().damageSources().mobAttack(z), 8); quito = 20 - p.getHealth(); });
    }
    public static void tick(Minecraft m) {
        if (!acepto && m.level == null && m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof net.minecraft.client.gui.components.AbstractButton q && q.getMessage().getString().startsWith("I Know")) { acepto = true; q.onPress(null); return; }
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return;
        t++; if (Trepar.estado == Datos.CUELGA) colgo = true; if (m.player.onGround()) alto = Math.max(alto, m.player.getY());
        if (t >= 196 && t < 232) System.out.println("[Sube] " + t + " e" + Trepar.estado + " y" + m.player.getY() + " z" + m.player.getZ() + " piso " + m.player.onGround() + " v" + m.player.getDeltaMovement() + " w" + Trepar.frenaW);
        switch (t) {
            case 60 -> { for (String s : new String[]{"difficulty normal", "gamemode survival @a", "tp @p 0.5 -60 0.5 0 5", "time set 2500", "fill -2 -60 12 2 -58 16 stone_bricks"}) cmd(m, s); m.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 100 -> { ok("anima el cuerpo", Dibujo.veces > 0); m.options.keyUp.setDown(true); m.options.keySprint.setDown(true); }
            case 118 -> System.out.println("[Vivo] FOTO");
            case 150 -> m.options.keyJump.setDown(true);
            case 194 -> { ok("se queda colgado y no sube solo", Trepar.estado == Datos.CUELGA && alto < -57.5); m.options.keyJump.setDown(false); }
            case 197 -> m.options.keyJump.setDown(true);
            case 199 -> m.options.keyJump.setDown(false);
            case 230 -> { ok("arriba se queda en el bloque, z " + m.player.getZ(), m.player.onGround() && m.player.getZ() < 13);  m.options.keyUp.setDown(false); m.options.keySprint.setDown(false); m.options.keyJump.setDown(false); ok("se colgo del borde", colgo); ok("trepo", alto > -57.1); golpe(m); }
            case 236 -> ok("sin cubrirse duele " + quito, quito > 5);
            case 270 -> Cliente.cubrirse.setDown(true);
            case 290 -> { ok("se cubre", Cliente.cubierto()); golpe(m); }
            case 296 -> { ok("cubierto duele la mitad: " + quito, quito > 2.5 && quito < 4.5); ok("llega el aviso del servidor", Cliente.avisos > 0); Cliente.cubrirse.setDown(false); m.options.setCameraType(CameraType.FIRST_PERSON); veces = Primera.veces; }
            case 310 -> { m.player.setXRot(65); m.player.setYRot(0); }
            case 325 -> { ok("dibuja el cuerpo en primera persona", Primera.veces > veces); ok("los brazos van en el cuerpo", Primera.brazos()); System.out.println("[Vivo] FOTO2"); }
            case 380 -> { ok("sigue vivo", m.player.isAlive()); System.out.println("[Vivo] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
