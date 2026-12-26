package portales.prueba;

import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import portales.*;
import portales.client.*;

/** Juega de verdad: craftea el anillo, sale del cuerpo, abre los portales, cruza, y deja que un zombi ataque al cuerpo. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int bad;

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule doMobSpawning false"); cmd("/time set 2000"); cmd("/difficulty normal");
            escena(0); craftear(); primero(); cruzar(); ejemplo(); direcciones(); ataque(); lejos(); muerte(); cerrar();
            if (bad > 0) throw new AssertionError("fallaron " + bad + " controles");
        }
    }
    // ------------------------------------------------------------------ escenarios
    /** Lugar A: una pradera con un muro. Lugar B, a 3000 bloques: un templo de cuarzo entre nieve, lava y cerezos. */
    private void escena(int x) {
        cmd("/tp @p 0.5 -60 0.5 0 0"); c.waitTicks(20); cmd("/fill -7 -60 9 7 -55 9 stone_bricks"); cmd("/fill -7 -60 9 -7 -53 9 oak_log"); cmd("/fill 7 -60 9 7 -53 9 oak_log"); cmd("/place feature minecraft:oak -9 -60 4"); cmd("/place feature minecraft:oak 10 -60 3"); cmd("/place feature minecraft:birch 9 -60 -7"); cmd("/fill -3 -60 8 3 -60 8 poppy"); cmd("/fill -4 -60 3 -2 -60 3 short_grass");
        cmd("/tp @p 3000.5 -60 0.5 0 0"); c.waitTicks(60); cmd("/fill 2975 -61 -25 3025 -61 25 snow_block"); cmd("/fill 2990 -61 -3 3010 -61 14 polished_blackstone_bricks"); for (int i = 0; i < 4; i++) { cmd("/fill " + (2992 + i * 5) + " -60 12 " + (2992 + i * 5) + " -55 12 quartz_pillar"); cmd("/fill " + (2992 + i * 5) + " -54 12 " + (2993 + i * 5) + " -54 12 sea_lantern"); } cmd("/fill 2990 -53 11 3009 -53 13 quartz_block"); cmd("/fill 2985 -61 4 2988 -61 10 lava"); cmd("/fill 3012 -61 2 3017 -61 9 water"); cmd("/fill 2999 -60 11 3002 -58 11 blue_stained_glass"); cmd("/place feature minecraft:cherry 2984 -60 14"); cmd("/place feature minecraft:cherry 3016 -60 13"); cmd("/place feature minecraft:spruce 3008 -60 20"); cmd("/setblock 3005 -60 9 chest"); cmd("/setblock 2996 -60 9 stone_stairs"); cmd("/setblock 3006 -60 7 lantern");
        cmd("/summon sheep 2998 -60 7 {NoAI:1b,Color:10b,Rotation:[160f,0f]}"); cmd("/summon iron_golem 3003 -60 9 {NoAI:1b,Rotation:[180f,0f]}"); cmd("/summon villager 2995 -60 6 {NoAI:1b,Rotation:[150f,0f]}"); c.waitTicks(30);
    }
    private void craftear() {
        cmd("/tp @p 0.5 -60 0.5 0 0"); cmd("/gamemode survival @p"); cmd("/clear @p"); c.waitTicks(50); cmd("/setblock 0 -60 2 crafting_table"); c.waitTicks(10); c.getInput().lookAt(new net.minecraft.core.BlockPos(0, -60, 2)); c.waitTicks(3); c.getInput().pressKey(o -> o.keyUse); c.waitTicks(10);
        ItemStack r = w.getServer().computeOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().get(0); int[] gold = {1, 3, 4, 6, 7, 8, 9}; for (int i : gold) p.containerMenu.getSlot(i).set(new ItemStack(Items.GOLD_INGOT)); p.containerMenu.getSlot(2).set(new ItemStack(Items.AMETHYST_SHARD)); p.containerMenu.broadcastChanges(); return p.containerMenu.getSlot(0).getItem().copy(); });
        c.waitTicks(6); foto("01-crafteo"); ok("la receta da el anillo", r.is(Portales.ring.get())); w.getServer().runOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().get(0); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); p.closeContainer(); }); c.waitTicks(4);
        cmd("/setblock 0 -60 2 air"); cmd("/give @p portales_arcanos:anillo_arcano"); cmd("/item replace entity @p armor.head with iron_helmet"); c.waitTicks(10); c.getInput().lookAt(0, 0); c.waitTicks(5); foto("02-anillo-en-la-mano");
    }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); }
    private void primero() {
        usar(); c.waitTicks(16); ok("salio del cuerpo", c.computeOnClient(m -> PortalesClient.state.active() && m.player.isSpectator())); foto("03-cuerpo-conjurando"); mirar(4, -58.2, 5.5, 0, -59, 0); c.waitTicks(6); foto("04-cuerpo-de-frente");
        ojos(new double[]{.5, -58.38, 6.5, 0, 0}); usar(); int[] t = {3, 5, 6, 8, 14}; for (int i = 0; i < t.length; i++) { c.waitTicks(t[i]); foto("05-abre-primero-" + i); }
        ok("primer portal puesto", c.computeOnClient(m -> PortalesClient.state.stage() == 1)); mirar(0, -58, 11, 0, -58, 14); c.waitTicks(4); ok("atraviesa paredes", c.computeOnClient(m -> m.player.getZ() > 10));
        cmd("/tp @p 3000.5 -60 -6.6 0 0"); c.waitTicks(80); foto("06-volando-lejos"); usar(); int[] u = {4, 6, 6, 8}; for (int i = 0; i < u.length; i++) { c.waitTicks(u[i]); foto("07-abre-segundo-" + i); }
        c.waitTicks(30); ok("volvio al cuerpo", c.computeOnClient(m -> !m.player.isSpectator() && Math.abs(m.player.getX() - .5) < 1.5 && !PortalesClient.state.active())); ok("volvio a supervivencia", w.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().get(0).gameMode() == GameType.SURVIVAL)); ok("cooldown puesto", c.computeOnClient(m -> m.player.getCooldowns().isOnCooldown(new ItemStack(Portales.ring.get()))));
        c.waitTicks(4); foto("08-cooldown"); c.waitTicks(100); ok("cooldown de 5 segundos termina", c.computeOnClient(m -> !m.player.getCooldowns().isOnCooldown(new ItemStack(Portales.ring.get()))));
        PortalEntity[] near = new PortalEntity[1]; c.runOnClient(m -> { for (var e : m.level.entitiesForRendering()) if (e instanceof PortalEntity p) near[0] = p; }); ok("hay un portal cerca", near[0] != null); if (near[0] != null) { int id = near[0].getId(); ok("llego la vista del otro lado", PortalesClient.ready(id)); System.err.println("[Portales] caras de la vista: " + PortalesClient.faces(id)); }
        c.runOnClient(m -> m.gui.hud.toggle()); mirar2(0.5, -60, 5.2, 0, 0); foto("09-a-traves-de-frente"); System.err.println("[Portales] caras dibujadas " + PortalRenderer.lastQuads + ", seres " + PortalRenderer.lastBeings); ok("se ve el otro lado", PortalRenderer.lastQuads > 200); ok("se ven los animales", PortalRenderer.lastBeings >= 2);
        mirar2(-2.6, -60, 5, -40, 0); foto("10-a-traves-izquierda"); mirar2(3.4, -60, 5.4, 45, -4); foto("11-a-traves-derecha"); mirar2(0.5, -60, 7.0, 0, 0); foto("12-a-traves-cerca"); mirar2(-4, -60, -6, -20, 0); foto("13-de-lejos"); cmd("/time set midnight"); c.waitTicks(20); mirar2(-1.5, -60, 3.5, -18, 0); foto("14-de-noche"); cmd("/time set 2000"); c.waitTicks(10); c.runOnClient(m -> m.gui.hud.toggle());
        long a = System.nanoTime(); c.waitTicks(40); System.err.println("[Portales] 40 ticks con el portal a la vista: " + (System.nanoTime() - a) / 1000000 + " ms, fps " + c.computeOnClient(m -> m.getFps()));
    }
    private void cruzar() {
        mirar2(0.5, -60, 5.5, 0, 0); c.getInput().holdKey(o -> o.keyUp); boolean done = false; for (int i = 0; i < 40 && !done; i++) { c.waitTicks(1); if (i >= 8 && i <= 16) foto("15-cruzando-" + i); done = c.computeOnClient(m -> m.player.getX() > 1000); } foto("16-recien-cruzado-0"); c.waitTicks(2); foto("16-recien-cruzado-1"); c.waitTicks(5); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(20); foto("17-del-otro-lado");
        double[] p = c.computeOnClient(m -> new double[]{m.player.getX(), m.player.getY(), m.player.getZ(), m.player.getYRot(), m.player.getHealth()}); System.err.printf(Locale.ROOT, "[Portales] cruzo a %.1f %.1f %.1f yaw %.0f vida %.1f%n", p[0], p[1], p[2], p[3], p[4]); ok("cruzo 3000 bloques caminando", p[0] > 2900 && p[1] > -61 && p[4] >= 20);
        mirarHacia(); c.waitTicks(30); c.runOnClient(m -> m.gui.hud.toggle()); foto("18-mirando-para-atras"); c.runOnClient(m -> m.gui.hud.toggle());
        // una flecha y una vaca tambien cruzan
        cmd("/summon pig 3000.5 -60 -12 {Tags:[\"cruza\"]}"); w.getServer().runOnServer(s -> { for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e.entityTags().contains("cruza")) { PortalEntity o = portal(s, true); if (o == null) return; var d = o.frame().n; e.snapTo(o.getX() + d.x * .6, o.getY() + .1, o.getZ() + d.z * .6, 0, 0); e.setDeltaMovement(d.scale(-1.1).add(0, .1, 0)); } }); c.waitTicks(30);
        ok("un animal cruzo", w.getServer().computeOnServer(s -> { for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e.entityTags().contains("cruza")) return e.getX() < 1000; return false; }));
        c.getInput().holdKeyFor(o -> o.keyUp, 40); c.waitTicks(30); ok("volvio caminando", c.computeOnClient(m -> m.player.getX() < 1000)); foto("19-de-vuelta");
    }
    private static PortalEntity portal(net.minecraft.server.MinecraftServer s, boolean far) { for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e instanceof PortalEntity p && p.getX() > 1000 == far) return p; return null; }
    private void mirarHacia() { double[] t = w.getServer().computeOnServer(s -> { PortalEntity o = portal(s, true); if (o == null) return new double[]{3000, -60, -1, 180}; var n = o.frame().n; return new double[]{o.getX(), o.getY(), o.getZ(), Math.toDegrees(Math.atan2(-n.x, n.z))}; }); double a = Math.toRadians(t[3]); mirar2(t[0] - Math.sin(a) * 3.6, -60, t[2] + Math.cos(a) * 3.6, (float) t[3] + 180, 0); }
    private double[] donde(boolean far) { return w.getServer().computeOnServer(s -> { PortalEntity p = null; for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e instanceof PortalEntity q && !q.closing() && q.getX() > 1000 == far) p = q; if (p == null) return new double[7]; var a = p.center(); var n = p.frame().n; return new double[]{a.x, a.y, a.z, n.x, n.y, n.z, p.blind() ? 1 : 0}; }); }
    /** Sale del cuerpo y pone los dos portales con los ojos en esos puntos y mirando para ahi. */
    private void conjurar(double[] a, double[] b, String foto) {
        w.getServer().runOnServer(s -> { var p = s.getPlayerList().getPlayers().get(0); p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(new ItemStack(Portales.ring.get()))); }); c.waitTicks(3); usar(); c.waitTicks(12); ojos(a); c.waitTicks(4); usar(); c.waitTicks(4); ojos(b); c.waitTicks(70); usar(); c.waitTicks(26); if (foto != null) foto(foto); c.waitTicks(40);
    }
    private void ojos(double[] p) { mirar2(p[0], p[1] - 1.62, p[2], (float) p[3], (float) p[4]); }
    /** El ejemplo del pedido: uno en 10 10 10 y el otro en 1980 100 -1677, en el aire y mirando para abajo. */
    private void ejemplo() {
        mirar2(.5, -60, -8, 0, 0); conjurar(new double[]{10, 10, 8, 0, 0}, new double[]{1980, 102, -1677, 30, 90}, null); double[] a = donde(false), b = donde(true); System.err.println("[Portales] A " + java.util.Arrays.toString(a) + " B " + java.util.Arrays.toString(b));
        ok("un portal en 10 10 10", Math.abs(a[0] - 10) + Math.abs(a[1] - 10) + Math.abs(a[2] - 10) < .1); ok("el otro en 1980 100 -1677", Math.abs(b[0] - 1980) + Math.abs(b[1] - 100) + Math.abs(b[2] + 1677) < .1); ok("mira para abajo como el jugador", b[4] < -.99);
    }
    private void direcciones() {
        double[] pared = {-3.5, -58.38, 6.5, 0, 0};
        mirar2(.5, -60, -8, 0, 0); conjurar(pared, new double[]{3000.5, -42, 5, 0, 90}, null); c.runOnClient(m -> m.gui.hud.toggle()); mirar2(-3.5, -60, 5.2, 0, 0); foto("24-mira-abajo"); ok("se ve el templo desde arriba", PortalRenderer.lastQuads > 200); cmd("/gamemode spectator @p"); mirar2(3005.5, -43, 1, 45, 10); c.waitTicks(50); foto("24b-acostado-de-lejos"); mirar2(.5, -60, -8, 0, 0); cmd("/gamemode survival @p"); c.waitTicks(20); c.runOnClient(m -> m.gui.hud.toggle());
        mirar2(.5, -60, -8, 0, 0); conjurar(pared, new double[]{3000.5, -52, -6, 0, 45}, "25-diagonal-puesto"); double[] d = donde(true); ok("en diagonal a 45 grados", Math.abs(d[4] + .7071) < .02 && Math.abs(d[5] - .7071) < .02); c.runOnClient(m -> m.gui.hud.toggle()); mirar2(-3.5, -60, 5.2, 0, 0); foto("26-a-traves-diagonal"); cmd("/gamemode spectator @p"); mirar2(3006, -55, -8, 60, 0); c.waitTicks(50); foto("27-diagonal-de-costado"); mirar2(.5, -60, -8, 0, 0); cmd("/gamemode survival @p"); c.waitTicks(20); c.runOnClient(m -> m.gui.hud.toggle());
        // acostado en el piso: se entra pisandolo y se sale por el otro, parado
        mirar2(.5, -60, -8, 0, 0); conjurar(new double[]{-3, -58.38, -4, 0, 90}, new double[]{3000.5, -58.38, -6.6, 0, 0}, null); double[] p = donde(false); ok("acostado en el piso", p[1] < -59.5 && p[4] > .99); c.runOnClient(m -> m.gui.hud.toggle()); mirar2(-3, -60, -8, 0, 35); foto("28-acostado-en-el-piso"); c.runOnClient(m -> m.gui.hud.toggle()); mirar2(-3, -60, -7, 0, 50); c.getInput().holdKey(o -> o.keyUp); boolean in = false; for (int i = 0; i < 40 && !in; i++) { c.waitTicks(1); in = c.computeOnClient(m -> m.player.getX() > 1000); } c.waitTicks(1); foto("29-salio-del-piso"); c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(10); ok("se entra pisando el portal del piso", in); ok("no rebota para atras", c.computeOnClient(m -> m.player.getX() > 1000));
        // inclinado contra la pared: se entra igual
        cmd("/tp @p 0.5 -60 -8 0 0"); c.waitTicks(30); conjurar(new double[]{-3.5, -58.38, 6.6, 0, 30}, new double[]{3000.5, -58.38, -6.6, 0, 0}, null); mirar2(-3.5, -60, 5.2, 0, 0); c.getInput().holdKey(o -> o.keyUp); boolean lean = false; for (int i = 0; i < 40 && !lean; i++) { c.waitTicks(1); lean = c.computeOnClient(m -> m.player.getX() > 1000); } c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(10); ok("se entra a uno inclinado contra la pared", lean);
        // uno en el techo mirando para arriba
        cmd("/tp @p 0.5 -60 -8 0 0"); c.waitTicks(30); conjurar(pared, new double[]{3003, -56, 0, 0, -60}, null); double[] q = donde(true); ok("mira para arriba 60 grados", Math.abs(q[4] - .866) < .02); c.runOnClient(m -> m.gui.hud.toggle()); mirar2(-3.5, -60, 5.2, 0, 0); foto("30-mira-arriba"); c.runOnClient(m -> m.gui.hud.toggle());
        // al reves: el primero mirando abajo y el segundo contra la pared
        mirar2(.5, -60, -8, 0, 0); conjurar(new double[]{3000.5, -44, 5, 0, 90}, pared, null); mirar2(-3.5, -60, 5.2, 0, 0); c.waitTicks(10); foto("31-al-reves"); c.waitTicks(5);
        // cruzar parado, cuadro por cuadro, sin ningun efecto
        conjurar(new double[]{.5, -58.38, 6.5, 0, 0}, new double[]{3000.5, -58.38, -6.6, 0, 0}, null); mirar2(.5, -60, 5.5, 0, 0); c.getInput().holdKey(o -> o.keyUp); int after = 0; for (int i = 0; i < 60 && after < 7; i++) { c.waitTicks(1); if (c.computeOnClient(m -> m.player.getX() > 1000)) { after++; foto("32-sin-corte-" + after); } } c.getInput().releaseKey(o -> o.keyUp); c.waitTicks(60); foto("33-ya-cargado"); ok("el paisaje siguio hasta cargar", PortalesClient.trails > 0); cmd("/tp @p 0.5 -60 -8 0 0"); c.waitTicks(30);
    }
    private void ataque() {
        cmd("/effect give @p instant_health 1 5"); cmd("/time set midnight"); mirar2(0.5, -60, -8, 180, 0); cmd("/effect give @p saturation 1 1"); c.waitTicks(110); cmd("/item replace entity @p armor.head with air"); usar(); c.waitTicks(10); cmd("/summon zombie 3.5 -60 -13 {PersistenceRequired:0b,CanPickUpLoot:0b}"); mirar(4.6, -57.6, -12.5, 0.5, -59.3, -8); c.waitTicks(25); boolean hit = false; for (int i = 0; i < 160 && !hit; i++) { c.waitTicks(1); hit = c.computeOnClient(m -> PortalesClient.hurt > 0); } c.waitTicks(2); foto("20-zombi-ataca-el-cuerpo"); ok("un zombi puede atacar al cuerpo", hit); float v = c.computeOnClient(m -> PortalesClient.state.health()); System.err.println("[Portales] vida del cuerpo despues del golpe: " + v); ok("el golpe le saca vida al jugador", v < 20);
    }
    /** El fantasma se va lejos: el zombi no tiene que desaparecer y tiene que seguir pegando. */
    private void lejos() {
        cmd("/effect give @e[type=portales_arcanos:cuerpo] resistance 60 1"); cmd("/tp @p 700 -40 0"); c.waitTicks(70); boolean alive = w.getServer().computeOnServer(s -> { for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e instanceof net.minecraft.world.entity.monster.zombie.Zombie) return true; return false; }); ok("el zombi sigue ahi aunque el jugador vuele lejos", alive); foto("21-fantasma-lejos");
        if (!c.computeOnClient(m -> PortalesClient.state.active())) return; c.getInput().pressKey(o -> o.keyAttack); c.waitTicks(40); ok("clic izquierdo vuelve al cuerpo", c.computeOnClient(m -> !m.player.isSpectator() && m.player.getX() < 100)); cmd("/kill @e[type=zombie]"); cmd("/time set 2000");
    }
    private void muerte() {
        cmd("/effect clear @p"); mirar2(-12.5, -60, -14, 180, 0); c.waitTicks(110); cmd("/item replace entity @p weapon.mainhand with portales_arcanos:anillo_arcano"); c.waitTicks(5); usar(); c.waitTicks(12); ok("vuelve a salir del cuerpo", c.computeOnClient(m -> PortalesClient.state.active())); cmd("/damage @e[type=portales_arcanos:cuerpo,limit=1] 60 minecraft:mob_attack"); c.waitTicks(10);
        ok("si matan al cuerpo, muere el jugador", c.computeOnClient(m -> m.player.isDeadOrDying())); foto("22-muerte"); c.runOnClient(m -> m.player.respawn()); c.waitTicks(30); c.runOnClient(m -> m.gui.setScreen(null)); ok("revive en supervivencia", w.getServer().computeOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().get(0); return p.isAlive() && p.gameMode() == GameType.SURVIVAL; }));
    }
    private void cerrar() {
        cmd("/clear @p"); cmd("/give @p portales_arcanos:anillo_arcano"); mirar2(-3, -60, 3.5, -40, 0); c.waitTicks(10); ok("los portales siguen abiertos", w.getServer().computeOnServer(s -> portal(s, false) != null)); c.getInput().holdKey(o -> o.keyShift); c.waitTicks(4); usar(); c.waitTicks(5); foto("23-cerrando"); c.waitTicks(20); c.getInput().releaseKey(o -> o.keyShift); ok("agachado cierra los portales", w.getServer().computeOnServer(s -> portal(s, false) == null && portal(s, true) == null));
    }
    // ------------------------------------------------------------------ ayudas
    private void ok(String what, boolean v) { System.err.println("[Portales] " + (v ? "BIEN  " : "MAL   ") + what); if (!v) bad++; }
    private void foto(String n) { c.takeScreenshot(n); }
    private void mirar(double x, double y, double z, double tx, double ty, double tz) { cmd(String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f facing %.2f %.2f %.2f", x, y - 1.62, z, tx, ty, tz)); c.waitTicks(4); }
    private void mirar2(double x, double y, double z, float yaw, float pitch) { cmd(String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch)); c.waitTicks(8); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Portales] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
