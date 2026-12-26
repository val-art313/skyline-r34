package garras.prueba;

import garras.*;
import garras.client.*;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Juega de verdad: craftea las garras, se las pone, trepa una pared, camina por el techo, salta, se suelta y prueba los casos raros. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int bad;

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/time set 2500"); cmd("/difficulty normal"); cmd("/gamemode survival @p");
            craftear(); escena(); pared(); techo(); salto(); rafagas(); borde(); guardar(); raros(); noche(); mundos();
            System.err.printf(Locale.ROOT, "[Garras] caras %d, %.2f ms por dibujo, fps %d%n", BrazosRenderer.caras, BrazosRenderer.tardo, c.computeOnClient(m -> m.getFps()));
        }
        servidor();
        {
            if (bad > 0) throw new AssertionError("fallaron " + bad + " controles");
        }
    }
    /** Un servidor de verdad, que echa a los que vuelan: colgado mas de 80 ticks no lo tiene que echar. */
    private void servidor() {
        try { java.nio.file.Files.writeString(java.nio.file.Path.of("eula.txt"), "eula=true"); } catch (java.io.IOException e) { System.err.println("[Garras] eula: " + e); }
        java.util.Properties q = new java.util.Properties(); q.setProperty("allow-flight", "false");
        try (var s = c.worldBuilder().createServer(q)) { try (var n = s.connect()) {
            n.waitForChunksRender(); s.runCommand("/gamemode survival @a"); s.runCommand("/tp @a 0.5 -60 5 0 0"); s.runCommand("/fill -7 -60 9 7 -45 9 stone_bricks"); s.runCommand("/item replace entity @a armor.chest with garras_mecanicas:garras"); c.waitTicks(30); ok("el servidor no deja volar", s.computeOnServer(v -> !v.allowFlight()));
            c.getInput().holdKey(o -> o.keyUp); c.waitTicks(60); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(260); ok("el servidor no lo echa por volar", c.computeOnClient(m -> m.player != null && m.getConnection() != null) && trepa()); ok("esta arriba tambien para el servidor", s.computeOnServer(v -> v.getPlayerList().getPlayers().size() == 1 && jugador(v).getY() > -56 && Servidor.trepando(jugador(v)))); foto("28-servidor");
            c.getInput().pressKey(o -> o.keyJump); c.waitTicks(3); ok("un toque corto de salto tambien sirve", dentro() && !trepa()); c.waitTicks(60); ok("despues de saltar sigue conectado", dentro()); s.runCommand("/tp @a 0.5 -60 6 0 0"); c.waitTicks(20); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(50); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(100); int r = rafaga(3, 60)[0]; c.waitTicks(100); ok("rafaga en el servidor: " + r + " cambios, sigue conectado", dentro() && r <= 2 && trepa()); c.getInput().holdKeyFor(o -> o.keyShift, 4); c.waitTicks(60);
            for (int i = 0; i < 2; i++) { s.runCommand("/tp @a 0.5 -60 6 0 0"); s.runCommand("/effect give @a instant_health 1 5"); c.waitTicks(20); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(50); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(150); ok("se cuelga otra vez", dentro() && trepa()); if (i == 0) { c.getInput().holdKeyFor(o -> o.keyShift, 4); } else s.runCommand("/item replace entity @a armor.chest with air"); c.waitTicks(60); ok(i == 0 ? "despues de soltarse sigue conectado" : "sacandole las garras sigue conectado", dentro()); ok("recupera el peso", s.computeOnServer(v -> jugador(v).getGravity() > .07) && c.computeOnClient(m -> m.player.getGravity() > .07)); }
        } }
    }
    private void craftear() {
        cmd("/tp @p 0.5 -60 -20.5 0 0"); c.waitTicks(20); cmd("/clear @p"); cmd("/setblock 0 -60 -18 crafting_table"); c.waitTicks(10); c.getInput().lookAt(new net.minecraft.core.BlockPos(0, -60, -18)); c.waitTicks(3); c.getInput().pressKey(o -> o.keyUse); c.waitTicks(10);
        ItemStack[] r = w.getServer().computeOnServer(s -> { ServerPlayer p = jugador(s); for (int i : new int[]{1, 3, 7, 9}) p.containerMenu.getSlot(i).set(new ItemStack(Items.REDSTONE)); for (int i : new int[]{2, 4, 6, 8}) p.containerMenu.getSlot(i).set(new ItemStack(Items.IRON_CHAIN)); ItemStack antes = p.containerMenu.getSlot(0).getItem().copy(); p.containerMenu.getSlot(5).set(new ItemStack(Items.IRON_INGOT)); p.containerMenu.broadcastChanges(); return new ItemStack[]{antes, p.containerMenu.getSlot(0).getItem().copy()}; });
        c.waitTicks(6); foto("01-crafteo"); ok("la receta da las garras", r[1].is(Garras.item.get())); ok("sin el lingote no da nada", r[0].isEmpty());
        w.getServer().runOnServer(s -> { ServerPlayer p = jugador(s); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); p.closeContainer(); }); c.waitTicks(4); cmd("/setblock 0 -60 -18 air"); cmd("/give @p garras_mecanicas:garras"); c.waitTicks(10); mira(0, 0); foto("02-en-la-mano");
        c.getInput().pressKey(o -> o.keyUse); c.waitTicks(30); ok("clic derecho se las pone", w.getServer().computeOnServer(s -> Garras.puestas(jugador(s)))); foto("03-puestas-primera-persona"); costado("04-puestas-frente", 1.6, .5, 3.4); costado("05-puestas-atras", -1.8, .9, -3.4); tercera("05b-tercera", 0, 12, false); tercera("05c-frente", 25, 10, true); mira(0, 0);
        c.waitTicks(40); ok("en el piso no hace nada raro", c.computeOnClient(m -> m.player.onGround() && !GarrasClient.trepador.activo));
    }
    /** Una pared de 13 de alto, con techo en la mitad derecha. */
    private void escena() {
        cmd("/tp @p 4.5 -60 -8 0 0"); c.waitTicks(20); cmd("/fill -10 -60 9 14 -48 11 stone_bricks"); cmd("/fill -10 -55 9 14 -55 9 chiseled_stone_bricks"); cmd("/fill -10 -60 9 -10 -48 11 polished_andesite"); cmd("/fill 1 -52 -3 14 -51 8 spruce_planks"); for (int i = 1; i <= 14; i += 4) cmd("/fill " + i + " -52 -3 " + i + " -52 8 stripped_dark_oak_log"); cmd("/fill 14 -60 -3 14 -53 -3 stripped_dark_oak_log"); cmd("/fill 1 -60 -3 1 -53 -3 stripped_dark_oak_log"); cmd("/setblock 7 -53 2 lantern[hanging=true]"); c.waitTicks(20);
    }
    private void pared() {
        va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(24); for (int i = 0; i < 6; i++) { c.waitTicks(3); costado("06-trepando-" + i, i % 2 == 0 ? -3.4 : 3.2, i > 2 ? -.6 : .7, -2.6); } double y = y(); ok("trepa la pared", y > -58 && trepa()); foto("07-trepando-primera-persona"); c.waitTicks(40); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(20);
        double a = y(); ok("subio hasta el techo", a > -55.5); c.waitTicks(120); ok("queda colgado quieto", Math.abs(y() - a) < .15 && trepa()); costado("08-colgado", -3, -.9, -3); ok("el servidor lo sabe", w.getServer().computeOnServer(s -> Servidor.trepando(jugador(s)) && jugador(s).fallDistance < .5)); ok("el aviso llega a los demas", c.computeOnClient(m -> Servidor.trepando(m.player))); ok("sin dano", vida() >= 20); tercera("08b-colgado-tercera", 60, 10, false); tercera("08c-colgado-tercera", -70, 20, false); mira(0, 0); ok("se agarra con 3 o mas garras", c.computeOnClient(m -> GarrasClient.datos(m.player).arnes.agarradas() >= 3));
        // bajar
        mira(0, 0); c.getInput().holdKeyFor(o -> o.keyDown, 25); c.waitTicks(5); ok("baja con S", y() < a - 2 && trepa()); mira(0, 0); double x = x(); c.getInput().holdKeyFor(o -> o.keyLeft, 20); c.waitTicks(3); ok("va para el costado", Math.abs(x() - x) > 1.5 && trepa()); costado("09-de-costado", 0, 1.2, -4);
    }
    private void techo() {
        mira(0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(40); mira(180, 0); for (int i = 0; i < 6; i++) { c.waitTicks(5); costado("10-techo-" + i, i % 2 == 0 ? 3.6 : -3.4, -.5, i < 3 ? .6 : -2.2); } foto("11-techo-primera-persona"); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(20); ok("camina colgado del techo", trepa() && z() < 6 && y() > -57); double y = y(); c.waitTicks(100); ok("no se cae del techo", trepa() && Math.abs(y() - y) < .2); mira(200, -70); c.waitTicks(3); foto("12-mirando-las-garras"); tercera("12b-techo-costado", 110, 5, false); tercera("12c-techo-frente", 200, 5, true); mira(180, 0);
        c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); c.waitTicks(4); foto("13-tercera-persona"); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON));
    }
    private void salto() {
        va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(34); c.getInput().releaseKey(o -> o.keyUp); mira(180, -15); c.waitTicks(5); ok("esta en la pared", trepa()); c.getInput().pressKey(o -> o.keyJump); c.waitTicks(3); ok("salta desde la pared", !trepa() && z() < 7.6); costado("14-saltando", 3.6, -.6, 0); c.getInput().pressKey(o -> o.keyJump); c.waitTicks(3); boolean s = trepa(); costado("15-se-agarra-en-el-aire", 3.6, -.6, 0); c.waitTicks(20); ok("se agarra del techo en el aire", s && trepa()); costado("16-ya-agarrado", 3.2, -.6, 1); ok("sin dano al agarrarse", vida() >= 20);
        mira(180, 0); double z0 = z(); c.getInput().pressKey(o -> o.keyJump); c.waitTicks(6); ok("desde el techo salta para donde mira", !trepa() && z() < z0 - 1); c.getInput().pressKey(o -> o.keyJump); c.waitTicks(12); ok("y se vuelve a agarrar", trepa());
        // soltarse: tiene que caer como siempre
        c.getInput().holdKeyFor(o -> o.keyShift, 3); c.waitTicks(1); ok("agachado se suelta", !trepa()); c.waitTicks(30); ok("cae al piso", c.computeOnClient(m -> m.player.onGround())); ok("vuelve la gravedad", w.getServer().computeOnServer(v -> !Servidor.trepando(jugador(v)) && jugador(v).getGravity() > .07)); cmd("/effect give @p instant_health 1 5"); c.waitTicks(5);
    }
    /** Aprieta espacio muchas veces seguidas y cuenta cuantas veces se suelta y se agarra. */
    private double alto;
    private int[] rafaga(int cada, int veces) { int[] r = new int[2]; boolean a = trepa(); for (int i = 0; i < veces; i++) { c.getInput().holdKey(o -> o.keyJump); for (int k = 0; k < cada; k++) { c.waitTicks(1); if (k == 0) c.getInput().releaseKey(o -> o.keyJump); alto = Math.max(alto, y()); boolean b = trepa(); if (a != b) { r[0]++; a = b; } if (c.computeOnClient(m -> m.player.getAbilities().flying)) r[1]++; } } return r; }
    private void rafagas() {
        for (int cada = 2; cada <= 5; cada++) { va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(34); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(15); int n = rafaga(cada, 60 / cada)[0]; if (cada == 3) costado("16b-rafaga", 3.2, -.6, 1); ok("espacio cada " + cada + " en la pared: " + n + " cambios", n <= 2 && trepa()); c.getInput().holdKeyFor(o -> o.keyShift, 3); c.waitTicks(25); cmd("/effect give @p instant_health 1 5"); }
        va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(80); mira(180, 0); c.waitTicks(15); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(15); int t = rafaga(3, 20)[0]; ok("en el techo: " + t + " cambios", t <= 2 && trepa()); double y = y(); c.waitTicks(30); ok("queda firme", trepa() && Math.abs(y() - y) < .6); c.waitTicks(15); c.getInput().pressKey(o -> o.keyJump); c.waitTicks(3); ok("un toque aparte lo suelta", !trepa()); c.waitTicks(40); cmd("/effect give @p instant_health 1 5");
        cmd("/fill -20 -60 -20 -14 -57 -14 stone hollow"); va(-16.5, -59, -16.5, 0, 0); alto = -99; int p = rafaga(3, 20)[0]; ok("saltando en una pieza baja no se engancha: " + p, p == 0 && !trepa()); ok("y de verdad saltaba", alto > -58.95);
        // creativo: trepando no se pone a volar; lejos de las paredes, si
        cmd("/gamemode creative @p"); va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(34); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(15); ok("en creativo trepa", trepa()); int[] v = rafaga(3, 20); ok("en creativo no alterna ni vuela: " + v[0] + " cambios, " + v[1] + " volando", v[0] <= 2 && v[1] == 0 && trepa()); ok("sigue pudiendo volar", c.computeOnClient(m -> m.player.getAbilities().mayfly)); c.getInput().holdKeyFor(o -> o.keyShift, 3); c.waitTicks(30);
        va(4.5, -60, -30, 0, 0); c.getInput().holdKeyFor(o -> o.keyJump, 2); c.waitTicks(2); c.getInput().holdKeyFor(o -> o.keyJump, 2); c.waitTicks(3); ok("en creativo se puede volar como siempre", c.computeOnClient(m -> m.player.getAbilities().flying)); cmd("/gamemode survival @p"); c.waitTicks(40); cmd("/effect give @p instant_health 1 5"); c.waitTicks(5);
    }
    private void borde() {
        va(-4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); for (int i = 0; i < 140; i++) { c.waitTicks(1); if (i >= 72 && i % 6 == 0) costado("17-borde-" + i, -3.6, 1.4, -2.6); if (y() >= -47.05 && c.computeOnClient(m -> m.player.onGround())) break; } c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(10); ok("sube arriba de la pared y queda parado", y() > -47.1 && c.computeOnClient(m -> m.player.onGround()) && !trepa()); costado("18-arriba", -3, 1.2, -3); ok("subir no lastima", vida() >= 20);
    }
    private void guardar() {
        va(4.5, -60, -6, 0, 0); c.getInput().pressKey(o -> GarrasClient.guardar); c.waitTicks(6); costado("19-guardando", -1.5, .9, -2.8); c.waitTicks(20); costado("20-guardadas", -1.5, .9, -2.6); ok("se guardan", c.computeOnClient(m -> GarrasClient.guardadas)); va(4.5, -60, 5, 0, 0); c.getInput().holdKeyFor(o -> o.keyUp, 40); c.waitTicks(2); ok("guardadas no trepan", y() < -59.5 && !trepa()); ok("el servidor sabe que estan guardadas", w.getServer().computeOnServer(s -> Servidor.guardadas(jugador(s)))); c.getInput().pressKey(o -> GarrasClient.guardar); c.waitTicks(15); ok("se vuelven a desplegar", !c.computeOnClient(m -> GarrasClient.guardadas));
        c.getInput().holdKey(o -> o.keyShift); c.waitTicks(8); costado("21-agachado", -2, .6, -2.6); c.getInput().releaseKey(o -> o.keyShift); c.waitTicks(5);
    }
    private void raros() {
        // un escalon de un bloque no se trepa solo
        cmd("/fill -10 -60 -14 14 -60 -12 stone"); va(4.5, -60, -16.5, 0, 0); c.getInput().holdKeyFor(o -> o.keyUp, 25); c.waitTicks(3); ok("un escalon no activa las garras", !trepa() && y() < -59.9);
        // le sacan la pared
        cmd("/fill 20 -60 9 26 -40 9 stone"); va(23.5, -60, 6, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(50); ok("trepa la torre", trepa() && y() > -56); c.getInput().releaseKey(o -> o.keyUp); cmd("/fill 20 -60 9 26 -40 9 air"); c.waitTicks(6); ok("si rompen la pared, se cae", !trepa()); c.waitTicks(40); cmd("/effect give @p instant_health 1 5");
        // bloques que no son cubos: vallas, losas, escaleras, hojas, cristal
        String[] raro = {"oak_fence", "stone_brick_slab[type=top]", "oak_stairs[half=top]", "oak_leaves[persistent=true]", "glass", "cobblestone_wall"}; for (int i = 0; i < raro.length; i++) { int x = 20 + i * 5; cmd("/fill " + x + " -60 9 " + (x + 2) + " -50 9 " + raro[i]); va(x + 1.5, -60, 6.5, 0, 0); c.getInput().holdKeyFor(o -> o.keyUp, 60); c.waitTicks(1); boolean si = trepa(); ok("trepa " + raro[i] + String.format(Locale.ROOT, " (y %.1f)", y()), si && y() > -57 || y() > -50.5); if (i % 2 == 1) costado("22-" + i, -3, .5, -3); c.getInput().holdKeyFor(o -> o.keyShift, 3); c.waitTicks(20); cmd("/effect give @p instant_health 1 5"); }
        // pasillo de dos de ancho, de una pared a la otra
        cmd("/fill 20 -60 -14 20 -46 -6 bricks"); cmd("/fill 25 -60 -14 25 -46 -6 bricks"); va(23.5, -60, -10, 90, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(55); ok("trepa el callejon", trepa()); mira(-90, 0); double x = x(); c.waitTicks(45); foto("23-callejon"); costado("23b-callejon", 0, .4, -4.4); c.getInput().releaseKey(o -> o.keyUp); ok("cruza a la pared de enfrente", trepa() && x() > x + 1.2); c.waitTicks(5);
        // quitarse las garras en el aire
        cmd("/item replace entity @p armor.chest with air"); c.waitTicks(6); ok("sin garras se cae", !trepa() && w.getServer().computeOnServer(s -> !Servidor.trepando(jugador(s)))); ok("los brazos desaparecen", c.computeOnClient(m -> GarrasClient.datos(m.player) == null)); c.waitTicks(40); cmd("/effect give @p instant_health 1 5"); cmd("/item replace entity @p armor.chest with garras_mecanicas:garras"); c.waitTicks(10);
        // agua y barco
        cmd("/fill 30 -60 -14 36 -57 -8 glass outline"); cmd("/fill 31 -60 -13 35 -57 -9 water"); va(33.5, -59, -11, 0, 0); c.getInput().holdKeyFor(o -> o.keyUp, 30); ok("en el agua se nada normal", !trepa()); costado("24-agua", 0, 3.4, -4.5); va(4.5, -60, -8, 0, 0); cmd("/summon oak_boat 4.5 -60 -8 {Tags:[\"b\"]}"); c.waitTicks(4); cmd("/ride @p mount @e[tag=b,limit=1]"); c.waitTicks(20); costado("25-barco", -2, 1, -3); ok("en un barco se guardan", c.computeOnClient(m -> m.player.isPassenger() && GarrasClient.datos(m.player).arnes.guardado > .9)); cmd("/ride @p dismount"); cmd("/kill @e[tag=b]"); c.waitTicks(10);
    }
    private void noche() { cmd("/time set midnight"); va(4.5, -60, 5, 0, 0); c.getInput().holdKey(o -> o.keyUp); c.waitTicks(80); mira(180, 0); c.waitTicks(22); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(10); costado("26-noche", 3, -.4, -2.4); cmd("/time set 2500"); }
    private void mundos() {
        // morir colgado y revivir
        cmd("/gamerule keep_inventory true"); cmd("/kill @p"); c.waitTicks(10); c.runOnClient(m -> m.player.respawn()); c.waitTicks(30); c.runOnClient(m -> m.gui.setScreen(null)); c.waitTicks(20); ok("revive y las garras siguen andando", c.computeOnClient(m -> m.player.isAlive() && GarrasClient.datos(m.player) != null) && !trepa()); ok("revive con gravedad", w.getServer().computeOnServer(s -> !Servidor.trepando(jugador(s))));
        cmd("/execute in minecraft:the_end run tp @p 100 60 0 0 0"); c.waitTicks(20); cmd("/execute in minecraft:the_end run fill 96 59 -4 104 59 9 end_stone_bricks"); cmd("/execute in minecraft:the_end run fill 96 60 6 104 70 6 purpur_block"); cmd("/execute in minecraft:the_end run tp @p 100.5 60 3 0 0"); c.waitTicks(20); c.getInput().holdKeyFor(o -> o.keyUp, 45); ok("en otra dimension tambien trepa", trepa()); costado("27-end", -3, .5, -3);
    }
    // ------------------------------------------------------------------ ayudas
    private static ServerPlayer jugador(net.minecraft.server.MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }
    private boolean dentro() { return c.computeOnClient(m -> m.player != null && m.getConnection() != null); }
    private boolean trepa() { return c.computeOnClient(m -> GarrasClient.trepador.activo); }
    private double x() { return c.computeOnClient(m -> m.player.getX()); } private double y() { return c.computeOnClient(m -> m.player.getY()); } private double z() { return c.computeOnClient(m -> m.player.getZ()); } private float vida() { return c.computeOnClient(m -> m.player.getHealth()); }
    private void ok(String what, boolean v) { System.err.println("[Garras] " + (v ? "BIEN  " : "MAL   ") + what + (v ? "" : String.format(Locale.ROOT, "  [%.2f %.2f %.2f trepa %b vida %.1f]", x(), y(), z(), trepa(), vida()))); if (!v) bad++; }
    private void foto(String n) { c.takeScreenshot(n); }
    private void mira(float yaw, float pitch) { c.runOnClient(m -> { m.player.setYRot(yaw); m.player.setXRot(pitch); m.player.setYHeadRot(yaw); }); c.waitTicks(1); }
    private void va(double x, double y, double z, float yaw, float pitch) { cmd(String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch)); c.waitTicks(12); }
    /** Una foto desde el costado: la camara se pone por un momento en una entidad que solo existe para eso. */
    private void costado(String n, double x, double y, double z) {
        c.runOnClient(m -> { BrazosEntity e = new BrazosEntity(Garras.brazos.get(), m.level); e.setId(-990000); double px = m.player.getX(), py = m.player.getY() + 1.1, pz = m.player.getZ(), h = Math.hypot(x, z); e.snapTo(px + x, py + y - e.getEyeHeight(), pz + z, (float) Math.toDegrees(Math.atan2(x, -z)), (float) Math.toDegrees(Math.atan2(y, h))); e.setOldPosAndRot(); m.level.addEntity(e); m.gui.hud.toggle(); m.setCameraEntity(e); });
        foto(n); c.runOnClient(m -> { m.getCameraEntity().discard(); m.setCameraEntity(m.player); m.gui.hud.toggle(); });
    }
    private void tercera(String n, float yaw, float pitch, boolean frente) { mira(yaw, pitch); c.runOnClient(m -> m.options.setCameraType(frente ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK)); c.waitTicks(14); foto(n); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Garras] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
