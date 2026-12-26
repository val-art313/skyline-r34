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
            cmd(w, "/gamemode creative @a"); cmd(w, "/fill -4 -61 -30 4 -61 120 minecraft:gray_concrete"); cmd(w, "/fill -8 -60 60 8 -56 60 minecraft:stone_bricks"); cmd(w, "/summon skyline_r34:skyline 0 -60 0");
            cmd(w, "/tp @a 3.4 -60 5.0 facing 0 -59.6 0"); w.getConnection().waitForChunksRender(); c.waitTicks(40); c.takeScreenshot("1-dia");
            cmd(w, "/tp @a -5 -60 -3 facing 0 -59.4 0"); c.waitTicks(10); c.takeScreenshot("2-atras");
            cmd(w, "/weather rain"); cmd(w, "/tp @a 2.0 -60 2.9 facing 0.4 -59.3 1.0"); c.waitTicks(260); c.takeScreenshot("3-lluvia");
            cmd(w, "/ride @p mount @e[type=skyline_r34:skyline,limit=1,sort=nearest]"); c.waitTicks(40); c.takeScreenshot("4-adentro");
            cmd(w, "/time set midnight"); c.waitTicks(20); c.getInput().pressKey(R34Client.lights); c.waitTicks(40); c.takeScreenshot("5-noche-adentro");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); c.waitTicks(10); c.takeScreenshot("6-noche-atras");
            double z0 = c.computeOnClient(m -> m.player.getZ()); c.getInput().holdKeyFor(o -> o.keyUp, 60); c.takeScreenshot("7-manejando");
            double z1 = c.computeOnClient(m -> m.player.getZ()); boolean in = c.computeOnClient(m -> m.player.getVehicle() instanceof R34Entity);
            if (!in || Math.abs(z1 - z0) < 8) throw new AssertionError("El auto no avanzo: subido=" + in + " recorrido=" + (z1 - z0));
        }
    }
    private static void cmd(TestSingleplayerContext w, String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Skyline R34] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
