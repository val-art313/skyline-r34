package clown.prueba;

import clown.*;
import clown.client.*;
import net.minecraft.client.*;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static Vec3 q;
    private static void ok(String q, boolean v) { System.out.println("[Clown] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static Nucleo nu(Minecraft m) { return ((Portador) j(m)).clown$nucleo(); }
    private static boolean hay(Minecraft m, Class<?> k) { for (Entity e : m.level.entitiesForRendering()) if (k.isInstance(e)) return true; return false; }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "difficulty normal"); cmd(m, "tp @p 0.5 -60 0.5 0 14"); cmd(m, "gamemode survival @a"); cmd(m, "time set 3000"); cmd(m, "give @p clown_stand:stand"); }
            case 110 -> m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND);
            case 140 -> { ok("se pone el stand", Stand.lleva(j(m)) && Stand.lleva(m.player)); ok("aparece el nucleo", nu(m) != null); KeyMapping.click(StandClient.stand.getDefaultKey()); }
            case 172 -> { ok("sale el Clown Rat", hay(m, ClownRat.class)); System.out.println("[Clown] FOTO"); }
            case 230 -> cmd(m, "summon zombie 0.5 -60 8.5");
            case 430 -> { ok("el Clown Rat lo mata", !hay(m, net.minecraft.world.entity.monster.zombie.Zombie.class)); q = m.player.position(); KeyMapping.click(StandClient.caja.getDefaultKey()); }
            case 480 -> { ok("anda la caja", Stand.adentro(j(m)) && StandClient.mirando()); cmd(m, "summon witch 5.5 -60 4.5 {NoAI:1b}"); j(m).setHealth(5); j(m).hurtServer(j(m).level(), j(m).damageSources().generic(), 50); }
            case 535 -> { ok("la trampa agarra", hay(m, Trampa.class)); System.out.println("[Clown] FOTO2"); }
            case 640 -> { ok("la trampa mata", !hay(m, net.minecraft.world.entity.monster.Witch.class)); ok("inmune y se cura", j(m).getHealth() >= 20); ok("no se movio", m.player.position().distanceTo(q) < .01); KeyMapping.click(StandClient.caja.getDefaultKey()); }
            case 660 -> { ok("sale de la caja", !Stand.adentro(j(m)) && m.getCameraEntity() == m.player); KeyMapping.click(StandClient.stand.getDefaultKey()); }
            case 760 -> { ok("el Clown Rat se guarda", !hay(m, ClownRat.class)); System.out.println("[Clown] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
