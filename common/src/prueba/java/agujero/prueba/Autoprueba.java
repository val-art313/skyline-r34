package agujero.prueba;

import agujero.*;
import agujero.client.*;
import agujero.nucleo.Fases;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Items;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static boolean acepto; private static volatile int diamantes = -1; private static volatile boolean suenia, duerme, cofre;
    private static void ok(String que, boolean v) { System.out.println("[Agujero] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { en(m, v -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static void en(Minecraft m, Consumer<MinecraftServer> f) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> f.accept(v)); }
    private static void medir(Minecraft m) { en(m, v -> { var p = v.getPlayerList().getPlayers().get(0); diamantes = p.getInventory().countItem(Items.DIAMOND); suenia = Estado.de(v).sueno(); duerme = p.isSleeping(); cofre = false; for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) for (int y = -61; y < -50; y++) if (v.overworld().getBlockEntity(new net.minecraft.core.BlockPos(x, y, z)) instanceof CofreBE b && b.getItem(13).is(Items.FILLED_MAP)) cofre = true; }); }
    public static void tick(Minecraft m) {
        if (!acepto && m.level == null && m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof net.minecraft.client.gui.components.AbstractButton q && q.getMessage().getString().startsWith("I Know")) { acepto = true; q.onPress(null); return; }
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { for (String s : new String[]{"gamemode survival @a", "difficulty normal", "time set 2500", "setblock 0 -60 4 white_bed[part=head,facing=south]", "setblock 0 -60 3 white_bed[part=foot,facing=south]", "spawnpoint @p 0 -60 4", "tp @p 0.5 -60 0.5 -90 -40", "give @p diamond 4"}) cmd(m, s); }
            case 90 -> { cmd(m, "agujero empezar"); en(m, v -> Sueno.saltar(v, Fases.ABRE + 300)); } case 150 -> { medir(m); m.player.setYRot(-90); m.player.setXRot(-14); } case 100 -> en(m, v -> { for (int i = 0; i < 3; i++) { var q = Agujero.nuevo(Agujero.MONSTRUOS[i], v.overworld()); q.setNoAi(true); q.snapTo(6, i == 0 ? -57 : -60, -2.5 + i * 2.5, 90, 0); q.yBodyRot = q.yHeadRot = 90; v.overworld().addFreshEntity(q); } }); case 156 -> { ok("esta soniando", suenia); ok("se dibujan los monstruos", MonstruoRenderer.dibujos > 0); ok("se dibuja", Cielo.agujeros > 0 && !Cielo.roto()); ok("el cielo cambia", Cliente.ahora(1) > 0); System.out.println("[Agujero] FOTO"); }
            case 190 -> { cmd(m, "clear @p"); cmd(m, "setblock 0 -60 4 air"); } case 200 -> cmd(m, "kill @p"); case 215 -> medir(m); case 219 -> { ok("se despierta", !suenia && duerme); ok("recupera los diamantes: " + diamantes, diamantes == 4); ok("sigue vivo", m.player.isAlive()); } case 300 -> System.out.println("[Agujero] FOTO2");
            case 580 -> medir(m); case 590 -> { ok("llego el cofre con el mapa", cofre); cmd(m, "tp @p 0.5 -60 -6.5 0 5"); cmd(m, "item replace entity @p armor.chest with agujero_negro:pechera_singularita"); } case 600 -> agujero.client.Cliente.pedir.run(); case 612 -> { ok("la tecla apaga", !Cliente.prendida(m.player.getId())); agujero.client.Cliente.pedir.run(); m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); for (String x : new String[]{"head with agujero_negro:casco_singularita", "legs with agujero_negro:grebas_singularita", "feet with agujero_negro:botas_horizonte"}) cmd(m, "item replace entity @p armor." + x); } case 624 -> ok("la tecla prende y se dibuja", Cliente.prendida(m.player.getId()) && Placas.dibujos > 0); case 630 -> System.out.println("[Agujero] FOTO3");
            case 700 -> { System.out.println("[Agujero] TERMINO con " + mal + " fallas"); m.stop(); } default -> { }
        }
    }
}
