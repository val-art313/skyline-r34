package alas.prueba;

import alas.client.AlasClient;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

/** Usa las alas en el juego de verdad, controla que todo ande y saca fotos. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); for (String s : new String[]{"/gamerule spawn_mobs false", "/gamerule show_advancement_messages false", "/time set 1500", "/weather clear 1000000", "/gamemode survival @p", "/tp @p 0.5 -60 0.5 0 5"}) cmd(s);
            c.runOnClient(m -> m.options.renderDistance().set(12)); espera(40); piso(); otros(); vuelo();
            System.err.println("[Alas] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }
    private void piso() {
        cmd("/give @p elytra"); cmd("/give @p elytra[damage=431]"); cmd("/give @p elytra[enchantments={\"mending\":1}]"); espera(10); vista(CameraType.THIRD_PERSON_FRONT); foto("01-en-la-mano"); poner("elytra"); espera(25); c.getInput().pressKey(o -> o.keyInventory); espera(8); foto("02-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(5); cmd("/clear @p"); poner("elytra"); espera(20);
        ok("se dibujan las alas", c.computeOnClient(m -> AlasClient.caras > 10000)); ok("van plegadas", c.computeOnClient(m -> AlasClient.ultima.atras > 48)); orbita(180, 8, "03-atras"); orbita(140, 14, "04-atras-costado"); orbita(90, 5, "05-costado"); orbita(0, 5, "06-frente"); orbita(35, 10, "07-frente-costado");
        cmd("/item replace entity @p armor.head with diamond_helmet"); cmd("/item replace entity @p armor.legs with diamond_leggings"); espera(5); orbita(150, 12, "08-con-armadura"); cmd("/item replace entity @p armor.head with air"); cmd("/item replace entity @p armor.legs with air");
        mantener(o -> o.keyShift); espera(20); orbita(145, 10, "09-agachado"); orbita(90, 5, "10-agachado-costado"); soltar(o -> o.keyShift); espera(10); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(25); orbita(140, 10, "11-corriendo"); orbita(90, 5, "12-corriendo-costado"); mantener(o -> o.keyJump); espera(7); orbita(140, 10, "13-saltando"); soltar(o -> o.keyJump); soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(15);
        poner("elytra[enchantments={\"mending\":1}]"); espera(10); orbita(150, 10, "14-encantada"); cmd("/time set 18000"); espera(10); orbita(150, 10, "15-de-noche"); cmd("/time set 1500"); poner("elytra"); espera(10);
    }
    private void otros() {
        cmd("/tp @p 30.5 -60 0.5 0 5"); espera(20); cmd("/summon armor_stand 29.0 -60 4.5 {NoGravity:1b,Rotation:[0f,0f],equipment:{chest:{id:\"elytra\",count:1}}}"); cmd("/summon zombie 30.7 -60 4.5 {NoAI:1b,Rotation:[0f,0f],equipment:{chest:{id:\"elytra\",count:1},head:{id:\"iron_helmet\",count:1}}}"); cmd("/summon zombie 32.2 -60 4.5 {NoAI:1b,IsBaby:1b,Rotation:[0f,0f],equipment:{chest:{id:\"elytra\",count:1},head:{id:\"iron_helmet\",count:1}}}"); vista(CameraType.FIRST_PERSON); espera(20); foto("20-soporte-zombi-y-bebe");
        cmd("/tp @p 30.5 -60 -10.5 0 5"); espera(20); foto("21-de-lejos"); cmd("/kill @e[type=!player]"); espera(25);
        // rendimiento: muchas alas a la vez
        for (int k = 0; k < 20; k++) cmd("/summon armor_stand " + (22 + k % 10 * 1.8) + " -60 " + (4 + k / 10 * 3) + " {Rotation:[0f,0f],equipment:{chest:{id:\"elytra\",count:1}}}"); espera(20); foto("22-veinte-soportes"); cmd("/kill @e[type=!player]"); espera(10);
    }
    private void vuelo() {
        vista(CameraType.THIRD_PERSON_BACK); cmd("/tp @p 100.5 120 0.5 0 0"); espera(10); despegar(); ok("vuela", vuela()); orbita(150, 25, "30-despega"); espera(3); orbita(150, 25, "31-despega-b"); espera(3); orbita(150, 25, "32-despega-c"); espera(3); orbita(150, 25, "33-despega-d"); espera(3); orbita(150, 25, "34-despega-e"); espera(25);
        ok("van abiertas", c.computeOnClient(m -> AlasClient.ultima.abanico > 20)); foto("35-planeando"); orbita(180, 40, "36-planeando-arriba"); orbita(0, -10, "37-planeando-frente"); orbita(90, 5, "38-planeando-costado"); orbita(140, -35, "39-planeando-abajo");
        cmd("/give @p firework_rocket 20"); c.runOnClient(m -> m.player.getInventory().setSelectedSlot(0)); espera(4); c.runOnClient(m -> m.player.setXRot(-35)); c.getInput().pressKey(o -> o.keyUse); float max = 0; for (int k = 0; k < 8; k++) { espera(2); float f = c.computeOnClient(m -> AlasClient.ultimo.fuerza()); System.err.println("[Alas] fuerza del aleteo " + f); max = Math.max(max, f); orbita(150, 20, "4" + k + "-cohete"); } ok("con el cohete aletea fuerte", max > .6F);
        espera(40); c.runOnClient(m -> m.player.setXRot(75)); espera(28); orbita(150, 15, "50-en-picada"); orbita(90, 5, "51-en-picada-costado"); ok("en picada las cierra", c.computeOnClient(m -> AlasClient.ultima.abanico < 20)); c.runOnClient(m -> m.player.setXRot(-20)); espera(15); foto("52-sale-de-la-picada");
        cmd("/effect give @p resistance 30 5"); c.runOnClient(m -> m.player.setXRot(30)); hasta(40, () -> !vuela()); espera(3); orbita(145, 10, "53-aterriza"); espera(25); ok("vuelve a plegarlas", c.computeOnClient(m -> AlasClient.ultima.atras > 48)); orbita(145, 10, "54-aterrizado");
        cmd("/item replace entity @p armor.chest with diamond_chestplate"); espera(10); orbita(150, 10, "55-peto-sin-alas");
    }
    // ------------------------------------------------------------------ ayudantes
    private void despegar() { mantener(o -> o.keyJump); espera(4); soltar(o -> o.keyJump); hasta(3, this::vuela); }
    private boolean vuela() { return c.computeOnClient(m -> m.player.isFallFlying()); }
    private void poner(String i) { cmd("/item replace entity @p armor.chest with " + i); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); } private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); espera(1); }
    /** Foto alrededor del jugador (0 de frente, 180 de atras): gira solo la camara, sin que pase el tiempo. */
    private void orbita(float desde, float alto, String n) {
        float[] v = new float[6]; c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float g = p.yBodyRot + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); m.gui.hud.toggle(); });
        foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; m.gui.hud.toggle(); });
    }
    private void espera(int t) { c.waitTicks(t); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Alas] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Alas] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
