package r34.prueba;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import r34.R34Entity;
import r34.client.R34Client;

/** Abre un mundo plano, pone el auto, lo maneja y saca fotos. Si algo falla, el error queda en el registro. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext c) {
        c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            w.getConnection().waitForChunksRender(); cmd(w, "/gamemode creative @a"); cmd(w, "/time set noon"); cmd(w, "/fill -4 -61 -30 4 -61 60 minecraft:gray_concrete"); cmd(w, "/fill -6 -60 15 6 -57 15 minecraft:stone_bricks"); cmd(w, "/fill 4 -60 0 4 -59 0 minecraft:gold_block"); cmd(w, "/summon skyline_r34:skyline 0 -60 0");
            c.waitTicks(40); c.runOnClient(m -> m.gui.hud.toggle());
            foto(c, w, "/tp @a 4.6 -60 7.4 facing 0.4 -60.8 0", 20, "1-dia"); foto(c, w, "/tp @a -6 -60 -6.5 facing 0 -60.8 0", 20, "2-atras"); foto(c, w, "/tp @a 1.5 -59.6 3.7 facing 0.2 -59.9 1.0", 20, "2b-vidrio"); foto(c, w, "/tp @a -9 -60 0 facing 0 -60.7 0", 20, "2c-altura");
            cmd(w, "/weather rain"); foto(c, w, "/tp @a 1.6 -59.4 4.2 facing 0.3 -60.0 1.0", 280, "3-lluvia");
            cmd(w, "/ride @p mount @e[type=skyline_r34:skyline,limit=1,sort=nearest]"); c.runOnClient(m -> m.gui.hud.toggle()); c.waitTicks(40); c.takeScreenshot("4-adentro"); String adentro = c.computeOnClient(m -> String.valueOf(m.level.getPrecipitationAt(m.player.blockPosition()))); System.err.println("[Skyline R34] lluvia en la cabina: " + adentro);
            cmd(w, "/weather clear"); cmd(w, "/time set noon"); c.waitTicks(520); c.takeScreenshot("4b-adentro-seco"); cmd(w, "/time set midnight"); c.waitTicks(120); c.getInput().pressKey(R34Client.lights); c.waitTicks(40); c.takeScreenshot("5-noche-adentro");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); c.waitTicks(10); c.takeScreenshot("6-noche-atras");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); c.waitTicks(10); c.takeScreenshot("6b-noche-frente");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); cmd(w, "/fill -6 -60 15 6 -57 15 minecraft:air"); cmd(w, "/time set noon"); c.waitTicks(20);
            double z0 = c.computeOnClient(m -> m.player.getZ()); c.getInput().holdKeyFor(o -> o.keyUp, 60); c.takeScreenshot("7-manejando");
            double z1 = c.computeOnClient(m -> m.player.getZ()); boolean in = c.computeOnClient(m -> m.player.getVehicle() instanceof R34Entity);
            if (!in || Math.abs(z1 - z0) < 8) throw new AssertionError("El auto no avanzo: subido=" + in + " recorrido=" + (z1 - z0));
        }
    }
    private static void foto(ClientGameTestContext c, TestSingleplayerContext w, String donde, int espera, String nombre) { cmd(w, donde); c.waitTicks(espera); c.takeScreenshot(nombre); }
    private static void cmd(TestSingleplayerContext w, String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Skyline R34] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
