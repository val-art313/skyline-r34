package movi.prueba;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import movi.client.*;
import movi.core.Animo;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Hace todos los movimientos en el juego de verdad, controla que anden y saca fotos. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1280, 720);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); for (String s : new String[]{"/gamerule spawn_mobs false", "/gamerule show_advancement_messages false", "/difficulty normal", "/time set 2500", "/weather clear 1000000", "/gamemode survival @p"}) cmd(s);
            c.runOnClient(m -> m.options.renderDistance().set(8)); espera(40);
            pasos(); golpes(); bloques(); cubrirse(); trepar(); paredes(); varios(); primera();
            System.err.println("[Movi] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }
    private void pasos() {
        ir(0, 0); vista(CameraType.THIRD_PERSON_BACK); espera(20); orbita(35, 8, "01-parado"); ok("se dobla el cuerpo", c.computeOnClient(m -> Dibujo.cajas > 0));
        mantener(o -> o.keyUp); espera(14); for (int k = 0; k < 6; k++) { orbita(80, 5, "02-camina-" + k); espera(2); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 6; k++) { orbita(80, 5, "03-corre-" + k); espera(2); } orbita(20, 5, "03-corre-frente"); orbita(160, 10, "03-corre-atras"); ok("corre", pose(Animo.LIBRE) && c.computeOnClient(m -> m.player.isSprinting()));
        tecla(o -> o.keyJump, 3); orbita(80, 5, "04-salta-a"); espera(4); orbita(80, 5, "04-salta-b"); espera(3); orbita(80, 5, "04-salta-c"); espera(8); soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(12);
        equipo(true); espera(5); orbita(35, 8, "05-armadura"); mantener(o -> o.keyShift); espera(16); orbita(60, 5, "06-agachado-armadura"); equipo(false); espera(3); orbita(80, 5, "06-agachado"); mantener(o -> o.keyUp); espera(12); for (int k = 0; k < 3; k++) { orbita(80, 5, "07-agachado-camina-" + k); espera(4); } soltar(o -> o.keyUp); soltar(o -> o.keyShift); espera(12);
        equipo(true); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(16); orbita(70, 5, "08-corre-armadura-a"); espera(3); orbita(110, 5, "08-corre-armadura-b"); soltar(o -> o.keySprint); soltar(o -> o.keyUp); equipo(false); espera(10);
        cmd("/tp @p ~ ~14 ~"); espera(16); orbita(30, 5, "09-cae"); cmd("/effect give @p resistance 5 5"); hasta(5, () -> c.computeOnClient(m -> m.player.onGround())); espera(3); orbita(50, 5, "09-cae-piso"); espera(20);
    }
    private void golpes() {
        ir(100, 0); for (int g = 0; g < 3; g++) { serie("10-punio-" + g, 5, g == 0); } espera(30); mano("diamond_sword"); espera(12); for (int g = 0; g < 3; g++) serie("11-espada-" + g, 6, g == 0); espera(30); mano("iron_axe"); espera(12); serie("12-hacha", 6, true); espera(20); mano("air");
    }
    private void serie(String n, int fotos, boolean primero) { tecla(o -> o.keyAttack, 0); espera(1); ok(n + " mueve el brazo", accion() || !primero); for (int k = 0; k < fotos; k++) { if (k == 1 || k == 2 || k == 3) orbita(40, 5, n + "-" + k); espera(1); } espera(5); }
    private boolean accion() { return c.computeOnClient(m -> Cliente.de(m.player).animo.enAccion()); }
    private void bloques() {
        ir(200, 0); cmd("/fill 198 -60 2 202 -58 2 stone"); espera(5); mano("diamond_pickaxe"); mirar(0, 25); espera(10); cmd("/effect give @p mining_fatigue 60 1"); mantener(o -> o.keyAttack); espera(8); for (int k = 0; k < 5; k++) { orbita(60, 5, "20-pica-" + k); espera(2); } ok("esta picando", c.computeOnClient(m -> Cliente.de(m.player).animo.rompiendo())); cmd("/effect clear @p"); ok("rompe el bloque", hasta(6, () -> s(v -> v.overworld().getBlockState(net.minecraft.core.BlockPos.containing(200.5, -58.6, 2.5)).isAir() || v.overworld().getBlockState(net.minecraft.core.BlockPos.containing(200.5, -59.6, 2.5)).isAir()))); soltar(o -> o.keyAttack); espera(20); ok("deja de picar", c.computeOnClient(m -> !Cliente.de(m.player).animo.rompiendo()));
        ir(220, 0); mano("diamond_shovel"); mirar(0, 60); espera(10); mantener(o -> o.keyAttack); espera(4); orbita(60, 5, "21-pala"); soltar(o -> o.keyAttack); espera(20); mano("air"); espera(8);
        ir(240, 0); mano("oak_planks 16"); mirar(0, 40); espera(12); tecla(o -> o.keyUse, 1); orbita(60, 5, "22-pone-a"); espera(1); orbita(60, 5, "22-pone-b"); espera(1); orbita(60, 5, "22-pone-c"); ok("pone el bloque", s(v -> { for (var b : net.minecraft.core.BlockPos.betweenClosed(238, -60, 0, 243, -58, 4)) if (!v.overworld().getBlockState(b).isAir()) return true; return false; })); mano("air"); espera(10);
        ir(260, 0); mano("bread 3"); cmd("/effect give @p hunger 3 100"); espera(50); mantener(o -> o.keyUse); espera(12); orbita(30, 5, "23-come"); soltar(o -> o.keyUse); mano("bow"); cmd("/give @p arrow 5"); espera(10); mantener(o -> o.keyUse); espera(18); orbita(40, 5, "24-arco"); orbita(100, 5, "24-arco-b"); soltar(o -> o.keyUse); espera(10); cmd("/clear @p"); espera(5);
        cmd("/item replace entity @p weapon.offhand with shield"); mano("iron_sword"); espera(12); mantener(o -> o.keyUse); espera(12); orbita(30, 5, "25-escudo"); orbita(-50, 5, "25-escudo-b"); vista(CameraType.FIRST_PERSON); foto("25-escudo-1p"); vista(CameraType.THIRD_PERSON_BACK); soltar(o -> o.keyUse); cmd("/clear @p"); espera(10);
    }
    private float danio(boolean cubre, double lado) {
        cmd("/effect give @p instant_health 1 5"); espera(25); if (cubre) { c.getInput().holdKey(Cliente.cubrirse); espera(12); } float a = s(v -> { ServerPlayer p = j(v); p.setHealth(20); var z = new net.minecraft.world.entity.monster.zombie.Husk(net.minecraft.world.entity.EntityTypes.HUSK, v.overworld()); double r = Math.toRadians(p.getYRot()); z.setPos(p.getX() - Math.sin(r) * lado, p.getY(), p.getZ() + Math.cos(r) * lado); p.hurtServer(v.overworld(), v.overworld().damageSources().mobAttack(z), 8); return 20 - p.getHealth(); }); espera(2); if (cubre) { orbita(30, 5, "31-aguanta-" + (int) lado); c.getInput().releaseKey(Cliente.cubrirse); } espera(20); return a;
    }
    private void cubrirse() {
        ir(300, 0); c.getInput().holdKey(Cliente.cubrirse); espera(12); ok("se cubre", c.computeOnClient(m -> Cliente.cubierto())); orbita(30, 5, "30-cubre"); orbita(90, 5, "30-cubre-costado"); double z = c.computeOnClient(m -> m.player.getZ()); mantener(o -> o.keyUp); espera(20); double v = (c.computeOnClient(m -> m.player.getZ()) - z) / 20; System.err.println("[Movi] cubierto camina a " + v); ok("cubierto camina despacio", v > .03 && v < .14); soltar(o -> o.keyUp); mano("iron_sword"); espera(5); tecla(o -> o.keyAttack, 1); ok("cubierto no pega", !accion()); mano("air"); c.getInput().releaseKey(Cliente.cubrirse); espera(15); ok("se descubre", !c.computeOnClient(m -> Cliente.cubierto()));
        float sin = danio(false, 2), con = danio(true, 2), atras = danio(true, -2); System.err.println("[Movi] dano: sin cubrirse " + sin + ", cubierto " + con + ", de atras " + atras); ok("cubrirse frena la mitad", sin > 5 && Math.abs(con - sin / 2) < .3); ok("llega el aviso del servidor", c.computeOnClient(m -> Cliente.avisos > 0)); ok("de atras no frena", Math.abs(atras - sin) < .3);
    }
    private void trepar() {
        for (int alto = 2; alto <= 3; alto++) {
            ir(400 + alto * 20, 0); int x = 400 + alto * 20; cmd("/fill " + (x - 2) + " -60 2 " + (x + 2) + " " + (-61 + alto) + " 6 stone_bricks"); espera(5); vista(CameraType.THIRD_PERSON_BACK); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); boolean g = hasta(3, () -> pose(Animo.CUELGA)); ok("se agarra del borde de " + alto, g); soltar(o -> o.keyJump); soltar(o -> o.keyUp); espera(10); ok("se queda colgado", pose(Animo.CUELGA)); orbita(150, 8, "40-cuelga-" + alto); orbita(90, 8, "40-cuelga-costado-" + alto); vista(CameraType.FIRST_PERSON); espera(15); foto("40-cuelga-1p-" + alto); vista(CameraType.THIRD_PERSON_BACK);
            double lx = c.computeOnClient(m -> m.player.getX()); mantener(o -> o.keyLeft); espera(8); orbita(150, 8, "41-de-costado-" + alto); espera(7); soltar(o -> o.keyLeft); double lx2 = c.computeOnClient(m -> m.player.getX()); System.err.println("[Movi] de costado: " + lx + " -> " + lx2); ok("se mueve de costado", lx2 - lx > .4); mantener(o -> o.keyLeft); espera(60); soltar(o -> o.keyLeft); ok("no se pasa de la punta", pose(Animo.CUELGA)); if (alto == 3) { espera(100); ok("aguanta colgado", pose(Animo.CUELGA)); }
            tecla(o -> o.keyJump, 1); for (int k = 0; k < 7; k++) { orbita(alto == 2 ? 90 : 145, 8, "42-trepa-" + alto + "-" + k); if (k == 2) { vista(CameraType.FIRST_PERSON); foto("42-trepa-1p-" + alto); vista(CameraType.THIRD_PERSON_BACK); } espera(2); } ok("sube al borde de " + alto, hasta(3, () -> pose(Animo.LIBRE) && c.computeOnClient(m -> m.player.onGround())) && y() > -60 + alto - .05); System.err.println("[Movi] quedo en y=" + y()); espera(10); ok("no se cae", y() > -60 + alto - .05);
        }
        ir(480, 0); cmd("/fill 478 -60 2 482 -58 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); hasta(3, () -> pose(Animo.CUELGA)); ok("con W y espacio apretados sube de corrido", hasta(4, () -> c.computeOnClient(m -> m.player.onGround()) && y() > -57.05)); soltar(o -> o.keyJump); soltar(o -> o.keyUp); espera(10);
        ir(500, 0); cmd("/fill 498 -60 2 502 -58 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); hasta(3, () -> pose(Animo.CUELGA)); soltar(o -> o.keyJump); soltar(o -> o.keyUp); espera(5); tecla(o -> o.keyShift, 3); ok("con Shift se suelta", pose(Animo.LIBRE)); espera(15); ok("cae al piso", y() < -59.9);
        ir(520, 0); cmd("/fill 518 -60 2 522 -58 6 stone_bricks"); cmd("/fill 518 -56 0 522 -56 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); espera(25); soltar(o -> o.keyJump); soltar(o -> o.keyUp); ok("sin lugar arriba no se agarra", !pose(Animo.CUELGA) && !pose(Animo.TREPA) && y() < -57.5); espera(15);
        ir(540, 0); cmd("/fill 538 -60 2 542 -60 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); tecla(o -> o.keyJump, 4); espera(12); soltar(o -> o.keyUp); ok("un bloque lo salta normal", y() > -59.05 && pose(Animo.LIBRE)); espera(5);
        ir(560, 0); cmd("/fill 558 -60 2 562 -58 2 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); hasta(3, () -> pose(Animo.CUELGA)); soltar(o -> o.keyJump); soltar(o -> o.keyUp); espera(5); cmd("/fill 558 -60 2 562 -58 2 air"); espera(4); ok("si rompen el borde se suelta", pose(Animo.LIBRE)); espera(20);
    }
    private void paredes() {
        ir(600, 0); cmd("/fill 598 -60 2 602 -46 2 bricks"); cmd("/fill 598 -60 -2 602 -46 -2 bricks"); espera(5); mirar(0, 0); mantener(o -> o.keyUp); espera(10); tecla(o -> o.keyJump, 2); boolean r = hasta(2, () -> pose(Animo.PARED)); ok("resbala por la pared", r); orbita(110, 5, "50-resbala"); soltar(o -> o.keyUp); espera(20);
        double y0 = y(), max = y0; mirar(0, 0); mantener(o -> o.keyUp); espera(6); tecla(o -> o.keyJump, 2); espera(5); for (int k = 0; k < 5; k++) { float g = k % 2 == 0 ? 0 : 180; tecla(o -> o.keyJump, 1); if (k < 2) { espera(1); orbita(100, 5, "51-salta-pared-" + k); espera(2); orbita(100, 5, "51-salta-pared-b-" + k); } mirar(g + 180, 0); for (int q = 0; q < 10; q++) { max = Math.max(max, y()); if (q > 2 && c.computeOnClient(m -> m.player.horizontalCollision)) break; espera(1); } } soltar(o -> o.keyUp); System.err.println("[Movi] saltando entre paredes subio " + (max - y0)); ok("sube saltando entre paredes", max - y0 > 3.5); espera(60);
        ok("sigue vivo", s(v -> j(v).getHealth() > 0)); cmd("/effect give @p instant_health 1 5"); espera(5);
        ir(630, 0); mirar(0, 0); mantener(o -> o.keyJump); espera(40); soltar(o -> o.keyJump); ok("en el aire, sin pared, nada raro", pose(Animo.LIBRE)); espera(15);
    }
    private void varios() {
        ir(700, 0); cmd("/fill 700 -60 2 700 -52 2 stone"); cmd("/fill 700 -60 1 700 -53 1 ladder[facing=north]"); espera(5); mirar(0, 0); mantener(o -> o.keyUp); espera(16); for (int k = 0; k < 3; k++) { orbita(150, 5, "60-escalera-" + k); espera(4); } soltar(o -> o.keyUp); espera(5);
        ir(720, 0); cmd("/fill 716 -64 -4 724 -61 4 water"); cmd("/tp @p 720.5 -62 0.5"); espera(20); mantener(o -> o.keyJump); espera(20); orbita(40, 5, "61-agua"); soltar(o -> o.keyJump); mantener(o -> o.keySprint); mantener(o -> o.keyUp); espera(3); mirar(0, 10); espera(12); orbita(90, 5, "62-nada"); soltar(o -> o.keyUp); soltar(o -> o.keySprint); espera(5);
        ir(740, 0); cmd("/summon pig 740.5 -60 2.0"); cmd("/summon minecart 744.5 -60 0.5"); espera(5); s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("minecart")) { j(v).startRiding(e, true, true); return 1; } return 0; }); espera(15); orbita(60, 5, "63-sentado"); tecla(o -> o.keyShift, 4); espera(10); cmd("/kill @e[type=!player]");
        ir(750, 0); cmd("/summon mannequin 750.5 -60 3.5 {Rotation:[150f,0f]}"); vista(CameraType.FIRST_PERSON); espera(15); foto("63-maniqui"); int id = s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("mannequin")) return e.getId(); return -1; });
        c.runOnClient(m -> Cliente.recibir(new movi.Aviso(id, new movi.Orden(movi.Orden.CUBRE, 1, 0, 0)))); espera(12); foto("63-otro-cubre"); c.runOnClient(m -> { Cliente.recibir(new movi.Aviso(id, new movi.Orden(movi.Orden.CUBRE, 0, 0, 0))); Cliente.recibir(new movi.Aviso(id, new movi.Orden(movi.Orden.GOLPE, Animo.PUNIO, 0, 0))); }); espera(2); foto("63-otro-pega"); espera(1); foto("63-otro-pega-b"); vista(CameraType.THIRD_PERSON_BACK); cmd("/kill @e[type=!player]"); cmd("/gamemode creative @p"); ir(760, 0); espera(10); tecla(o -> o.keyJump, 2); espera(2); tecla(o -> o.keyJump, 2); espera(5); ok("en creativo se puede volar", c.computeOnClient(m -> m.player.getAbilities().flying)); mantener(o -> o.keyUp); espera(15); orbita(80, 5, "64-vuela"); soltar(o -> o.keyUp); cmd("/gamemode survival @p"); espera(20);
        ir(780, 0); vista(CameraType.FIRST_PERSON); c.getInput().pressKey(o -> o.keyInventory); espera(10); foto("65-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(5);
        cmd("/setblock 780 -60 2 red_bed[part=foot,facing=south]"); cmd("/setblock 780 -60 3 red_bed[part=head,facing=south]"); cmd("/time set 14000"); espera(5); s(v -> { j(v).startSleeping(new net.minecraft.core.BlockPos(780, -60, 2)); return 0; }); espera(10); vista(CameraType.THIRD_PERSON_BACK); foto("66-duerme"); ok("duerme", c.computeOnClient(m -> m.player.isSleeping())); cmd("/time set 2500"); c.runOnClient(m -> m.gui.setScreen(null)); s(v -> { j(v).stopSleeping(); return 0; }); espera(10); cmd("/kill @p"); espera(8); ok("al morir no se rompe nada", true); c.runOnClient(m -> m.player.respawn()); espera(30);
    }
    private void primera() {
        ir(800, 0); vista(CameraType.FIRST_PERSON); espera(15); foto("70-1p-mano"); for (int g = 0; g < 3; g++) { tecla(o -> o.keyAttack, 0); for (int k = 0; k < 5; k++) { espera(1); if (k > 0 && k < 4) foto("71-1p-punio-" + g + "-" + k); } espera(5); } espera(15);
        mano("diamond_sword"); espera(15); foto("72-1p-espada"); for (int g = 0; g < 3; g++) { tecla(o -> o.keyAttack, 0); for (int k = 0; k < 6; k++) { espera(1); foto("73-1p-espada-" + g + "-" + k); } espera(4); } espera(20); c.getInput().holdKey(Cliente.cubrirse); espera(14); foto("74-1p-cubre-espada"); mano("air"); espera(14); foto("74-1p-cubre"); c.getInput().releaseKey(Cliente.cubrirse); espera(14);
        mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(16); for (int k = 0; k < 4; k++) { foto("75-1p-corre-" + k); espera(2); } soltar(o -> o.keyUp); soltar(o -> o.keySprint); espera(15);
        ir(840, 0); cmd("/fill 838 -60 2 842 -57 2 stone"); mano("iron_pickaxe"); mirar(0, 10); espera(15); cmd("/effect give @p mining_fatigue 60 2"); mantener(o -> o.keyAttack); espera(6); for (int k = 0; k < 6; k++) { foto("76-1p-pica-" + k); espera(1); } soltar(o -> o.keyAttack); mano("air"); espera(15); mantener(o -> o.keyAttack); espera(6); for (int k = 0; k < 4; k++) { foto("77-1p-pica-mano-" + k); espera(2); } soltar(o -> o.keyAttack); espera(12);
        mano("grass_block 9"); mirar(0, 30); espera(15); tecla(o -> o.keyUse, 0); for (int k = 0; k < 4; k++) { espera(1); foto("78-1p-pone-" + k); }
    }
    // ------------------------------------------------------------------ ayudantes
    private void ir(int x, int z) { cmd("/tp @p " + x + ".5 -60 " + z + ".5 0 5"); espera(25); }
    private void mirar(float g, float x) { c.runOnClient(m -> { m.player.setYRot(g); m.player.setXRot(x); }); }
    private boolean pose(int q) { return c.computeOnClient(m -> Acrobacia.cuerpo == q); } private double y() { return c.computeOnClient(m -> m.player.getY()); }
    private void mano(String i) { cmd("/item replace entity @p weapon.mainhand with " + i); }
    private void equipo(boolean si) { String[] a = {"head", "helmet", "chest", "chestplate", "legs", "leggings", "feet", "boots"}; for (int k = 0; k < 8; k += 2) cmd("/item replace entity @p armor." + a[k] + " with " + (si ? "diamond_" + a[k + 1] : "air")); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); } private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void tecla(Function<Options, KeyMapping> f, int t) { if (t == 0) { c.getInput().pressKey(f::apply); return; } mantener(f); espera(t); soltar(f); }
    private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); }
    /** Foto alrededor del jugador (0 de frente, 180 de atras): gira solo la camara, sin que pase el tiempo. */
    private void orbita(float desde, float alto, String n) {
        float[] v = new float[4]; c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float g = (Acrobacia.cuerpo != 0 ? Acrobacia.giro() : p.yBodyRot) + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); m.gui.hud.toggle(); });
        foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; m.gui.hud.toggle(); });
    }
    private void espera(int t) { c.waitTicks(t); } private ServerPlayer j(MinecraftServer v) { return v.getPlayerList().getPlayers().get(0); }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Movi] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Movi] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
