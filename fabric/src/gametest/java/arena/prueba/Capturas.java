package arena.prueba;

import arena.*;
import arena.client.*;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; Manto.sinGiro = true; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule show_advancement_messages false"); cmd("/difficulty normal"); cmd("/time set 3000"); cmd("/weather clear 1000000"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); m.options.renderDistance().set(10); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            slot(); bola(); vigia(); reloj(); doble(); golem(); ojo(); muerte();
            System.err.println("[Arena] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal);
        }
    }
    private void slot() {
        ir(0); ok("la receta existe", s(s -> s.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Arena.id("calabaza"))))); cmd("/give @p arenas_vivas:calabaza"); espera(6); c.getInput().pressKey(o -> o.keyInventory); espera(8); foto("01-slot-vacio");
        c.runOnClient(m -> m.gameMode.handleContainerInput(m.player.inventoryMenu.containerId, 36, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, m.player)); espera(6); ok("shift + clic la pone en su lugar", lleva()); foto("02-slot-lleno"); c.runOnClient(m -> m.gameMode.handleContainerInput(m.player.inventoryMenu.containerId, 46, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, m.player)); espera(6); ok("y la saca", !lleva() && cuenta() == 1); c.getInput().pressKey(o -> o.keyInventory); espera(4);
        c.runOnClient(m -> m.player.getInventory().setSelectedSlot(0)); if (cuenta() == 1) { cmd("/clear @p"); cmd("/give @p arenas_vivas:calabaza"); espera(5); } c.getInput().pressKey(o -> o.keyUse); espera(6); ok("clic derecho se la pone", lleva() && cuenta() == 0); ok("el cliente lo sabe", c.computeOnClient(m -> Arena.lleva(m.player))); espera(15); orbita(150, 10, "03-calabaza-de-atras"); orbita(60, 8, "04-calabaza-de-costado");
        c.getInput().holdKey(o -> o.keyShift); espera(12); orbita(120, 10, "05-agachado"); c.getInput().releaseKey(o -> o.keyShift); cmd("/gamemode creative @p"); espera(5); c.getInput().pressKey(o -> o.keyInventory); espera(8); c.runOnClient(m -> { try { var t = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("inventory")); var q = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class); q.setAccessible(true); q.invoke(m.gui.screen(), t); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }); espera(4); foto("06-creativo"); c.getInput().pressKey(o -> o.keyInventory); espera(3); cmd("/gamemode survival @p"); espera(5); ok("en creativo no se pierde", lleva());
    }
    private void bola() {
        poner(200); cmd("/summon husk 203.5 -60 0.5 {Health:900f,attributes:[{id:\"minecraft:max_health\",base:900}]}"); espera(25); ok("sin 5 segundos quieto no se cierra", !tiene(Manto.CUPULA)); cmd("/effect give @p minecraft:instant_health 1 5"); boolean r = hasta(12, () -> tiene(Manto.CUPULA)); ok("quieto y atacado, se cierra", r);
        for (int k = 0; k < 6; k++) { orbita(25, 12, "10-bola-entra-" + k); espera(4); } espera(6); orbita(25, 12, "11-bola-cerrada"); orbita(200, 25, "12-bola-de-atras"); vista(CameraType.FIRST_PERSON); foto("13-bola-desde-adentro");
        float v = vida(); cmd("/kill @e[type=husk]"); s(s -> { j(s).setHealth(9); return 0; }); espera(80); ok("cura", vida() > 11); c.getInput().holdKey(o -> o.keyUp); espera(3); c.getInput().releaseKey(o -> o.keyUp); espera(2); ok("al moverse se abre", !tiene(Manto.CUPULA)); for (int k = 0; k < 4; k++) { orbita(25, 12, "14-bola-sale-" + k); espera(5); }
    }
    private void vigia() {
        poner(400); cmd("/effect clear @p"); espera(105); s(s -> { j(s).setHealth(7); return 0; }); cmd("/summon husk 402.0 -60 0.5 {Health:900f,attributes:[{id:\"minecraft:max_health\",base:900}]}"); ok("primero se cierra la bola", hasta(14, () -> tiene(Manto.CUPULA))); espera(30); s(s -> { j(s).setHealth(5); return 0; }); ok("con poca vida sale la piramide", hasta(4, () -> tiene(Manto.VIGIA))); for (int k = 0; k < 6; k++) { orbita(20, 14, "20-piramide-entra-" + k); espera(5); } orbita(20, 4, "21-piramide"); orbita(160, 14, "22-piramide-de-atras"); vista(CameraType.FIRST_PERSON); foto("23-piramide-desde-adentro");
        s(s -> { j(s).setHealth(5); return 0; }); float a = vida(); espera(60); ok("nada le pega", tiene(Manto.VIGIA) && vida() > a); ok("con vida se guarda", hasta(20, () -> !tiene(Manto.VIGIA) || vida() >= 16)); espera(6); orbita(20, 6, "24-piramide-sale"); espera(20); cmd("/kill @e[type=husk]");
    }
    private void reloj() {
        poner(600); espera(105); cmd("/summon husk 602.5 -60 1.5"); cmd("/summon ravager 598 -60 4 {NoAI:1b}"); ok("atrapa al mob", hasta(14, () -> s(s -> hay(s, Reloj.class)))); orbita(-20, 14, "30-reloj-a"); for (int k = 0; k < 6; k++) { espera(6); orbita(-20, 14, "31-reloj-" + k); } espera(20); ok("lo mata", s(s -> !hay(s, net.minecraft.world.entity.monster.zombie.Husk.class))); ok("al fuerte no", s(s -> hay(s, net.minecraft.world.entity.monster.Ravager.class))); cmd("/kill @e[type=ravager]");
    }
    private void doble() {
        poner(800); tecla(ArenaClient.doble); for (int k = 0; k < 5; k++) { espera(5); orbita(-25, 10, "40-doble-entra-" + k); } ok("sale el doble", s(s -> hay(s, Doble.class))); vista(CameraType.THIRD_PERSON_FRONT); foto("41-doble"); cmd("/summon husk 808.5 -60 6.5"); espera(30); orbita(150, 16, "42-doble-pelea"); ok("el doble mata", hasta(15, () -> s(s -> !hay(s, net.minecraft.world.entity.monster.zombie.Husk.class)))); tecla(ArenaClient.doble); espera(9); orbita(-25, 10, "43-doble-sale"); espera(30); ok("se va", s(s -> !hay(s, Doble.class)));
    }
    private void golem() {
        poner(1000); tecla(ArenaClient.golem); for (int k = 0; k < 6; k++) { espera(6); orbita(150, -5, "50-golem-entra-" + k); } ok("sale el golem", s(s -> hay(s, Golem.class))); lejos("51-golem", 1000.5, -56.5, 12, 1000.5, -56, -5); cmd("/summon husk 1000.5 -60 14.5 {Health:60f,attributes:[{id:\"minecraft:max_health\",base:60}]}"); boolean b = hasta(12, () -> c.computeOnClient(m -> { for (var e : m.level.entitiesForRendering()) if (e instanceof Golem g && g.tira >= 5) return true; return false; })); ok("golpea con las manos", b); Vec3 g = s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e instanceof Golem x) return x.position(); return Vec3.ZERO; });
        for (int k = 0; k < 6; k++) { lejos("52-golem-golpe-" + k, g.x + 11, g.y + 5, g.z + 8, g.x, g.y + 4, g.z + 1); espera(3); } ok("mata", hasta(15, () -> s(s -> !hay(s, net.minecraft.world.entity.monster.zombie.Husk.class)))); tecla(ArenaClient.golem); espera(14); lejos("53-golem-sale", g.x + 11, g.y + 5, g.z + 8, g.x, g.y + 4, g.z); espera(40); ok("se va", s(s -> !hay(s, Golem.class)));
    }
    private void ojo() {
        poner(1200); cmd("/summon cow 1200.5 -60 14.5 {NoAI:1b}"); vista(CameraType.THIRD_PERSON_BACK); tecla(ArenaClient.ojo); espera(4); foto("60-ojo-sale"); espera(16); ok("mira por el ojo", c.computeOnClient(m -> ArenaClient.mirando())); ok("la bola se cierra sola", tiene(Manto.CUPULA)); Vec3 a = c.computeOnClient(m -> m.player.position()); c.getInput().holdKey(o -> o.keyUp); espera(20); c.getInput().releaseKey(o -> o.keyUp); espera(6); foto("61-ojo-vuela"); ok("el cuerpo no se mueve", c.computeOnClient(m -> m.player.position()).distanceTo(a) < .1); ok("el ojo si", c.computeOnClient(m -> ArenaClient.camara().position().distanceTo(a)) > 4); c.runOnClient(m -> m.player.setYRot(180)); espera(12); foto("62-mira-su-cuerpo"); tecla(ArenaClient.ojo); espera(4); orbita(20, 8, "63-ojo-vuelve"); espera(20); ok("vuelve", c.computeOnClient(m -> !ArenaClient.mirando() && m.getCameraEntity() == m.player)); cmd("/kill @e[type=cow]");
    }
    private void muerte() { poner(1400); cmd("/kill @p"); espera(10); ok("al morir la calabaza cae", s(s -> { for (Entity e : s.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.item.ItemEntity i && Arena.es(i.getItem())) return true; return false; })); c.runOnClient(m -> m.player.respawn()); espera(20); ok("y no se duplica", !lleva()); }

    private void ir(int x) { cmd("/clear @p"); cmd("/effect clear @p"); cmd("/gamemode survival @p"); cmd("/effect give @p minecraft:instant_health 1 5"); cmd("/effect give @p minecraft:saturation 1 5"); cmd("/tp @p " + x + ".5 -60 0.5 0 10"); vista(CameraType.FIRST_PERSON); espera(35); }
    private void poner(int x) { ir(x); s(s -> { ((Portador) j(s)).arena$caja().setItem(0, new net.minecraft.world.item.ItemStack(Arena.item.get())); return 0; }); espera(12); }
    private static ServerPlayer j(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }
    private static boolean hay(MinecraftServer s, Class<?> k) { for (Entity e : s.overworld().getAllEntities()) if (k.isInstance(e) && e.isAlive()) return true; return false; }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private boolean lleva() { return s(s -> Arena.lleva(j(s))); } private int cuenta() { return s(s -> j(s).getInventory().countItem(Arena.item.get())); } private float vida() { return s(s -> j(s).getHealth()); }
    private boolean tiene(int f) { return s(s -> { Manto m = ((Portador) j(s)).arena$manto(); return m != null && m.tiene(f); }); }
    private void tecla(KeyMapping k) { c.getInput().pressKey(k); espera(2); } private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); espera(1); }
    /** Gira solo la camara: el servidor no se entera y el jugador sigue quieto. */
    private void orbita(float desde, float alto, String n) { float[] v = new float[4]; c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float g = p.yBodyRot + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); }); foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; }); }
    /** Foto desde cualquier lugar, con una camara suelta. */
    private void lejos(String n, double x, double y, double z, double a, double b, double d) { c.runOnClient(m -> { var o = new Ojo(Arena.ojo.get(), m.level); double h = Math.hypot(a - x, d - z); o.snapTo(x, y, z, (float) Math.toDegrees(Math.atan2(x - a, d - z)), (float) Math.toDegrees(Math.atan2(y - b, h))); o.setOldPosAndRot(); m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(o); }); foto(n); c.runOnClient(m -> m.setCameraEntity(m.player)); }
    private void espera(int t) { c.waitTicks(t); } private boolean hasta(double g, BooleanSupplier b) { for (int n = 0; n < g * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String q, boolean v) { System.err.println("[Arena] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } } private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Arena] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
