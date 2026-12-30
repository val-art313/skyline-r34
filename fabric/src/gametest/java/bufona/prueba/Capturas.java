package bufona.prueba;

import bufona.*;
import bufona.core.Animo;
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
            cascabel(); sigue(); agacharse(); cama(); camaContraLaPared(); duerme(); espera(); pelea(); inmortal(); lugares(); dimension(); muerte(); costo(); poner(2700); ok("antes de salir", ella() == 1); guardado = w.getWorldSave();
        }
        try (TestSingleplayerContext w = guardado.open()) {
            this.w = w; espera(160); foto("60-al-volver-a-entrar"); ok("al volver a entrar al mundo sigue con vos, una sola", ella() == 1 && dist() < 8);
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
        poner(1600); ok("parada derecha", agacha() == 0); ok("mide 3 bloques", c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/companera.bin")) { var b = new bufona.core.Cuerpo(e); float[] p = new float[b.puntos * 3], n = p.clone(); b.doblar(Animo.pose(new Animo.Datos()).huesos(b), p, n); float a = 999, z = -999; for (int k = 1; k < p.length; k += 3) { a = Math.min(a, p[k]); z = Math.max(z, p[k]); } return Math.abs((z - a) * bufona.core.Cuerpo.ESCALA - 3) < .03; } catch (java.io.IOException x) { return false; } }));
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
    private void costo() { float ms = c.computeOnClient(m -> { try (var e = Companera.class.getResourceAsStream("/assets/amiga_bufona/malla/companera.bin")) { var b = new bufona.core.Cuerpo(e); float[] p = new float[b.puntos * 3], n = new float[b.puntos * 3]; long a = 0; for (int k = 0; k < 400; k++) { if (k == 200) a = System.nanoTime(); var d = new Animo.Datos(); d.edad = k; b.doblar(Animo.pose(d).huesos(b), p, n); } return (System.nanoTime() - a) / 200 / 1e6F; } catch (java.io.IOException x) { return 99F; } }); System.err.println("[Bufona] doblar la malla: " + ms + " ms"); ok("es liviana", ms < 4); }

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
        boolean si = c.computeOnClient(m -> { Companera x = null; for (Entity e : m.level.entitiesForRendering()) if (e instanceof Companera q) x = q; if (x == null) return false; double a = Math.toRadians((x.modo() != 0 ? x.giro() : x.yBodyRot) + g); double cy = x.modo() != 0 ? 1.0 : 1.55; if (lejos < 2) cy = 2.4; Vec3 v = x.position(), o = v.add(-Math.sin(a) * lejos, alto, Math.cos(a) * lejos); ArmorStand k = new ArmorStand(m.level, o.x, o.y, o.z); m.player.getInventory().setSelectedSlot(8); double ey = k.getEyeHeight(), h = lejos, dy = alto - cy; k.snapTo(o.x, o.y - ey, o.z, (float) Math.toDegrees(Math.atan2(o.x - v.x, v.z - o.z)), (float) Math.toDegrees(Math.atan2(dy, h))); k.setYHeadRot(k.getYRot()); k.yHeadRotO = k.getYRot(); k.setOldPosAndRot(); m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(k); var cam = m.gameRenderer.mainCamera(); try { for (var f : net.minecraft.client.Camera.class.getDeclaredFields()) if (f.getName().startsWith("eyeHeight")) { f.setAccessible(true); f.setFloat(cam, (float) ey); } } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } return true; });
        if (!si) { System.err.println("[Bufona] sin foto " + n); return; } espera(1); foto(n); c.runOnClient(m -> { m.setCameraEntity(m.player); m.player.getInventory().setSelectedSlot(0); });
    }
    private void espera(int t) { c.waitTicks(t); } private boolean hasta(double g, BooleanSupplier b) { for (int n = 0; n < g * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String q, boolean v) { System.err.println("[Bufona] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } } private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Bufona] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
