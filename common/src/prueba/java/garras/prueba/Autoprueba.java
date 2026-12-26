package garras.prueba;

import garras.*;
import garras.client.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.InteractionHand;

/** Prueba corta para NeoForge y Forge: se pone las garras y trepa en un mundo de verdad. No va en el mod. */
public final class Autoprueba {
    private static int t, bad; private static double y;
    private static void ok(String what, boolean v) { System.out.println("[Garras] " + (v ? "BIEN  " : "MAL   ") + what); if (!v) bad++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 5 0 0"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2500"); cmd(m, "give @p garras_mecanicas:garras"); cmd(m, "fill -7 -60 9 7 -48 9 stone_bricks"); cmd(m, "fill -7 -53 0 7 -53 8 spruce_planks"); }
            case 100 -> { ok("tiene las garras", m.player.getMainHandItem().is(Garras.item.get())); m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND); }
            case 130 -> { ok("se las puso", Garras.puestas(m.player)); ok("aparecen los brazos", GarrasClient.datos(m.player) != null); y = m.player.getY(); m.options.keyUp.setDown(true); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 172 -> { ok("trepa la pared", GarrasClient.trepador.activo && m.player.getY() > y + 1.5); ok("se dibujan (" + BrazosRenderer.caras + " caras)", BrazosRenderer.caras > 2000); ok("el servidor lo sabe", Servidor.trepando(m.player)); System.out.println("[Garras] FOTO"); }
            case 230 -> m.player.setYRot(180);
            case 260 -> { m.options.keyUp.setDown(false); ok("camina por el techo", GarrasClient.trepador.activo && m.player.getZ() < 6.5); System.out.println("[Garras] FOTO2"); }
            case 330 -> { ok("sigue colgado y sin dano", GarrasClient.trepador.activo && m.player.getHealth() >= 20); m.options.keyShift.setDown(true); }
            case 333 -> { m.options.keyShift.setDown(false); ok("se suelta", !GarrasClient.trepador.activo); }
            case 370 -> { ok("cayo al piso", m.player.onGround()); System.out.println("[Garras] TERMINO con " + bad + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
