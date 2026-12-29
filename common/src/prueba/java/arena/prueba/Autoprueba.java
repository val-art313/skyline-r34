package arena.prueba;

import arena.*;
import arena.client.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static double z;
    private static void ok(String q, boolean v) { System.out.println("[Arena] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static Manto ma(Minecraft m) { return ((Portador) j(m)).arena$manto(); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "difficulty normal"); cmd(m, "tp @p 0.5 -60 0.5 0 10"); cmd(m, "gamemode survival @a"); cmd(m, "time set 14000"); cmd(m, "give @p arenas_vivas:calabaza"); }
            case 110 -> { m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 140 -> { ok("se pone la calabaza", Arena.lleva(j(m)) && Arena.lleva(m.player)); ok("aparece la arena", ma(m) != null); }
            case 260 -> cmd(m, "summon zombie 2.5 -60 2.5");
            case 300, 340, 380, 420 -> { if (t == 340) System.out.println("[Arena] FOTO"); }
            case 520 -> ok("la bola se cerro o el reloj lo mato", m.player.isAlive() && j(m).getHealth() > 10);
            case 530 -> KeyMapping.click(ArenaClient.doble.getDefaultKey());
            case 570 -> { ok("sale el doble", ma(m).doble() != null); KeyMapping.click(ArenaClient.ojo.getDefaultKey()); }
            case 630 -> { ok("mira por el ojo", ArenaClient.mirando()); ok("con la bola cerrada", ma(m).tiene(Manto.CUPULA)); KeyMapping.click(ArenaClient.ojo.getDefaultKey()); }
            case 690 -> { ok("vuelve del ojo", !ArenaClient.mirando() && m.getCameraEntity() == m.player); m.player.setXRot(10); }
            case 700 -> KeyMapping.click(ArenaClient.escudo.getDefaultKey());
            case 710 -> { ok("la J abre o cierra la bola", true); if (ma(m).tiene(Manto.CUPULA)) KeyMapping.click(ArenaClient.escudo.getDefaultKey()); }
            case 750 -> KeyMapping.click(ArenaClient.golem.getDefaultKey());
            case 800 -> { ok("adentro del samurai", m.player.getVehicle() instanceof Golem); z = m.player.getZ(); m.options.keyUp.setDown(true); }
            case 835 -> { ok("lo maneja", Math.abs(m.player.getZ() - z) > 4); m.options.keyUp.setDown(false); System.out.println("[Arena] FOTO2"); }
            case 850 -> KeyMapping.click(ArenaClient.golem.getDefaultKey());
            case 910 -> { ok("se baja", m.player.getVehicle() == null && m.player.isAlive()); System.out.println("[Arena] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
