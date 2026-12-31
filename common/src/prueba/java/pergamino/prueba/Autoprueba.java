package pergamino.prueba;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import pergamino.*;
import pergamino.client.*;
import pergamino.client.ui.Boton;
import pergamino.core.Reglas;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal, i; private static BlockPos p;
    private static void ok(String q, boolean v) { System.out.println("[Pergamino] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static void mira(Minecraft m, Vec3 v) { Vec3 d = v.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) Math.toDegrees(-Math.atan2(d.y, Math.hypot(d.x, d.z)))); }
    private static void usar() { KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT)); }
    private static void tecla(KeyMapping k) { KeyMapping.click(k.getDefaultKey()); }
    private static void boton(Minecraft m, String c) { if (m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof Boton b && b.clave.equals(c)) { b.onPress(null); return; } ok("falta el boton " + c, false); }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        try { switch (t) {
            case 60 -> { cmd(m, "time set 3000"); cmd(m, "gamemode survival @a"); cmd(m, "tp @p 0.5 -60 0.5 0 15"); cmd(m, "give @p pergamino_constructor:pergamino"); cmd(m, "effect give @p resistance infinite 10 true"); }
            case 90 -> tecla(Cliente.panel);
            case 96 -> { ok("la Z abre el panel", m.gui.screen() instanceof pergamino.client.ui.PanelScreen); m.gui.setScreen(null); Cliente.elegir(Cliente.leer("ejemplo:torii"), "ejemplo:torii"); Cliente.instante = false; Cliente.fijada = true; }
            case 100 -> tecla(Cliente.panel);
            case 110 -> { p = Cliente.obra.lugar(); boton(m, "norte"); ok("mueve al norte", Cliente.obra.lugar().equals(p.north())); boton(m, "sur"); boton(m, "derecha"); ok("gira", Cliente.obra.giro() == 1); boton(m, "izquierda"); }
            case 140 -> System.out.println("[Pergamino] FOTO");
            case 200 -> { m.gui.setScreen(null); tecla(Cliente.rayo); for (Obra.Material x : Cliente.obra.materiales()) cmd(m, "give @p " + BuiltInRegistries.ITEM.getKey(x.item()) + " " + x.total()); }
            case 206 -> ok("la B prende la colocacion", Cliente.instante);
            case 1240 -> { m.gui.setScreen(null); cmd(m, "tp @p " + (p.getX() + 8.5) + " -56 " + (p.getZ() - 9) + " 0 10"); cmd(m, "gamemode spectator @p"); int n = 0; for (int y = 0; y < Cliente.obra.ay; y++) for (int z = 0; z < Cliente.obra.az; z++) for (int x = 0; x < Cliente.obra.ax; x++) { BlockState s = Cliente.obra.bloque(x, y, z); if (!s.isAir() && !Reglas.iguales(s, j(m).level().getBlockState(Cliente.obra.mundo(x, y, z)))) n++; } ok("construyo el torii; faltan " + n, n == 0); ok("se gastaron los materiales", Cliente.tengo(BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.Identifier.parse("minecraft:red_concrete")).orElseThrow()) == 0); }
            case 1290 -> { ok("el dibujo nunca fallo", Dibujo.fallas() == 0); System.out.println("[Pergamino] FOTO2"); }
            case 1360 -> { System.out.println("[Pergamino] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { if (t > 210 && t < 1230 && t % 3 == 0) uno(m); if (t > 210 && t < 1230 && t % 3 == 2) usar(); }
        } } catch (Exception e) { e.printStackTrace(); ok("error " + e, false); }
    }
    /** Se para cerca del proximo bloque y lo mira. */
    private static void uno(Minecraft m) {
        Obra o = Cliente.obra; int n = o.ax * o.ay * o.az; for (int k = 0; k < n; k++) { i = k; int x = k % o.ax, z = k / o.ax % o.az, y = k / o.ax / o.az; if (Reglas.costo(o.bloque(x, y, z)) == null || o.estado(x, y, z) == Obra.BIEN) continue; BlockPos b = o.mundo(x, y, z); Vec3 d = new Vec3(b.getX() + .5, b.getY() + .5, b.getZ() + .5); double[] q = new double[][]{{.3, 3, .5}, {0, 1, -2.6}, {2.4, .6, 0}, {-2.4, .8, .3}, {0, .8, 2.6}, {.3, -2.4, .5}}[t / 3 % 6]; ServerPlayer s = j(m); m.getSingleplayerServer().execute(() -> { s.setNoGravity(true); s.teleportTo(d.x + q[0], d.y + q[1] - 1.62, d.z + q[2]); }); m.player.setNoGravity(true); m.player.setPos(d.x + q[0], d.y + q[1] - 1.62, d.z + q[2]); mira(m, d); return; }
    }
}
