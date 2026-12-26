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
            cmd(w, "/ride @p mount @e[type=skyline_r34:skyline,limit=1,sort=nearest]"); c.runOnClient(m -> m.gui.hud.toggle()); c.waitTicks(40); c.takeScreenshot("4-adentro"); String adentro = c.computeOnClient(m -> String.valueOf(m.level.getPrecipitationAt(m.player.blockPosition()))); System.err.println("[Skyline R34] lluvia en la cabina: " + adentro + "; lluvia de afuera callada " + R34Client.rainMuted + " veces; volumen adentro " + R34Client.cabinRain); if (R34Client.rainMuted == 0 || R34Client.cabinRain < .2f) throw new AssertionError("no suena la lluvia de cabina");
            cmd(w, "/weather clear"); cmd(w, "/time set noon"); c.waitTicks(520); c.takeScreenshot("4b-adentro-seco"); cmd(w, "/time set midnight"); c.waitTicks(120); c.getInput().pressKey(R34Client.lights); c.waitTicks(40); c.takeScreenshot("5-noche-adentro");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); c.waitTicks(10); c.takeScreenshot("6-noche-atras");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); c.waitTicks(10); c.takeScreenshot("6b-noche-frente");
            c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); cmd(w, "/fill -6 -60 15 6 -57 15 minecraft:air"); cmd(w, "/time set noon"); c.waitTicks(20);
            double z0 = c.computeOnClient(m -> m.player.getZ()); c.getInput().holdKeyFor(o -> o.keyUp, 60); c.takeScreenshot("7-manejando");
            double z1 = c.computeOnClient(m -> m.player.getZ()); boolean in = c.computeOnClient(m -> m.player.getVehicle() instanceof R34Entity);
            if (!in || Math.abs(z1 - z0) < 8) throw new AssertionError("El auto no avanzo: subido=" + in + " recorrido=" + (z1 - z0));
            // un bloque para arriba y despues para abajo
            c.getInput().holdKeyFor(o -> o.keyDown, 34); int z = (int) (double) c.computeOnClient(m -> m.player.getVehicle().getZ()); cmd(w, "/fill -12 -61 " + (z - 8) + " 12 -61 " + (z + 90) + " minecraft:gray_concrete"); cmd(w, "/fill -12 -60 " + (z + 14) + " 12 -60 " + (z + 40) + " minecraft:polished_andesite"); c.waitTicks(20);
            c.getInput().holdKey(o -> o.keyUp); double top = -99, end = 0; boolean foto = false; for (int i = 0; i < 120; i++) { c.waitTicks(1); double[] p = c.computeOnClient(m -> new double[]{m.player.getVehicle().getY(), m.player.getVehicle().getZ()}); top = Math.max(top, p[0]); end = p[1]; if (!foto && p[1] > z + 12.2) { foto = true; c.takeScreenshot("8-sube-bloque"); } if (p[1] > z + 60) break; }
            c.getInput().releaseKey(o -> o.keyUp); c.getInput().holdKeyFor(o -> o.keyDown, 40); double fin = c.computeOnClient(m -> m.player.getVehicle().getY()); System.err.println("[Skyline R34] escalon: subio a " + top + " y bajo a " + fin + ", z " + end); if (top < -59.1 || Math.abs(fin + 60) > .2 || end < z + 45) throw new AssertionError("no paso el bloque");
            // arena: se ensucia sola al andar
            z = (int) (double) c.computeOnClient(m -> m.player.getVehicle().getZ()); cmd(w, "/fill -20 -61 " + (z - 10) + " 20 -61 " + (z + 60) + " minecraft:sand"); cmd(w, "/fill -20 -61 " + (z + 61) + " 20 -61 " + (z + 130) + " minecraft:sand"); c.waitTicks(20); c.getInput().holdKeyFor(o -> o.keyUp, 70); c.takeScreenshot("9-arena-andando"); c.getInput().holdKeyFor(o -> o.keyDown, 45);
            float arena = c.computeOnClient(m -> ((R34Entity) m.player.getVehicle()).sand()); System.err.println("[Skyline R34] arena juntada en 70 ticks: " + arena); if (arena < .03f) throw new AssertionError("no se ensucio");
            c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); cmd(w, "/data merge entity @e[type=skyline_r34:skyline,limit=1] {arena:1f}"); c.waitTicks(20); c.takeScreenshot("9b-arena-adentro"); cmd(w, "/ride @p dismount"); c.runOnClient(m -> m.gui.hud.toggle()); double[] q = c.computeOnClient(m -> { for (var e : m.level.entitiesForRendering()) if (e instanceof R34Entity) return new double[]{e.getX(), e.getZ()}; return new double[2]; });
            cerca(c, w, q, 4.8, 6.6, "9c-arena"); cmd(w, "/fill -20 -61 " + (int) (q[1] - 25) + " 20 -61 " + (int) (q[1] + 25) + " minecraft:snow_block"); cmd(w, "/data merge entity @e[type=skyline_r34:skyline,limit=1] {arena:0f,nieve:1f}"); cerca(c, w, q, -4.8, -6.4, "10-nieve-atras"); cmd(w, "/data merge entity @e[type=skyline_r34:skyline,limit=1] {nieve_encima:1f}"); cerca(c, w, q, 4.8, 6.6, "10b-nieve-encima");
            supervivencia(c, w);
        }
    }
    /** En supervivencia: arma la llave en la mesa con el mouse, la usa en el piso, se sube y anda. */
    private static void supervivencia(ClientGameTestContext c, TestSingleplayerContext w) {
        for (String l : new String[]{"es_es", "es_ar", "es_mx"}) System.err.println("[Skyline R34] nombres " + l + ": " + c.computeOnClient(m -> { try (var in = m.getResourceManager().open(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "lang/" + l + ".json"))) { String t = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8); var r = java.util.regex.Pattern.compile("\"block.minecraft.(tinted_glass|black_wool|black_stained_glass)\": *\"([^\"]*)\"").matcher(t); StringBuilder b = new StringBuilder(); while (r.find()) b.append(r.group(1)).append("=").append(r.group(2)).append("; "); return b.toString(); } catch (Exception e) { return e.toString(); } }));
        cmd(w, "/kill @e[type=skyline_r34:skyline]"); cmd(w, "/gamemode survival @a"); cmd(w, "/clear @a"); cmd(w, "/tp @a 60.5 -60 -1.6 facing 60.5 -60.9 0.5"); c.waitTicks(60); cmd(w, "/setblock 60 -60 0 minecraft:crafting_table"); c.waitTicks(20);
        cmd(w, "/item replace entity @p hotbar.0 with minecraft:iron_ingot 3"); cmd(w, "/item replace entity @p hotbar.1 with minecraft:tinted_glass 1"); cmd(w, "/item replace entity @p hotbar.2 with minecraft:black_wool 2"); c.runOnClient(m -> m.gui.hud.toggle()); c.waitTicks(20);
        c.takeScreenshot("11a-mesa"); c.getInput().pressKey(o -> o.keyUse); c.waitTicks(15); if (!c.computeOnClient(m -> m.player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu)) throw new AssertionError("no abrio la mesa");
        poner(c, 0, 4, 5, 8); poner(c, 1, 6); poner(c, 2, 7, 9); c.waitTicks(10); String sale = c.computeOnClient(m -> m.player.containerMenu.getSlot(0).getItem().getHoverName().getString()); c.takeScreenshot("11-crafteo"); System.err.println("[Skyline R34] la mesa da: " + sale);
        if (!c.computeOnClient(m -> m.player.containerMenu.getSlot(0).getItem().is(r34.R34.item.get()))) throw new AssertionError("la receta no da la llave: " + sale);
        clic(c, 0, 0); clic(c, 37, 0); c.runOnClient(m -> m.player.closeContainer()); c.waitTicks(10);
        int[] n = c.computeOnClient(m -> { var i = m.player.getInventory(); return new int[]{i.countItem(r34.R34.item.get()), i.countItem(net.minecraft.world.item.Items.IRON_INGOT)}; }); System.err.println("[Skyline R34] llaves " + n[0] + ", hierro que queda " + n[1]); if (n[0] != 1 || n[1] != 0) throw new AssertionError("no se pudo sacar la llave");
        cmd(w, "/tp @a 60.5 -60 8 facing 60.5 -61.6 10.5"); c.waitTicks(20); c.getInput().pressKey(o -> o.keyUse); c.waitTicks(30); int autos = autos(c), quedan = c.computeOnClient(m -> m.player.getInventory().countItem(r34.R34.item.get())); System.err.println("[Skyline R34] autos puestos " + autos + ", llaves que quedan " + quedan); if (autos != 1 || quedan != 0) throw new AssertionError("la llave no puso el auto");
        cmd(w, "/tp @a 64 -60 13.4 facing 60.5 -60.6 13.4"); c.waitTicks(20); c.takeScreenshot("12-auto-supervivencia"); c.getInput().pressKey(o -> o.keyUse); c.waitTicks(20); if (!c.computeOnClient(m -> m.player.getVehicle() instanceof R34Entity)) throw new AssertionError("no se pudo subir");
        double z = c.computeOnClient(m -> m.player.getZ()); c.getInput().holdKeyFor(o -> o.keyUp, 60); double d = c.computeOnClient(m -> m.player.getZ()) - z; System.err.println("[Skyline R34] en supervivencia anduvo " + d + " bloques"); if (Math.abs(d) < 8) throw new AssertionError("no anduvo");
    }
    private static int autos(ClientGameTestContext c) { return c.computeOnClient(m -> { int k = 0; for (var e : m.level.entitiesForRendering()) if (e instanceof R34Entity) k++; return k; }); }
    /** Clic en una casilla del menu abierto, por el mismo camino que la ventana del juego (el servidor lo valida igual). */
    private static void clic(ClientGameTestContext c, int casilla, int boton) {
        c.runOnClient(m -> { try { for (var f : m.gameMode.getClass().getMethods()) { Class<?>[] t = f.getParameterTypes(); if (t.length == 5 && t[0] == int.class && t[1] == int.class && t[2] == int.class && t[3].isEnum() && t[4].isInstance(m.player)) { for (Object e : t[3].getEnumConstants()) if (((Enum<?>) e).name().equals("PICKUP")) { f.invoke(m.gameMode, m.player.containerMenu.containerId, casilla, boton, e, m.player); return; } } } throw new AssertionError("no encontre el clic"); } catch (ReflectiveOperationException e) { throw new AssertionError(e); } }); c.waitTicks(4); }
    /** Agarra lo que hay en la barra y deja uno en cada casilla (1 a 9). En la mesa: 0 resultado, 1-9 grilla, 37-45 barra. */
    private static void poner(ClientGameTestContext c, int barra, int... casillas) { clic(c, 37 + barra, 0); for (int k : casillas) clic(c, k, 1); }
    private static void cerca(ClientGameTestContext c, TestSingleplayerContext w, double[] q, double dx, double dz, String nombre) { foto(c, w, String.format(java.util.Locale.ROOT, "/tp @a %.2f -60 %.2f facing %.2f -60.8 %.2f", q[0] + dx, q[1] + dz, q[0], q[1]), 25, nombre); }
    private static void foto(ClientGameTestContext c, TestSingleplayerContext w, String donde, int espera, String nombre) { cmd(w, donde); c.waitTicks(espera); c.takeScreenshot(nombre); }
    private static void cmd(TestSingleplayerContext w, String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Skyline R34] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
