package novia.prueba;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import novia.*;
import novia.client.*;
import novia.core.Gesto;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal;
    private static void ok(String q, boolean v) { System.out.println("[Agostina] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static Novia s(Minecraft m) { return Novia.de(j(m)); }
    private static Novia c(Minecraft m) { return m.level.getEntitiesOfClass(Novia.class, m.player.getBoundingBox().inflate(16)).stream().findFirst().orElse(null); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 50 -> { cmd(m, "gamemode survival @a"); cmd(m, "tp @p 0.5 -60 0.5 0 5"); cmd(m, "gamerule spawn_mobs false"); cmd(m, "give @p agostina:timbre"); }
            case 110 -> m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND);
            case 150 -> { ok("viene con el timbre", s(m) != null && c(m) != null); ok("saluda y dice algo", c(m) != null && c(m).frase.length() > 3); if (c(m) != null) m.gameMode.interact(m.player, c(m), new EntityHitResult(c(m)), InteractionHand.MAIN_HAND); }
            case 162 -> { ok("se abre la charla", m.gui.screen() instanceof CharlaScreen); Amor.alServidor.accept(new Orden(Orden.ROPA, 4)); }
            case 176 -> { ok("se cambia la ropa", c(m) != null && c(m).ropa() == 4); System.out.println("[Agostina] FOTO"); }
            case 230 -> { m.gui.setScreen(null); KeyMapping.click(Cliente.abrazo.getDefaultKey()); }
            case 262 -> { ok("G: abrazo", c(m) != null && c(m).haciendo == Gesto.ABRAZO); }
            case 360 -> KeyMapping.click(Cliente.beso.getDefaultKey());
            case 384 -> ok("B: beso", c(m) != null && c(m).haciendo == Gesto.BESO);
            case 440 -> KeyMapping.click(Cliente.mano.getDefaultKey());
            case 470 -> { ok("J: de la mano", s(m) != null && s(m).deLaMano() && s(m).distanceTo(j(m)) < 1.3); cmd(m, "tp @p 0.5 -60 30.5"); }
            case 540 -> { ok("lo encuentra si queda lejos", s(m) != null && s(m).distanceTo(j(m)) < 4); m.player.setXRot(12); System.out.println("[Agostina] FOTO2"); }
            case 600 -> { ok("junta amor", s(m) != null && s(m).carinio() >= 4); System.out.println("[Agostina] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
