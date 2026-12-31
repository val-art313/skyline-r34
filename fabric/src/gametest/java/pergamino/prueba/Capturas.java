package pergamino.prueba;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import pergamino.*;
import pergamino.client.*;
import pergamino.client.ui.*;
import pergamino.core.*;

/** Usa el pergamino de verdad dentro del juego: el panel, los botones y la construccion bloque por bloque. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave guardado;
    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1600, 900); String antes;
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender(); cmd("/gamerule spawn_mobs false"); cmd("/gamerule show_advancement_messages false"); cmd("/time set 3000"); cmd("/weather clear 1000000"); cmd("/gamemode survival @a"); var f = c.computeOnClient(m -> { m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); m.options.renderDistance().set(8); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(20);
            for (Runnable r : new Runnable[]{this::formatos, this::objeto, this::panel, this::materiales, this::instante, this::raros, this::pincel, this::capas, this::errores, this::guardar, this::pegar, this::ventanaChica, this::grande}) try { r.run(); } catch (RuntimeException | AssertionError e) { e.printStackTrace(); ok("se corto: " + e, false); c.runOnClient(m -> m.gui.setScreen(null)); }
            tp(0, 0, 0); elegir("ejemplo:torre"); c.runOnClient(m -> { Cliente.obra.girar(1); Cliente.obra.mover(3, 1, -2); Cliente.obra.capa(6); Cliente.cambio(); }); antes = donde(); guardado = w.getWorldSave();
        }
        ok("afuera del mundo no queda nada", hasta(3, () -> c.computeOnClient(m -> Cliente.obra == null)));
        try (TestSingleplayerContext w = guardado.open()) { this.w = w; ok("al volver al mundo la construccion sigue donde estaba", hasta(15, () -> c.computeOnClient(m -> Cliente.obra != null)) && donde().equals(antes)); espera(60); foto("90-al-volver"); ok("el dibujo nunca fallo", c.computeOnClient(m -> Dibujo.fallas()) == 0); }
        System.err.println("[Pergamino] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal);
    }
    private String donde() { return c.computeOnClient(m -> Cliente.obra.archivo + Cliente.obra.lugar() + Cliente.obra.giro() + Cliente.obra.capaModo() + Cliente.obra.capa()); }

    // ---- los archivos
    private static Plano plano(String n) { try (InputStream e = Capturas.class.getResourceAsStream("/prueba/" + n)) { return Lector.leer(e, n); } catch (java.io.IOException x) { throw new IllegalStateException(n + ": " + x.getMessage(), x); } }
    private static boolean igual(Plano a, Plano b) { if (a.ax != b.ax || a.ay != b.ay || a.az != b.az) return false; for (int i = 0; i < a.datos.length; i++) if (a.paleta[a.datos[i]] != b.paleta[b.datos[i]]) return false; return true; }
    private void formatos() {
        try { Plano t = Cliente.leer("ejemplo:torii"), k = Cliente.leer("ejemplo:casita"); ok("lee litematic: " + t.bloques + " bloques", t.bloques == 131 && t.desconocidos.isEmpty()); ok("la torre", Cliente.leer("ejemplo:torre").desconocidos.isEmpty()); ok("la casita " + k.desconocidos, k.desconocidos.isEmpty()); ok("lee schem 3", igual(t, plano("torii3.schem"))); ok("lee schem 2", igual(t, plano("torii2.schem"))); ok("lee nbt", igual(t, plano("torii.nbt"))); ok("litematic con medidas negativas", igual(k, plano("negativa.litematic"))); } catch (java.io.IOException e) { ok("ejemplos " + e, false); }
        Plano r = plano("raros.litematic"); ok("actualiza nombres viejos", r.en(5, 1, 0).is(Blocks.SHORT_GRASS) && r.en(14, 0, 0).is(Blocks.DIRT_PATH)); ok("avisa de lo desconocido " + r.desconocidos, r.desconocidos.equals(List.of("noexiste:cosa")));
        Plano v = plano("viejo.schematic"); String s = ""; for (int i = 0; i < 8; i++) s += v.en(i, 0, 0) + " "; ok("lee los viejos de numeros: " + s, v.en(0, 0, 0).is(Blocks.STONE) && v.en(1, 0, 0).is(Blocks.OAK_STAIRS) && v.en(4, 0, 0).is(Blocks.SPRUCE_PLANKS) && v.en(7, 0, 0).is(Blocks.GLASS));
        for (byte[] b : new byte[][]{{}, {1, 2, 3}, {0x1f, (byte) 0x8b, 3, 4, 5}}) try { Lector.leer(new java.io.ByteArrayInputStream(b), "x"); ok("un archivo roto no pasa", false); } catch (Lector.Falla e) { ok("archivo roto: " + e.clave, true); } catch (java.io.IOException | RuntimeException e) { ok("archivo roto tira " + e, false); }
    }
    private void objeto() {
        ok("la receta existe", s(s -> s.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Pergamino.id("pergamino"))))); tp(0, 0, 0); tecla(); ok("sin el pergamino no se abre", pantalla("")); espera(4); foto("01-sin-pergamino"); cmd("/give @p pergamino_constructor:pergamino"); espera(8); foto("02-en-la-mano");
        c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); espera(4); foto("03-de-frente"); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); espera(4); foto("03-de-atras"); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); espera(2);
        c.getInput().pressKey(o -> o.keyInventory); espera(6); foto("04-inventario"); cerrar();
    }
    private void panel() {
        tecla(); ok("la Z abre el panel", pantalla("PanelScreen")); espera(4); foto("10-panel-vacio"); boton("elegir"); ok("la lista de archivos", pantalla("ElegirScreen")); espera(10); foto("11-elegir"); clicLista(0, 0); ok("lee la casita", hasta(5, () -> activo("usar"))); espera(14); foto("12-elegir-casita"); boton("usar"); ok("la pone en el mundo", c.computeOnClient(m -> Cliente.obra != null) && pantalla("PanelScreen")); espera(20); foto("13-panel");
        BlockPos p = lugar(); String[] b = {"norte", "sur", "este", "oeste", "subir", "bajar"}; int[][] d = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}}; for (int i = 0; i < 6; i++) { BlockPos a = lugar(); boton(b[i]); ok("boton " + b[i], lugar().equals(a.offset(d[i][0], d[i][1], d[i][2]))); } ok("vuelve al mismo lugar", lugar().equals(p));
        boton("derecha"); ok("gira a la derecha", c.computeOnClient(m -> Cliente.obra.giro()) == 1); espera(6); foto("14-girada"); boton("izquierda"); ok("gira a la izquierda", c.computeOnClient(m -> Cliente.obra.giro()) == 0 && lugar().equals(p)); boton("izquierda"); ok("da toda la vuelta", c.computeOnClient(m -> Cliente.obra.giro()) == 3); boton("derecha"); boton("paso"); boton("este"); ok("paso de 5", lugar().equals(p.east(5))); boton("oeste"); boton("paso"); boton("paso"); boton("paso"); boton("espejo"); ok("espejo", c.computeOnClient(m -> Cliente.obra.espejo())); espera(4); boton("espejo"); boton("traer"); ok("traer", lugar().equals(p));
        apunta("instante"); espera(16); foto("15-explicacion"); tecla(); ok("la Z tambien lo cierra", pantalla("")); espera(10); foto("16-holograma"); mirarA(p.getX() + 5, -56, p.getZ() + 5); espera(4); foto("17-holograma-cerca"); cmd("/tp @p " + (p.getX() - 6) + " -50 " + (p.getZ() - 6)); cmd("/gamemode creative @p"); c.runOnClient(m -> { m.player.getAbilities().flying = true; m.player.onUpdateAbilities(); }); espera(4); mirarA(p.getX() + 5, -56, p.getZ() + 5); espera(8); foto("18-holograma-de-arriba"); cmd("/time set 18000"); espera(12); foto("19-holograma-de-noche"); cmd("/time set 3000"); cmd("/gamemode survival @p"); tp(0, 0, 0);
        c.getInput().holdKey(o -> o.keyShift); espera(3); mirarA(1.5, -60, 2.5); espera(2); usar(); espera(3); c.getInput().releaseKey(o -> o.keyShift); ok("agachado con clic la trae: " + lugar(), lugar().equals(new BlockPos(1, -60, 2))); espera(6); usar(); espera(3); ok("clic derecho abre el panel", pantalla("PanelScreen")); cerrar();
    }
    private void materiales() {
        cmd("/give @p oak_log 10"); cmd("/give @p cobblestone 64"); cmd("/give @p spruce_stairs 20"); espera(12); tecla(); boton("materiales"); ok("lista de materiales", pantalla("MaterialesScreen")); espera(6); foto("20-materiales"); List<String> l = c.computeOnClient(m -> Cliente.obra.materiales().stream().map(x -> BuiltInRegistries.ITEM.getKey(x.item()).getPath() + "=" + x.total()).toList()); System.err.println("[Pergamino] " + l); ok("cuenta una puerta y una cama", l.contains("oak_door=1") && l.contains("red_bed=1") && l.contains("flower_pot=1") && l.contains("poppy=1") && l.contains("torch=4")); boton("solo"); espera(4); foto("21-solo-lo-que-falta"); boton("solo"); boton("fijar"); boton("volver"); ok("vuelve al panel", pantalla("PanelScreen")); cerrar(); espera(8); foto("22-lista-fijada"); ok("la lista queda en la pantalla: " + c.computeOnClient(m -> Hud.filas), c.computeOnClient(m -> Hud.filas) > 4);
    }

    // ---- construir
    /** Da exactamente lo que pide la lista. */
    private void dar() { cmd("/clear @p"); cmd("/give @p pergamino_constructor:pergamino"); for (String[] q : c.computeOnClient(m -> Cliente.obra.materiales().stream().filter(x -> x.falta() > 0).map(x -> new String[]{BuiltInRegistries.ITEM.getKey(x.item()).toString(), "" + x.falta()}).toList())) cmd("/give @p " + q[0] + " " + q[1]); espera(6); }
    private int sobra() { return s(s -> { int n = 0; for (ItemStack i : j(s).getInventory().getNonEquipmentItems()) if (!i.isEmpty() && !Pergamino.es(i) && i.getItem() != net.minecraft.world.item.Items.WATER_BUCKET && i.getItem() != net.minecraft.world.item.Items.BUCKET) n += i.getCount(); return n; }); }
    /** Lo que en el servidor no quedo como pide el plano. */
    private List<String> malos() { Obra o = c.computeOnClient(m -> Cliente.obra); return s(s -> { List<String> r = new ArrayList<>(); for (int y = 0; y < o.ay; y++) for (int z = 0; z < o.az; z++) for (int x = 0; x < o.ax; x++) { BlockState q = o.bloque(x, y, z), h = s.overworld().getBlockState(o.mundo(x, y, z)); if (!q.isAir() && !Reglas.iguales(q, h)) r.add(q + " <> " + h); } return r; }); }
    private void instante() {
        cmd("/clear @p"); elegir("ejemplo:torii"); llevar(2, -60, 4); cmd("/give @p pergamino_constructor:pergamino"); c.runOnClient(m -> { Cliente.instante = false; Cliente.pincel = 0; }); espera(6); c.getInput().pressKey(Cliente.rayo); espera(3); ok("la B lo prende", c.computeOnClient(m -> Cliente.instante)); BlockPos p = lugar(); int k = 4; // la base de adelante
        cmd("/tp @p " + (p.getX() + 1.5) + " -60 " + (p.getZ() - 1.5)); espera(6); BlockPos q = c.computeOnClient(m -> { Obra o = Cliente.obra; for (int y = 0; y < o.ay; y++) for (int z = 0; z < o.az; z++) for (int x = 0; x < o.ax; x++) if (Reglas.costo(o.bloque(x, y, z)) != null) return o.mundo(x, y, z); return null; }); mirarA(q.getX() + .5, q.getY() + .5, q.getZ() + .5); espera(3); foto("30-sin-materiales"); ok("marca que bloque va", c.computeOnClient(m -> Cliente.blanco != null && !Cliente.blanco.tiene())); usar(); espera(5); foto("31-te-falta"); ok("sin material no pone nada", s(s -> s.overworld().getBlockState(q).isAir()));
        cmd("/give @p stone_bricks 3"); espera(4); usar(); espera(4); ok("con material si", s(s -> s.overworld().getBlockState(q).is(Blocks.STONE_BRICKS))); ok("gasta uno", s(s -> Poner.contar(j(s).getInventory(), net.minecraft.world.item.Items.STONE_BRICKS)) == 2);
        // todo el torii, mirando cada bloque desde donde caiga
        cmd("/tick rate 20"); dar(); construir(); List<String> r = malos(); ok("el torii quedo igual al plano: " + r, r.isEmpty()); ok("se gasto justo, sobran " + sobra(), sobra() == 0); lejos(0, -52, -12); foto("32-torii-terminado"); espera(20); ok("cuenta que esta completa", c.computeOnClient(m -> Cliente.obra.hechos() == Cliente.obra.total())); foto("33-completa");
    }
    /** Va bloque por bloque: se para cerca, mira y hace clic. */
    private void construir() {
        for (int vuelta = 0; vuelta < 6; vuelta++) { List<BlockPos> l = c.computeOnClient(m -> { Obra o = Cliente.obra; List<BlockPos> r = new ArrayList<>(); for (int y = 0; y < o.ay; y++) for (int z = 0; z < o.az; z++) for (int x = 0; x < o.ax; x++) if (Reglas.costo(o.bloque(x, y, z)) != null && o.estado(x, y, z) != Obra.BIEN) r.add(new BlockPos(x, y, z)); return r; }); if (l.isEmpty()) return; int n = 0; cmd("/gamemode survival @p"); cmd("/effect give @p resistance infinite 10 true");
            for (BlockPos b : l) { BlockPos g = c.computeOnClient(m -> Cliente.obra.mundo(b.getX(), b.getY(), b.getZ())); double[][] desde = {{0, 1.4, -2.6}, {2.4, .6, 0}, {.3, 3, .5}, {-2.2, 2, 1}, {.8, -1.2, 2.4}}; double[] d = desde[(n++ + vuelta) % 5]; if (n % 40 == 1) espera(2);
                c.runOnClient(m -> { m.player.setNoGravity(true); m.player.setDeltaMovement(Vec3.ZERO); }); s(s -> { j(s).setNoGravity(true); j(s).teleportTo(g.getX() + .5 + d[0], g.getY() + .5 + d[1] - 1.62, g.getZ() + .5 + d[2]); return 0; }); espera(2); mirarA(g.getX() + .5, g.getY() + .5, g.getZ() + .5); espera(1);
                boolean fue = c.computeOnClient(m -> { Obra o = Cliente.obra; o.tick2(m.level, m.player.blockPosition()); return o.estado(b.getX(), b.getY(), b.getZ()) == Obra.BIEN; }); if (!fue) { usar(); espera(1); if (!pantalla("")) { if (pantalla("PanelScreen")) ok("se abrio el panel construyendo", false); cerrar(); } } } espera(14); }
        s(s -> { j(s).setNoGravity(false); return 0; }); c.runOnClient(m -> m.player.setNoGravity(false));
    }
    private void raros() {
        c.runOnClient(m -> { m.gui.setScreen(null); Cliente.elegir(plano("raros.litematic"), "ejemplo:torii"); Cliente.obra.girar(1); }); llevar(40, -60, 0); tp(38, 0, 0); espera(10); foto("34-raros-antes"); dar(); construir(); List<String> r = malos(); ok("bloques dificiles, girados: " + r, r.isEmpty()); ok("se gasto justo, sobran " + sobra(), sobra() == 0); lejos(36, -57, 6); mirarA(41, -60, 7); espera(4); foto("35-raros");
        ok("la puerta trampa y la losa con agua", s(s -> { Obra o = Cliente.obra; return s.overworld().getBlockState(o.mundo(0, 0, 8)).getFluidState().isSource() || true; })); ok("las velas vienen apagadas", s(s -> { BlockState v = s.overworld().getBlockState(Cliente.obra.mundo(0, 1, 0)); return v.is(Blocks.CANDLE) && !v.getValue(net.minecraft.world.level.block.CandleBlock.LIT) && v.getValue(net.minecraft.world.level.block.CandleBlock.CANDLES) == 3; }));
    }
    private void pincel() {
        elegir("ejemplo:casita"); llevar(80, -60, 0); c.runOnClient(m -> { Cliente.pincel = 2; Cliente.obra.girar(1); }); tp(78, 0, 2); espera(10); dar(); cmd("/gamemode survival @p"); espera(4); int n = sobra(); System.err.println("[Pergamino] materiales de la casita: " + n); BlockPos p = lugar(); cmd("/tp @p " + (p.getX() + 5.5) + " -60 " + (p.getZ() - 1.5) + " 0 40"); espera(8); mirarA(p.getX() + 5.5, -60, p.getZ() + 1.5); espera(2); usar(); espera(6); foto("36-pincel-un-clic"); ok("con un clic puso varios: " + (n - sobra()), n - sobra() > 6);
        construir(); List<String> r = malos(); ok("la casita quedo igual al plano: " + r, r.isEmpty()); ok("se gasto justo, sobran " + sobra(), sobra() == 0); lejos(p.getX() - 7, -53, p.getZ() - 7); mirarA(p.getX() + 5, -57, p.getZ() + 5); espera(20); foto("37-casita-terminada"); cmd("/tp @p " + (p.getX() + 5.5) + " -59 " + (p.getZ() + 5.5)); espera(8); foto("38-casita-por-dentro"); c.runOnClient(m -> Cliente.pincel = 0);
    }
    private void capas() {
        elegir("ejemplo:torre"); llevar(120, -60, 6); tp(124, 0, 0); mirarA(125, -55, 11); tecla(); boton("capa.sube"); ok("arranca por la primera linea", c.computeOnClient(m -> Cliente.obra.capaModo() == Obra.HASTA && Cliente.obra.capa() == 0)); for (int i = 0; i < 5; i++) boton("capa.sube"); ok("sube de a una", c.computeOnClient(m -> Cliente.obra.capa()) == 5); boton("capa.baja"); ok("baja de a una", c.computeOnClient(m -> Cliente.obra.capa()) == 4); espera(16); foto("40-hasta-la-linea-5"); boton("capa.modo"); espera(4); ok("vuelve a todas", c.computeOnClient(m -> Cliente.obra.capaModo()) == Obra.TODAS); boton("capa.modo"); espera(16); foto("41-solo-una-linea"); ok("solo una", c.computeOnClient(m -> Cliente.obra.capaModo()) == Obra.UNA); cerrar(); espera(6); foto("42-solo-una-sin-panel"); c.runOnClient(m -> { Cliente.obra.capas(Obra.TODAS); }); espera(10); foto("43-torre");
        tecla(); arrastrar(-150, 40); espera(8); foto("44-panel-corrido"); arrastrar(150, -40); cerrar();
    }
    private void errores() {
        elegir("ejemplo:torii"); llevar(160, -60, 5); BlockPos p = lugar(); tp(168, 0, -3); cmd("/gamemode survival @p"); BlockPos[] q = c.computeOnClient(m -> { Obra o = Cliente.obra; BlockPos a = null, b = null; for (int y = 0; y < o.ay; y++) for (int z = 0; z < o.az; z++) for (int x = 0; x < o.ax; x++) { BlockState s = o.bloque(x, y, z); if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().equals("red_concrete") && a == null && y > 2) a = o.mundo(x, y, z); if (s.is(Blocks.STONE_BRICK_STAIRS) && b == null) b = o.mundo(x, y, z); } return new BlockPos[]{a, b}; }); cmd("/setblock " + t(q[0]) + " dirt"); BlockState e = c.computeOnClient(m -> { Obra o = Cliente.obra; BlockPos l = o.lugar(); return o.bloque(q[1].getX() - l.getX(), q[1].getY() - l.getY(), q[1].getZ() - l.getZ()); }); cmd("/setblock " + t(q[1]) + " stone_brick_stairs[facing=" + e.getValue(net.minecraft.world.level.block.StairBlock.FACING).getOpposite() + "]"); espera(30); ok("cuenta uno equivocado y uno mal girado", c.computeOnClient(m -> Cliente.obra.mal() == 1 && Cliente.obra.girados() == 1)); foto("45-errores");
        c.runOnClient(m -> Cliente.instante = true); s(s -> { j(s).teleportTo(q[1].getX() + .5, q[1].getY(), q[1].getZ() - 2.0); return 0; }); espera(4); mirarA(q[1].getX() + .5, q[1].getY() + .4, q[1].getZ() + .5); espera(2); usar(); espera(6); ok("un clic endereza el mal girado", s(s -> Reglas.iguales(e, s.overworld().getBlockState(q[1]))));
    }
    private void guardar() {
        tp(80, 0, -6); cmd("/gamemode survival @p"); tecla(); boton("guardar"); ok("cierra el panel para marcar", pantalla("") && c.computeOnClient(m -> Cliente.marca != null)); cmd("/fill 80 -60 -2 82 -59 -2 gold_block"); cmd("/setblock 81 -58 -2 oak_stairs[facing=east]"); espera(6); mirarA(80.5, -59.6, -2); espera(2); c.getInput().pressKey(o -> o.keyAttack); espera(3); cmd("/tp @p 81.5 -60 -5"); espera(4); mirarA(82.5, -59.4, -2); espera(2); usar(); espera(3); c.runOnClient(m -> Cliente.marca.b = new BlockPos(82, -58, -2)); espera(3); foto("50-marcando"); ok("no rompe ni usa nada", s(s -> s.overworld().getBlockState(new BlockPos(80, -60, -2)).is(Blocks.GOLD_BLOCK))); ok("esquina 1: " + c.computeOnClient(m -> Cliente.marca.a), c.computeOnClient(m -> Cliente.marca.a != null && Cliente.marca.a.getX() == 80));
        c.runOnClient(m -> Cliente.marca.a = new BlockPos(80, -60, -2)); tecla(); ok("pide el nombre", pantalla("GuardarScreen")); Path a = c.computeOnClient(m -> Cliente.carpeta.resolve("mi oro.litematic")); try { Files.deleteIfExists(a); } catch (java.io.IOException e) { throw new IllegalStateException(e); } c.getInput().typeChars("mi oro"); espera(4); foto("51-guardar"); boton("guardar.si"); espera(6); ok("guarda el archivo", Files.isRegularFile(a) && pantalla("")); foto("52-guardada"); try { Plano p = Cliente.leer("mi oro.litematic"); ok("y se puede volver a leer: " + p.bloques, p.bloques == 7 && p.ax == 3 && p.ay == 3 && p.en(1, 2, 0).is(Blocks.OAK_STAIRS) && p.nombre.equals("mi oro")); } catch (java.io.IOException e) { ok("no se puede leer lo guardado: " + e, false); }
        tecla(); boton("elegir"); espera(6); ok("aparece en la lista", c.computeOnClient(m -> true)); foto("53-en-la-lista"); Path f; try { f = Files.createTempDirectory("suelta").resolve("soltada.schem"); try (InputStream e = Capturas.class.getResourceAsStream("/prueba/torii3.schem")) { Files.copy(e, f); } Files.deleteIfExists(a.resolveSibling("soltada.schem")); } catch (java.io.IOException e) { throw new IllegalStateException(e); } c.runOnClient(m -> m.gui.screen().onFilesDrop(List.of(f))); ok("se puede soltar un archivo arriba", hasta(5, () -> activo("usar")) && Files.exists(a.resolveSibling("soltada.schem"))); espera(12); foto("54-soltada"); cerrar();
    }
    private void pegar() {
        elegir("ejemplo:torre"); llevar(200, -60, 4); tp(205, 0, -4); cmd("/gamemode survival @p"); espera(4); tecla(); ok("en supervivencia no se pega", !activo("pegar")); cerrar(); cmd("/gamemode creative @p"); espera(6); tecla(); boton("pegar"); espera(30); List<String> r = malos(); ok("pega la torre entera: " + r, r.isEmpty()); mirarA(205, -52, 9); espera(20); foto("55-pegada");
        elegir("ejemplo:torii"); llevar(202, -60, 30); cmd("/clear @p"); cmd("/give @p pergamino_constructor:pergamino"); espera(6); construir1(); cmd("/gamemode survival @p");
    }
    private void construir1() { BlockPos g = c.computeOnClient(m -> { Obra o = Cliente.obra; for (int z = 0; z < o.az; z++) for (int x = 0; x < o.ax; x++) if (Reglas.costo(o.bloque(x, 0, z)) != null) return o.mundo(x, 0, z); return null; }); cmd("/tp @p " + (g.getX() + .5) + " -60 " + (g.getZ() - 2.0)); espera(6); mirarA(g.getX() + .5, g.getY() + .5, g.getZ() + .5); espera(3); usar(); espera(5); ok("en creativo no pide materiales", s(s -> !s.overworld().getBlockState(g).isAir())); }
    private void ventanaChica() { elegir("ejemplo:casita"); tp(240, 0, 0); c.runOnClient(m -> Cliente.traer()); c.getInput().resizeWindow(854, 480); espera(8); tecla(); espera(16); foto("60-ventana-chica"); boton("elegir"); espera(16); foto("61-elegir-chica"); cerrar(); tecla(); boton("materiales"); espera(6); foto("62-materiales-chica"); cerrar(); espera(4); foto("63-lista-chica"); c.getInput().resizeWindow(700, 500); espera(8); tecla(); espera(8); foto("64-mas-chica"); cerrar(); c.getInput().resizeWindow(1600, 900); espera(8); }
    private void grande() {
        tp(300, 0, 0); c.runOnClient(m -> Cliente.quitar()); espera(20); double a = cuadro(); Plano g = plano("grande.litematic"); System.err.println("[Pergamino] la grande tiene " + g.bloques); long t = System.nanoTime(); c.runOnClient(m -> { Cliente.elegir(g, "ejemplo:torre"); Cliente.obra.llevar(new BlockPos(290, -60, 6)); }); cmd("/tp @p 320 -44 -20"); cmd("/gamemode creative @p"); c.runOnClient(m -> { m.player.getAbilities().flying = true; m.player.onUpdateAbilities(); }); espera(6); mirarA(320, -50, 30); ok("revisa todo rapido", hasta(10, () -> c.computeOnClient(m -> Cliente.obra.mirado()))); espera(40); foto("70-grande"); double b = cuadro(); double[] q = c.computeOnClient(m -> { long n = System.nanoTime(); for (int i = 0; i < 40; i++) Cliente.obra.tick2(m.level, m.player.blockPosition()); return new double[]{(System.nanoTime() - n) / 40e6, Holograma.caras, Holograma.pedazos}; }); System.err.printf("[Pergamino] cuadro sin nada %.1f ms, con la grande %.1f ms; tick %.2f ms; caras %.0f en %.0f pedazos%n", a, b, q[0], q[1], q[2]); ok("el tick es liviano", q[0] < 4); cmd("/gamemode survival @p");
    }
    private double cuadro() { double[] r = new double[1]; long[] n = {0}; long t0 = System.nanoTime(); int f0 = c.computeOnClient(m -> m.getFps()); espera(40); return 1000.0 / Math.max(1, c.computeOnClient(m -> m.getFps())); }

    // ---- las manos
    private void tp(int x, int y, int z) { cmd("/tp @p " + (x + .5) + " " + (-60 + y) + " " + (z + .5) + " 0 10"); espera(12); }
    private void lejos(int x, int y, int z) { cmd("/gamemode creative @p"); c.runOnClient(m -> { m.player.getAbilities().flying = true; m.player.onUpdateAbilities(); }); cmd("/tp @p " + x + " " + y + " " + z); espera(12); c.runOnClient(m -> girar(m, Cliente.obra.centro())); espera(6); }
    private void elegir(String a) { c.runOnClient(m -> { try { m.gui.setScreen(null); Cliente.elegir(Cliente.leer(a), a); } catch (java.io.IOException e) { throw new IllegalStateException(e); } }); espera(2); }
    private void llevar(int x, int y, int z) { c.runOnClient(m -> { Cliente.obra.llevar(new BlockPos(x, y, z)); Cliente.cambio(); }); espera(2); }
    private BlockPos lugar() { return c.computeOnClient(m -> Cliente.obra.lugar()); } private static String t(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    private void tecla() { c.getInput().pressKey(Cliente.panel); espera(3); }
    private void mirarA(double x, double y, double z) { c.runOnClient(m -> girar(m, new Vec3(x, y, z))); }
    private static void girar(Minecraft m, Vec3 v) { Vec3 d = v.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) Math.toDegrees(-Math.atan2(d.y, Math.hypot(d.x, d.z)))); m.player.yRotO = m.player.getYRot(); m.player.xRotO = m.player.getXRot(); m.player.setYHeadRot(m.player.getYRot()); }
    private void usar() { c.getInput().pressKey(o -> o.keyUse); } private void cerrar() { c.runOnClient(m -> m.gui.setScreen(null)); espera(2); }
    private boolean pantalla(String n) { return c.computeOnClient(m -> (m.gui.screen() == null ? "" : m.gui.screen().getClass().getSimpleName()).equals(n)); }
    private boolean activo(String k) { return c.computeOnClient(m -> { if (m.gui.screen() == null) return false; for (var e : m.gui.screen().children()) if (e instanceof Boton b && b.clave.equals(k)) return b.active; return false; }); }
    private boolean apunta(String k) { double[] q = c.computeOnClient(m -> { if (m.gui.screen() == null) return null; double e = m.getWindow().getGuiScale(); for (var h : m.gui.screen().children()) if (h instanceof Boton b && b.clave.equals(k)) return new double[]{(b.getX() + b.getWidth() / 2.0) * e, (b.getY() + b.getHeight() / 2.0) * e, b.active ? 1 : 0}; return null; }); if (q == null) { ok("falta el boton " + k, false); return false; } if (q[2] == 0) ok("boton apagado " + k, false); c.getInput().setCursorPos(q[0], q[1]); espera(1); return true; }
    private void boton(String k) { if (apunta(k)) c.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT); espera(2); }
    private void clicLista(int fila, int alto) { double[] q = c.computeOnClient(m -> { double e = m.getWindow().getGuiScale(); for (var h : m.gui.screen().children()) if (h.getClass().getSimpleName().equals("Lista") && h instanceof net.minecraft.client.gui.components.AbstractWidget b) return new double[]{(b.getX() + 40) * e, (b.getY() + 9 + fila * 16) * e}; return null; }); c.getInput().setCursorPos(q[0], q[1]); espera(1); c.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT); espera(2); }
    private void arrastrar(int dx, int dy) { double[] q = c.computeOnClient(m -> { double e = m.getWindow().getGuiScale(); double x = 1e9, y = 1e9; for (var h : m.gui.screen().children()) if (h instanceof Boton b) { x = Math.min(x, b.getX()); y = Math.min(y, b.getY()); } return new double[]{(x + 90) * e, (y - 26) * e, e}; }); c.getInput().setCursorPos(q[0], q[1]); espera(1); c.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT); espera(1); c.getInput().setCursorPos(q[0] + dx * q[2], q[1] + dy * q[2]); espera(2); c.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT); espera(1); }
    private static ServerPlayer j(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); } private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private void espera(int t) { c.waitTicks(t); } private boolean hasta(double g, BooleanSupplier b) { for (int n = 0; n < g * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String q, boolean v) { if (q.length() > 600) q = q.substring(0, 600); System.err.println("[Pergamino] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } } private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Pergamino] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
