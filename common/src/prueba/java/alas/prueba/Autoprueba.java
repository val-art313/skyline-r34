package alas.prueba;

import alas.client.AlasClient;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

/** Prueba corta para NeoForge y Forge: se pone la elytra, vuela y aterriza. No va en el mod. */
public final class Autoprueba {
    private static int t, mal;
    private static void ok(String que, boolean v) { System.out.println("[Alas] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 0.5 0 5"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2500"); cmd(m, "item replace entity @p armor.chest with elytra"); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 100 -> { ok("tiene la elytra", m.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)); ok("se dibujan las alas", AlasClient.caras > 10000); ok("en el piso van plegadas", AlasClient.ultima != null && AlasClient.ultima.atras > 60); }
            case 130 -> System.out.println("[Alas] FOTO");
            case 170 -> cmd(m, "tp @p 0.5 60 0.5 0 20");
            case 180 -> m.options.keyJump.setDown(true);
            case 184 -> m.options.keyJump.setDown(false);
            case 230 -> { ok("vuela", m.player.isFallFlying()); ok("en el aire van abiertas", AlasClient.ultima.abanico > 20); System.out.println("[Alas] FOTO2"); }
            case 300 -> { ok("sigue vivo", m.player.isAlive()); System.out.println("[Alas] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
