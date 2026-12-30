package bufona.prueba;

import bufona.*;
import bufona.client.Teclas;
import bufona.core.Animo;
import bufona.core.Modelo;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave guardado;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule show_advancement_messages false"); cmd("/difficulty normal"); cmd("/time set 3000"); cmd("/weather clear 1000000"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); m.options.renderDistance().set(10); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            s(s -> Companera.cada = Integer.MAX_VALUE); cascabel(); sigue(); agacharse(); cama(); camaContraLaPared(); duerme(); espera(); pelea(); inmortal(); enCuatroPatas(); personajes(); besos(); fisicas(); lugares(); dimension(); muerte(); costo(); poner(2700); tecla(true); tecla(true); tecla(true); ok("antes de salir", ella() == 1 && numero() == 3); guardado = w.getWorldSave();
        }
        try (TestSingleplayerContext w = guardado.open()) {
            this.w = w; espera(160); foto("60-al-volver-a-entrar"); ok("al volver a entrar al mundo sigue con vos, una sola", ella() == 1 && dist() < 8); ok("y sigue siendo el mismo personaje", numero() == 3);
            System.err.println("[Bufona] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal);
        }
    }
    private void cascabel() {
        ir(0); ok("la receta existe", s(s -> s.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Bufona.id("cascabel"))))); cmd("/give @p amiga_bufona:cascabel"); espera(6); ok("todavia no esta", ella() == 0);
        c.getInput().pressKey(o -> o.keyUse); espera(8); ok("clic derecho la trae", ella() == 1); c.getInput().pressKey(o -> o.keyInventory); espera(8); c.getInput().setCursorPos(0, 0); foto("01-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(3);
        mira("02-saluda", 0, 1.5, 3.2); espera(5); mira("02-saluda-b", 0, 1.5, 3.2); espera(40); mira("03-de-frente", 0, 1.3, 2.9); mira("04-de-costado", 80, 1.3, 2.9); mira("05-de-atras", 180, 1.5, 3.1); mira("06-cara", 12, 1.65, 1.15);
        agachado(true); c.getInput().pressKey(o -> o.keyUse); espera(6); agachado(false); ok("agachado la despide", ella() == 0); espera(30); ok("y no vuelve sola", ella() == 0); c.getInput().pressKey(o -> o.keyUse); espera(10); ok("otra vez la trae", ella() == 1);
        for (int k = 0; k < 6; k++) { c.getInput().pressKey(o -> o.keyUse); espera(2); } espera(10); ok("nunca hay dos", ella() == 1);
    }
    private void sigue() {
        poner(200); c.getInput().holdKey(o -> o.keyUp); c.getInput().holdKey(o -> o.keySprint); espera(30); vista(CameraType.THIRD_PERSON_FRONT); foto("10-corre-a"); espera(4); foto("10-corre-b"); espera(4); foto("10-corre-c"); System.err.println("[Bufona] corriendo: jugador " + s(s -> j(s).position()) + " ella " + s(s -> yo(s).position())); espera(16); foto("10-corre-d"); mira("12-a-la-par", 25, 1.6, 5); double[] lejos = {0}; for (int k = 0; k < 30; k++) { espera(2); lejos[0] = Math.max(lejos[0], dist()); } System.err.println("[Bufona] corriendo, lo mas lejos: " + lejos[0]); ok("corre a la par", lejos[0] < 8); mira("11-corre-de-costado", 80, 1.2, 3.2); espera(3); mira("11-corre-de-costado-b", 80, 1.2, 3.2); c.getInput().releaseKey(o -> o.keyUp); c.getInput().releaseKey(o -> o.keySprint); vista(CameraType.FIRST_PERSON); espera(60); ok("lo alcanza", dist() < 5);
        cmd("/tp @p 260.5 -60 40.5"); espera(40); ok("aparece si queda lejos", dist() < 6); cmd("/tp @p 1500.5 -60 0.5"); espera(60); ok("tambien si queda lejisimos", ella() == 1 && dist() < 6);
        cmd("/fill 1510 -60 -8 1510 -58 8 stone"); cmd("/setblock 1510 -60 0 oak_door[half=lower,facing=east]"); cmd("/setblock 1510 -59 0 oak_door[half=upper,facing=east]"); cmd("/tp @p 1506.5 -60 0.5"); espera(30); cmd("/tp @p 1516.5 -60 0.5"); espera(160); ok("abre la puerta o rodea", dist() < 6);
    }
    private float agacha() { return c.computeOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera x) return x.agacha; return -1F; }); }
    /** Mide 3 bloques: por una puerta o un pasillo de 2 pasa agachada. */
    private void agacharse() {
        poner(1600); ok("parada derecha", agacha() == 0); for (int k = 0; k < Modelo.CUANTOS; k++) { float a = alto(k, 0); System.err.println("[Bufona] " + Modelo.de(k).id + " mide " + a); ok(Modelo.de(k).id + " mide lo que tiene que medir", Math.abs(a - Modelo.de(k).alto) < .03); } ok("Nicole mide 2,5 bloques", Math.abs(alto(0, 0) - 2.5F) < .03); for (int k = 0; k < Modelo.CUANTOS; k++) { float a = alto(k, 1); System.err.println("[Bufona] " + Modelo.de(k).id + " en cuatro patas mide " + a); ok(Modelo.de(k).id + " en cuatro patas entra en 2 bloques", a > .5F && a < 1.95F); float r = rodilla(k); System.err.println("[Bufona] rodilla de " + Modelo.de(k).id + ": " + r); ok("las rodillas de " + Modelo.de(k).id + " no pasan el lomo", r < -4); }
        cmd("/fill 1590 -60 8 1612 -57 14 glass"); cmd("/fill 1600 -60 8 1600 -59 14 air"); cmd("/tp @p 1600.5 -60 12.5"); espera(45); ok("se agacha en el pasillo", agacha() > .9F); mira("13-agachada-de-frente", 20, 1.0, 2.2); mira("13-agachada-de-costado", 90, .8, 2.4);
        cmd("/tp @p 1600.5 -60 19.5"); float[] mx = {0}; for (int k = 0; k < 40; k++) { espera(2); mx[0] = Math.max(mx[0], agacha()); if (k == 8 || k == 12) mira("14-pasillo-" + k, 60, 1.2, 3); } espera(40); ok("cruza y se endereza", dist() < 6 && agacha() < .05F);
    }
    private void cama() {
        poner(1700); cama(1702, 3, "south"); ok("se sienta sola", hasta(14, this::enCama)); double y = s(s -> yo(s).getY()); ok("arriba del colchon", Math.abs(y + 60 - .5625) < .02); double[] bo = s(s -> { Vec3 v = yo(s).position(); return new double[]{v.x, v.z}; }); double filo = Math.min(Math.min(Math.abs(bo[0] - 1702), Math.abs(bo[0] - 1703)), Math.min(Math.abs(bo[1] - 3), Math.abs(bo[1] - 5))); System.err.println("[Bufona] distancia al filo: " + filo); ok("justo en el borde de la cama", filo < .08); espera(16); for (int k = 0; k < 8; k++) { mira(String.format("20-brinca-%02d", k), 35, 1.0, 2.6); espera(3); }
        mira("21-brinca-de-frente", 0, 1.0, 2.6); mira("21-brinca-de-costado", 90, .8, 2.4); mira("21-brinca-de-atras", 180, 1.5, 3); for (int k = 0; k < 7; k++) { mira(String.format("22-festeja-%02d", k), -35, 1.1, 2.8); espera(3); } espera(30); foto("23-desde-el-jugador"); for (int k = 0; k < 90; k++) { mira(String.format("g-%03d", k), -30, 1.0, 2.7); } ok("sigue sentada", enCama()); ok("brinca sin moverse del borde", s(s -> yo(s).position()).distanceTo(new Vec3(bo[0], y, bo[1])) < .02);
        ok("los brincos se ven", c.computeOnClient(m -> { float a = 99, b = -99; for (float t = 60; t < 120; t++) { a = Math.min(a, Animo.altura(t)); b = Math.max(b, Animo.altura(t)); } return b * .0151F > .15F && a < 0; }));
        cmd("/tp @p 1722.5 -60 0.5"); espera(60); ok("se baja si te vas", !enCama() && dist() < 7);
        poner(1750); cama(1753, 0, "east"); cmd("/tp @p 1751.2 -60 0.5 -90 30"); espera(20); agachado(true); c.getInput().pressKey(o -> o.keyUse); espera(4); agachado(false); ok("la mandas a una cama con el cascabel", hasta(8, this::enCama)); espera(25); mira("24-mandada", 30, 1.1, 2.7);
        cmd("/setblock 1753 -60 0 air"); espera(12); ok("si rompen la cama se baja", !enCama() && ella() == 1); cmd("/kill @e[type=item]"); espera(8); mira("25-sin-cama", 20, 1.3, 3);
    }
    /** Una cama metida entre paredes: no hay borde libre. */
    private void camaContraLaPared() {
        poner(1800); cmd("/fill 1802 -60 2 1804 -59 6 stone"); cmd("/fill 1803 -60 3 1803 -58 4 air"); cama(1803, 3, "south"); cmd("/setblock 1803 -59 2 air"); ok("entra estirada", hasta(25, this::enCama)); ok("piernas estiradas", s(s -> yo(s).modo() == Animo.ESTIRADA)); espera(40); mira("26-estirada", 25, 2.2, 2.4); espera(4); mira("26-estirada-b", 25, 2.2, 2.4);
        poner(1850); cmd("/fill 1851 -60 1 1857 -56 7 oak_planks hollow"); cmd("/fill 1852 -59 2 1856 -57 6 air"); cama(1852, 4, "south"); cmd("/tp @p 1855.5 -59 3.5 90 10"); cmd("/fill 1852 -60 2 1856 -60 6 oak_planks"); cmd("/setblock 1852 -59 4 red_bed[part=foot,facing=south]"); cmd("/setblock 1852 -59 5 red_bed[part=head,facing=south]"); ok("en un cuarto chico tambien", hasta(25, this::enCama)); espera(25); foto("27-cuarto-chico");
    }
    private void duerme() {
        poner(1900); cama(1902, 0, "east"); cama(1902, 4, "east"); ok("se sienta", hasta(14, this::enCama)); cmd("/time set 14000"); espera(5);
        s(s -> { net.minecraft.core.BlockPos b = net.minecraft.core.BlockPos.containing(yo(s).position().add(0, -.3, 0)); j(s).startSleeping(b); return 0; }); espera(20); ok("dormis en su cama y se corre", s(s -> j(s).isSleeping())); ok("se fue a la otra", hasta(20, () -> enCama() && s(s -> !s.overworld().getBlockState(yo(s).blockPosition()).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OCCUPIED)))); c.runOnClient(m -> m.gui.setScreen(null)); s(s -> { j(s).stopSleeping(); return 0; }); cmd("/time set 3000"); espera(10);
    }
    private void espera() {
        poner(2000); clicEnElla(); espera(14); ok("te espera", s(s -> yo(s).espera())); mira("30-espera", 30, 1.2, 2.9); Vec3 a = s(s -> yo(s).position()); cmd("/tp @p 2012.5 -60 0.5"); espera(60); ok("se queda", s(s -> yo(s).position()).distanceTo(a) < .3); cmd("/tp @p 2000.5 -60 0.5"); espera(8); clicEnElla(); espera(6); ok("te sigue otra vez", !s(s -> yo(s).espera()));
    }
    private void pelea() {
        poner(2100); cmd("/summon husk 2105.5 -60 4.5"); cmd("/summon husk 2097.5 -60 6.5"); espera(25); for (int k = 0; k < 6; k++) { mira("40-pelea-" + k, 60, 1.4, 3.4); espera(4); } ok("te defiende", hasta(25, () -> s(s -> !hay(s, Husk.class)))); ok("y seguis vivo", vida() > 6); cmd("/kill @e[type=item]"); cmd("/kill @e[type=experience_orb]");
        cmd("/summon villager 2102.5 -60 2.5"); cmd("/summon wolf 2099.5 -60 3.5"); espera(60); ok("no ataca a los buenos", s(s -> hayTipo(s, "villager"))); cmd("/kill @e[type=villager]"); cmd("/kill @e[type=wolf]");
    }
    private float alto(int k, float gatea) { return c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/" + Modelo.de(k).id + ".bin")) { var b = new bufona.core.Cuerpo(e); float[] p = new float[b.puntos * 3], n = p.clone(); var d = new Animo.Datos(); d.m = Modelo.de(k); d.gatea = gatea; b.doblar(Animo.pose(d).huesos(b), p, n); float a = 999, z = -999; for (int q = 1; q < p.length; q += 3) { a = Math.min(a, p[q]); z = Math.max(z, p[q]); } return (z - a) * d.m.escala; } catch (java.io.IOException x) { return -1F; } }); }
    /** Lo mas alto que sube una rodilla respecto del lomo en todo el paso, en unidades del modelo. */
    private float rodilla(int k) { return c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/" + Modelo.de(k).id + ".bin")) { var b = new bufona.core.Cuerpo(e); float mx = -999; for (int i = 0; i < 80; i++) { var d = new Animo.Datos(); d.m = Modelo.de(k); d.gatea = 1; d.vel = i < 40 ? .5F : 1; d.paso = i * .18F; float[] h = Animo.pose(d).huesos(b), v; float[] y = new float[2]; int[] r = {bufona.core.Cuerpo.PIERNA_D, bufona.core.Cuerpo.PIERNA_I}; v = b.pivote[0]; float lomo = h[4] * v[0] + h[5] * v[1] + h[6] * v[2] + h[7]; for (int q = 0; q < 2; q++) { v = b.pivote[r[q]]; int o = r[q] * 12; y[q] = h[o + 4] * v[0] + h[o + 5] * v[1] + h[o + 6] * v[2] + h[o + 7]; mx = Math.max(mx, y[q] - lomo); } } return mx; } catch (java.io.IOException x) { return 99F; } }); }
    private void tecla(boolean modelo) { c.getInput().pressKey(modelo ? Teclas.modelo : Teclas.gata); espera(6); }
    private int numero() { return s(s -> yo(s).numero()); } private boolean gata() { return s(s -> yo(s).gata()); }
    private float gatea() { return c.computeOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera x) return x.gatea; return -1F; }); }
    /** La tecla K. */
    private void enCuatroPatas() {
        poner(2800); ok("empieza parada", !gata() && gatea() == 0); c.getInput().pressKey(Teclas.gata); espera(4); mira("70-baja", 70, .9, 2.4); espera(14); ok("K la pone en cuatro patas", gata() && gatea() == 1); foto("71-desde-el-jugador"); mira("72-gata-de-frente", 15, .7, 1.9); mira("72-gata-de-costado", 85, .6, 2.1); mira("72-gata-de-atras", 165, 1.0, 2.3);
        for (int v = 0; v < 2; v++) { c.getInput().holdKey(o -> o.keyUp); if (v == 1) c.getInput().holdKey(o -> o.keySprint); espera(50); double mx = 0; for (int k = 0; k < 50; k++) { espera(2); mx = Math.max(mx, dist()); } System.err.println("[Bufona] en cuatro patas, " + (v == 0 ? "caminando" : "corriendo") + ", lo mas lejos: " + mx); ok(v == 0 ? "te sigue en cuatro patas" : "y tambien si corres", mx < 8 && gata()); c.getInput().releaseKey(o -> o.keySprint); c.getInput().releaseKey(o -> o.keyUp); }
        espera(50); ok("te alcanza", dist() < 5); for (int k = 0; k < 90; k++) { s(s -> { var p = j(s); p.teleportTo(p.getX(), p.getY(), p.getZ() + .36); return 0; }); if (k < 30) espera(1); else { mira(String.format("h-%03d", k - 30), 65, .7, 2.3); } } for (int k = 0; k < 16; k++) { s(s -> { var p = j(s); p.teleportTo(p.getX(), p.getY(), p.getZ() + .16); return 0; }); if (k % 4 == 3) mira("73-camina-" + k, k < 8 ? 100 : 20, .6, 2.0); else espera(1); } espera(40);
        poner(2900); tecla(false); espera(12); cmd("/fill 2890 -60 8 2912 -57 14 glass"); cmd("/fill 2900 -60 8 2900 -59 14 air"); cmd("/tp @p 2900.5 -60 12.5"); espera(45); ok("en un pasillo bajo no hace falta que se agache", agacha() == 0 && gatea() == 1); mira("75-gata-en-el-pasillo", 25, .8, 1.8); cmd("/tp @p 2900.5 -60 19.5"); espera(90); ok("lo cruza", dist() < 6);
        poner(2950); tecla(false); cama(2952, 3, "south"); ok("va a la cama en cuatro patas y se sienta", hasta(14, this::enCama)); espera(30); mira("76-sentada", 30, 1.0, 2.6); cmd("/tp @p 2972.5 -60 0.5"); espera(60); ok("al bajar sigue en cuatro patas", !enCama() && gata() && gatea() == 1);
        poner(3000); tecla(false); cmd("/summon husk 3005.5 -60 4.5"); espera(22); for (int k = 0; k < 3; k++) { mira("77-pelea-" + k, 60, 1.0, 3); espera(4); } ok("tambien te defiende", hasta(25, () -> s(s -> !hay(s, Husk.class)))); cmd("/kill @e[type=item]"); cmd("/kill @e[type=experience_orb]");
        s(s -> { yo(s).discard(); return 0; }); espera(25); ok("si reaparece, sigue en cuatro patas", ella() == 1 && gata()); tecla(false); espera(14); ok("K otra vez la para", !gata() && gatea() == 0);
    }
    private int beso() { return c.computeOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera x) return x.besoT < 0 ? -1 : x.besoVuela ? 1000 + x.besoT : x.besoT; return -1; }); }
    /** A que distancia queda la boca del cachete, en bloques, en el momento del beso. */
    private float boca(int k, float adelante, float alto) { return c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/" + Modelo.de(k).id + ".bin")) { var b = new bufona.core.Cuerpo(e); var d = new Animo.Datos(); d.m = Modelo.de(k); d.beso = Animo.TOCA + 2; d.cacheteZ = adelante; d.cacheteY = alto; float[] h = Animo.pose(d).huesos(b), q = d.m.boca(); int o = bufona.core.Cuerpo.CABEZA * 12; float y = h[o + 5] * q[0] + h[o + 6] * q[1] + h[o + 7], z = h[o + 9] * q[0] + h[o + 10] * q[1] + h[o + 11]; return (float) Math.hypot((y - bufona.core.Cuerpo.SUELO) * d.m.escala - alto, z * d.m.escala - adelante); } catch (java.io.IOException x) { return 99F; } }); }
    /** La tecla U. */
    private void besos() {
        for (int k = 0; k < Modelo.CUANTOS; k++) {
            poner(3500 + k * 30); for (int q = 0; q < k; q++) tecla(true); String id = Modelo.de(k).id; float di = (float) Math.hypot(Modelo.de(k).alto < 2 ? .5 : .3 + Modelo.de(k).alto * .2, .36) - .27F, b = boca(k, di, 1.52F); System.err.println("[Bufona] " + id + ": de la boca al cachete " + b); ok("la boca de " + id + " llega al cachete", b < .12F);
            c.getInput().pressKey(Teclas.beso); ok(id + " va y te da un beso", hasta(8, () -> beso() >= 0 && beso() < 1000)); espera(6); if (k == 0) foto("90-se-acerca"); mira("91-" + k + "-inclina-" + id, 90, .9, 2.3); espera(Math.max(1, 17 - beso())); mira("92-" + k + "-beso-" + id, 80, .9, 2.1); foto("93-" + k + "-beso-desde-el-jugador-" + id); mira("94-" + k + "-beso-b-" + id, 125, 1.1, 2.1); ok(id + " esta al lado", dist() < 1.6); espera(40); ok(id + " termina el beso", beso() < 0);
        }
        poner(3680); s(s -> Companera.cada = 1); ok("a veces te besa sola", hasta(12, () -> beso() >= 0)); s(s -> Companera.cada = Integer.MAX_VALUE); espera(50);
        poner(3700); cama(3702, 3, "south"); hasta(14, this::enCama); espera(30); c.getInput().pressKey(Teclas.beso); ok("sentada en la cama lo tira con la mano", hasta(3, () -> beso() >= 1000)); espera(8); mira("95-tira-boca", 15, 1.0, 2.0); espera(13); mira("95-tira-corazones", 40, 1.0, 2.4); espera(40); ok("y sigue en la cama", enCama() && beso() < 0);
        poner(3750); clicEnElla(); espera(12); c.getInput().pressKey(Teclas.beso); ok("esperando en el piso tambien", hasta(3, () -> beso() >= 1000)); espera(50);
        poner(3800); tecla(false); espera(12); c.getInput().pressKey(Teclas.beso); ok("en cuatro patas se para para dar el beso", hasta(8, () -> beso() >= 0 && beso() < 1000)); espera(16); mira("96-beso-desde-cuatro-patas", 80, .9, 2.1); espera(50); ok("y vuelve a las cuatro patas", gata() && beso() < 0 && gatea() == 1);
        poner(3850); c.getInput().pressKey(Teclas.beso); espera(3); c.getInput().holdKey(o -> o.keyUp); c.getInput().holdKey(o -> o.keySprint); boolean b = hasta(9, () -> beso() >= 0); c.getInput().releaseKey(o -> o.keySprint); c.getInput().releaseKey(o -> o.keyUp); ok("si salis corriendo te lo tira o te alcanza", b); espera(80); ok("y te sigue", dist() < 6);
        poner(3900); cmd("/fill 3897 -58 -3 3903 -58 4 glass"); espera(5); c.getInput().pressKey(Teclas.beso); ok("con techo bajo lo tira", hasta(4, () -> beso() >= 1000)); espera(55); for (int k = 0; k < 6; k++) { c.getInput().pressKey(Teclas.beso); espera(4); } espera(100); ok("apretar muchas veces no la traba", beso() < 0);
    }
    private float[] fis() { return c.computeOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera x) return new float[]{x.fisica.vertical(1), x.fisica.adelante(1), x.fisica.costado(1), x.fisica.amortigua(1), x.sube}; return new float[5]; }); }
    private void fisicas() {
        for (int k = 0; k < Modelo.CUANTOS; k++) { String id = Modelo.de(k).id; int n = c.computeOnClient(m -> { int t = 0; for (String s : new String[]{"", "_lejos"}) try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/" + id + s + ".bin")) { if (e == null) continue; var b = new bufona.core.Cuerpo(e); for (int i = 0; i < b.h.length; i++) if (b.h[i] == bufona.core.Cuerpo.PELO && b.w[i] > 0) t++; } catch (java.io.IOException x) { t = 99999; } return t; }); if (k == 0 || k == 5) ok(id + " ya no tiene cola", n == 0); }
        for (int k = 0; k < Modelo.CUANTOS; k++) {
            poner(4000 + k * 30); for (int q = 0; q < k; q++) tecla(true); String id = Modelo.de(k).id; espera(20); double y0 = s(s -> yo(s).getY()); double j0 = s(s -> j(s).getY()); c.getInput().holdKeyFor(o -> o.keyJump, 3); float[] mx = new float[4]; double alto = s(s -> yo(s).getY()) - y0, ju = s(s -> j(s).getY()) - j0; for (int i = 0; i < 34; i++) { if (i == 1 || i == 5 || i == 9 || i == 11) mira("97-" + k + "-salto-" + String.format("%02d", i) + "-" + id, 65, 1.1, 2.6); else espera(1); float[] f = fis(); for (int q = 0; q < 4; q++) mx[q] = Math.max(mx[q], Math.abs(f[q])); alto = Math.max(alto, s(s -> yo(s).getY()) - y0); ju = Math.max(ju, s(s -> j(s).getY()) - j0); }
            System.err.println("[Bufona] " + id + " salto " + alto + " jugador " + ju + " vertical " + mx[0] + " rodillas " + mx[3]); ok(id + " salta con vos", alto > .8); ok("lo que cuelga se mueve y amortigua al caer", mx[0] > 12 && mx[0] <= 70 && mx[3] > .15F && mx[3] <= 1); espera(50); float[] f = fis(); ok("y despues queda quieta", Math.abs(f[0]) < 1 && Math.abs(f[1]) < 1.5F && Math.abs(f[2]) < 1.5F && Math.abs(f[3]) < .03F);
        }
        poner(4200); s(s -> { yo(s).setPos(yo(s).getX(), yo(s).getY() + 7, yo(s).getZ()); return 0; }); espera(8); mira("98-cae", 65, 1.1, 3); float mx = 0; for (int i = 0; i < 40; i++) { espera(1); float a = fis()[3]; if (a > mx) { mx = a; if (a > .3F) mira("98-aterriza-" + i, 65, 1.0, 2.6); } } ok("de mas alto dobla mas las rodillas", mx > .3F && ella() == 1);
    }
    /** La tecla I. */
    private void personajes() {
        poner(3100); for (int k = 1; k < Modelo.CUANTOS; k++) { tecla(true); ok("I: " + Modelo.de(k).id, numero() == k && ella() == 1); espera(22); float lejos = Modelo.de(k).alto < 2 ? 2.2F : 3; mira("80-" + k + "-" + Modelo.de(k).id, 20, 1.2, lejos); tecla(false); espera(14); ok("K: " + Modelo.de(k).id + " en cuatro patas", gata() && gatea() == 1); mira("82-" + k + "-gato-" + Modelo.de(k).id, 50, .8, 2.2);
            for (int q = 0; q < 26; q++) { s(s -> { var p = j(s); p.teleportTo(p.getX(), p.getY(), p.getZ() + .2); return 0; }); if (q == 19) mira("83-" + k + "-camina-" + Modelo.de(k).id, 80, .6, 2.3); else if (q == 23) mira("83-" + k + "-camina-atras-" + Modelo.de(k).id, 160, .8, 2.3); else espera(1); } espera(30); ok(Modelo.de(k).id + " te sigue asi", dist() < 7); tecla(false); espera(14); ok(Modelo.de(k).id + " se para", !gata() && gatea() == 0); }
        s(s -> { yo(s).discard(); return 0; }); espera(25); ok("si reaparece, es el mismo personaje", ella() == 1 && numero() == Modelo.CUANTOS - 1); tecla(true); ok("despues del ultimo vuelve Nicole", numero() == 0);
        for (int k = 1; k < Modelo.CUANTOS; k++) { poner(3150 + k * 30); for (int q = 0; q < k; q++) tecla(true); cama(3152 + k * 30, 3, "south"); ok(Modelo.de(k).id + " se sienta en la cama", numero() == k && hasta(14, this::enCama)); espera(40); mira("81-" + k + "-cama-" + Modelo.de(k).id, 35, 1.0, 2.6); }
        poner(3370); tecla(false); espera(12); tecla(true); ok("al cambiar de personaje sigue en cuatro patas", numero() == 1 && gata()); poner(3400); agachado(true); c.getInput().pressKey(o -> o.keyUse); espera(6); agachado(false); c.getInput().pressKey(Teclas.modelo); c.getInput().pressKey(Teclas.gata); espera(6); ok("sin ella las teclas no hacen nada", ella() == 0);
    }
    private void inmortal() {
        poner(2200); s(s -> { var n = s.overworld(); var d = n.damageSources(); for (var x : java.util.List.of(d.generic(), d.magic(), d.onFire(), d.lava(), d.fall(), d.drown(), d.wither(), d.playerAttack(j(s)))) yo(s).hurtServer(n, x, 1000); return 0; }); cmd("/gamemode creative @p"); cmd("/summon tnt 2201 -60 1 {fuse:0}"); espera(20); ok("no puede morir", ella() == 1 && s(s -> yo(s).getHealth() == 40)); cmd("/kill @e[type=amiga_bufona:companera]"); espera(25); ok("ni con /kill", ella() == 1);
    }
    private void lugares() {
        poner(2300); cmd("/fill 2310 -61 -6 2330 -61 6 water"); cmd("/fill 2310 -62 -6 2330 -62 6 water"); cmd("/tp @p 2336.5 -60 0.5"); espera(120); ok("cruza o rodea el agua", dist() < 7); cmd("/summon pig 2340.5 -60 0.5"); cmd("/fill 2336 -60 6 2346 -50 16 stone"); cmd("/tp @p 2341.5 -49 11.5"); espera(110); ok("sube con vos arriba de una torre", dist() < 6); mira("45-torre", 20, 1.4, 3.2); cmd("/kill @e[type=pig]"); cmd("/tp @p 2360.5 -20 0.5"); espera(5);
        cmd("/gamemode creative @p"); espera(30); cmd("/tp @p 2400.5 -60 0.5"); espera(60); ok("te encuentra despues de volar", dist() < 7);
    }
    private void dimension() {
        cmd("/execute in minecraft:the_nether run forceload add 0 0"); espera(20); espera(60); cmd("/execute in minecraft:the_nether run fill -5 99 -5 5 99 5 stone"); cmd("/execute in minecraft:the_nether run fill -5 100 -5 5 104 5 air"); cmd("/execute in minecraft:the_nether run tp @p 0.5 100 0.5"); ok("va al Nether con vos", hasta(20, () -> s(s -> j(s).level().dimension() == Level.NETHER && Companera.de(j(s)) != null))); espera(40); mira("50-nether", 30, 1.3, 3); ok("no queda otra en el mundo", s(s -> !hay(s, Companera.class))); cmd("/execute in minecraft:overworld run tp @p 2500.5 -60 0.5"); espera(60); ok("y vuelve", ella() == 1);
    }
    private void muerte() { poner(2600); cmd("/kill @p"); espera(15); ok("si moris se va", ella() == 0); c.runOnClient(m -> m.player.respawn()); espera(30); ok("sin cascabel no vuelve", ella() == 0); }
    /** Cuanto tarda en doblarse la malla: tiene que entrar de sobra en un cuadro. */
    private void costo() { float ms = c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/nami.bin")) { var b = new bufona.core.Cuerpo(e); float[] p = new float[b.puntos * 3], n = new float[b.puntos * 3]; long a = 0; for (int k = 0; k < 400; k++) { if (k == 200) a = System.nanoTime(); var d = new Animo.Datos(); d.edad = k; b.doblar(Animo.pose(d).huesos(b), p, n); } return (System.nanoTime() - a) / 200 / 1e6F; } catch (java.io.IOException x) { return 99F; } }); System.err.println("[Bufona] doblar la malla: " + ms + " ms"); ok("es liviana", ms < 4); }

    private void ir(int x) { cmd("/clear @p"); cmd("/effect clear @p"); cmd("/gamemode survival @p"); cmd("/effect give @p minecraft:instant_health 1 5"); cmd("/effect give @p minecraft:saturation 1 5"); cmd("/tp @p " + x + ".5 -60 0.5 0 10"); vista(CameraType.FIRST_PERSON); espera(35); }
    private void poner(int x) { ir(x); s(s -> { Companera a = Companera.de(j(s)); if (a != null) a.discard(); j(s).getInventory().setSelectedSlot(0); var i = new net.minecraft.world.item.ItemStack(Bufona.item.get()); i.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); j(s).getInventory().setItem(0, i); return 0; }); c.runOnClient(m -> m.player.getInventory().setSelectedSlot(0)); hasta(5, () -> ella() == 1); espera(10); }
    private void cama(int x, int z, String d) { int a = d.equals("east") ? 1 : 0; cmd("/setblock " + x + " -60 " + z + " red_bed[part=foot,facing=" + d + "]"); cmd("/setblock " + (x + a) + " -60 " + (z + 1 - a) + " red_bed[part=head,facing=" + d + "]"); }
    private void clicEnElla() { c.runOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera x) { m.gameMode.interact(m.player, x, new net.minecraft.world.phys.EntityHitResult(x, x.position().add(0, 1, 0)), net.minecraft.world.InteractionHand.MAIN_HAND); return; } }); }
    private void agachado(boolean si) { if (si) c.getInput().holdKey(o -> o.keyShift); else c.getInput().releaseKey(o -> o.keyShift); espera(4); }
    private static ServerPlayer j(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); } private static Companera yo(MinecraftServer s) { Companera a = Companera.de(j(s)); if (a == null) throw new AssertionError("no hay companera"); return a; }
    private static boolean hay(MinecraftServer s, Class<?> k) { for (Entity e : s.overworld().getAllEntities()) if (k.isInstance(e) && e.isAlive()) return true; return false; }
    private static boolean hayTipo(MinecraftServer s, String t) { for (Entity e : s.overworld().getAllEntities()) if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(t) && e.isAlive()) return true; return false; }
    private int ella() { return s(s -> { int n = 0; for (Entity e : s.overworld().getAllEntities()) if (e instanceof Companera && !e.isRemoved()) n++; return n; }); } private boolean enCama() { return s(s -> { Companera a = Companera.de(j(s)); return a != null && a.enCama(); }); } private double dist() { return s(s -> { Companera a = Companera.de(j(s)); return a == null ? 1e9 : (double) a.distanceTo(j(s)); }); } private float vida() { return s(s -> j(s).getHealth()); }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); } private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); espera(1); }
    /** Foto mirandola a ella: g es desde que lado (0 = de frente), con una camara suelta. */
    private void mira(String n, float g, double alto0, double lejos0) { double alto = alto0 * 1.5, lejos = lejos0 * 1.5;
        boolean si = c.computeOnClient(m -> { Companera x = null; for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera q) x = q; if (x == null) return false; double a = Math.toRadians((x.modo() != 0 ? x.giro() : x.yBodyRot) + g); double cy = x.modo() != 0 ? 1.0 : 1.55; if (lejos < 2) cy = 2.05; if (x.gata() && x.modo() == 0) cy = .75; Vec3 v = x.position(), o = v.add(-Math.sin(a) * lejos, alto, Math.cos(a) * lejos); ArmorStand k = new ArmorStand(m.level, o.x, o.y, o.z); m.player.getInventory().setSelectedSlot(8); double ey = k.getEyeHeight(), h = lejos, dy = alto - cy; k.snapTo(o.x, o.y - ey, o.z, (float) Math.toDegrees(Math.atan2(o.x - v.x, v.z - o.z)), (float) Math.toDegrees(Math.atan2(dy, h))); k.setYHeadRot(k.getYRot()); k.yHeadRotO = k.getYRot(); k.setOldPosAndRot(); m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(k); var cam = m.gameRenderer.mainCamera(); try { for (var f : net.minecraft.client.Camera.class.getDeclaredFields()) if (f.getName().startsWith("eyeHeight")) { f.setAccessible(true); f.setFloat(cam, (float) ey); } } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } return true; });
        if (!si) { System.err.println("[Bufona] sin foto " + n); return; } espera(1); foto(n); c.runOnClient(m -> { m.setCameraEntity(m.player); m.player.getInventory().setSelectedSlot(0); });
    }
    private void espera(int t) { c.waitTicks(t); } private boolean hasta(double g, BooleanSupplier b) { for (int n = 0; n < g * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String q, boolean v) { System.err.println("[Bufona] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } } private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Bufona] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
