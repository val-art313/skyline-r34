package ajedrez.prueba;

import ajedrez.*;
import ajedrez.client.*;
import ajedrez.core.*;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Juega al ajedrez de verdad dentro del juego, apuntando y haciendo clic en cada casilla. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave guardado; private static final double Y = -60;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900); String antes;
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule show_advancement_messages false"); cmd("/time set 3000"); cmd("/weather clear 1000000"); cmd("/gamemode survival @a"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); m.options.renderDistance().set(8); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            poner(); empezar(); jugada(); principiante(); reglas(); finales(); negras(); entera(); dificil(); levantar(); lugares(); costo();
            // para la vuelta: una partida a la mitad
            colocar(); menu("nivel.1", 0); cargar("e2e4 e7e5 g1f3 b8c6"); espera(12); antes = s(s -> t(s).texto()); guardado = w.getWorldSave();
        }
        try (TestSingleplayerContext w = guardado.open()) {
            this.w = w; espera(140); ok("al volver al mundo sigue la partida", hay() && s(s -> t(s).texto()).startsWith(antes) && s(s -> t(s).jugando())); foto("70-al-volver"); ok("y se puede seguir jugando", mover("f1", "b5") && hasta(12, () -> jugadas() == 6));
            System.err.println("[Ajedrez] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal);
        }
    }
    private void poner() {
        ok("la receta existe", s(s -> s.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Ajedrez.id("tablero"))))); cmd("/tp @p 0.5 -60 3.2 180 0"); espera(20); cmd("/give @p ajedrez_pelusa:tablero"); espera(6); foto("01-en-la-mano"); mirarA(.5, Y, .5); espera(2); usar(); espera(10); ok("se apoya en el piso", hay()); ok("gasta el objeto", s(s -> j(s).getInventory().countItem(Ajedrez.item.get()) == 0)); foto("02-recien-puesto"); quieta("03-pelusa-echado", 1.3, 1.5, -.6, 0, .5, -2.0); quieta("04-pelusa-echado-cerca", .3, 1.05, -.7, -.15, .62, -2.0);
        mirarA(.5, Y + .2, .5); espera(1); c.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT); espera(6); ok("sin partida se levanta de un golpe", !hay()); cmd("/kill @e[type=item]"); espera(3); colocar(); ok("se vuelve a poner", hay());
    }
    private void empezar() {
        sentarse(); casilla("e4"); usar(); espera(3); ok("Pelusa pregunta la dificultad", pantalla("PelusaScreen")); c.getInput().setCursorPos(5, 5); espera(2); foto("05-pregunta"); boton("color.0"); espera(2); apunta("nivel.0"); espera(2); foto("06-elige-facil"); boton("nivel.0"); espera(8); ok("arranca en facil", s(s -> t(s).jugando() && t(s).nivel() == 0 && !t(s).negras())); espera(8); foto("07-te-saluda"); quieta("08-pelusa-sentado", .5, 1.5, -.35, 0, .95, -2.05); quieta("09-pelusa-cara", .18, 1.35, -1.05, 0, 1.16, -2.05); quieta("10-pelusa-costado", 1.8, 1.1, -1.9, 0, .75, -2.05); quieta("11-tablero-de-arriba", 0, 3.6, 1.2, 0, .3, 0); quieta("12-piezas-cerca", .6, .95, 2.1, 0, .5, .8);
    }
    private void jugada() {
        ok("no se mueve una pieza trabada", !mover("e1", "e2") && jugadas() == 0); ok("un peon no salta tres casillas", !mover("e2", "e5") && jugadas() == 0); ok("no se tocan las piezas de Pelusa", !mover("e7", "e5") && jugadas() == 0);
        elegir("g1"); espera(3); foto("13-ayudas"); elegir("e2"); espera(2); foto("14-peon-elegido"); casilla("e4"); usar(); espera(5); foto("15-en-el-aire"); espera(8); ok("e4", s(s -> t(s).texto()).startsWith("e2e4")); boolean r = hasta(8, () -> s(s -> t(s).partida().jugadas.size()) == 2); for (int k = 0; k < 6; k++) { espera(3); foto("16-pelusa-juega-" + k); } ok("Pelusa contesta", r);
        double lejos = 0; String peor = ""; int mal0 = 0; for (int k = 0; k < 64; k++) if (!casilla(Posicion.nombre(k))) { mal0++; peor += Posicion.nombre(k) + " "; } ok("se puede apuntar a casi todas las casillas sin moverse; faltan " + mal0 + " " + peor, mal0 <= 3);
    }
    private void principiante() {
        menu("nivel.0", 0); carga("e2e4 e7e5 g1f3 b8c6"); elegir("f3"); espera(3); foto("17-peligro"); ok("marca las casillas peligrosas", c.computeOnClient(m -> (t(m).mirada.riesgo() >> Posicion.casilla("e5") & 1) != 0)); elegir("f3");
        menuPartida(); foto("18-menu-con-ayudas"); boton("consejo"); ok("Pelusa aconseja", hasta(4, () -> !s(s -> t(s).consejo()).isEmpty())); espera(8); sentarse(); casilla("d4"); espera(3); foto("19-consejo"); ok("el consejo se puede jugar", c.computeOnClient(m -> t(m).mirada.consejo() != 0));
        menuPartida(); boton("deshacer"); espera(5); ok("deshace la ultima", jugadas() == 2 && s(s -> t(s).consejo()).isEmpty()); espera(4); foto("19b-deshecho");
        cerrar(); menuPartida(); boton("guia"); espera(3); ok("abre la guia", pantalla("GuiaScreen")); for (int k = 0; k < 12; k++) { c.getInput().setCursorPos(5, 5); espera(2); foto(String.format("g%02d-guia", k)); if (k < 11) boton("siguiente"); } boton("volver"); espera(2); ok("vuelve al menu", pantalla("PelusaScreen")); cerrar(); s(s -> { t(s).cargar("abandonan"); return 0; }); espera(4); menu("nivel.0", 0);
        menu("nivel.2", 0); carga("e2e4 e7e5 g1f3 b8c6"); menuPartida(); ok("en dificil no se deshace", c.computeOnClient(m -> m.gui.screen().children().stream().anyMatch(k -> k instanceof AbstractWidget b && b.getMessage().getString().equals(AjedrezClient.texto("deshacer").getString()) && !b.active))); cerrar(); s(s -> { t(s).cargar("abandonan"); return 0; }); espera(4); menu("nivel.0", 0);
    }
    private void reglas() {
        carga("e2e4 e7e5 g1f3 g8f6 f1c4 f8c5"); ok("enroca", mover("e1", "g1") && s(s -> t(s).partida().pos.t[5]) == Posicion.TORRE); foto("20-enroque"); carga("e2e4 a7a6 e4e5 d7d5"); elegir("e5"); espera(2); foto("21-al-paso"); casilla("d6"); usar(); espera(5); foto("22-al-paso-b"); espera(12); ok("come al paso", s(s -> t(s).partida().pos.t[Posicion.casilla("d5")]) == 0 && s(s -> t(s).partida().comidas.contains(Posicion.PEON | 8)));
        carga("a2a4 b7b5 a4b5 a7a6 b5a6 c8b7 a6b7 h7h6"); elegir("b7"); casilla("a8"); usar(); espera(4); ok("pregunta en que se convierte", pantalla("CoronaScreen")); foto("23-corona"); boton("pieza.2"); espera(6); ok("corona un caballo", s(s -> t(s).partida().pos.t[56]) == Posicion.CABALLO); espera(16); foto("24-coronado");
        carga("e2e4 f7f6 d1h5 g7g6 h5g6 h7g6 f1c4 d8e7 c4f7 e7f7"); carga("e2e4 e7e5 f1c4 d8g5 d2d3 g5g2 c4f7"); foto("25-jaque-a-pelusa"); carga("e2e4 e7e5 d2d4 f8b4"); foto("26-te-dan-jaque"); ok("en jaque solo vale salvar al rey", !mover("a2", "a3")); foto("27-aviso-jaque"); ok("tapa el jaque", mover("c2", "c3"));
    }
    private void finales() {
        carga("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6"); int xp = s(s -> j(s).totalExperience); ok("mate del pastor", mover("h5", "f7") && s(s -> t(s).partida().fin()) == Partida.Fin.MATE && s(s -> t(s).partida().gano()) == 0 && !s(s -> t(s).jugando())); espera(20); foto("30-ganaste"); quieta("31-pelusa-triste", .3, 1.4, -.5, 0, 1.0, -2.05); ok("da experiencia", s(s -> j(s).totalExperience) > xp); casilla("d4"); usar(); espera(4); foto("32-otra-partida"); cerrar();
        menu("nivel.2", 0); cargar("f2f3 e7e5 g2g4"); ok("Pelusa ve el mate del loco", hasta(12, () -> s(s -> t(s).partida().fin()) == Partida.Fin.MATE && s(s -> t(s).partida().gano()) == 1)); espera(34); foto("33-gana-pelusa"); quieta("34-pelusa-contento", .3, 1.4, -.5, 0, 1.0, -2.05);
        menu("nivel.1", 0); carga("g1f3 g8f6 f3g1 f6g8 g1f3 g8f6 f3g1 f6g8"); menuPartida(); foto("35-menu-de-la-partida"); boton("reclamar"); espera(5); ok("tablas por repeticion", s(s -> t(s).partida().fin()) == Partida.Fin.REPETICION);
        menu("nivel.1", 0); carga("e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 h2h4 a6h6 a5c7 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6"); ok("ahogado", mover("c8", "e6") && s(s -> t(s).partida().fin()) == Partida.Fin.AHOGADO); espera(20); foto("36-ahogado");
        menu("nivel.1", 0); carga("e2e4 e7e5"); menuPartida(); boton("tablas"); espera(4); ok("al principio no acepta tablas", s(s -> t(s).jugando()) && s(s -> t(s).frase()).contains("rechaza")); menuPartida(); boton("abandonar"); espera(3); ok("pide confirmar", s(s -> t(s).jugando())); foto("37-confirmar"); boton("seguro"); espera(5); ok("abandonas", s(s -> t(s).partida().fin()) == Partida.Fin.ABANDONO && !s(s -> t(s).jugando()));
        espera(5); apuntarPelusa(); espera(2); c.getInput().holdKey(o -> o.keyShift); espera(4); apuntarPelusa(); espera(1); c.getInput().pressKey(o -> o.keyUse); espera(4); c.getInput().releaseKey(o -> o.keyShift); ok("se deja acariciar", s(s -> t(s).frase()).contains("mimo")); espera(12); quieta("38-mimos", .3, 1.4, -.5, 0, 1.0, -2.05); espera(5);
    }
    private void negras() { menu("nivel.1", 1); ok("con negras empieza Pelusa", hasta(10, () -> jugadas() == 1)); espera(20); foto("40-con-negras"); ok("y contestas", mover("e7", "e5") || mover("d7", "d5")); ok("Pelusa sigue", hasta(10, () -> jugadas() == 3)); espera(20); quieta("41-con-negras-arriba", 0, 3.6, 1.2, 0, .3, 0); }
    /** Una partida entera contra el nivel facil, eligiendo jugadas con el motor y haciendolas con clics. */
    private void entera() {
        menu("nivel.0", 0); int n = 0, errados = 0; Motor m = new Motor(11); while (s(s -> t(s).jugando()) && n < 45) { hasta(12, () -> !s(s -> t(s).jugando()) || s(s -> t(s).partida().pos.turnoNegro == t(s).negras())); if (!s(s -> t(s).jugando())) break; espera(18); int j = m.pensar(Partida.leer(s(s -> t(s).texto())), Motor.NORMAL); String a = Posicion.nombre(Posicion.desde(j)), b = Posicion.nombre(Posicion.hasta(j)); int de = jugadas(); elegir(a); casilla(b); usar(); espera(3); if (pantalla("CoronaScreen")) { boton("pieza.5"); espera(3); } hasta(1, () -> jugadas() > de || !s(s -> t(s).jugando())); if (jugadas() == de && s(s -> t(s).jugando())) { errados++; System.err.println("[Ajedrez] no salio " + a + b + " en " + s(s -> t(s).texto())); c.runOnClient(q -> q.gui.setScreen(null)); if (errados > 3) break; } n++; if (n == 12 || n == 24) { espera(14); foto("50-partida-" + n); } }
        String fin = s(s -> t(s).partida().fin() + " gana " + t(s).partida().gano() + " en " + t(s).partida().jugadas.size()); System.err.println("[Ajedrez] partida entera: " + fin + " " + s(s -> t(s).partida().notas)); espera(20); foto("51-fin-de-la-partida"); ok("todos los clics salen", errados == 0); ok("la partida avanza", s(s -> t(s).partida().jugadas.size()) > 20); ok("el cliente ve lo mismo", c.computeOnClient(q -> t(q).mirada.partida.pos.fen()).equals(s(s -> t(s).partida().pos.fen())));
    }
    private void dificil() { menu("nivel.2", 0); long a = System.nanoTime(); int[] mx = {0}; carga("e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 e1g1 g8f6 d2d3 d7d6"); mover("c2", "c3"); int de = jugadas(); int k = 0; while (jugadas() == 11 && k < 400) { espera(1); k++; if (k == 25) foto("55-pelusa-piensa"); } System.err.println("[Ajedrez] dificil tarda " + k + " ticks"); ok("dificil contesta en menos de 6 segundos", k < 120); }
    private void levantar() { menu("nivel.0", 0); carga("e2e4 e7e5"); casilla("d4"); c.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT); espera(5); ok("en partida un golpe no lo levanta", hay()); foto("56-aviso-levantar"); c.getInput().holdKey(o -> o.keyShift); espera(4); casilla("d4"); c.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT); espera(6); c.getInput().releaseKey(o -> o.keyShift); ok("agachado si", !hay()); espera(20); ok("devuelve el tablero", s(s -> j(s).getInventory().countItem(Ajedrez.item.get()) + s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, j(s).getBoundingBox().inflate(9)).size()) >= 1); cmd("/kill @e[type=item]"); }
    private void lugares() {
        cmd("/tp @p 40.5 -60 3.2 180 0"); espera(20); cmd("/fill 41 -60 0 41 -59 0 stone"); cmd("/clear @p"); cmd("/give @p ajedrez_pelusa:tablero"); espera(6); mirarA(40.5, Y, .5); usar(); espera(6); ok("sin lugar no se pone", !hay() && s(s -> j(s).getInventory().countItem(Ajedrez.item.get()) == 1)); foto("57-sin-lugar"); cmd("/fill 41 -60 0 41 -59 0 air"); cmd("/fill 39 -60 -2 42 -58 -2 stone"); espera(6); mirarA(40.5, Y, .5); usar(); espera(8); ok("contra la pared se pone", hay()); cmd("/tp @p 40.5 -60 3.0"); espera(4); mirarA(40.5, Y + .37, 1.2); usar(); espera(4); if (pantalla("PelusaScreen")) boton("nivel.0"); espera(5); ok("pero Pelusa avisa que no entra", !s(s -> t(s).jugando())); foto("58-pelusa-no-entra"); cmd("/kill @e[type=ajedrez_pelusa:tablero]"); espera(4);
        cmd("/tp @p 80.5 -60 3.2 180 0"); cmd("/time set 18000"); espera(20); X = 80.5; colocar(); cmd("/fill 78 -60 -1 78 -60 -1 lantern"); menu("nivel.0", 0); espera(30); foto("59-de-noche"); cmd("/time set 3000"); cmd("/kill @e[type=ajedrez_pelusa:tablero]"); X = .5; cmd("/tp @p 0.5 -60 3.2 180 0"); espera(20);
    }
    private void costo() {
        colocar(); menu("nivel.0", 0); espera(20); float[] ms = c.computeOnClient(m -> { float[] r = new float[3]; TableroEntity t = t(m); float[] suma = {0}; Lienzo l = (x, y, z, k, u, v, a, b, d) -> suma[0] += x + u + a; for (int p = 0; p < 3; p++) { long a = 0; for (int k = 0; k < 160; k++) { if (k == 80) a = System.nanoTime(); Mat q = new Mat().mover(0, -1.6, -2); if (p == 0) Gata.de(false).dibujar(l, q, t.mirada.animo(0)); else { Escena e = Escena.armar(t.mirada.partida, 99, -1, -1, false, true); Escena.casillas(l, q); e.piezas(l, q, p == 2); } } r[p] = (System.nanoTime() - a) / 80 / 1e6F; } return r; }); System.err.println("[Ajedrez] costo por cuadro: Pelusa " + ms[0] + " ms, piezas " + ms[1] + " ms, de lejos " + ms[2] + " ms"); ok("es liviano", ms[0] + ms[1] < 9); cmd("/kill @e[type=ajedrez_pelusa:tablero]"); espera(5);
    }

    private double X = .5;
    private void colocar() { cmd("/clear @p"); cmd("/tp @p " + X + " -60 3.2 180 0"); espera(6); cmd("/give @p ajedrez_pelusa:tablero"); espera(6); mirarA(X, Y, .5); espera(1); usar(); espera(8); sentarse(); }
    private void sentarse() { cmd("/tp @p " + X + " -60 2.75 180 30"); espera(6); }
    /** Empieza una partida con el boton de una dificultad. */ private void menu(String nivel, int color) { cerrar(); sentarse(); casilla("d4"); if (s(s -> t(s).jugando())) { s(s -> { t(s).cargar("abandonan"); return 0; }); espera(4); } usar(); espera(4); if (!pantalla("PelusaScreen")) ok("abre el menu", false); boton("color." + color); espera(1); boton(nivel); espera(6); }
    private void menuPartida() { apuntarPelusa(); espera(1); usar(); espera(4); ok("menu de la partida", pantalla("PelusaScreen")); }
    private void apuntarPelusa() { Vec3 v = s(s -> t(s).punto(0, t(s).jugando() ? 1.1 : .8, -TableroEntity.PELUSA, t(s).lado())); mirarA(v.x, v.y, v.z); }
    private void cargar(String p) { s(s -> { t(s).cargar(p); return 0; }); espera(3); } private void carga(String p) { if (!s(s -> t(s).jugando())) s(s -> { t(s).cargar(""); return 0; }); cargar(p); espera(22); }
    private int jugadas() { return s(s -> t(s).partida().jugadas.size()); }
    private void elegir(String a) { casilla(a); usar(); espera(2); }
    private boolean mover(String a, String b) { int n = jugadas(); elegir(a); casilla(b); usar(); espera(5); boolean si = jugadas() > n; c.runOnClient(m -> { if (hayC(m)) t(m).mirada.elegida = -1; }); espera(1); return si; }
    /** Apunta la mira a una casilla; falso si no hay forma de apuntarle desde donde se esta parado. */
    private boolean casilla(String n) {
        int k = Posicion.casilla(n); return c.computeOnClient(m -> { TableroEntity t = t(m); double g = t.negras() ? -1 : 1; Posicion p = t.mirada.partida.pos; double alto = p.t[k] == 0 ? 0 : Malla.pieza(p.t[k] & 7, true).alto; for (double h : p.t[k] == 0 ? new double[]{0} : new double[]{alto * .5, alto * .85, 0, alto * .97}) for (double[] o : new double[][]{{0, 0}, {.08, 0}, {-.08, 0}, {0, .08}, {0, -.1}, {.11, .1}, {-.11, .1}, {.12, -.12}, {-.12, -.12}, {.06, 0}, {-.06, 0}}) { if (h > 0 && Math.abs(o[0]) + Math.abs(o[1]) > .07) continue; Vec3 v = t.punto(g * Escena.cx(k) + o[0], Escena.ALTO + h, g * Escena.cz(k) + o[1], t.lado()); girar(m, v); var q = AjedrezClient.mirar(m); if (q != null && q.casilla() == k) return true; } return false; });
    }
    private void mirarA(double x, double y, double z) { c.runOnClient(m -> girar(m, new Vec3(x, y, z))); }
    private static void girar(Minecraft m, Vec3 v) { Vec3 d = v.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) Math.toDegrees(-Math.atan2(d.y, Math.hypot(d.x, d.z)))); m.player.yRotO = m.player.getYRot(); m.player.xRotO = m.player.getXRot(); m.player.setYHeadRot(m.player.getYRot()); }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); } private void cerrar() { c.runOnClient(m -> m.gui.setScreen(null)); espera(1); }
    private boolean pantalla(String n) { return c.computeOnClient(m -> m.gui.screen() != null && m.gui.screen().getClass().getSimpleName().equals(n)); }
    private boolean apunta(String clave) { double[] q = c.computeOnClient(m -> { if (m.gui.screen() == null) return null; String t = AjedrezClient.texto(clave).getString(); for (var k : m.gui.screen().children()) if (k instanceof AbstractWidget b && b.getMessage().getString().equals(t)) { double e = m.getWindow().getGuiScale(); return new double[]{(b.getX() + b.getWidth() / 2.0) * e, (b.getY() + b.getHeight() / 2.0) * e, b.active ? 1 : 0}; } return null; }); if (q == null) { ok("falta el boton " + clave, false); return false; } if (q[2] == 0) ok("boton apagado " + clave, false); c.getInput().setCursorPos(q[0], q[1]); espera(1); return true; }
    private void boton(String clave) { if (apunta(clave)) c.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT); espera(1); }
    private static ServerPlayer j(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); } private static TableroEntity t(MinecraftServer s) { var l = s.overworld().getEntitiesOfClass(TableroEntity.class, new AABB(j(s).blockPosition()).inflate(14)); if (l.isEmpty()) throw new AssertionError("no hay tablero"); return l.get(0); }
    private static boolean hayC(Minecraft m) { return !m.level.getEntitiesOfClass(TableroEntity.class, m.player.getBoundingBox().inflate(14)).isEmpty(); } private static TableroEntity t(Minecraft m) { return m.level.getEntitiesOfClass(TableroEntity.class, m.player.getBoundingBox().inflate(14)).get(0); }
    private boolean hay() { return s(s -> !s.overworld().getEntitiesOfClass(TableroEntity.class, new AABB(j(s).blockPosition()).inflate(14)).isEmpty()); }
    /** Foto con una camara suelta; los puntos son vistos desde el jugador, con el 0 en el centro del tablero. */
    private void quieta(String n, double ox, double oy, double oz, double mx, double my, double mz) {
        c.runOnClient(m -> { TableroEntity t = t(m); Vec3 o = t.punto(ox, oy, oz, t.lado()), v = t.punto(mx, my, mz, t.lado()); var k = new net.minecraft.world.entity.decoration.ArmorStand(m.level, o.x, o.y, o.z); double ey = k.getEyeHeight(); k.snapTo(o.x, o.y - ey, o.z, (float) Math.toDegrees(Math.atan2(o.x - v.x, v.z - o.z)), (float) Math.toDegrees(Math.atan2(o.y - v.y, Math.hypot(o.x - v.x, o.z - v.z)))); k.setYHeadRot(k.getYRot()); k.yHeadRotO = k.getYRot(); k.setOldPosAndRot(); m.setCameraEntity(k); var cam = m.gameRenderer.mainCamera(); try { for (var f : net.minecraft.client.Camera.class.getDeclaredFields()) if (f.getName().startsWith("eyeHeight")) { f.setAccessible(true); f.setFloat(cam, (float) ey); } } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } });
        espera(1); foto(n); c.runOnClient(m -> m.setCameraEntity(m.player)); espera(1);
    }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); } private void espera(int t) { c.waitTicks(t); } private boolean hasta(double g, BooleanSupplier b) { for (int n = 0; n < g * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String q, boolean v) { System.err.println("[Ajedrez] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } } private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Ajedrez] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
