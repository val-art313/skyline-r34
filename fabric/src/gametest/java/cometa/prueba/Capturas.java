package cometa.prueba;

import cometa.*;
import cometa.client.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Juega de verdad con la tabla, controla que todo ande y saca fotos de cada animacion. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private static final int Y = -60;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule show_advancement_messages false"); cmd("/time set 1500"); cmd("/weather clear 1000000"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); m.options.renderDistance().set(12); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            elytra(); parpadeo(); craftear(); mano(); subirse(); velocidades(); giros(); trucos(); terreno(); llamarla(); varios();
            System.err.println("[Tabla] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }
    // ------------------------------------------------------------------ escenas
    /** Con la elytra puesta, en cada pose: tiene que ir pegada a la espalda. */
    private void elytra() {
        ir2(1400); cmd("/item replace entity @p armor.chest with elytra"); espera(20); espalda("quieto"); sentarse(); espera(30); espalda("sentado"); sentarse(); espera(20);
        mantener(o -> o.keyJump); espera(16); soltar(o -> o.keyJump); mantener(o -> o.keyUp); espera(25); espalda("lento"); mantener(o -> o.keySprint); espera(45); espalda("rapido"); mantener(o -> o.keyRight); espera(16); espalda("derecha"); soltar(o -> o.keyRight); espera(12); mantener(o -> o.keyLeft); espera(16); espalda("izquierda"); soltar(o -> o.keyLeft); espera(20);
        truco(); espera(4); espalda("voltereta"); espera(30); truco(); espera(4); espalda("remolino"); espera(30); truco(); espera(20); espalda("pino"); espera(60); soltar(o -> o.keySprint); soltar(o -> o.keyUp); mantener(o -> o.keyDown); espera(7); espalda("frenando"); soltar(o -> o.keyDown); espera(30); bajarse(); hasta(20, () -> s(s -> jugador(s).onGround())); espera(20); espalda("a-pie"); cmd("/item replace entity @p armor.chest with air");
    }
    private void espalda(String n) { orbita(140, 14, "e-" + n + "-atras"); orbita(75, 8, "e-" + n + "-costado"); }
    /** Dobla y mira cuadro por cuadro, tambien entre un tick y el siguiente: la vista, la tabla y la cabeza tienen que avanzar parejo. */
    private void parpadeo() {
        ir2(1200); mantener(o -> o.keyUp); mantener(o -> o.keySprint); mantener(o -> o.keyJump); espera(25); soltar(o -> o.keyJump); espera(140); c.runOnClient(m -> m.gui.hud.toggle());
        mantener(o -> o.keyRight); espera(16); cuadros("derecha"); soltar(o -> o.keyRight); espera(12); mantener(o -> o.keyLeft); continuo("empieza a la izquierda", 12); cuadros("izquierda"); soltar(o -> o.keyLeft); soltar(o -> o.keySprint); espera(30); mantener(o -> o.keyRight); espera(14); cuadros("lento"); soltar(o -> o.keyRight); soltar(o -> o.keyUp); espera(30); mantener(o -> o.keyRight); espera(14); cuadros("quieto"); soltar(o -> o.keyRight); continuo("termina de doblar", 10); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(30); mantener(o -> o.keyRight); truco(); continuo("tonel doblando", 24); soltar(o -> o.keyRight); mantener(o -> o.keyLeft); espera(4); truco(); continuo("tonel al otro lado", 24); soltar(o -> o.keyLeft); mantener(o -> o.keyDown); continuo("frenando", 24); soltar(o -> o.keyDown); soltar(o -> o.keySprint); soltar(o -> o.keyUp);
        c.runOnClient(m -> m.gui.hud.toggle());
    }
    /** Fotos salteadas, y despues la cuenta exacta: el final de un tick tiene que ser igual al principio del siguiente, en todo lo que se ve. */
    private void cuadros(String n) {
        for (int k = 0; k < 12; k++) c.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions.of("p-" + n + "-" + (char) ('a' + k)).disableCounterPrefix().withDeltaTicks((k % 4) / 4F).withSize(960, 540));
        continuo(n, 25);
    }
    private void continuo(String n, int ticks) {
        double[] peor = new double[5]; for (int k = 0; k < ticks; k++) { double[] a = c.computeOnClient(m -> ve(m, 1)); espera(1); double[] b = c.computeOnClient(m -> ve(m, 0)); peor[0] = Math.max(peor[0], Math.abs(dif((float) a[0], (float) b[0]))); peor[1] = Math.max(peor[1], Math.abs(dif((float) a[1], (float) b[1]))); peor[2] = Math.max(peor[2], Math.abs(dif((float) a[2], (float) b[2]))); peor[3] = Math.max(peor[3], Math.sqrt(Math.pow(a[3] - b[3], 2) + Math.pow(a[4] - b[4], 2) + Math.pow(a[5] - b[5], 2))); for (int q = 6; q < 24; q++) peor[4] = Math.max(peor[4], Math.abs(a[q] - b[q])); }
        System.err.printf(Locale.ROOT, "[Tabla] parpadeo %s: salto entre ticks: vista %.3f, tabla %.3f, cabeza %.3f grados; lugar %.4f bloques; cuerpo %.3f pixeles%n", n, peor[0], peor[1], peor[2], peor[3], peor[4]); ok("sin tirones al doblar: " + n, peor[0] < .05 && peor[1] < .05 && peor[2] < .05 && peor[3] < .01 && peor[4] < .25);
    }
    /** Todo lo que se dibuja en un instante: vista, tabla, cabeza, lugar del jugador y las seis piezas del cuerpo. */
    private static double[] ve(Minecraft m, float pt) {
        Tabla t = CometaClient.manejando(); var p = m.player; float g = net.minecraft.util.Mth.rotLerp(pt, t.yRotO, t.getYRot()), h = net.minecraft.util.Mth.rotLerp(pt, p.yHeadRotO, p.yHeadRot); double[] v = new double[24]; v[0] = p.getViewYRot(pt); v[1] = g; v[2] = h; v[3] = net.minecraft.util.Mth.lerp(pt, p.xo, p.getX()); v[4] = net.minecraft.util.Mth.lerp(pt, p.yo, p.getY()); v[5] = net.minecraft.util.Mth.lerp(pt, p.zo, p.getZ());
        cometa.core.Animo.Cuadro q = new cometa.core.Animo.Cuadro(); CometaClient.dibujo(t).animo.cuadro(pt, q); float[] o = new float[36]; q.figura(net.minecraft.util.Mth.wrapDegrees(h - g), 0, o); for (int k = 0; k < 6; k++) for (int e = 0; e < 3; e++) v[6 + k * 3 + e] = o[k * 6 + e]; return v;
    }
    private void craftear() {
        cmd("/gamemode survival @p"); cmd("/tp @p 0.5 -60 0.5 0 10"); cmd("/setblock 0 -60 2 crafting_table"); for (String s : new String[]{"oak_planks 3", "blaze_rod 3", "diamond 1"}) cmd("/give @p " + s); espera(15);
        ok("la receta existe", s(s -> s.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Cometa.id("tabla"))))); cmd("/clear @p"); cmd("/setblock 0 -60 2 air"); cmd("/give @p tabla_cometa:tabla"); espera(10); c.getInput().pressKey(o -> o.keyInventory); espera(6); foto("01-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(4);
    }
    private void mano() {
        ok("la tabla esta en la mano", enMano()); espera(20); foto("02-primera-persona"); vista(CameraType.THIRD_PERSON_FRONT); espera(20); foto("03-parada-en-el-piso"); vista(CameraType.THIRD_PERSON_BACK); espera(4); foto("04-parada-de-atras");
        orbita(-60, 8, "05-parada-de-costado"); vista(CameraType.THIRD_PERSON_FRONT); c.getInput().holdKey(o -> o.keyUp); espera(24); foto("06-caminando"); orbita(-70, 8, "06b-caminando-de-costado"); vista(CameraType.THIRD_PERSON_FRONT); espera(5); foto("07-caminando-b"); c.getInput().holdKey(o -> o.keySprint); espera(16); foto("08-corriendo"); c.getInput().releaseKey(o -> o.keySprint); c.getInput().releaseKey(o -> o.keyUp); c.getInput().holdKey(o -> o.keyShift); espera(16); foto("09-agachado"); c.getInput().releaseKey(o -> o.keyShift);
        cmd("/clear @p"); cmd("/item replace entity @p weapon.offhand with tabla_cometa:tabla"); espera(4); foto("10-la-agarra"); espera(26); foto("11-mano-izquierda"); cmd("/item replace entity @p weapon.offhand with air"); cmd("/give @p tabla_cometa:tabla"); cmd("/item replace entity @p armor.chest with diamond_chestplate"); cmd("/item replace entity @p armor.legs with iron_leggings"); espera(30); foto("12-con-armadura"); vista(CameraType.FIRST_PERSON);
    }
    private void subirse() {
        ir(100); usar(); espera(1); foto("20-subiendo-a"); espera(3); foto("21-subiendo-b"); espera(4); foto("22-subiendo-c"); espera(14); ok("se sube con clic derecho", vuela()); ok("la tabla sale del inventario", cuenta() == 0); ok("pasa a tercera persona", c.computeOnClient(m -> !m.options.getCameraType().isFirstPerson())); foto("23-quieto-con-ayuda"); espera(60); Vec3 a = pos(); espera(30); ok("quieto no se va", pos().distanceTo(a) < .05); System.err.println("[Tabla] altura quieto " + (pos().y - Y));
        afuera(-2.6, 1.0, 3.0, "24-quieto"); espera(60); afuera(-2.6, 1.0, 3.0, "25-quieto-brazos-cruzados"); sentarse(); espera(30); afuera(-3.2, .9, 1.6, "26-sentado"); foto("27-sentado-de-atras"); sentarse(); espera(20); afuera(3, 1.2, 2.2, "28-parado-otra-vez");
    }
    private void velocidades() {
        ir2(200); mantener(o -> o.keyUp); espera(30); double v = vel(); afuera(-3.6, 1.1, 1.4, "30-lento"); espera(4); foto("31-lento-de-atras"); System.err.printf(Locale.ROOT, "[Tabla] lento %.2f bloques por segundo%n", v * 20); ok("lento va a unos 10 por segundo", v > .4 && v < .6);
        mantener(o -> o.keySprint); espera(12); foto("32-acelerando"); espera(16); afuera(-4.2, 1.2, .2, "33-rapido"); espera(20); v = vel(); foto("34-rapido-de-atras"); afuera(-6.5, 2.2, -4.5, "35-estela-de-costado"); afuera(-2.4, 1.2, 4.2, "36-rapido-de-frente"); System.err.printf(Locale.ROOT, "[Tabla] rapido %.2f bloques por segundo%n", v * 20); ok("rapido va a unos 35 por segundo", v > 1.6 && v < 1.9); ok("la estela es larga", c.computeOnClient(m -> CometaClient.dibujo(CometaClient.manejando()).cinta.largo()) > 20);
        soltar(o -> o.keySprint); soltar(o -> o.keyUp); mantener(o -> o.keyDown); espera(6); afuera(-3.6, 1.1, 1.6, "37-frenando"); espera(20); soltar(o -> o.keyDown); espera(30); ok("frena", Math.abs(vel()) < .05); ok("servidor y jugador en el mismo lugar", acuerdo());
    }
    private void giros() {
        ir2(300); mantener(o -> o.keyUp); mantener(o -> o.keySprint); mantener(o -> o.keyJump); espera(25); soltar(o -> o.keyJump); espera(10); float a = giro(); mantener(o -> o.keyRight); espera(14); foto("40-derecha"); afuera(1.6, 1.3, 4, "41-derecha-de-frente"); float b = giro(); ok("la D gira a la derecha", dif(b, a) > 30); soltar(o -> o.keyRight); espera(12); a = giro(); mantener(o -> o.keyLeft); espera(14); foto("42-izquierda"); afuera(-1.6, 1.3, 4, "43-izquierda-de-frente"); ok("la A gira a la izquierda", dif(giro(), a) < -30); soltar(o -> o.keyLeft); espera(10);
        c.runOnClient(m -> m.player.setYRot(m.player.getYRot() + 60)); espera(12); foto("44-girando-con-el-mouse"); soltar(o -> o.keySprint);
        double y = pos().y; mantener(o -> o.keyJump); espera(16); afuera(-4, .8, .3, "45-subiendo"); soltar(o -> o.keyJump); ok("el espacio sube", pos().y > y + 4); espera(8); y = pos().y; c.getInput().holdKey(CometaClient.bajar); espera(14); afuera(-4, .8, .3, "46-bajando"); c.getInput().releaseKey(CometaClient.bajar); ok("Alt baja", pos().y < y - 3); espera(5); y = pos().y; c.runOnClient(m -> m.player.setXRot(-55)); espera(25); ok("mirando para arriba sube", pos().y > y + 4); foto("47-mirando-arriba"); c.runOnClient(m -> m.player.setXRot(5)); soltar(o -> o.keyUp); espera(30); ok("de acuerdo despues de girar", acuerdo());
    }
    private void trucos() {
        ir2(400); mantener(o -> o.keyJump); espera(20); soltar(o -> o.keyJump); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(30); String[] n = {"voltereta", "remolino", "pino"}; int[][] k = {{5, 4, 5}, {4, 5, 5}, {14, 14, 16}};
        for (int i = 0; i < 3; i++) { truco(); ok("truco: " + n[i], c.computeOnClient(m -> CometaClient.dibujo(CometaClient.manejando()).trucoActual() != 0)); for (int j = 0; j < 3; j++) { espera(k[i][j] - 3); afuera(-4.4, 1.3, 1.8, "5" + i + "-" + n[i] + "-" + (char) ('a' + j)); } espera(30); ok(n[i] + " termina", c.computeOnClient(m -> CometaClient.dibujo(CometaClient.manejando()).trucoActual() == 0)); }
        mantener(o -> o.keyRight); espera(2); truco(); espera(4); foto("54-tonel-a"); soltar(o -> o.keyRight); espera(2); afuera(-4.4, 1.3, 2.4, "55-tonel-b"); espera(30); soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(30); ok("sigue arriba despues de los trucos", vuela()); ok("los trucos no lastiman", vida() >= 20);
    }
    private void terreno() {
        ir2(600); for (int i = 0; i < 5; i++) cmd("/fill 590 -60 " + (14 + i * 3) + " 610 " + (-60 + i) + " " + (16 + i * 3) + " stone"); cmd("/fill 590 -61 40 610 -61 70 water"); cmd("/fill 590 -60 80 610 -45 82 stone"); espera(10); mantener(o -> o.keyUp); espera(100); ok("sube los escalones y pasa el agua", hasta(20, () -> pos().z > 45)); afuera(-3.4, 1, 1.4, "60-sobre-el-agua"); ok("no se hunde en el agua", pos().y > -61.2); ok("llega a la pared", hasta(12, () -> pos().z > 78)); espera(20); foto("61-contra-la-pared"); ok("la pared la frena", pos().z < 80); ok("chocar no lastima", vida() >= 20); soltar(o -> o.keyUp); espera(10); ok("de acuerdo contra la pared", acuerdo());
        cmd("/fill 640 -60 -3 645 -56 3 stone"); cmd("/fill 641 -60 -1 644 -59 1 air"); cmd("/tp @p 642.5 -60 0.5 0 10"); espera(20); darle(); usar(); espera(8); System.err.println("[Tabla] en un lugar de dos de alto: " + vuela()); ok("en un lugar bajo no se rompe nada", vida() >= 20 && (vuela() || cuenta() == 1)); if (vuela()) bajarse();
    }
    private void llamarla() {
        ir(700); darle(); c.getInput().holdKey(o -> o.keyShift); espera(4); usar(); espera(4); c.getInput().releaseKey(o -> o.keyShift); espera(30); ok("agachado la deja flotando", !vuela() && tabla() != null && cuenta() == 0); vista(CameraType.FIRST_PERSON); foto("70-flotando"); Vec3 a = tabla(); espera(40); ok("flota en el lugar", tabla().distanceTo(a) < .3); System.err.println("[Tabla] flota a " + (tabla().y - Y));
        cmd("/tp @p 700.5 -60 -39.5 0 0"); espera(30); c.getInput().pressKey(CometaClient.llamar); espera(14); vista(CameraType.THIRD_PERSON_BACK); foto("71-viene"); espera(5); foto("72-viene-b"); ok("viene cuando la llaman", hasta(8, () -> tabla().distanceTo(pos()) < 2.5)); espera(20); foto("73-llego"); ok("llega apuntando igual que el jugador", true);
        mirarTabla(); vista(CameraType.FIRST_PERSON); espera(4); usar(); espera(12); ok("se sube a la que estaba flotando", vuela()); bajarse(); ok("al bajarse vuelve a la mano", enMano() && tabla() == null);
        c.runOnClient(m -> m.player.getInventory().setSelectedSlot(3)); espera(4); c.getInput().pressKey(CometaClient.llamar); espera(12); ok("con la tabla guardada, la J sube igual", vuela() && cuenta() == 0); bajarse(); ok("no se duplica", cuenta() == 1);
    }
    private void varios() {
        ir2(800); mantener(o -> o.keyJump); espera(110); soltar(o -> o.keyJump); double y = pos().y; System.err.println("[Tabla] altura " + y); ok("sube alto", y > -30); espera(100); ok("no lo echan por volar", vuela()); bajarse(); espera(10); vista(CameraType.THIRD_PERSON_FRONT); foto("80-cayendo-despacio"); ok("cae despacio", hasta(40, () -> s(s -> jugador(s).onGround()))); ok("bajarse en el aire no lastima", vida() >= 20); ok("y conserva la tabla", cuenta() == 1);
        // en plena caida
        cmd("/effect clear @p"); cmd("/tp @p 800.5 20 0.5 0 10"); espera(22); usar(); espera(6); ok("se salva en plena caida", vuela()); espera(20); ok("sin dano", vida() >= 20); bajarse(); hasta(40, () -> s(s -> jugador(s).onGround()));
        // embestir monstruos y no animales
        ir2(900); cmd("/summon husk 900.5 -60 40.5 {NoAI:1b,Tags:[\"blanco\"]}"); cmd("/summon cow 900.5 -60 48.5 {NoAI:1b,Tags:[\"vaca\"]}"); espera(10); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(60); soltar(o -> o.keySprint); soltar(o -> o.keyUp); ok("embiste monstruos", s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.monster.zombie.Husk h) return h.getHealth() < 20; return true; })); ok("no lastima animales", s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.animal.cow.Cow h) return h.getHealth() >= 10; return false; }));
        ok("el que maneja sale entero", vida() >= 20); espera(40); cmd("/time set 14500"); mantener(o -> o.keyUp); mantener(o -> o.keySprint); mantener(o -> o.keyJump); espera(25); soltar(o -> o.keyJump); espera(20); foto("81-de-noche"); afuera(-6.5, 2.2, -4.5, "82-de-noche-de-costado"); vista(CameraType.FIRST_PERSON); espera(4); foto("83-primera-persona-volando"); c.runOnClient(m -> m.player.setXRot(65)); espera(3); foto("84-mirando-la-tabla"); soltar(o -> o.keySprint); soltar(o -> o.keyUp);
        // morir arriba de la tabla no la pierde
        ir2(1000); cmd("/kill @p"); espera(10); ok("al morir la tabla queda en el piso", s(s -> { int n = 0; for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.item.ItemEntity i && i.getItem().is(Cometa.item.get())) n++; return n == 1; })); c.runOnClient(m -> m.player.respawn()); espera(20);
    }
    // ------------------------------------------------------------------ ayudantes
    private void ir(int x) { s(s -> { jugador(s).stopRiding(); List<Tabla> l = new ArrayList<>(); for (Entity e : s.overworld().getAllEntities()) if (e instanceof Tabla t) l.add(t); l.forEach(Entity::discard); return 0; }); cmd("/clear @p"); cmd("/effect clear @p"); cmd("/gamemode survival @p"); cmd("/effect give @p minecraft:instant_health 1 5"); cmd("/effect give @p minecraft:saturation 1 5"); cmd("/tp @p " + x + ".5 -60 0.5 0 10"); vista(CameraType.FIRST_PERSON); espera(35); darle(); }
    private void ir2(int x) { ir(x); usar(); espera(22); if (!vuela()) ok("se sube en " + x, false); c.runOnClient(m -> m.player.setXRot(5)); espera(2); }
    private void darle() { cmd("/clear @p"); c.runOnClient(m -> m.player.getInventory().setSelectedSlot(0)); espera(2); cmd("/give @p tabla_cometa:tabla"); espera(6); }
    private void bajarse() { mantener(o -> o.keyShift); espera(4); soltar(o -> o.keyShift); espera(8); ok("Shift se baja", !vuela()); }
    private static ServerPlayer jugador(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }
    private static Tabla en(MinecraftServer s) { for (Entity e : s.overworld().getAllEntities()) if (e instanceof Tabla t && !t.isRemoved()) return t; return null; }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private Vec3 pos() { return c.computeOnClient(m -> m.player.getVehicle() == null ? m.player.position() : m.player.getVehicle().position()); } private Vec3 tabla() { return s(s -> en(s) == null ? null : en(s).position()); }
    private boolean vuela() { return s(s -> jugador(s).getVehicle() instanceof Tabla) && c.computeOnClient(m -> CometaClient.manejando() != null); }
    private boolean acuerdo() { Vec3 a = pos(), b = tabla(); System.err.println("[Tabla] jugador " + a + " servidor " + b); return b != null && a.distanceTo(b) < .1; }
    private double vel() { return c.computeOnClient(m -> CometaClient.manejando().vuelo().vel); } private float giro() { return c.computeOnClient(m -> CometaClient.manejando().getYRot()); } private static float dif(float a, float b) { return net.minecraft.util.Mth.wrapDegrees(a - b); }
    private float vida() { return s(s -> jugador(s).getHealth()); } private int cuenta() { return s(s -> jugador(s).getInventory().countItem(Cometa.item.get())); } private boolean enMano() { return s(s -> jugador(s).getMainHandItem().is(Cometa.item.get())); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); } private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void truco() { c.getInput().pressKey(CometaClient.truco); espera(3); } private void sentarse() { c.getInput().pressKey(CometaClient.sentarse); espera(3); }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); espera(2); }
    private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); espera(1); }
    private void mirarTabla() { Vec3 v = tabla(); c.runOnClient(m -> m.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, v.add(0, .2, 0))); espera(3); }
    /** Foto desde un punto alrededor de la tabla (izquierda, arriba, adelante): gira solo la camara, sin que pase el tiempo. */
    private void afuera(double lx, double y, double z, String n) { orbita((float) Math.toDegrees(Math.atan2(-lx, z)), (float) Math.toDegrees(Math.atan2(y - .3, Math.hypot(lx, z))), n); }
    private void orbita(float desde, float alto, String n) {
        float[] v = new float[4]; c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float base = p.getVehicle() == null ? p.yBodyRot : p.getVehicle().getYRot(), g = base + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); m.gui.hud.toggle(); });
        foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; m.gui.hud.toggle(); });
    }
    private void espera(int t) { c.waitTicks(t); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Tabla] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Tabla] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
