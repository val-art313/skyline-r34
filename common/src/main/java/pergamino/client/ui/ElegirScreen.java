package pergamino.client.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import pergamino.client.Cliente;
import pergamino.core.Lector;
import pergamino.core.Plano;

/** Elegir el archivo de la construccion, con la maqueta al costado. Los archivos se pueden soltar arriba de la ventana. */
public final class ElegirScreen extends Morado {
    private record Archivo(String ruta, String nombre, String tipo) { }
    private static final String[] EJEMPLOS = {"casita", "torii", "torre"}; private static String elegido = "", busca = "";
    private final List<Archivo> todos = new ArrayList<>(), ve = new ArrayList<>(); private Lista lista; private EditBox caja; private Plano plano; private String falla = ""; private int pedido, dx, dw; private double va;
    public ElegirScreen() { super("elegir.titulo"); buscarArchivos(); if (elegido.isEmpty() && Cliente.obra != null) elegido = Cliente.obra.archivo; if (!elegido.isEmpty()) ver(elegido); }

    private void buscarArchivos() {
        todos.clear(); Path c = Cliente.carpeta; try (Stream<Path> s = Files.walk(c, 6)) { s.filter(p -> Files.isRegularFile(p) && Lector.sirve(p.getFileName().toString())).sorted().limit(5000).forEach(p -> { String r = c.relativize(p).toString().replace('\\', '/'); int k = r.lastIndexOf('.'); todos.add(new Archivo(r, r.substring(0, k), r.substring(k + 1).toLowerCase(Locale.ROOT))); }); } catch (IOException | java.io.UncheckedIOException e) { Cliente.LOG.warn("No se pudo leer la carpeta schematics", e); }
        for (String e : EJEMPLOS) todos.add(new Archivo("ejemplo:" + e, t("ejemplo." + e).getString(), "")); filtrar();
    }
    private void filtrar() { ve.clear(); String q = busca.toLowerCase(Locale.ROOT).trim(); for (Archivo a : todos) if (q.isEmpty() || a.nombre.toLowerCase(Locale.ROOT).contains(q)) ve.add(a); if (lista != null) lista.cuantas = ve.size(); }
    private void ver(String ruta) {
        elegido = ruta; plano = null; falla = ""; int n = ++pedido; CompletableFuture.supplyAsync(() -> { try { return (Object) Cliente.leer(ruta); } catch (Lector.Falla e) { return e.clave; } catch (IOException | RuntimeException e) { Cliente.LOG.warn("No se pudo abrir {}", ruta, e); return "roto"; } catch (OutOfMemoryError e) { return "grande"; } }).thenAcceptAsync(r -> { if (n != pedido) return; if (r instanceof Plano p) plano = p; else falla = (String) r; }, net.minecraft.client.Minecraft.getInstance());
    }
    @Override protected void init() {
        medir(416, 226); int lw = Math.min(214, w - 160), x0 = x + 8, y0 = y + 26; dx = x0 + lw + 8; dw = x + w - 8 - dx; caja = new EditBox(font, x0, y0, lw, 16, t("buscar")); caja.setMaxLength(60); caja.setHint(t("buscar")); caja.setValue(busca); caja.setResponder(s -> { busca = s; if (lista != null) lista.va(0); filtrar(); }); addRenderableWidget(caja);
        lista = addRenderableWidget(new Lista(x0, y0 + 20, lw, h - 26 - 20 - 30, 16, this::fila, (i, doble) -> { Archivo a = ve.get(i); if (!a.ruta.equals(elegido) || plano == null && !falla.isEmpty()) ver(a.ruta); else if (doble) usar(); })); lista.cuantas = ve.size(); lista.va(va);
        int b = y + h - 26, m = (lw - 4) / 2; addRenderableWidget(new Boton("carpeta", x0, b, m, 18, CARPETA, false, ElegirScreen::abrirCarpeta)); addRenderableWidget(new Boton("actualizar", x0 + m + 4, b, m, 18, DER, false, this::buscarArchivos));
        addRenderableWidget(new Boton("usar", dx, b, dw - 56, 18, CUBO, false, this::usar).sirve(() -> plano != null)); addRenderableWidget(new Boton("volver", dx + dw - 52, b, 52, 18, -1, false, () -> minecraft.gui.setScreen(new PanelScreen())));
    }
    private void fila(GuiGraphicsExtractor g, int i, int x, int y, int w, int h, boolean sobre) {
        Archivo a = ve.get(i); boolean es = a.ruta.equals(elegido); if (es || sobre) g.fill(x, y, x + w, y + h, es ? 0xB08A4CE0 : 0x50B57BFF); icono(g, a.tipo.isEmpty() ? CUBO : LISTA, x + 2, y + 2, 12); String e = a.tipo.isEmpty() ? t("ejemplo").getString() : a.tipo; int n = font.width(e); g.text(font, corto(a.nombre, w - n - 26), x + 17, y + 4, es ? 0xFFFFFFFF : BLANCO, false); g.text(font, e, x + w - n - 4, y + 4, APAGADO, false);
    }
    @Override void fondo(GuiGraphicsExtractor g) {
        super.fondo(g); va = lista == null ? 0 : lista.va(); int y0 = y + 26, alto = Math.min(dw, h - 26 - 30 - 46); hueco(g, dx, y0, dw, alto); int b = y0 + alto + 4;
        if (plano != null) { PanelScreen.maqueta(g, plano, System.currentTimeMillis() % 20000 / 20000F * (float) Math.PI * 2, 0, plano.ay, dx + 1, y0 + 1, dw - 2, alto - 2); g.text(font, corto(plano.nombre, dw), dx, b, BLANCO, true); g.text(font, corto(plano.ax + " x " + plano.ay + " x " + plano.az + (plano.autor.isBlank() ? "" : "  -  " + plano.autor), dw), dx, b + 11, LILA, false); g.text(font, corto(t("bloques", miles(plano.bloques)).getString(), dw), dx, b + 22, LILA, false); if (!plano.desconocidos.isEmpty()) g.text(font, corto(t("desconocidos", plano.desconocidos.size()).getString(), dw), dx, b + 33, AMARILLO, false); }
        else { String s = !falla.isEmpty() ? "falla." + falla : elegido.isEmpty() ? "elegir.ayuda" : "abriendo"; int j = y0 + 14; for (var l : font.split(t(s), dw - 12)) { g.text(font, l, dx + 6, j, falla.isEmpty() ? LILA : ROJO, false); j += 11; } }
    }
    private void usar() { if (plano == null) return; Cliente.elegir(plano, elegido); minecraft.gui.setScreen(new PanelScreen()); }
    @Override public void onClose() { minecraft.gui.setScreen(new PanelScreen()); }
    private static void abrirCarpeta() { String c = Cliente.carpeta.toAbsolutePath().toString(), o = System.getProperty("os.name", "").toLowerCase(Locale.ROOT); try { new ProcessBuilder(o.contains("win") ? "explorer" : o.contains("mac") ? "open" : "xdg-open", c).start(); } catch (IOException e) { Cliente.LOG.warn("No se pudo abrir la carpeta {}", c, e); } }
    /** Archivos soltados sobre la ventana: se copian a la carpeta sin pisar los que ya estan. */
    @Override public void onFilesDrop(List<Path> l) {
        String u = null; for (Path p : l) { String n = p.getFileName().toString(); if (!Lector.sirve(n) || !Files.isRegularFile(p)) continue; Path a = Cliente.carpeta.resolve(n); for (int k = 2; Files.exists(a); k++) { int i = n.lastIndexOf('.'); a = Cliente.carpeta.resolve(n.substring(0, i) + "-" + k + n.substring(i)); } try { Files.copy(p, a, StandardCopyOption.COPY_ATTRIBUTES); u = a.getFileName().toString(); } catch (IOException e) { Cliente.LOG.warn("No se pudo copiar {}", p, e); } } busca = ""; caja.setValue(""); buscarArchivos(); if (u != null) ver(u); else { plano = null; falla = "formato"; }
    }
}
