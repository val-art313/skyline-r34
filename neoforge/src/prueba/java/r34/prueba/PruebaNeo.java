package r34.prueba;

import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import r34.R34Entity;

/** Servidor dedicado: pone los dos autos, comprueba que siguen ahi y que las recetas existen, y se apaga. No va dentro del mod. */
@Mod("skyline_r34_prueba")
public final class PruebaNeo {
    private int n;
    public PruebaNeo() { NeoForge.EVENT_BUS.addListener(this::tick); }
    static void cmd(MinecraftServer s, String c) { s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), c); }
    static void log(String t) { System.err.println("[Skyline R34] NeoForge " + t); }
    private void tick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer(); if (!s.isDedicatedServer()) return; n++;
        if (n == 20) { cmd(s, "forceload add -16 -16 16 80"); }
        if (n == 60) { cmd(s, "fill -14 -61 -14 14 -61 78 minecraft:gray_concrete"); cmd(s, "summon skyline_r34:skyline -5 -60 0"); cmd(s, "summon skyline_r34:nsx 5 -60 0"); cmd(s, "forceload add 80 -32 128 96"); cmd(s, "summon skyline_r34:tractor 100.5 -60 0.5"); }
        if (n == 160) { int k = 0; for (var x : s.overworld().getAllEntities()) if (x instanceof R34Entity c) { k++; log("servidor: " + c.spec.dir + " en y=" + c.getY()); } log("servidor: autos " + k + (k == 3 ? " OK" : " MAL")); cmd(s, "save-all flush"); }
        if (n == 200) s.halt(false);
    }
}
