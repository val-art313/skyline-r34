package parlante.prueba;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import parlante.*;
import parlante.client.*;
import parlante.core.Medio;

/** Juega de verdad: craftea el parlante, baja los programas, pone links, lo apoya, lo agarra y mide el sonido. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private static final String WEB = "http://127.0.0.1:8099/";
    private ParlanteClient.Uno uno;

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900);
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/time set 2500"); cmd("/weather clear 1000000"); idioma(); escena(); craftear(); activar(); mano(); piso(); interfaz(); sigue(); distancia(); agarrar(); otros(); recarga(); enLaMano(); copias(); reales();
            System.err.println("[Parlante] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }
    private void idioma() { var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20); }
    private void escena() {
        cmd("/tp @p 0.5 -60 0.5 0 0"); espera(20); cmd("/fill -14 -61 -6 14 -61 18 grass_block"); cmd("/fill -5 -61 3 5 -61 9 spruce_planks"); cmd("/fill -6 -60 10 6 -60 10 oak_leaves[persistent=true]"); for (int x : new int[]{-9, 9}) cmd("/place feature minecraft:oak " + x + " -60 8"); cmd("/place feature minecraft:cherry -12 -60 14"); cmd("/fill -4 -60 9 -4 -60 9 lantern"); cmd("/fill 4 -60 9 4 -60 9 lantern"); cmd("/gamemode survival @p"); cmd("/clear @p"); espera(30);
    }
    private void craftear() {
        cmd("/setblock 0 -60 2 crafting_table"); espera(10); c.getInput().lookAt(new net.minecraft.core.BlockPos(0, -60, 2)); espera(3); c.getInput().pressKey(o -> o.keyUse); espera(10);
        ItemStack r = w.getServer().computeOnServer(s -> { ServerPlayer p = jugador(s); for (int i : new int[]{1, 3, 7, 9}) p.containerMenu.getSlot(i).set(new ItemStack(Items.IRON_INGOT)); p.containerMenu.getSlot(2).set(new ItemStack(Items.REDSTONE)); p.containerMenu.getSlot(8).set(new ItemStack(Items.LAPIS_LAZULI)); p.containerMenu.getSlot(5).set(new ItemStack(Items.NOTE_BLOCK)); for (int i : new int[]{4, 6}) p.containerMenu.getSlot(i).set(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("blue_wool")))); p.containerMenu.broadcastChanges(); return p.containerMenu.getSlot(0).getItem().copy(); });
        espera(8); foto("01-crafteo"); ok("la receta da el parlante", r.is(Parlantes.item.get())); w.getServer().runOnServer(s -> { ServerPlayer p = jugador(s); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); p.closeContainer(); }); espera(5);
        cmd("/setblock 0 -60 2 air"); cmd("/give @p parlante_portatil:parlante"); espera(12); mira(0, 0); foto("02-en-la-mano"); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); espera(12); foto("03-en-la-mano-de-frente"); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); espera(4);
    }
    private void activar() {
        mira(0, -30); usar(); ok("clic al aire abre la interfaz", pantalla()); espera(5); if (c.computeOnClient(m -> ParlanteClient.programas.listo())) return; foto("04-pide-permiso"); c.clickScreenButton("parlante_portatil.bajar"); hasta(8, () -> c.computeOnClient(m -> ParlanteClient.programas.avance > .2)); foto("05-bajando"); ok("baja los programas", hasta(240, () -> c.computeOnClient(m -> ParlanteClient.programas.listo())));
        if (!c.computeOnClient(m -> ParlanteClient.programas.listo())) throw new AssertionError("no bajo los programas: " + c.computeOnClient(m -> ParlanteClient.programas.error)); espera(5);
    }
    private void mano() {
        link("ftp://no"); c.clickScreenButton("parlante_portatil.reproducir"); espera(3); foto("06-no-es-un-link"); link(WEB + "v.mp4"); c.clickScreenButton("parlante_portatil.reproducir"); ok("suena en la mano", suena(40)); espera(40); foto("07-interfaz-en-la-mano"); ok("llega sonido a la placa", c.computeOnClient(m -> uno.mandados() > 200000 && uno.fuerza() > 100)); ok("en la mano no hay pantalla", !c.computeOnClient(m -> uno.conImagen()));
        ok("volumen en la mano 80%", cerca(real(), .8, .05)); cerrar(); mira(0, 0); espera(15); foto("08-sonando-en-la-mano"); ok("no aparece ninguna pantalla", ParlanteRenderer.pantallas == 0);
    }
    private void piso() {
        double antes = pos(); mirarBloque(0, -61, 4); usar(); espera(6); ok("quedo apoyado", entidad() != null); ok("sigue sonando sin cortarse", c.computeOnClient(m -> uno() != null && uno.medio.estado() == Medio.Estado.SONANDO && uno.medio.posicion() > antes)); ok("aparece la pantalla", hasta(10, () -> c.computeOnClient(m -> uno.conImagen()))); ok("ya no esta en la mano", c.computeOnClient(m -> m.player.getMainHandItem().isEmpty()));
        ver(0.5, -60, -0.5, 0, -4, "10-en-el-piso-de-frente"); ver(-3.5, -60, 0.8, -48, -4, "11-en-el-piso-de-costado"); ver(1.4, -60, 2.7, 35, 38, "12-parlante-de-cerca"); ver(0.5, -60, 9.2, 180, -8, "13-de-atras"); ver(0.5, -60, -16, 0, -2, "14-de-lejos"); cmd("/time set midnight"); espera(10); ver(0.5, -60, -1.5, 0, -5, "15-de-noche"); cmd("/time set 2500");
        int a = c.computeOnClient(m -> uno.subidos()); long t = System.nanoTime(); espera(60); int b = c.computeOnClient(m -> uno.subidos()); double s = (System.nanoTime() - t) / 1e9; System.err.printf(Locale.ROOT, "[Parlante] %.1f cuadros de video por segundo, %d fps del juego%n", (b - a) / s, c.computeOnClient(Minecraft::getFps)); ok("el video avanza", b - a > 10);
    }
    private void abrirPiso() { cmd("/tp @p 0.5 -60 1.5 0 30"); espera(10); mirarParlante(); usar(); espera(4); ok("clic derecho abre la interfaz", pantalla()); }
    private void interfaz() {
        abrirPiso(); espera(20); foto("20-interfaz"); c.clickScreenButton("parlante_portatil.pausar"); espera(12); ok("pausa", c.computeOnClient(m -> uno.medio.estado() == Medio.Estado.PAUSA)); double p = pos(); espera(20); ok("en pausa no avanza", cerca(pos(), p, .05)); foto("21-en-pausa"); c.clickScreenButton("parlante_portatil.seguir"); ok("sigue", hasta(5, () -> pos() > p + .5) && pos() < p + 4);
        double q = pos(); toque("+30s"); ok("adelanta 30 segundos", suena(20) && hasta(3, () -> pos() > q + 29.5) && pos() < q + 40); double r = pos(); toque("-10s"); espera(3); ok("retrocede 10 segundos", suena(20) && hasta(3, () -> pos() < r)); foto("22-adelantado");
        toque("-", 0); toque("-", 0); espera(8); ok("baja el volumen", cerca(c.computeOnClient(m -> (double) uno.estado.volumen()), .6, .01)); toque("+", 0); espera(8); ok("sube el volumen", cerca(c.computeOnClient(m -> (double) uno.estado.volumen()), .7, .01)); toque("+", 1); toque("+", 1); toque("+", 1); toque("+", 1); espera(8); ok("agranda la pantalla", cerca(c.computeOnClient(m -> (double) uno.estado.pantalla()), 6, .01));
        c.clickScreenButton("parlante_portatil.repetir_no"); espera(8); ok("repetir", c.computeOnClient(m -> uno.estado.repetir())); foto("23-interfaz-cambiada"); arrastrar(.8); ok("la barra lleva a donde se suelta", suena(20) && hasta(3, () -> Math.abs(pos() - 73) < 4)); arrastrar(.2); ok("la barra tambien va para atras", suena(20) && hasta(3, () -> Math.abs(pos() - 18) < 4)); arrastrar(.95); ok("al terminar vuelve a empezar", hasta(25, () -> pos() < 20 && sonando())); cerrar(); ver(0.5, -60, -3, 0, -8, "24-pantalla-grande");
    }
    private int dibujadas(int ticks) { c.runOnClient(m -> ParlanteRenderer.pantallas = 0); espera(ticks); return c.computeOnClient(m -> ParlanteRenderer.pantallas); }
    private boolean siguiendo() { return c.computeOnClient(m -> uno() != null && uno.vuelo.siguiendo); }
    private void ir(double z, float yaw, float pitch) { cmd(String.format(Locale.ROOT, "/tp @p 0.5 -60 %.1f %.1f %.1f", z, yaw, pitch)); espera(40); }
    /** La pantalla acompana al jugador y el volumen no depende de para donde mira. */
    private void sigue() {
        abrirPiso(); for (int i = 0; i < 4; i++) toque("-", 1); cerrar();
        ir(0.5, 0, -4); ok("de cerca y mirandolo, queda arriba del parlante", !siguiendo() && dibujadas(10) > 0); double v = real(); foto("25-mirando");
        ir(0.5, 180, 0); ok("al darse vuelta, la pantalla lo sigue", siguiendo() && dibujadas(10) > 0); ok("al darse vuelta, el volumen es el mismo", cerca(real(), v, .005)); foto("26-de-espaldas-al-parlante");
        ir(0.5, 90, 0); ok("de costado, el volumen es el mismo", cerca(real(), v, .005)); ir(-25, 180, 0); ok("lejos y de espaldas, sigue a la vista", siguiendo() && dibujadas(10) > 0); foto("27-lejos-de-espaldas");
        c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); espera(10); foto("28-tercera-persona"); double t = real(); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); espera(10); ok("la camara no cambia el volumen", cerca(real(), t, .005)); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON));
        cmd("/fill -6 -60 -30 6 -56 -29 stone_bricks"); cmd("/fill -6 -60 -23 6 -56 -22 stone_bricks"); espera(20); ok("en un lugar chico no se mete en la pared", dibujadas(20) > 0 && c.computeOnClient(m -> uno.vuelo.escala < .95 && uno.vuelo.centro.z > -28.99)); foto("29-lugar-chico"); cmd("/fill -6 -60 -30 6 -56 -22 air"); ir(-10, 0, 0);
        ParlanteClient.Uno.modo(2); ir(0.5, 180, 0); ok("fija: no lo sigue", !siguiendo() && dibujadas(10) == 0); ParlanteClient.Uno.modo(1); cmd("/tp @p -4.5 -60 4.5 -90 -8"); espera(30); foto("29b-gira-hacia-el-jugador"); ok("gira: mira al jugador", c.computeOnClient(m -> { var o = m.player.getEyePosition().subtract(uno.vuelo.centro); double g = Math.toRadians(uno.vuelo.giro); return (-Math.sin(g) * o.x + Math.cos(g) * o.z) / Math.hypot(o.x, o.z) > .99; }));
        abrirPiso(); toque("Pantalla: te mira"); toque("Pantalla: fija"); foto("29c-boton"); ok("el boton cambia el modo", c.computeOnClient(m -> { for (var x : m.gui.screen().children()) if (x instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals("Pantalla: te sigue")) return true; return false; })); for (int i = 0; i < 4; i++) toque("+", 1); cerrar();
    }
    private void distancia() {
        for (double[] d : new double[][]{{10, .56}, {25, .35}, {40, .14}, {48, .028}, {53, 0}}) { cmd(String.format(Locale.ROOT, "/tp @p 0.5 -60 %.1f 0 0", 4.5 - d[0])); espera(16); double g = real(); System.err.printf(Locale.ROOT, "[Parlante] a %.0f bloques: volumen %.3f%n", d[0], g); ok("volumen a " + (int) d[0] + " bloques", cerca(g, d[1], .03)); }
        cmd("/tp @p 0.5 -60 -80 0 0"); ok("de lejos se apaga", hasta(6, () -> c.computeOnClient(m -> uno() == null))); cmd("/tp @p 0.5 -60 1.5 0 0"); ok("al volver suena otra vez", suena(20)); ok("sigue por donde iba", pos() > 1);
    }
    private void agarrar() {
        cmd("/tp @p 0.5 -60 1.5 0 30"); espera(10); mirarParlante(); double a = pos(); c.getInput().holdKey(o -> o.keyShift); espera(4); usar(); espera(3); c.getInput().releaseKey(o -> o.keyShift); espera(8); ok("agachado lo agarra", entidad() == null && c.computeOnClient(m -> m.player.getMainHandItem().is(Parlantes.item.get()))); ok("en la mano sigue sonando", sonando() && pos() > a); ParlanteRenderer.pantallas = 0; mira(0, 0); espera(20); ok("en la mano no se ve la pantalla", ParlanteRenderer.pantallas == 0); foto("30-agarrado");
        c.getInput().pressKey(o -> o.keyDrop); espera(30); ok("tirado sigue sonando", sonando() && c.computeOnClient(m -> uno.estado.lugar() == Mensajes.TIRADO)); foto("31-tirado"); cmd("/tp @e[type=item] @p"); espera(50); ok("al levantarlo sigue", sonando() && c.computeOnClient(m -> uno.estado.lugar() == Mensajes.JUGADOR));
        cmd("/tp @p 0.5 -60 0.5 0 0"); espera(5); mirarBloque(0, -61, 4); usar(); espera(10); ok("se puede volver a apoyar", entidad() != null); cmd("/tp @p 0.5 -60 1.5 0 30"); espera(8); mirarParlante(); c.getInput().pressKey(o -> o.keyAttack); espera(10); ok("con un golpe se agarra", entidad() == null && sonando()); mirarBloque(0, -61, 4); usar(); espera(10);
    }
    private void otros() {
        poner("c.png", "imagen"); ok("imagen: se ve", conImagen()); ver(0.5, -60, -1.5, 0, -6, "40-imagen"); poner("g.gif", "gif"); int a = c.computeOnClient(m -> uno.subidos()); espera(40); ok("gif: se mueve", c.computeOnClient(m -> uno.subidos()) > a + 5); ver(0.5, -60, -1.5, 0, -6, "41-gif"); poner("tapa.mp3", "musica"); ok("musica: se ve la portada", conImagen()); ver(0.5, -60, -1.5, 0, -6, "42-musica-con-portada");
        poner("vertical.mp4", "vertical"); ok("vertical: se ve", conImagen()); ver(0.5, -60, -1.5, 0, -6, "43-vertical"); poner("vivo.m3u8", "directo"); ok("directo: lo reconoce", c.computeOnClient(m -> uno.medio.vivo())); espera(60); ok("directo: sigue", sonando()); ver(0.5, -60, -1.5, 0, -6, "44-directo"); abrirPiso(); espera(5); foto("45-interfaz-directo"); link(WEB + "nada.mp4"); c.clickScreenButton("parlante_portatil.reproducir"); ok("link roto: avisa", hasta(60, () -> c.computeOnClient(m -> uno.medio.estado() == Medio.Estado.ERROR))); espera(5); foto("46-link-roto"); cerrar(); ver(0.5, -60, 0, 0, 5, "47-cartel-de-error"); poner("v.mp4", "despues de un error");
    }
    private void recarga() {
        int a = c.computeOnClient(m -> uno.subidos()); c.runOnClient(m -> m.getSoundManager().reload()); espera(40); ok("reiniciar el sonido no lo corta", sonando() && real() > .3); var f = c.computeOnClient(m -> m.reloadResourcePacks()); hasta(60, f::isDone); ok("recargar texturas (F3+T) no lo corta", hasta(15, () -> sonando() && c.computeOnClient(m -> uno.subidos()) > a + 5) && conImagen() && c.computeOnClient(m -> uno.subidos()) > a); ver(0.5, -60, -1.5, 0, -6, "50-despues-de-recargar");
        c.runOnClient(m -> m.pauseGame(false)); espera(10); double p = pos(); long t = System.nanoTime(); while (System.nanoTime() - t < 2e9) espera(1); ok("el menu de pausa lo frena", cerca(pos(), p, .3)); c.runOnClient(m -> m.gui.setScreen(null)); ok("y despues sigue", hasta(10, () -> pos() > p + 1));
        w.getServer().runOnServer(s -> { ParlanteEntity e = en(s); Ajustes b = Ajustes.leer(e.ajustes().guardar(Central.ahora()), Central.ahora()); okS("se guarda con el mundo", b.id.equals(e.ajustes().id) && b.url.equals(e.ajustes().url) && b.sonando == e.ajustes().sonando && b.pantalla == e.ajustes().pantalla && Math.abs(b.posicion(Central.ahora()) - e.ajustes().posicion(Central.ahora())) < .1); });
    }
    /** Una imagen puesta con el parlante en la mano tiene que verse al apoyarlo. */
    private void enLaMano() {
        cmd("/tp @p 0.5 -60 1.5 0 30"); espera(10); mirarParlante(); c.getInput().pressKey(o -> o.keyAttack); espera(10); mira(0, -30); usar(); espera(5); link(WEB + "c.png"); c.clickScreenButton("parlante_portatil.reproducir"); espera(8); ok("imagen en la mano: carga", suena(30)); espera(30); cerrar(); mirarBloque(0, -61, 4); usar(); ok("imagen en la mano: se ve al apoyarlo", conImagen()); ver(0.5, -60, -1.5, 0, -6, "51-imagen-puesta-en-la-mano"); poner("v.mp4", "vuelve el video");
    }
    private void copias() {
        cmd("/tp @p 0.5 -60 0.5 0 0"); w.getServer().runOnServer(s -> { ServerPlayer p = jugador(s); ParlanteEntity e = en(s); ItemStack i = new ItemStack(Parlantes.item.get()); var g = e.ajustes().guardar(Central.ahora()); var t = new net.minecraft.nbt.CompoundTag(); t.put("parlante_portatil", g); i.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(t)); p.getInventory().add(i); }); espera(60);
        ok("una copia es otro parlante", w.getServer().computeOnServer(s -> { var id = Ajustes.idDe(jugador(s).getInventory().getItem(0)); return id != null && en(s) != null && !id.equals(en(s).ajustes().id); })); ok("quedan dos parlantes", w.getServer().computeOnServer(s -> Central.cuantos()) == 2);
        mira(0, -30); usar(); espera(5); link(WEB + "a.mp3"); c.clickScreenButton("parlante_portatil.reproducir"); espera(60); ok("suenan los dos a la vez", c.computeOnClient(m -> { int n = 0; for (var id : new java.util.UUID[]{Ajustes.idDe(m.player.getMainHandItem()), uno.estado.id()}) { var u = ParlanteClient.de(id); if (u != null && u.medio.estado() == Medio.Estado.SONANDO) n++; } return n == 2; })); cerrar(); cmd("/clear @p"); espera(50); ok("sin el parlante se calla", w.getServer().computeOnServer(s -> Central.cuantos()) == 1);
    }
    /** Links de internet: se informan, pero no hacen fallar la prueba (GitHub suele estar bloqueado). */
    private void reales() {
        int n = 60; for (String l : new String[]{"https://www.youtube.com/watch?v=aqz-KE-bpKQ", "https://soundcloud.com/forss/flickermood", "https://www.twitch.tv/relaxbeats", "https://kick.com/korekore_ch", "https://kick.com/kingteka", "https://archive.org/details/BigBuckBunny_124"}) { abrirPiso(); link(l); c.clickScreenButton("parlante_portatil.reproducir"); hasta(5, () -> c.computeOnClient(m -> uno() != null && uno.estado.url().equals(l) && uno.medio.estado() != Medio.Estado.SONANDO)); boolean s = hasta(70, () -> c.computeOnClient(m -> uno() != null && uno.medio.estado() == Medio.Estado.SONANDO || uno.medio.estado() == Medio.Estado.ERROR)) && sonando(); espera(90); System.err.println("[Parlante] " + (s ? "REAL SI " : "REAL NO ") + l + " " + c.computeOnClient(m -> uno.medio.titulo() + " | " + uno.medio.clave + " " + uno.medio.detalle)); foto(n + "-real-interfaz"); cerrar(); ver(0.5, -60, -1.5, 0, -6, n++ + "-real"); }
    }

    // ------------------------------------------------------------------ ayudantes
    private static ServerPlayer jugador(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }
    private static ParlanteEntity en(MinecraftServer s) { for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) if (e instanceof ParlanteEntity p && !p.isRemoved()) return p; return null; }
    private double[] entidad() { return w.getServer().computeOnServer(s -> { ParlanteEntity e = en(s); return e == null ? null : new double[]{e.getX(), e.getY(), e.getZ()}; }); }
    private ParlanteClient.Uno uno() { Minecraft m = Minecraft.getInstance(); ParlanteClient.Uno u = null; for (var e : m.level.entitiesForRendering()) if (e instanceof ParlanteEntity p && p.pantallaDe == null) u = ParlanteClient.de(p.getId()); if (u == null) for (int i = 0; i < m.player.getInventory().getContainerSize() && u == null; i++) { ItemStack s = m.player.getInventory().getItem(i); if (s.is(Parlantes.item.get())) u = ParlanteClient.de(Ajustes.idDe(s)); } if (u == null && uno != null) u = ParlanteClient.de(uno.estado.id()); if (u != null) uno = u; return u; }
    private boolean suena(double s) { return hasta(s, () -> c.computeOnClient(m -> uno() != null && uno.medio.estado() == Medio.Estado.SONANDO)); }
    private boolean sonando() { return c.computeOnClient(m -> uno() != null && uno.medio.estado() == Medio.Estado.SONANDO); }
    private boolean conImagen() { return hasta(10, () -> c.computeOnClient(m -> uno() != null && uno.conImagen())); }
    private double pos() { return c.computeOnClient(m -> uno() == null ? -1 : uno.medio.posicion()); }
    private double real() { return c.computeOnClient(m -> uno() == null ? -1.0 : (double) uno.real()); }
    private static boolean cerca(double a, double b, double e) { return Math.abs(a - b) <= e; }
    private boolean pantalla() { return hasta(3, () -> c.computeOnClient(m -> m.gui.screen() instanceof ParlanteScreen)); }
    private void link(String l) { c.runOnClient(m -> { for (var x : m.gui.screen().children()) if (x instanceof EditBox b) b.setValue(l); }); espera(1); }
    private void poner(String l, String que) { abrirPiso(); link(WEB + l); c.clickScreenButton("parlante_portatil.reproducir"); espera(8); ok(que + ": arranca", suena(40)); cerrar(); }
    private void toque(String t) { toque(t, 0); }
    private void toque(String t, int cual) { c.runOnClient(m -> { int k = cual; for (var x : m.gui.screen().children()) if (x instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals(t) && k-- == 0) { b.onPress(new net.minecraft.client.input.KeyEvent(0, 0, 0, false)); return; } throw new AssertionError("no hay boton " + t); }); espera(6); }
    /** Aprieta y suelta la barra de tiempo en ese punto. */
    private void arrastrar(double donde) { c.runOnClient(m -> { for (var x : m.gui.screen().children()) if (x instanceof net.minecraft.client.gui.components.AbstractSliderButton b && b.getWidth() > 200) { var e = new net.minecraft.client.input.MouseButtonEvent(b.getX() + b.getWidth() * donde, b.getY() + 4, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0)); m.gui.screen().mouseClicked(e, false); m.gui.screen().mouseReleased(e); } }); espera(8); }
    private void cerrar() { c.runOnClient(m -> m.gui.setScreen(null)); espera(3); }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); espera(3); }
    private void mira(float yaw, float pitch) { c.getInput().lookAt(yaw, pitch); espera(3); }
    private void mirarBloque(int x, int y, int z) { cmd("/tp @p 0.5 -60 0.5 0 0"); espera(6); c.runOnClient(m -> m.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(x + .5, y + 1, z + .5))); espera(3); }
    private void mirarParlante() { double[] e = entidad(); if (e == null) { ok("hay un parlante para mirar", false); return; } c.runOnClient(m -> m.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(e[0], e[1] + .3, e[2]))); espera(3); }
    private void ver(double x, double y, double z, float yaw, float pitch, String n) { cmd(String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch)); espera(14); c.runOnClient(m -> m.gui.hud.toggle()); espera(2); foto(n); c.runOnClient(m -> m.gui.hud.toggle()); }
    private void espera(int ticks) { c.waitTicks(ticks); }
    private boolean hasta(double seg, BooleanSupplier b) { long f = System.nanoTime() + (long) (seg * 1e9); while (System.nanoTime() < f) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void okS(String que, boolean v) { System.err.println("[Parlante] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private void ok(String que, boolean v) { okS(que + (v ? "" : c.computeOnClient(m -> uno() == null ? " [no hay parlante]" : String.format(Locale.ROOT, " [%s %s %s pos %.2f vol %.2f lugar %d]", uno.medio.estado(), uno.medio.clave, uno.medio.detalle, uno.medio.posicion(), uno.real(), uno.estado.lugar()))), v); }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Parlante] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
