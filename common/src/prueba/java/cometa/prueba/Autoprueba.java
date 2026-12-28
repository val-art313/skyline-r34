package cometa.prueba;

import cometa.*;
import cometa.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** Prueba corta para NeoForge y Forge: se sube, vuela, dobla, hace un truco y se baja. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static Vec3 a;
    private static void ok(String que, boolean v) { System.out.println("[Tabla] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++; Tabla v = CometaClient.manejando();
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 0.5 0 5"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2500"); cmd(m, "give @p tabla_cometa:tabla"); }
            case 110 -> { ok("tiene la tabla", m.player.getMainHandItem().is(Cometa.item.get())); m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); }
            case 130 -> System.out.println("[Tabla] FOTO");
            case 170 -> { m.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND); }
            case 200 -> { ok("se sube", v != null); ok("la camara pasa a tercera persona", !m.options.getCameraType().isFirstPerson()); ok("la tabla sale de la mano", !m.player.getMainHandItem().is(Cometa.item.get())); a = m.player.position(); m.options.keyUp.setDown(true); m.options.keySprint.setDown(true); m.options.keyJump.setDown(true); }
            case 215 -> m.options.keyJump.setDown(false);
            case 240 -> { ok("va rapido", v != null && v.vuelo().vel > 1.4); m.options.keyRight.setDown(true); }
            case 252 -> { ok("dibuja la estela", TablaRenderer.caras > 100); System.out.println("[Tabla] FOTO2"); }
            case 270 -> { m.options.keyRight.setDown(false); m.options.keyUp.setDown(false); m.options.keySprint.setDown(false); m.options.keyDown.setDown(true); }
            case 300 -> { m.options.keyDown.setDown(false); ok("se movio", m.player.position().distanceTo(a) > 25); var j = m.getSingleplayerServer().getPlayerList().getPlayers().get(0); ok("el servidor esta de acuerdo", j.position().distanceTo(m.player.position()) < 1); }
            case 310 -> KeyMapping.click(CometaClient.truco.getDefaultKey());
            case 318 -> ok("hace un truco", v != null && CometaClient.dibujo(v).trucoActual() != 0);
            case 350 -> m.options.keyShift.setDown(true);
            case 356 -> m.options.keyShift.setDown(false);
            case 420 -> { ok("se baja con la tabla en la mano", m.player.getVehicle() == null && m.player.getMainHandItem().is(Cometa.item.get())); ok("vuelve la camara", m.options.getCameraType().isFirstPerson()); }
            case 520 -> { ok("sigue vivo y entero", m.player.getHealth() > 19); System.out.println("[Tabla] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
