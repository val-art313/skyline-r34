package taladro.prueba;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import taladro.*;
import taladro.client.*;

/** Juega de verdad: craftea la maquina, la maneja, abre tuneles en todos los modos y revisa bloque por bloque lo que rompio. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private static final int CX = 200, Y = -60;

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/time set 2500"); cmd("/weather clear 1000000"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            craftear(); afuera(); tunel(); vueltas(); pozo(); obstaculos(); liquidos(); arena(); cofre(); lleno(); modos(); monstruos(); bajar(); guardado(); chico(); golpear();
            System.err.println("[Taladro] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }
    // ------------------------------------------------------------------ escenas
    private void craftear() {
        cmd("/gamemode survival @p"); cmd("/clear @p"); cmd("/tp @p 0.5 -60 0.5 0 0"); cmd("/setblock 0 -60 2 crafting_table"); espera(15); c.getInput().lookAt(new BlockPos(0, -60, 2)); espera(3); for (int i = 0; i < 5 && c.computeOnClient(m -> m.gui.screen() == null); i++) { c.getInput().pressKey(o -> o.keyUse); espera(12); }
        ItemStack r = s(s -> { ServerPlayer p = jugador(s); int[][] q = {{2, 0}, {3, 1}, {4, 2}, {5, 3}, {6, 0}, {8, 0}, {9, 1}}; for (int[] k : q) p.containerMenu.getSlot(k[0]).set(new ItemStack(k[1] == 0 ? Items.IRON_BLOCK : k[1] == 1 ? Items.REDSTONE : k[1] == 2 ? Items.DIAMOND : Items.PISTON)); p.containerMenu.broadcastChanges(); return p.containerMenu.getSlot(0).getItem().copy(); });
        espera(8); foto("01-crafteo"); ok("la receta da la taladradora", r.is(Taladros.item.get())); s(s -> { ServerPlayer p = jugador(s); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); p.closeContainer(); return 0; }); cmd("/setblock 0 -60 2 air"); espera(5);
    }
    private void afuera() {
        for (int x : new int[]{-9, 10}) cmd("/place feature minecraft:oak " + x + " -60 14"); cmd("/fill -20 -60 22 20 -46 60 stone"); cmd("/fill -20 -45 22 20 -45 60 grass_block"); cmd("/fill -20 -50 22 20 -46 22 dirt"); for (int i = 0; i < 26; i++) cmd("/setblock " + (-12 + i * 7 % 25) + " " + (-59 + i * 5 % 12) + " " + (22 + i % 3) + " " + new String[]{"coal_ore", "iron_ore", "gold_ore", "diamond_ore"}[i % 4]);
        cmd("/tp @p 0.5 -60 0.5 0 35"); cmd("/give @p taladradora:taladradora"); espera(30); foto("02-item"); usar(); espera(10); ok("quedo en el piso", t() != null); ok("gasta el item", s(s -> jugador(s).getMainHandItem().isEmpty())); if (t() == null) throw new AssertionError("no hay taladradora"); ver(-6.5, -60, -1.5, -40, 5, "03-de-costado"); ver(6, -58, 13, 145, 12, "04-de-frente"); ver(-3, -57, 0, -30, 25, "05-de-atras");
        Vec3 a = t(); cmd(String.format(Locale.ROOT, "/tp @p %.2f -60 %.2f 0 10", a.x, a.z - 4.2)); espera(12); mirarA(a.add(0, 2.5, -1.5)); usar(); espera(10); ok("clic derecho: se sube", manejando()); foto("06-arriba-broca-apagada"); ok("muestra el area antes de prender", c.computeOnClient(m -> TaladroClient.marca(TaladroClient.manejando()) != null && TaladradoraRenderer.marcas > 0));
        double z = t().z; tecla('W', 14); ok("anda", t().z > z + 2); tecla('S', 12); tecla('A', 10); espera(5); float g = giro(); ok("dobla a la izquierda", g < -20); foto("07-doblando"); tecla('D', 10); espera(5); ok("dobla a la derecha", Math.abs(giro()) < 6);
        // un escalon de un bloque
        cmd("/fill -4 -60 14 4 -60 16 stone"); espera(5); tecla('W', 90); espera(10); System.err.println("[Taladro] despues del escalon " + t()); ok("sube el escalon y no atraviesa la pared", t().z > 13 && t().z < 17.6 && t().y > -59.2); tecla('S', 40); espera(10); cmd("/fill -4 -60 14 4 -60 16 air"); espera(20); ok("baja al piso", Math.abs(t().y + 60) < .1);
        tecla(TaladroClient.modos); espera(6); ok("abre el menu de modos", c.computeOnClient(m -> m.gui.screen() instanceof ModosScreen)); foto("08-menu-de-modos"); tecla(TaladroClient.modos); espera(4); ok("la misma tecla lo cierra", c.computeOnClient(m -> m.gui.screen() == null));
    }
    private void tunel() {
        camara(t().x + 5, -57.5, t().z + 9, 145, 8, "09-manejando"); cmd("/clear @p"); poner(0.5, 14, 0, 0); broca(); ok("prende", listo(5)); espera(5); foto("10-area-marcada"); ok("marca justo 25 bloques de la pared", c.computeOnClient(m -> { Marca q = TaladroClient.marca(TaladroClient.manejando()); System.err.println("[Taladro] marcados " + q.bloques.size() + " en z " + (q.bloques.isEmpty() ? "-" : q.bloques.get(0).getZ())); return q.bloques.isEmpty() || q.bloques.size() == 25; }));
        c.getInput().holdKey(o -> o.keyUp); espera(24); foto("11-taladrando"); double z0 = t().z; long r0 = rotos(); int seg = 80; espera(seg / 2); BlockPos fin = marcado(); foto("12-adentro"); espera(seg / 2); double v = (t().z - z0) / (seg / 20.0); System.err.printf(Locale.ROOT, "[Taladro] %.1f bloques de tunel por segundo, %.0f bloques rotos por segundo%n", v, (rotos() - r0) / (seg / 20.0)); ok("es rapida (mas de 3 bloques de tunel por segundo)", v > 3); ok("rompio lo que habia marcado", fin != null && s(s -> s.overworld().getBlockState(fin).isAir() || s.overworld().getBlockState(fin).is(Blocks.LIGHT)));
        camara(t().x, t().y + 1.8, t().z - 7.5, 0, 12, "13-de-atras-en-el-tunel"); camara(t().x - 2.2, t().y + 2.4, t().z - .5, -28, 0, "14-la-broca-de-costado"); c.getInput().releaseKey(o -> o.keyUp); espera(8); int hasta = (int) Math.floor(t().z) + 3; exacto("tunel de 5x5", -2, 2, Y, Y + 4, 22, hasta); System.err.println("[Taladro] ms por tick del servidor " + s(s -> { try { return ((Number) s.getClass().getMethod("getAverageTickTimeNanos").invoke(s)).doubleValue() / 1e6; } catch (ReflectiveOperationException e) { return -1.0; } })); ok("junto la piedra", cuenta(Items.COBBLESTONE) > 300); ok("junto minerales", cuenta(Items.COAL) + cuenta(Items.RAW_IRON) + cuenta(Items.RAW_GOLD) + cuenta(Items.DIAMOND) > 0); ok("no quedan cosas tiradas", cosas() == 0);
        double z = t().z; tecla('S', 30); espera(12); ok("retrocede", t().z < z - 4); z = t().z; espera(20); ok("quieta no se mueve", Math.abs(t().z - z) < .05); foto("15-luz-en-el-tunel"); broca(); espera(8); ok("la V no la apaga", es(Taladradora.PRENDIDA)); var otra = c.computeOnClient(m -> new net.minecraft.client.KeyMapping("prueba.otra", com.mojang.blaze3d.platform.InputConstants.KEY_R, TaladroClient.apagar.getCategory())); apagar(); espera(8); ok("la R la apaga", !es(Taladradora.PRENDIDA)); ok("la R sirve tambien para otro mod", c.computeOnClient(m -> otra.consumeClick())); foto("15b-apagada-con-R"); apagar(); espera(8); ok("la R no la prende", !es(Taladradora.PRENDIDA)); espera(10); ok("apagada queda en el piso", Math.abs(t().y - Y) < .1); broca(); listo(5);
    }
    private void vueltas() {
        c.getInput().holdKey(o -> o.keyUp); espera(30); c.getInput().releaseKey(o -> o.keyUp); espera(6); tecla('D', 2); espera(6); foto("16-doblando-90"); ok("gira 90 grados", listo(8) && Math.abs(giro() + 90) > 170); double x = t().x; int z = (int) Math.floor(t().z); tecla('W', 50); espera(5); ok("sigue para el costado", t().x < x - 6); exacto2("tunel de costado", (int) Math.floor(t().x) - 2, (int) x - 4, Y, Y + 4, z - 2, z + 2); foto("17-tunel-de-costado"); tecla('A', 2); ok("vuelve a girar", listo(8) && Math.abs(giro()) < 1);
    }
    private void pozo() {
        ir(CX);        cmd(String.format("/fill %d -60 -20 %d -5 20 stone", CX - 14, CX + 14)); cmd(String.format("/fill %d -59 -12 %d -40 12 deepslate", CX - 13, CX + 13)); espera(10); cmd(String.format("/fill %d -30 -10 %d -5 10 air", CX - 8, CX + 8)); espera(10); poner(CX + .5, 0, 0, 0, -30); broca(); ok("prende sobre la piedra", listo(8)); tecla(TaladroClient.modos); espera(3); c.runOnClient(m -> m.gui.setScreen(null));
        c.getInput().holdKey(o -> o.keySprint); espera(3); c.getInput().releaseKey(o -> o.keySprint); ok("apunta para abajo", listo(8)); espera(5); foto("20-hacia-abajo"); double y = t().y; tecla('W', 70); espera(8); System.err.println("[Taladro] pozo " + y + " -> " + t().y); ok("baja", t().y < y - 8); foto("21-en-el-pozo"); mirar(0, 60); espera(3); foto("22-mirando-la-broca"); mirar(0, 10); ok("ventana de 5x5 hacia abajo", s(s -> { ServerLevel l = s.overworld(); int k = -46; for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) { boolean borde = Math.abs(i) == 3 || Math.abs(j) == 3, a = l.getBlockState(new BlockPos(CX + i, k, j)).isAir() || l.getBlockState(new BlockPos(CX + i, k, j)).is(Blocks.LIGHT); if (a == borde) { System.err.println("[Taladro] mal en " + i + " " + j); return false; } } return true; }));
        apagar(); espera(5); ok("no se apaga acostada en el pozo", es(Taladradora.PRENDIDA)); float vida = vida(); c.getInput().holdKey(o -> o.keyShift); espera(4); c.getInput().releaseKey(o -> o.keyShift); espera(60); ok("se baja en el pozo sin lastimarse", !manejando() && vida() >= vida); foto("23-abajo-de-la-maquina"); subir(); ok("se vuelve a subir", manejando());
        c.getInput().holdKey(o -> o.keyJump); espera(3); c.getInput().releaseKey(o -> o.keyJump); ok("se nivela en el fondo", listo(10)); c.getInput().holdKey(o -> o.keyJump); espera(3); c.getInput().releaseKey(o -> o.keyJump); ok("apunta para arriba", listo(10)); y = t().y; tecla('W', 40); espera(5); ok("sube", t().y > y + 6); foto("24-hacia-arriba"); vida = vida(); c.getInput().holdKey(o -> o.keyShift); espera(4); c.getInput().releaseKey(o -> o.keyShift); espera(80); ok("se baja de arriba sin lastimarse", !manejando() && vida() >= vida);
    }
    private void obstaculos() {
        cueva(400); cmd("/fill 390 -60 24 410 -50 24 bedrock"); espera(5); poner(400.5, 4, 0, 0); broca(); listo(5); tecla('W', 90); espera(5); ok("la bedrock la frena", es(Taladradora.PRENDIDA) && t().z < 20 && t().z > 17); c.getInput().holdKey(o -> o.keyUp); espera(6); ok("avisa que esta trabada", es(Taladradora.TRABADA)); foto("30-bedrock"); c.getInput().releaseKey(o -> o.keyUp); ok("la bedrock sigue entera", s(s -> s.overworld().getBlockState(new BlockPos(400, -58, 24)).is(Blocks.BEDROCK)));
        double z = t().z; tecla('S', 10); ok("puede volver", t().z < z - 1);
        cmd("/gamemode adventure @p"); espera(3); long r = rotos(); tecla('D', 2); espera(25); ok("en modo aventura no rompe", rotos() == r); cmd("/gamemode survival @p"); espera(3); listo(10);
    }
    private void liquidos() {
        cueva(500); cmd("/fill 490 -60 16 498 -50 20 water"); cmd("/fill 502 -60 16 510 -50 20 lava"); cmd("/fill 494 -60 26 506 -52 28 water"); cmd("/fill 494 -60 34 506 -52 36 lava"); espera(5); poner(500.5, 4, 0, 0); broca(); listo(5); float v = vida(); c.getInput().holdKey(o -> o.keyUp); espera(34); foto("31-agua-y-lava"); espera(150); c.getInput().releaseKey(o -> o.keyUp); espera(40); System.err.println("[Taladro] liquidos z " + t().z); ok("cruza el agua y la lava", t().z > 38);
        ok("el tunel queda seco", s(s -> { int n = 0; for (BlockPos p : BlockPos.betweenClosed(498, -60, 12, 502, -56, 40)) if (!s.overworld().getFluidState(p).isEmpty()) n++; System.err.println("[Taladro] bloques mojados " + n); return n == 0; })); ok("no se quemo ni se ahogo", vida() >= v && s(s -> !jugador(s).isOnFire())); tecla('S', 25); mirar(180, 5); espera(4); foto("32-tunel-sellado"); mirar(0, 5);
    }
    private void arena() {
        cueva(600); cmd("/fill 590 -60 14 610 -45 40 sand"); cmd("/fill 590 -60 30 610 -45 40 gravel"); espera(5); poner(600.5, 4, 0, 0); broca(); listo(5); float v = vida(); tecla('W', 180); espera(40); System.err.println("[Taladro] arena z " + t().z); ok("cruza la arena", t().z > 32); ok("el techo no se cae", s(s -> { int n = 0; for (BlockPos p : BlockPos.betweenClosed(598, -60, 18, 602, -56, 30)) if (!s.overworld().getBlockState(p).isAir() && !s.overworld().getBlockState(p).is(Blocks.LIGHT)) n++; System.err.println("[Taladro] caidos " + n); return n == 0; })); ok("no lo ahoga", vida() >= v); mirar(180, 0); espera(4); foto("33-tunel-en-la-arena"); mirar(0, 5);
    }
    private void cofre() {
        cueva(700); cmd("/clear @p"); cmd("/setblock 700 -58 16 chest[facing=north]{Items:[{Slot:0b,id:\"minecraft:emerald\",count:33},{Slot:4b,id:\"minecraft:golden_apple\",count:7}]}"); cmd("/setblock 701 -60 18 oak_door[half=lower]"); cmd("/setblock 701 -59 18 oak_door[half=upper]"); cmd("/setblock 699 -60 18 obsidian"); espera(5); poner(700.5, 4, 0, 0); broca(); listo(5); tecla('W', 80); espera(30); ok("junta lo que habia en un cofre", cuenta(Items.EMERALD) == 33 && cuenta(Items.GOLDEN_APPLE) == 7 && cuenta(Items.CHEST) == 1); ok("puerta entera, sin duplicar", cuenta(Items.OAK_DOOR) == 1); ok("obsidiana", cuenta(Items.OBSIDIAN) == 1);
    }
    private void lleno() {
        cmd("/clear @p"); for (int i = 0; i < 4; i++) cmd("/give @p stick 576"); espera(5); cmd("/kill @e[type=item]"); tecla('W', 60); espera(10); System.err.println("[Taladro] con el inventario lleno quedan " + cosas() + " montones en el piso"); ok("avisa que esta lleno", es(Taladradora.LLENO)); ok("lo que no entra queda en pilas, sin llenar el piso", cosas() > 0 && cosas() < 14); foto("34-inventario-lleno"); cmd("/clear @p"); cmd("/kill @e[type=item]"); espera(25); cmd("/clear @p"); cmd("/gamemode creative @p"); espera(3); tecla('W', 20); espera(5); ok("en creativo no junta nada", s(s -> jugador(s).getInventory().isEmpty()) && cosas() == 0); cmd("/gamemode survival @p"); espera(3);
    }
    private void modos() {
        cmd("/clear @p"); for (int i = 0; i < Modo.TODOS.length; i++) {
            Modo m = Modo.de(i); int x = 800 + i * 32; ir(x); cmd(String.format("/fill %d -60 10 %d -46 40 stone", x - 14, x + 14)); espera(4); int modo = i; poner(x + .5, 3, i, 0); if (!manejando()) { ok(m + ": se sube", false); continue; } ok(m + ": prende", prende()); espera(3); if (i > 0) foto(String.format("40-modo-%s", m)); tecla('W', 90); espera(8); int fin = (int) Math.floor(t().z), n = s(s -> { int[] b = {99, -99, 99, -99}; int k = 0; for (int a = -13; a <= 13; a++) for (int y = -60; y < -47; y++) { var e = s.overworld().getBlockState(new BlockPos(x + a, y, 20)); if (!e.isAir() && !e.is(Blocks.LIGHT)) continue; k++; b[0] = Math.min(b[0], a); b[1] = Math.max(b[1], a); b[2] = Math.min(b[2], y); b[3] = Math.max(b[3], y); } System.err.println("[Taladro] modo " + m + ": llego a z " + fin + ", hueco " + (b[1] - b[0] + 1) + "x" + (b[3] - b[2] + 1) + " desde y " + b[2]); return k == m.ancho() * m.alto() && b[1] - b[0] + 1 == m.ancho() && b[3] - b[2] + 1 == m.alto() && b[2] == -60 ? 1 : 0; });
            ok(m + ": agujero justo", n == 1); ok(m + ": no lo ahoga", vida() >= 20); int luz = s(s -> s.overworld().getMaxLocalRawBrightness(BlockPos.containing(jugador(s).getEyePosition()))); ok(m + ": se ve (luz " + luz + ")", luz >= 9); espera(6); foto(String.format("41-adentro-%s", m)); double zz = t().z; tecla('D', 2); boolean g = listo(10); tecla('W', 30); espera(5); ok(m + ": dobla y sigue", g && t().x < x - 2); ok(m + ": entero despues de doblar", vida() >= 20); c.getInput().holdKey(o -> o.keyShift); espera(4); c.getInput().releaseKey(o -> o.keyShift); espera(25); ok(m + ": se baja sin quedar trabado", !manejando() && vida() >= 20); if (i == 4) foto("42-bajarse-en-1x1"); subir(); 
        }
        // cambiar de tamano adentro del tunel
        cueva(1300); poner(1300.5, 4, 4, 0); broca(); listo(5); tecla('W', 40); modo(0); ok("crece adentro del tunel", listo(10)); espera(4); foto("43-crecer-adentro"); tecla('W', 40); modo(2); ok("se achica", listo(10)); ok("crecer no lo aplasta", vida() >= 20); tecla('W', 20); espera(4); foto("44-de-5x5-a-3x3");
    }
    private void monstruos() {
        cueva(1400); cmd("/fill 1398 -60 14 1402 -56 26 air"); cmd("/difficulty normal"); poner(1400.5, 4, 0, 0); broca(); listo(5); cmd("/summon husk 1400 -60 22 {PersistenceRequired:1b,NoAI:1b}"); cmd("/summon villager 1401 -60 20 {NoAI:1b}"); espera(5); tecla('W', 70); espera(5); ok("la broca frena al monstruo", s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e.getType().toString().contains("husk") && e.isAlive()) return false; return true; })); ok("no lastima al aldeano", s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.LivingEntity l && e.getType().toString().contains("villager") && l.getHealth() >= l.getMaxHealth()) return true; return false; })); cmd("/difficulty peaceful"); cmd("/kill @e[type=villager]");
    }
    private void bajar() { c.getInput().holdKey(o -> o.keyShift); espera(4); c.getInput().releaseKey(o -> o.keyShift); espera(10); ok("al bajar no queda ninguna luz suelta", s(s -> { int n = 0; for (BlockPos p : BlockPos.betweenClosed(1390, -60, 0, 1410, -46, 40)) if (s.overworld().getBlockState(p).is(Blocks.LIGHT)) n++; return n == 0; })); ok("se puede pasar al lado", s(s -> !jugador(s).isInWall())); foto("50-al-bajar"); }
    private void guardado() {
        ok("se guarda con el mundo", s(s -> { Taladradora a = en(s); var o = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, s.registryAccess()); a.saveWithoutId(o); Taladradora b = new Taladradora(Taladros.entidad.get(), s.overworld()); b.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, s.registryAccess(), o.buildResult())); return b.numeroModo() == a.numeroModo() && b.es(Taladradora.PRENDIDA) == a.es(Taladradora.PRENDIDA) && b.dir() == a.dir() && b.rotos() == a.rotos() && b.position().distanceTo(a.position()) < .001; }));
    }
    /** En un lugar bajo aparece chica, y no se puede poner donde no entra. */
    private void chico() {
        ir(1510); cmd("/fill 1500 -60 0 1520 -50 30 stone"); cmd("/fill 1509 -60 1 1511 -58 29 air"); cmd("/clear @p"); cmd("/give @p taladradora:taladradora"); cmd("/tp @p 1510.5 -60 3.5 0 40"); espera(30); usar(); espera(10); ok("en un lugar bajo aparece mas chica", t() != null && c.computeOnClient(m -> cliente() != null && cliente().numeroModo() > 0)); espera(5); foto("51-en-un-lugar-bajo");
    }
    private void golpear() {
        ir(1600); cmd("/clear @p"); cmd("/fill 1590 -60 0 1610 -40 30 air"); cmd("/tp @p 1600.5 -60 3.8 0 0"); espera(20); cmd("/summon taladradora:taladradora 1600.5 -60 8"); espera(10); mirarA(new Vec3(1600.5, -57.5, 8)); for (int i = 0; i < 9 && t() != null; i++) { c.getInput().pressKey(o -> o.keyAttack); espera(14); } ok("a golpes se guarda", t() == null && cuenta(Taladros.item.get()) == 1);
    }

    // ------------------------------------------------------------------ ayudantes
    private void ir(int x) { matar(); cmd("/gamemode survival @p"); cmd("/tp @p " + (x - 6) + ".5 -60 0.5 0 10"); espera(45); }
    private void cueva(int x) { ir(x); cmd(String.format("/fill %d -60 10 %d -46 48 stone", x - 14, x + 14)); espera(6); }
    private void poner(double x, double z, int modo, float yaw) { poner(x, z, modo, yaw, Y); }
    private void poner(double x, double z, int modo, float yaw, double y) {
        matar(); cmd(String.format(Locale.ROOT, "/tp @p %.1f %.1f %.1f 0 10", x - 6, y, z)); cmd("/effect give @p minecraft:instant_health 1 5"); cmd("/effect give @p minecraft:slow_falling 5 0 true"); espera(25); s(s -> { Taladradora t = new Taladradora(Taladros.entidad.get(), s.overworld()); t.poner(x, y, z, yaw, modo); s.overworld().addFreshEntity(t); return 0; }); espera(6); subir(); espera(6); if (!manejando()) ok("se sube en " + x + " " + z, false);
    }
    private void subir() { s(s -> { Taladradora t = en(s); return t != null && jugador(s).startRiding(t); }); espera(6); }
    private void matar() { s(s -> { jugador(s).stopRiding(); java.util.List<Taladradora> l = new java.util.ArrayList<>(); for (var e : s.overworld().getAllEntities()) if (e instanceof Taladradora t) l.add(t); l.forEach(Entity::discard); return 0; }); espera(4); }
    private static ServerPlayer jugador(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }
    private static Taladradora en(MinecraftServer s) { for (var e : s.overworld().getAllEntities()) if (e instanceof Taladradora p && !p.isRemoved()) return p; return null; }
    private static double ty(MinecraftServer s) { return en(s).getY(); }
    private static Taladradora cliente() { var m = net.minecraft.client.Minecraft.getInstance(); for (var e : m.level.entitiesForRendering()) if (e instanceof Taladradora t) return t; return null; }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private Vec3 t() { return s(s -> en(s) == null ? null : en(s).position()); }
    private float giro() { return s(s -> en(s).giro); } private long rotos() { return s(s -> (long) en(s).rotos()); } private float vida() { return s(s -> jugador(s).getHealth()); }
    private boolean es(int f) { return s(s -> en(s) != null && en(s).es(f)); }
    private boolean manejando() { return s(s -> jugador(s).getVehicle() instanceof Taladradora) && c.computeOnClient(m -> TaladroClient.manejando() != null); }
    private boolean listo(double seg) { espera(3); return hasta(seg, () -> es(Taladradora.PRENDIDA) && es(Taladradora.LISTA)); }
    private void apagar() { c.getInput().pressKey(TaladroClient.apagar); espera(4); }
    private boolean prende() { broca(); return listo(8); }
    private void broca() { c.getInput().pressKey(TaladroClient.broca); espera(4); }
    private void modo(int m) { c.runOnClient(x -> Taladros.alServidor.accept(new Boton(Boton.MODO, m))); espera(4); }
    private BlockPos marcado() { return c.computeOnClient(m -> { Marca q = TaladroClient.marca(TaladroClient.manejando()); return q == null || q.bloques.isEmpty() ? null : q.bloques.get(q.bloques.size() / 2); }); }
    private int cuenta(net.minecraft.world.item.Item i) { return s(s -> jugador(s).getInventory().countItem(i)); }
    private int cosas() { return s(s -> { int n = 0; for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.item.ItemEntity && e.isAlive()) n++; return n; }); }
    private void exacto(String que, int x0, int x1, int y0, int y1, int z0, int z1) { ok(que + ": ni un bloque de mas ni de menos", s(s -> { int malos = 0; for (int z = z0 + 1; z <= z1; z++) for (int x = x0 - 1; x <= x1 + 1; x++) for (int y = y0; y <= y1 + 1; y++) { var e = s.overworld().getBlockState(new BlockPos(x, y, z)); boolean aire = e.isAir() || e.is(Blocks.LIGHT), dentro = x >= x0 && x <= x1 && y <= y1; if (aire != dentro) { if (malos++ < 5) System.err.println("[Taladro] distinto en " + x + " " + y + " " + z + " " + e); } } return malos == 0; })); }
    private void exacto2(String que, int x0, int x1, int y0, int y1, int z0, int z1) { ok(que + ": justo", s(s -> { int malos = 0; for (int x = x0; x <= x1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) for (int y = y0; y <= y1 + 1; y++) { var e = s.overworld().getBlockState(new BlockPos(x, y, z)); boolean aire = e.isAir() || e.is(Blocks.LIGHT), dentro = z >= z0 && z <= z1 && y <= y1; if (aire != dentro && malos++ < 5) System.err.println("[Taladro] distinto en " + x + " " + y + " " + z + " " + e); } return malos == 0; })); }
    private void tecla(char k, int ticks) { Function<net.minecraft.client.Options, net.minecraft.client.KeyMapping> f = o -> k == 'W' ? o.keyUp : k == 'S' ? o.keyDown : k == 'A' ? o.keyLeft : o.keyRight; c.getInput().holdKey(f::apply); espera(ticks); c.getInput().releaseKey(f::apply); espera(3); }
    private void tecla(net.minecraft.client.KeyMapping k) { c.getInput().pressKey(k); espera(2); }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); espera(3); }
    private void mirar(float yaw, float pitch) { c.runOnClient(m -> { m.player.setYRot(yaw); m.player.setXRot(pitch); }); espera(3); }
    private void mirarA(Vec3 v) { c.runOnClient(m -> m.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, v)); espera(3); }
    private void ver(double x, double y, double z, float yaw, float pitch, String n) { cmd("/gamemode spectator @p"); cmd(String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch)); espera(12); c.runOnClient(m -> m.gui.hud.toggle()); espera(2); foto(n); c.runOnClient(m -> m.gui.hud.toggle()); cmd("/gamemode survival @p"); espera(2); }
    /** Foto desde afuera sin bajarse: la camara se pone en una entidad que no se ve. */
    private void camara(double x, double y, double z, float yaw, float pitch, String n) { cmd(String.format(Locale.ROOT, "/summon armor_stand %.2f %.2f %.2f {Marker:1b,Invisible:1b,NoGravity:1b,Rotation:[%.1ff,%.1ff],Tags:[\"camara\"]}", x, y, z, yaw, pitch)); espera(4); c.runOnClient(m -> { for (var e : m.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.decoration.ArmorStand) m.setCameraEntity(e); m.gui.hud.toggle(); }); espera(2); foto(n); c.runOnClient(m -> { m.setCameraEntity(m.player); m.gui.hud.toggle(); }); cmd("/kill @e[tag=camara]"); espera(2); }
    private void espera(int ticks) { c.waitTicks(ticks); }
    private boolean hasta(double seg, BooleanSupplier b) { long f = System.nanoTime() + (long) (seg * 1e9); int n = 0; while (System.nanoTime() < f || n < seg * 20) { if (b.getAsBoolean()) return true; c.waitTicks(1); n++; } return b.getAsBoolean(); }
    private float antes = 20;
    private void ok(String que, boolean v) { float h = vida(); if (h < antes - .01) { System.err.println("[Taladro] LASTIMADO " + antes + " -> " + h + " antes de: " + que + " por " + s(s -> { var d = jugador(s).getLastDamageSource(); return d == null ? "?" : d.getMsgId(); })); } antes = h; System.err.println("[Taladro] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 25) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Taladro] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
