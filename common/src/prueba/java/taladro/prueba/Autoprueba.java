package taladro.prueba;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import taladro.*;
import taladro.client.*;

/** Prueba corta para NeoForge y Forge: pone la maquina, se sube, abre un tunel, cambia de modo y se baja. No va en el mod. */
public final class Autoprueba {
    private static int t, mal;
    private static void ok(String que, boolean v) { System.out.println("[Taladro] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static Taladradora en(Minecraft m) { for (var e : m.level.entitiesForRendering()) if (e instanceof Taladradora x) return x; return null; }
    private static int aire(Minecraft m, int x0, int y0, int z0, int x1, int y1, int z1) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) if (Zona.tipo(m.level, p, m.level.getBlockState(p)) == Zona.LIBRE) n++; return n; }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 0.5 0 0"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2500"); cmd(m, "fill -12 -60 14 12 -45 50 stone"); cmd(m, "give @p taladradora:taladradora"); }
            case 110 -> { ok("tiene la taladradora", m.player.getMainHandItem().is(Taladros.item.get())); m.player.setXRot(40); m.player.setYRot(0); }
            case 115 -> { if (m.hitResult instanceof net.minecraft.world.phys.BlockHitResult h) m.gameMode.useItemOn(m.player, InteractionHand.MAIN_HAND, h); }
            case 130 -> { Taladradora x = en(m); ok("quedo en el piso", x != null); if (x != null) m.gameMode.interact(m.player, x, new net.minecraft.world.phys.EntityHitResult(x), InteractionHand.MAIN_HAND); }
            case 150 -> { ok("se sube", TaladroClient.manejando() != null); System.out.println("[Taladro] FOTO"); }
            case 190 -> net.minecraft.client.KeyMapping.click(TaladroClient.broca.getDefaultKey());
            case 220 -> { ok("la R la prende", TaladroClient.manejando() != null && TaladroClient.manejando().es(Taladradora.PRENDIDA)); m.options.keyUp.setDown(true); }
            case 330 -> { ok("marca el area", TaladroClient.manejando() != null && TaladroClient.marca(TaladroClient.manejando()) != null && TaladradoraRenderer.marcas > 0); System.out.println("[Taladro] FOTO2"); }
            case 370 -> { m.options.keyUp.setDown(false); }
            case 380 -> { Taladradora x = TaladroClient.manejando(); int z = x == null ? 0 : (int) x.getZ(), a = x == null ? 0 : (int) Math.floor(x.getX()); System.out.println("[Taladro] z " + z + " x " + a); ok("avanzo adentro de la piedra", z > 20); ok("tunel de 5x5 justo", aire(m, a - 2, -60, 14, a + 2, -56, 20) == 175 && aire(m, a - 3, -60, 15, a - 3, -56, 20) == 0 && aire(m, a + 3, -60, 15, a + 3, -56, 20) == 0 && aire(m, a - 2, -55, 15, a + 2, -55, 20) == 0); ok("guarda la piedra", m.player.getInventory().countItem(Items.COBBLESTONE) > 150); Taladros.alServidor.accept(new Boton(Boton.MODO, 2)); }
            case 400 -> net.minecraft.client.KeyMapping.click(TaladroClient.broca.getDefaultKey());
            case 415 -> ok("la R la apaga", TaladroClient.manejando() != null && !TaladroClient.manejando().es(Taladradora.PRENDIDA));
            case 420 -> { ok("cambia a 3x3", TaladroClient.manejando() != null && TaladroClient.manejando().numeroModo() == 2); m.player.stopRiding(); m.options.keyShift.setDown(true); }
            case 440 -> { m.options.keyShift.setDown(false); ok("se baja y sigue vivo", TaladroClient.manejando() == null && m.player.getHealth() > 19); System.out.println("[Taladro] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
