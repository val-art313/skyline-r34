package bufona.prueba;

import bufona.*;
import bufona.client.Teclas;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal;
    private static void ok(String q, boolean v) { System.out.println("[Bufona] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static Companera c(Minecraft m) { return Companera.de(j(m)); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "difficulty normal"); cmd(m, "tp @p 0.5 -60 0.5 0 10"); cmd(m, "gamemode survival @a"); cmd(m, "time set 3000"); cmd(m, "gamerule spawn_mobs false"); cmd(m, "give @p amiga_bufona:cascabel"); }
            case 110 -> m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND);
            case 130 -> { ok("aparece", c(m) != null); cmd(m, "tp @p 0.5 -60 12.5 180 10"); }
            case 230 -> { ok("lo sigue", c(m) != null && c(m).distanceTo(j(m)) < 6); m.player.setXRot(20); System.out.println("[Bufona] FOTO"); cmd(m, "setblock 0 -60 8 red_bed[part=foot,facing=east]"); cmd(m, "setblock 1 -60 8 red_bed[part=head,facing=east]"); }
            case 90, 200, 280 -> cmd(m, "kill @e[type=slime]");
            case 420 -> { if (c(m) != null) System.out.println("[Bufona] esta en " + c(m).position() + " y pelea con " + c(m).getTarget()); ok("se sienta en la cama", c(m) != null && c(m).enCama()); ok("el cliente la ve sentada", m.level.getEntitiesOfClass(Companera.class, m.player.getBoundingBox().inflate(12)).stream().anyMatch(x -> x.sienta >= 1 && x.modo() == 1)); System.out.println("[Bufona] FOTO2"); }
            case 422 -> KeyMapping.click(Teclas.beso.getDefaultKey());
            case 424 -> ok("U: un beso", m.level.getEntitiesOfClass(Companera.class, m.player.getBoundingBox().inflate(12)).stream().anyMatch(x -> x.besoT >= 0));
            case 425 -> KeyMapping.click(Teclas.gata.getDefaultKey());
            case 435 -> { ok("K: en cuatro patas", c(m) != null && c(m).gata()); KeyMapping.click(Teclas.modelo.getDefaultKey()); }
            case 445 -> { ok("I: cambia de personaje y sigue en cuatro patas", c(m) != null && c(m).numero() == 1 && c(m).gata()); KeyMapping.click(Teclas.gata.getDefaultKey()); }
            case 452 -> ok("K otra vez: se para", c(m) != null && !c(m).gata());
            case 460 -> { cmd(m, "execute in minecraft:the_nether run forceload add -16 -16 16 16"); cmd(m, "summon husk 2.5 -60 14.5"); }
            case 700 -> { ok("lo defiende", m.level.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, m.player.getBoundingBox().inflate(20)).isEmpty() && m.player.isAlive()); cmd(m, "execute in minecraft:the_nether run fill -5 99 -5 5 105 5 stone hollow"); cmd(m, "execute in minecraft:the_nether run tp @p 0 100 0"); }
            case 900 -> { ok("va con el al Nether", c(m) != null && c(m).level() == j(m).level() && j(m).level().dimension() == net.minecraft.world.level.Level.NETHER); System.out.println("[Bufona] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
