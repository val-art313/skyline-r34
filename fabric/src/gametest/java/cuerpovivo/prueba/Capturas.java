package cuerpovivo.prueba;

import cuerpovivo.*;
import cuerpovivo.cliente.*;
import cuerpovivo.nucleo.Acciones;
import cuerpovivo.nucleo.Datos;
import net.minecraft.core.BlockPos;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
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
    private ClientGameTestContext c;
    private TestSingleplayerContext w;
    private int mal;

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1280, 720);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender();
            for (String s : new String[]{"/gamerule spawn_mobs false", "/gamerule show_advancement_messages false", "/gamerule send_command_feedback false", "/difficulty normal", "/time set 2500", "/weather clear 1000000", "/gamemode survival @p"}) cmd(s);
            c.runOnClient(m -> m.options.renderDistance().set(8)); espera(40);
            if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("tabla_cometa")) juntos(); else { String p = System.getProperty("cuerpo.parte", ""); if (!p.equals("2")) { abajo(); primera(); pasos(); golpes(); } if (!p.equals("1")) { bloques(); cubrirse(); trepar(); varios(); } }
            System.err.println("[Vivo] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }

    // ---- primera persona: el cuerpo y la mano
    private void primera() {
        ir(0, 0); vista(CameraType.FIRST_PERSON); mirar(0, 0); espera(10); foto("01-ojos-0"); for (int a : new int[]{30, 40, 50, 60, 70, 90}) { mirar(0, a); espera(8); foto("01-ojos-" + a); }
        ok("dibuja el cuerpo en primera persona", c.computeOnClient(m -> Primera.veces > 0));
        c.getInput().pressKey(Cliente.verCuerpo); espera(4); int n = c.computeOnClient(m -> Primera.veces); espera(5); ok("la tecla Y lo saca", c.computeOnClient(m -> Primera.veces) == n); foto("01-sin-cuerpo"); c.getInput().pressKey(Cliente.verCuerpo); espera(4); ok("y lo vuelve a poner", c.computeOnClient(m -> Primera.veces) > n);
        equipo(true); espera(5); mirar(0, 65); espera(6); foto("02-ojos-armadura"); mirar(0, 40); espera(5); foto("02-ojos-armadura-40"); equipo(false);
        mirar(0, 60); mantener(o -> o.keyUp); espera(12); for (int k = 0; k < 4; k++) { foto("03-ojos-camina-" + k); espera(2); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 4; k++) { foto("04-ojos-corre-" + k); espera(2); } mirar(0, 5); espera(6); for (int k = 0; k < 6; k++) { foto("05-1p-corre-" + k); espera(1); } mirar(0, 60); espera(5); tecla(o -> o.keyJump, 2); espera(3); foto("06-ojos-salta-a"); espera(4); foto("06-ojos-salta-b"); espera(6); soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(10);
        mantener(o -> o.keyShift); espera(14); foto("07-ojos-agachado"); mirar(0, 85); espera(5); foto("07-ojos-agachado-85"); soltar(o -> o.keyShift); espera(10);
        mirar(0, 3); espera(10); foto("10-1p-mano"); for (int g = 0; g < 3; g++) { tecla(o -> o.keyAttack, 0); for (int k = 0; k < 6; k++) { espera(1); foto("11-1p-punio-" + g + "-" + k); } espera(4); } espera(20);
        mano("diamond_sword"); espera(20); foto("12-1p-espada"); for (int g = 0; g < 3; g++) { tecla(o -> o.keyAttack, 0); for (int k = 0; k < 7; k++) { espera(1); foto("13-1p-tajo-" + g + "-" + k); } espera(3); } espera(20);
        c.getInput().holdKey(Cliente.cubrirse); espera(14); foto("14-1p-cubre-espada"); mano("air"); espera(16); foto("14-1p-cubre"); mirar(0, 55); espera(5); foto("14-ojos-cubre"); mirar(0, 3); c.getInput().releaseKey(Cliente.cubrirse); mano("diamond_sword"); espera(14); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 4; k++) { foto("15-1p-corre-espada-" + k); espera(2); } mirar(0, 60); espera(4); foto("15-ojos-corre-espada"); soltar(o -> o.keyUp); soltar(o -> o.keySprint); espera(15);
        ir(40, 0); cmd("/fill 38 -60 2 42 -57 2 stone"); mano("iron_pickaxe"); mirar(0, 10); espera(15); cmd("/effect give @p mining_fatigue 60 2 true"); mantener(o -> o.keyAttack); espera(12); for (int k = 0; k < 10; k++) { foto("16-1p-pica-" + k); espera(1); } soltar(o -> o.keyAttack); mano("air"); espera(15); mantener(o -> o.keyAttack); espera(12); for (int k = 0; k < 6; k++) { foto("17-1p-pica-mano-" + k); espera(1); } soltar(o -> o.keyAttack); espera(12);
        mano("grass_block 9"); mirar(0, 30); espera(15); tecla(o -> o.keyUse, 0); for (int k = 0; k < 5; k++) { espera(1); foto("18-1p-pone-" + k); } cmd("/effect clear @p"); mano("filled_map"); espera(15); foto("19-1p-mapa"); mano("air"); espera(5);
        cmd("/item replace entity @p weapon.offhand with shield"); mano("iron_sword"); espera(12); foto("19-1p-escudo-quieto"); mantener(o -> o.keyUse); espera(12); foto("19-1p-escudo"); soltar(o -> o.keyUse); cmd("/clear @p"); espera(10);
    }
    // ---- mirando para abajo: los brazos en el cuerpo y ninguna mano suelta
    private boolean brazos() { return c.computeOnClient(m -> Primera.brazos()); }
    private void abajo() {
        ir(0, 20); vista(CameraType.FIRST_PERSON); mirar(0, 0); espera(12); ok("mirando al frente se ve la mano", !brazos()); foto("00-frente"); mirar(0, 60); for (int k = 0; k < 6; k++) { foto("00-baja-" + k); espera(1); } espera(8); ok("mirando para abajo los brazos van en el cuerpo", brazos());
        for (int a : new int[]{50, 60, 70, 80, 90}) { mirar(0, a); espera(8); foto("00-brazos-" + a); }
        mirar(0, 75); mano("diamond_sword"); espera(12); foto("00-espada"); for (int g = 0; g < 2; g++) { tecla(o -> o.keyAttack, 0); for (int k = 0; k < 4; k++) { espera(1); foto("00-espada-pega-" + g + "-" + k); } espera(4); } cmd("/item replace entity @p weapon.offhand with shield"); espera(12); foto("00-escudo"); mantener(o -> o.keyUse); espera(12); foto("00-escudo-cubre"); soltar(o -> o.keyUse); cmd("/clear @p"); espera(8);
        mirar(0, 65); mantener(o -> o.keyUp); espera(14); for (int k = 0; k < 4; k++) { foto("00-camina-" + k); espera(1); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 5; k++) { foto("00-corre-" + k); espera(1); } soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(12); mantener(o -> o.keyShift); espera(14); foto("00-agachado"); soltar(o -> o.keyShift); equipo(true); espera(10); foto("00-armadura"); equipo(false);
        mano("diamond_shovel"); mirar(0, 80); espera(12); cmd("/effect give @p mining_fatigue 60 3 true"); mantener(o -> o.keyAttack); espera(10); for (int k = 0; k < 6; k++) { foto("00-cava-" + k); espera(1); } soltar(o -> o.keyAttack); cmd("/effect clear @p"); mano("stone 9"); ir(20, 20); mirar(0, 60); espera(15); foto("00-bloque"); tecla(o -> o.keyUse, 1); foto("00-bloque-pone-a"); espera(1); foto("00-bloque-pone-b"); mano("bow"); cmd("/give @p arrow 5"); espera(12); mantener(o -> o.keyUse); espera(18); foto("00-arco"); soltar(o -> o.keyUse); mano("bread"); espera(12); foto("00-pan");
        mano("filled_map"); espera(14); ok("con un mapa en la mano se ve el mapa", !brazos()); foto("00-mapa"); mano("air"); espera(10); c.getInput().holdKey(Cliente.cubrirse); espera(14); foto("00-cubre"); c.getInput().releaseKey(Cliente.cubrirse); mirar(0, 10); espera(10); ok("al levantar la vista vuelve la mano", !brazos()); foto("00-vuelve"); mirar(0, 80); espera(10); c.getInput().pressKey(Cliente.verCuerpo); espera(12); ok("sin cuerpo se ve la mano", !brazos()); c.getInput().pressKey(Cliente.verCuerpo); espera(5); cmd("/clear @p");
    }
    // ---- con todos los otros mods del autor puestos
    private void sube(String tipo, int x) {
        ir(x, 0); cmd("/summon " + tipo + " " + (x + 6) + ".5 -60 0.5"); espera(20); boolean si = s(v -> { for (var e : v.overworld().getAllEntities()) if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(tipo) && e.distanceToSqr(j(v)) < 400) return j(v).startRiding(e, true, true); return false; }); espera(25); String n = tipo.substring(tipo.indexOf(':') + 1); ok("se sube a " + n, si && c.computeOnClient(m -> m.player.isPassenger()));
        vista(CameraType.FIRST_PERSON); mirar(c.computeOnClient(m -> m.player.getVehicle() == null ? 0F : m.player.getVehicle().getYRot()), 5); espera(12); foto("80-" + n + "-frente"); mirar(c.computeOnClient(m -> m.player.getYRot()), 60); espera(14); foto("80-" + n + "-abajo"); mirar(c.computeOnClient(m -> m.player.getYRot()), 10); espera(5); orbita(50, 12, "80-" + n + "-afuera"); s(v -> { j(v).stopRiding(); return 0; }); espera(5); cmd("/kill @e[type=!player]"); espera(10);
    }
    private void juntos() {
        ir(0, 0); vista(CameraType.FIRST_PERSON); mirar(0, 70); espera(20); ok("con todos los mods: brazos en el cuerpo", brazos()); foto("81-brazos");
        c.getInput().holdKey(Cliente.cubrirse); espera(12); ok("la V cubre aunque otro mod la use", c.computeOnClient(m -> Cliente.cubierto())); c.getInput().releaseKey(Cliente.cubrirse); espera(10); int n = c.computeOnClient(m -> Primera.veces); c.getInput().pressKey(Cliente.verCuerpo); espera(6); int q = c.computeOnClient(m -> Primera.veces); espera(5); ok("la Y saca el cuerpo", q >= n && c.computeOnClient(m -> Primera.veces) == q); c.getInput().pressKey(Cliente.verCuerpo); espera(5);
        cmd("/item replace entity @p armor.chest with elytra"); espera(15); foto("82-alas-abajo"); mirar(0, 0); espera(10); foto("82-alas-frente"); vista(CameraType.THIRD_PERSON_BACK); espera(5); orbita(150, 8, "82-alas"); mantener(o -> o.keyShift); espera(14); orbita(110, 8, "82-alas-agachado"); soltar(o -> o.keyShift); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(16); orbita(110, 8, "82-alas-corre"); soltar(o -> o.keyUp); soltar(o -> o.keySprint); espera(10);
        cmd("/item replace entity @p armor.chest with garras_mecanicas:garras"); espera(40); orbita(150, 8, "83-garras"); vista(CameraType.FIRST_PERSON); mirar(0, 70); espera(14); foto("83-garras-abajo"); mirar(0, 0); vista(CameraType.THIRD_PERSON_BACK);
        ir(120, 0); cmd("/fill 118 -60 2 122 -50 4 stone_bricks"); espera(10); mantener(o -> o.keyUp); boolean[] mal2 = {false}; for (int k = 0; k < 60; k++) { espera(1); if (!borde(Datos.LIBRE)) mal2[0] = true; if (k == 40) orbita(120, 8, "83-garras-trepa"); } mantener(o -> o.keyJump); for (int k = 0; k < 30; k++) { espera(1); if (!borde(Datos.LIBRE)) mal2[0] = true; } soltar(o -> o.keyJump); soltar(o -> o.keyUp); ok("con las garras puestas trepan las garras", !mal2[0]); ok("las garras trepan", y() > -58); espera(5); cmd("/item replace entity @p armor.chest with air"); espera(30);
        ir(140, 0); mano("tabla_cometa:tabla"); espera(20); orbita(40, 8, "84-tabla-mano"); mantener(o -> o.keyUp); espera(12); orbita(80, 8, "84-tabla-mano-camina"); soltar(o -> o.keyUp); vista(CameraType.FIRST_PERSON); mirar(0, 70); espera(14); foto("84-tabla-mano-abajo"); ir(160, 0); mirar(0, 20); tecla(o -> o.keyUse, 1); espera(30); ok("se sube a la tabla", c.computeOnClient(m -> m.player.isPassenger())); orbita(40, 8, "85-tabla"); mantener(o -> o.keyUp); espera(20); orbita(80, 8, "85-tabla-anda"); soltar(o -> o.keyUp); vista(CameraType.FIRST_PERSON); mirar(c.computeOnClient(m -> m.player.getYRot()), 70); espera(14); foto("85-tabla-abajo"); mirar(c.computeOnClient(m -> m.player.getYRot()), 0); s(v -> { j(v).stopRiding(); return 0; }); espera(20); cmd("/kill @e[type=!player]"); cmd("/clear @p");
        String[] t = {"skyline_r34:skyline", "skyline_r34:nsx", "skyline_r34:tractor", "taladradora:taladradora"}; for (int k = 0; k < t.length; k++) sube(t[k], 200 + k * 60);
        String[] it = {"arenas_vivas:calabaza", "clown_stand:stand", "parlante_portatil:parlante", "portales_arcanos:anillo_arcano", "apagon:linterna", "ajedrez_pelusa:tablero", "amiga_bufona:cascabel"}; ir(500, 0); for (String i : it) { mano(i); vista(CameraType.FIRST_PERSON); mirar(0, 70); espera(14); foto("86-" + i.substring(i.indexOf(':') + 1) + "-abajo"); } cmd("/clear @p");
        ir(520, 0); vista(CameraType.THIRD_PERSON_BACK); cmd("/item replace entity @p weapon.mainhand with arenas_vivas:calabaza"); espera(5); tecla(o -> o.keyUse, 1); espera(20); orbita(150, 8, "87-calabaza-puesta"); vista(CameraType.FIRST_PERSON); mirar(0, 70); espera(14); foto("87-calabaza-puesta-abajo"); mirar(0, 0); espera(5);
        KeyMapping g = c.computeOnClient(m -> { for (KeyMapping k : m.options.keyMappings) if (k.getName().equals("key.arenas_vivas.ojo")) return k; return null; }); c.getInput().pressKey(g); espera(15); mantener(o -> o.keyDown); espera(12); soltar(o -> o.keyDown); espera(6); foto("88-ojo"); ok("mira por el ojo", c.computeOnClient(m -> m.getCameraEntity() != m.player)); ok("desde el ojo se ve el cuerpo propio", c.computeOnClient(m -> Cliente.propio)); c.getInput().pressKey(g); espera(60); ok("vuelve del ojo", c.computeOnClient(m -> m.getCameraEntity() == m.player)); cmd("/clear @p"); golpes(); ok("sigue vivo", c.computeOnClient(m -> m.player.isAlive()));
    }
    // ---- tercera persona
    private void pasos() {
        ir(80, 0); vista(CameraType.THIRD_PERSON_BACK); espera(10); orbita(35, 8, "20-parado");
        mantener(o -> o.keyUp); espera(14); for (int k = 0; k < 5; k++) { orbita(80, 5, "21-camina-" + k); espera(2); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 6; k++) { orbita(80, 5, "22-corre-" + k); espera(1); } orbita(20, 5, "22-corre-frente"); orbita(160, 10, "22-corre-atras"); ok("corre", c.computeOnClient(m -> m.player.isSprinting()) && borde(Datos.LIBRE));
        tecla(o -> o.keyJump, 3); orbita(80, 5, "23-salta-a"); espera(4); orbita(80, 5, "23-salta-b"); espera(3); orbita(80, 5, "23-salta-c"); espera(8); soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(12);
        mantener(o -> o.keyLeft); espera(12); orbita(0, 5, "24-de-costado"); soltar(o -> o.keyLeft); espera(10); mantener(o -> o.keyDown); espera(12); for (int k = 0; k < 3; k++) { orbita(80, 5, "24-atras-" + k); espera(3); } soltar(o -> o.keyDown); espera(8); mano("diamond_sword"); espera(6); orbita(35, 8, "20-parado-espada"); mantener(o -> o.keyUp); espera(14); for (int k = 0; k < 3; k++) { orbita(60, 5, "21-camina-espada-" + k); espera(3); } mantener(o -> o.keySprint); espera(12); for (int k = 0; k < 3; k++) { orbita(60, 5, "22-corre-espada-" + k); espera(2); } soltar(o -> o.keySprint); soltar(o -> o.keyUp); mano("air"); espera(10); equipo(true); espera(8); orbita(35, 8, "25-armadura"); mantener(o -> o.keyShift); espera(16); orbita(60, 5, "26-agachado-armadura"); equipo(false); espera(3); orbita(80, 5, "26-agachado"); orbita(25, 5, "26-agachado-frente"); mantener(o -> o.keyUp); espera(12); for (int k = 0; k < 3; k++) { orbita(80, 5, "27-agachado-camina-" + k); espera(4); } soltar(o -> o.keyUp); soltar(o -> o.keyShift); espera(12);
        cmd("/tp @p ~ ~14 ~"); espera(16); orbita(30, 5, "28-cae"); cmd("/effect give @p resistance 5 5 true"); hasta(5, () -> c.computeOnClient(m -> m.player.onGround())); espera(2); orbita(60, 5, "28-cae-piso"); espera(20);
    }
    private void golpes() {
        ir(100, 0); for (int g = 0; g < 3; g++) serie("30-punio-" + g); espera(30); mano("diamond_sword"); espera(12); for (int g = 0; g < 3; g++) serie("31-espada-" + g); espera(30); mano("iron_axe"); espera(12); serie("32-hacha-0"); serie("32-hacha-1"); espera(30); mano("air");
        ok("no queda ningun gesto colgado", !gesto());
    }
    private void serie(String n) { tecla(o -> o.keyAttack, 0); espera(1); ok(n + " mueve el brazo", gesto()); for (int k = 0; k < 6; k++) { if (k > 0 && k < 5) orbita(40, 5, n + "-" + k); espera(1); } espera(4); }
    private boolean gesto() { return c.computeOnClient(m -> { for (var g : Cliente.de(m.player).animo.gestos) if (g.cual != 0) return true; return false; }); }
    private boolean trabaja() { return c.computeOnClient(m -> Cliente.de(m.player).animo.trabajando()); }
    private void bloques() {
        ir(200, 0); cmd("/fill 198 -60 2 202 -58 2 stone"); espera(5); mano("diamond_pickaxe"); mirar(0, 25); espera(10); cmd("/effect give @p mining_fatigue 60 1 true"); mantener(o -> o.keyAttack); espera(8); for (int k = 0; k < 6; k++) { orbita(60, 5, "40-pica-" + k); espera(2); } ok("esta picando", trabaja()); cmd("/effect clear @p");
        ok("rompe el bloque", hasta(6, () -> s(v -> { for (var b : BlockPos.betweenClosed(200, -60, 2, 200, -58, 2)) if (v.overworld().getBlockState(b).isAir()) return true; return false; }))); soltar(o -> o.keyAttack); espera(20); ok("deja de picar", !trabaja());
        ir(220, 0); mano("diamond_shovel"); mirar(0, 60); espera(10); mantener(o -> o.keyAttack); espera(5); orbita(60, 5, "41-pala"); soltar(o -> o.keyAttack); espera(20); mano("air"); espera(8);
        ir(240, 0); mano("oak_planks 1"); mirar(0, 40); espera(12); tecla(o -> o.keyUse, 1); orbita(60, 5, "42-pone-a"); espera(1); orbita(60, 5, "42-pone-b"); ok("gesto de poner", c.computeOnClient(m -> Cliente.de(m.player).animo.gestos[0].cual == Acciones.PONER)); espera(1); orbita(60, 5, "42-pone-c"); ok("pone el bloque", s(v -> { for (var b : BlockPos.betweenClosed(238, -60, 0, 243, -58, 4)) if (!v.overworld().getBlockState(b).isAir()) return true; return false; })); mano("air"); espera(10);
        ir(250, 0); mano("snowball 3"); mirar(0, 0); espera(12); tecla(o -> o.keyUse, 1); orbita(60, 5, "43-lanza-a"); espera(2); orbita(60, 5, "43-lanza-b"); ok("gesto de lanzar", c.computeOnClient(m -> Cliente.de(m.player).animo.gestos[0].cual == Acciones.LANZAR)); espera(12);
        ir(260, 0); mano("bread 3"); cmd("/effect give @p hunger 3 100 true"); espera(50); mantener(o -> o.keyUse); espera(12); orbita(30, 5, "44-come"); soltar(o -> o.keyUse); mano("bow"); cmd("/give @p arrow 5"); espera(10); mantener(o -> o.keyUse); espera(18); orbita(40, 5, "45-arco"); soltar(o -> o.keyUse); espera(10); cmd("/clear @p"); espera(5);
        cmd("/item replace entity @p weapon.offhand with shield"); mano("iron_sword"); espera(12); mantener(o -> o.keyUse); espera(12); orbita(30, 5, "46-escudo"); soltar(o -> o.keyUse); cmd("/clear @p"); espera(10);
    }
    private float danio(boolean cubre, double lejos) {
        cmd("/effect give @p instant_health 1 5 true"); espera(25); if (cubre) { c.getInput().holdKey(Cliente.cubrirse); espera(12); }
        float a = s(v -> { ServerPlayer p = j(v); p.setHealth(20); var z = new net.minecraft.world.entity.monster.zombie.Husk(net.minecraft.world.entity.EntityTypes.HUSK, v.overworld()); double r = Math.toRadians(p.getYRot()); z.setPos(p.getX() - Math.sin(r) * lejos, p.getY(), p.getZ() + Math.cos(r) * lejos); p.hurtServer(v.overworld(), v.overworld().damageSources().mobAttack(z), 8); return 20 - p.getHealth(); });
        espera(2); if (cubre) { orbita(30, 5, "51-aguanta-" + (lejos > 0 ? "frente" : "atras")); c.getInput().releaseKey(Cliente.cubrirse); } espera(20); return a;
    }
    private void cubrirse() {
        ir(300, 0); c.getInput().holdKey(Cliente.cubrirse); espera(12); ok("se cubre", c.computeOnClient(m -> Cliente.cubierto())); orbita(30, 5, "50-cubre"); orbita(90, 5, "50-cubre-costado");
        double z = c.computeOnClient(m -> m.player.getZ()); mantener(o -> o.keyUp); espera(20); double v = (c.computeOnClient(m -> m.player.getZ()) - z) / 20; ok("cubierto camina despacio: " + v, v > .03 && v < .14); soltar(o -> o.keyUp); mano("iron_sword"); espera(5); tecla(o -> o.keyAttack, 1); ok("cubierto no pega", !gesto()); mano("air"); c.getInput().releaseKey(Cliente.cubrirse); espera(15); ok("se descubre", !c.computeOnClient(m -> Cliente.cubierto()));
        float sin = danio(false, 2), con = danio(true, 2), atras = danio(true, -2); ok("cubrirse frena la mitad: " + sin + " -> " + con, sin > 5 && Math.abs(con - sin / 2) < .3); ok("de atras no frena: " + atras, Math.abs(atras - sin) < .3); ok("llega el aviso del servidor", c.computeOnClient(m -> Cliente.avisos > 0));
    }
    private void agarrarse(int x, int alto) { ir(x, 0); cmd("/fill " + (x - 2) + " -60 2 " + (x + 2) + " " + (-61 + alto) + " 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); boolean g = hasta(3, () -> borde(Datos.CUELGA)); soltar(o -> o.keyJump); soltar(o -> o.keyUp); ok("se agarra del borde de " + alto, g); }
    private void trepar() {
        for (int alto = 2; alto <= 3; alto++) {
            int x = 400 + alto * 20; vista(CameraType.THIRD_PERSON_BACK); agarrarse(x, alto); espera(12); ok("se queda colgado", borde(Datos.CUELGA)); orbita(150, 8, "60-cuelga-" + alto); orbita(90, 8, "60-cuelga-costado-" + alto); vista(CameraType.FIRST_PERSON); espera(15); foto("60-1p-cuelga-" + alto); mirar(0, 60); espera(4); foto("60-ojos-cuelga-" + alto); mirar(0, 5); vista(CameraType.THIRD_PERSON_BACK);
            double lx = c.computeOnClient(m -> m.player.getX()); mantener(o -> o.keyLeft); espera(8); orbita(150, 8, "61-de-costado-" + alto); espera(7); soltar(o -> o.keyLeft); double lx2 = c.computeOnClient(m -> m.player.getX()); ok("se mueve de costado: " + (lx2 - lx), lx2 - lx > .4); mantener(o -> o.keyLeft); espera(60); soltar(o -> o.keyLeft); ok("no se pasa de la punta", borde(Datos.CUELGA)); if (alto == 3) { espera(100); ok("aguanta colgado", borde(Datos.CUELGA)); }
            boolean ojos = alto == 2; if (ojos) vista(CameraType.FIRST_PERSON); tecla(o -> o.keyJump, 1); for (int k = 0; k < 7; k++) { if (ojos) foto("62-1p-trepa-" + k); else orbita(120, 8, "62-trepa-" + k); espera(2); } vista(CameraType.THIRD_PERSON_BACK);
            ok("sube al borde de " + alto, hasta(3, () -> borde(Datos.LIBRE) && c.computeOnClient(m -> m.player.onGround())) && y() > -60 + alto - .05); espera(10); ok("no se cae", y() > -60 + alto - .05); double zs = c.computeOnClient(m -> m.player.getZ()); ok("no sigue solo: z " + zs, zs > 2 && zs < 3);
        }
        ir(480, 0); cmd("/fill 478 -60 2 482 -58 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); hasta(3, () -> borde(Datos.CUELGA)); espera(50); ok("con W y espacio apretados se queda colgado", borde(Datos.CUELGA) && y() < -57.5); orbita(120, 8, "63-espera"); soltar(o -> o.keyJump); espera(3); mantener(o -> o.keyJump); ok("con otro espacio sube", hasta(4, () -> borde(Datos.LIBRE) && c.computeOnClient(m -> m.player.onGround()) && y() > -57.05)); espera(6); double z1 = c.computeOnClient(m -> m.player.getZ()); ok("arriba camina de una con W apretada: z " + z1 + " y " + y(), z1 > 2.8 && Math.abs(y() + 57) < .05); orbita(120, 8, "63-arriba"); soltar(o -> o.keyJump); soltar(o -> o.keyUp); espera(10);
        agarrarse(500, 3); espera(5); tecla(o -> o.keyShift, 3); ok("con Shift se suelta", borde(Datos.LIBRE)); espera(15); ok("cae al piso", y() < -59.9);
        agarrarse(510, 3); espera(5); mirar(180, 0); espera(3); tecla(o -> o.keyJump, 1); espera(3); ok("de espaldas se tira para atras", borde(Datos.LIBRE)); espera(20);
        ir(520, 0); cmd("/fill 518 -60 2 522 -58 6 stone_bricks"); cmd("/fill 518 -56 0 522 -56 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); espera(25); soltar(o -> o.keyJump); soltar(o -> o.keyUp); ok("sin lugar arriba no se agarra", borde(Datos.LIBRE) && y() < -57.5); espera(15);
        ir(540, 0); cmd("/fill 538 -60 2 542 -60 6 stone_bricks"); espera(5); mantener(o -> o.keyUp); espera(8); tecla(o -> o.keyJump, 4); espera(12); soltar(o -> o.keyUp); ok("un bloque lo salta normal", y() > -59.05 && borde(Datos.LIBRE)); espera(5);
        agarrarse(560, 3); espera(5); cmd("/fill 558 -60 2 562 -58 6 air"); espera(4); ok("si rompen el borde se suelta", borde(Datos.LIBRE)); espera(20);
    }
    /** Un paquetito propio, escrito aca, para probar que el mod lo encuentra, lo usa y lo suelta. */
    private void paquete() {
        ir(690, 0); mano("air"); espera(5); java.nio.file.Path z = c.computeOnClient(m -> m.gameDirectory.toPath().resolve("resourcepacks/prueba.zip"));
        try { java.nio.file.Files.createDirectories(z.getParent()); try (var o = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(z))) {
            String[][] q = {{"pack.mcmeta", "{}"}, {"assets/minecraft/emf/cem/player.jem", "{\"models\":[{\"model\":\"mio.jpm\"},{\"animations\":[{\"body.rz\":\"var.a\",\"right_arm.rz\":\"if(is_on_ground && !is_in_water, torad(120), 0)\",\"right_arm.tx\":\"-5\"}]}]}"}, {"assets/minecraft/emf/cem/mio.jpm", "{\"animations\":[{\"var.a\":\"torad(10+5*2)\",\"var.b\":\"swing_progress\"}]}"}};
            for (String[] e : q) { o.putNextEntry(new java.util.zip.ZipEntry(e[0])); o.write(e[1].getBytes()); o.closeEntry(); } } } catch (java.io.IOException e) { throw new RuntimeException(e); }
        espera(60); ok("encuentra el paquete: " + cuerpovivo.nucleo.Paquete.aviso(), cuerpovivo.nucleo.Paquete.hay()); orbita(0, 5, "79-paquete"); var g = c.computeOnClient(m -> { float[] a = new float[3]; cuerpovivo.cliente.Cliente.de(m.player).pose.giro[1].angulos(a); return (float) Math.toDegrees(a[2]); }); ok("usa sus formulas: " + g, Math.abs(g - 20) < 1);
        vista(CameraType.FIRST_PERSON); mirar(0, 10); for (String q2 : new String[]{"diamond_sword", "iron_pickaxe", "air"}) { mano(q2); espera(14); for (int k = 0; k < 2; k++) { c.getInput().pressKey(o -> o.keyAttack); if (k == 0) ok("pega con " + q2, c.computeOnClient(m -> cuerpovivo.cliente.Cliente.de(m.player).animo.golpe(0)) >= 0); for (int j = 0; j < 4; j++) { espera(1); if (k == 1) foto("79-1p-" + q2 + "-" + j); } espera(10); } }
        mirar(0, 45); mano("diamond_sword"); espera(14); c.getInput().pressKey(o -> o.keyAttack); espera(2); foto("79-ojos-pega"); vista(CameraType.THIRD_PERSON_BACK); mirar(0, 0); mano("air"); espera(5);
        try { java.nio.file.Files.delete(z); } catch (java.io.IOException e) { throw new RuntimeException(e); } espera(60); ok("sin paquete vuelve a lo suyo", !cuerpovivo.nucleo.Paquete.hay());
    }

    private void varios() {
        paquete();
        ir(700, 0); cmd("/fill 700 -60 2 700 -52 2 stone"); cmd("/fill 700 -60 1 700 -53 1 ladder[facing=north]"); espera(5); mirar(0, 0); mantener(o -> o.keyUp); espera(16); for (int k = 0; k < 3; k++) { orbita(150, 5, "70-escalera-" + k); espera(4); } soltar(o -> o.keyUp); espera(5);
        cmd("/effect give @p saturation 1 20 true"); ir(720, 0); cmd("/fill 716 -64 -4 724 -61 24 water"); cmd("/tp @p 720.5 -62 0.5"); espera(20); mantener(o -> o.keyJump); espera(20); orbita(40, 5, "71-agua"); soltar(o -> o.keyJump); espera(5);
        cmd("/fill 726 -60 -4 734 -50 30 glass hollow"); cmd("/fill 727 -59 -3 733 -51 29 water"); cmd("/tp @p 730.5 -56 0.5 0 0"); espera(4); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(12); ok("nada", c.computeOnClient(m -> m.player.isSwimming())); for (int k = 0; k < 5; k++) { orbita(90, 5, "72-nada-" + k); espera(2); } vista(CameraType.FIRST_PERSON); mirar(0, 40); espera(3); foto("72-ojos-nada"); mirar(0, 0); vista(CameraType.THIRD_PERSON_BACK); soltar(o -> o.keyUp); soltar(o -> o.keySprint); espera(5);
        ir(740, 0); cmd("/summon minecart 744.5 -60 0.5"); espera(5); s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("minecart")) { j(v).startRiding(e, true, true); return 1; } return 0; }); espera(15); orbita(60, 5, "73-sentado"); vista(CameraType.FIRST_PERSON); mirar(0, 50); espera(5); foto("73-ojos-sentado"); vista(CameraType.THIRD_PERSON_BACK); tecla(o -> o.keyShift, 4); espera(10); cmd("/kill @e[type=!player]");
        ir(750, 0); cmd("/summon mannequin 750.5 -60 3.5 {Rotation:[150f,0f]}"); vista(CameraType.FIRST_PERSON); espera(15); foto("74-maniqui"); int id = s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("mannequin")) return e.getId(); return -1; });
        c.runOnClient(m -> Cliente.recibir(new HaceOtro(id, new Hace(Hace.CUBRE, 1, 0, 0, 0)))); espera(12); foto("74-otro-cubre"); c.runOnClient(m -> { Cliente.recibir(new HaceOtro(id, new Hace(Hace.CUBRE, 0, 0, 0, 0))); Cliente.recibir(new HaceOtro(id, new Hace(Hace.GESTO, Acciones.DIRECTO, 0, 0, 0))); }); espera(3); foto("74-otro-pega"); cmd("/kill @e[type=!player]");
        vista(CameraType.THIRD_PERSON_BACK); cmd("/gamemode creative @p"); ir(760, 0); espera(10); tecla(o -> o.keyJump, 2); espera(2); tecla(o -> o.keyJump, 2); espera(5); ok("en creativo se puede volar", c.computeOnClient(m -> m.player.getAbilities().flying)); mantener(o -> o.keyUp); espera(15); orbita(80, 5, "75-vuela"); soltar(o -> o.keyUp); cmd("/gamemode survival @p"); espera(20);
        ir(780, 0); vista(CameraType.FIRST_PERSON); c.getInput().pressKey(o -> o.keyInventory); espera(10); foto("76-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(5);
        cmd("/setblock 780 -60 2 red_bed[part=foot,facing=south]"); cmd("/setblock 780 -60 3 red_bed[part=head,facing=south]"); cmd("/time set 14000"); espera(5); s(v -> { j(v).startSleeping(new BlockPos(780, -60, 2)); return 0; }); espera(10); vista(CameraType.THIRD_PERSON_BACK); foto("77-duerme"); ok("duerme", c.computeOnClient(m -> m.player.isSleeping())); cmd("/time set 2500"); c.runOnClient(m -> m.gui.setScreen(null)); s(v -> { j(v).stopSleeping(); return 0; }); espera(10);
        vista(CameraType.FIRST_PERSON); cmd("/kill @p"); espera(8); c.runOnClient(m -> m.player.respawn()); espera(30); ok("revive bien", c.computeOnClient(m -> m.player.isAlive()));
    }

    // ---- ayudantes
    private void ir(int x, int z) { cmd("/tp @p " + x + ".5 -60 " + z + ".5 0 5"); espera(25); }
    private void mirar(float g, float x) { c.runOnClient(m -> { m.player.setYRot(g); m.player.setXRot(x); }); }
    private boolean borde(int q) { return c.computeOnClient(m -> Trepar.estado == q); }
    private double y() { return c.computeOnClient(m -> m.player.getY()); }
    private void mano(String i) { cmd("/item replace entity @p weapon.mainhand with " + i); }
    private void equipo(boolean si) { String[] a = {"head", "helmet", "chest", "chestplate", "legs", "leggings", "feet", "boots"}; for (int k = 0; k < 8; k += 2) cmd("/item replace entity @p armor." + a[k] + " with " + (si ? "diamond_" + a[k + 1] : "air")); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); }
    private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void tecla(Function<Options, KeyMapping> f, int t) { if (t == 0) { c.getInput().pressKey(f::apply); return; } mantener(f); espera(t); soltar(f); }
    private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); }
    /** Foto alrededor del jugador (0 de frente, 180 de atras): gira y acerca solo la camara, sin que pase el tiempo. */
    private void orbita(float desde, float alto, String n) {
        float[] v = new float[4]; double[] lejos = new double[1];
        c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float g = (m.player.isPassenger() ? m.player.yBodyRot : Trepar.agarrado() ? Trepar.pared.toYRot() : p.yBodyRot) + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); m.gui.hud.toggle(); var a = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.CAMERA_DISTANCE); lejos[0] = a.getBaseValue(); a.setBaseValue(2.6); });
        foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; m.gui.hud.toggle(); p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.CAMERA_DISTANCE).setBaseValue(lejos[0]); });
    }
    private void espera(int t) { c.waitTicks(t); }
    private ServerPlayer j(MinecraftServer v) { return v.getPlayerList().getPlayers().get(0); }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Vivo] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Vivo] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
