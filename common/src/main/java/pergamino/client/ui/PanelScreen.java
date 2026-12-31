package pergamino.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import pergamino.client.Cliente;
import pergamino.client.Obra;
import pergamino.client.Vista;

/** El panel de control: elegir la construccion, moverla, girarla, las capas y todo lo demas. */
public final class PanelScreen extends Morado {
    private static final int VISTA = 112, CELDA = 46, ALTO = 34; private int mx, dx, sinVista;
    public PanelScreen() { super("titulo"); }

    @Override protected void init() {
        boolean ancho = width >= 420; medir(ancho ? 416 : 416 - VISTA - 8, 226); sinVista = ancho ? 0 : 1; int x0 = x + 8; mx = ancho ? x0 + VISTA + 8 : x0; dx = mx + CELDA * 3 + 4 + 8; int d = x + w - 8 - dx, y0 = y + 26; boolean[] hay = {Cliente.obra != null};
        // elegir la construccion
        if (ancho) boton("elegir", x0, y + h - 44, VISTA, 18, CARPETA, () -> minecraft.gui.setScreen(new ElegirScreen()));
        // los ocho botones de posicion, como una rosa de los vientos
        grande("izquierda", 0, 0, IZQ, () -> girar(-1)); grande("norte", 1, 0, NORTE, () -> mover(0, 0, -1)); grande("derecha", 2, 0, DER, () -> girar(1));
        grande("oeste", 0, 1, OESTE, () -> mover(-1, 0, 0)); grande("este", 2, 1, ESTE, () -> mover(1, 0, 0));
        grande("bajar", 0, 2, BAJA, () -> mover(0, -1, 0)); grande("sur", 1, 2, SUR, () -> mover(0, 0, 1)); grande("subir", 2, 2, SUBE, () -> mover(0, 1, 0));
        addRenderableWidget(new Boton("paso", mx + CELDA + 2, y0 + 11 + ALTO + 2, CELDA, ALTO, -1, false, () -> { int i = 0; while (i < Cliente.PASOS.length && Cliente.PASOS[i] != Cliente.paso) i++; Cliente.paso = Cliente.PASOS[(i + 1) % Cliente.PASOS.length]; Cliente.guardarAjustes(); }).texto(() -> t("paso.n", Cliente.paso)));
        // las capas
        int yc = y0 + 11 + (ALTO + 2) * 3 + 14; addRenderableWidget(new Boton("capa.baja", mx, yc, 20, 18, BAJA, false, () -> capa(-1)).texto(Component::empty).sirve(() -> Cliente.obra != null)); addRenderableWidget(new Boton("capa.sube", mx + CELDA * 3 + 4 - 20, yc, 20, 18, SUBE, false, () -> capa(1)).texto(Component::empty).sirve(() -> Cliente.obra != null));
        addRenderableWidget(new Boton("capa.modo", mx + 22, yc, CELDA * 3 + 4 - 44, 18, -1, false, () -> { Obra o = Cliente.obra; o.capas((o.capaModo() + 1) % 3); Cliente.guardarObra(); }).texto(() -> { Obra o = Cliente.obra; return o == null || o.capaModo() == Obra.TODAS ? t("capa.todas") : t(o.capaModo() == Obra.UNA ? "capa.una" : "capa.hasta", o.capa() + 1, o.ay); }).prendido(() -> Cliente.obra != null && Cliente.obra.capaModo() != Obra.TODAS).sirve(() -> Cliente.obra != null));
        int m = (CELDA * 3 + 2) / 2; addRenderableWidget(new Boton("traer", mx, yc + 21, m, 18, TRAER, false, Cliente::traer).sirve(() -> Cliente.obra != null)); addRenderableWidget(new Boton("espejo", mx + m + 2, yc + 21, m, 18, ESPEJO, false, () -> { Cliente.obra.espejar(); Cliente.cambio(); }).prendido(() -> Cliente.obra != null && Cliente.obra.espejo()).sirve(() -> Cliente.obra != null));
        // la columna de la derecha
        int k = 0, p = 21, a = 19; if (!ancho) addRenderableWidget(new Boton("elegir", dx, y0 + p * k++, d, a, CARPETA, false, () -> minecraft.gui.setScreen(new ElegirScreen())));
        addRenderableWidget(new Boton("materiales", dx, y0 + p * k++, d, a, LISTA, false, () -> minecraft.gui.setScreen(new MaterialesScreen())).sirve(() -> Cliente.obra != null));
        addRenderableWidget(new Boton("fijar", dx, y0 + p * k++, d, a, PIN, false, () -> { Cliente.fijada = !Cliente.fijada; Cliente.guardarAjustes(); }).texto(() -> t("fijar.es", siNo(Cliente.fijada))).prendido(() -> Cliente.fijada));
        addRenderableWidget(new Boton("instante", dx, y0 + p * k++, d, a, RAYO, false, () -> { Cliente.instante = !Cliente.instante; Cliente.guardarAjustes(); }).texto(() -> t("instante.es", siNo(Cliente.instante))).prendido(() -> Cliente.instante));
        addRenderableWidget(new Boton("pincel", dx, y0 + p * k++, d, a, PINCEL, false, () -> { Cliente.pincel = (Cliente.pincel + 1) % 3; Cliente.guardarAjustes(); }).texto(() -> t("pincel.es", Cliente.pincel * 2 + 1)).prendido(() -> Cliente.pincel > 0));
        int u = (d - 2) * 2 / 5 + 3; addRenderableWidget(new Boton("alfa", dx, y0 + p * k, u, a, OJO, false, () -> { int i = 0; while (i < Cliente.ALFAS.length && Cliente.ALFAS[i] != Cliente.alfa) i++; Cliente.alfa = Cliente.ALFAS[(i + 1) % Cliente.ALFAS.length]; Cliente.guardarAjustes(); }).texto(() -> Component.literal(Cliente.alfa + "%")));
        addRenderableWidget(new Boton("errores", dx + u + 2, y0 + p * k++, d - u - 2, a, BUSCAR, false, () -> { Cliente.errores = !Cliente.errores; Cliente.guardarAjustes(); }).prendido(() -> Cliente.errores));
        addRenderableWidget(new Boton("guardar", dx, y0 + p * k++, d, a, GUARDAR, false, () -> { Cliente.marca = new Cliente.Marca(); minecraft.gui.setScreen(null); }));
        addRenderableWidget(new Boton("pegar", dx, y0 + p * k++, d, a, CUBO, false, () -> { Cliente.pegar(); minecraft.gui.setScreen(null); }).sirve(() -> Cliente.obra != null && minecraft.player != null && minecraft.player.isCreative()));
        if (k < 9) addRenderableWidget(new Boton("quitar", dx, y0 + p * k++, d, a, QUITAR, false, Cliente::quitar).sirve(() -> Cliente.obra != null));
    }
    private static Component siNo(boolean b) { return t(b ? "si" : "no"); }
    private void boton(String k, int x, int y, int w, int h, int i, Runnable r) { addRenderableWidget(new Boton(k, x, y, w, h, i, false, r)); }
    private void grande(String k, int c, int f, int i, Runnable r) { addRenderableWidget(new Boton(k, mx + c * (CELDA + 2), y + 26 + 11 + f * (ALTO + 2), CELDA, ALTO, i, true, r).sirve(() -> Cliente.obra != null)); }
    private static void mover(int x, int y, int z) { int p = Cliente.paso; Cliente.obra.mover(x * p, y * p, z * p); Cliente.cambio(); }
    private static void girar(int g) { Cliente.obra.girar(g); Cliente.cambio(); }
    private static void capa(int d) { Obra o = Cliente.obra; if (o.capaModo() == Obra.TODAS) o.capa(d > 0 ? 0 : o.ay - 1); else o.capa(o.capa() + d); Cliente.guardarObra(); }

    @Override void fondo(GuiGraphicsExtractor g) {
        super.fondo(g); Obra o = Cliente.obra; int y0 = y + 26; g.text(font, t("mover"), mx + 1, y0, LILA, true); g.text(font, t("capas"), mx + 1, y0 + 11 + (ALTO + 2) * 3 + 3, LILA, true); String z = t("tecla", Cliente.panel.getTranslatedKeyMessage(), Cliente.rayo.getTranslatedKeyMessage()).getString(); g.text(font, z, x + w - 8 - font.width(z), y + 6, 0xFFCFB2F5, false);
        // un puntito en el boton para donde esta mirando el jugador
        if (sinVista == 1) { if (o != null) g.text(font, corto(o.plano.nombre + "  " + porcentaje(o), w - 16), x + 8, y + h - 14, BLANCO, true); return; }
        int a = x + 8, alto = h - 26 - 48 - 41; hueco(g, a, y0, VISTA, alto); if (o == null) { int j = y0 + alto / 2 - 14; icono(g, CUBO, a + VISTA / 2 - 14, j - 20, 28); for (var l : font.split(t("vacio"), VISTA - 10)) { g.text(font, l, a + (VISTA - font.width(l)) / 2, j + 14, LILA, true); j += 10; } return; }
        maqueta(g, o.plano, o.giro() * -(float) Math.PI / 2 + System.currentTimeMillis() % 24000 / 24000F * (float) Math.PI * 2, o.capaModo() == Obra.UNA ? o.capa() : 0, o.capaModo() == Obra.TODAS ? o.ay : o.capa() + 1, a + 1, y0 + 1, VISTA - 2, alto - 2);
        int b = y0 + alto + 4; g.text(font, corto(o.plano.nombre, VISTA), a, b, BLANCO, true); g.text(font, corto(o.ax + " x " + o.ay + " x " + o.az, VISTA), a, b + 11, LILA, false); barra(g, a, b + 23, VISTA, 9, o.total() == 0 ? 0 : (float) o.hechos() / o.total()); String p = porcentaje(o); g.text(font, p, a + (VISTA - font.width(p)) / 2, b + 24, 0xFFFFFFFF, true);
        int f = y + h - 22; String l = t("lugar", o.lugar().getX(), o.lugar().getY(), o.lugar().getZ()).getString(); g.text(font, corto(l, VISTA), a, f, 0xFFCFB2F5, false); if (o.mal() + o.girados() > 0) g.text(font, corto(t("malos", o.mal() + o.girados()).getString(), VISTA), a, f + 10, ROJO, false);
    }
    static String porcentaje(Obra o) { return o.total() == 0 ? "0%" : (int) (o.hechos() * 100L / o.total()) + "%"; }
    static void maqueta(GuiGraphicsExtractor g, pergamino.core.Plano p, float angulo, int desde, int hasta, int x, int y, int w, int h) { Identifier i = Vista.pedir(p, angulo, desde, hasta); if (i == null) return; int l = Math.min(w, h), a = x + (w - l) / 2, b = y + (h - l) / 2; g.blit(i, a, b, a + l, b + l, 0, 1, 0, 1); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g); if (minecraft.player == null || Cliente.obra == null) return; Direction d = minecraft.player.getDirection(); int c = d == Direction.WEST ? 0 : d == Direction.EAST ? 2 : 1, f = d == Direction.NORTH ? 0 : d == Direction.SOUTH ? 2 : 1, a = mx + c * (CELDA + 2) + CELDA - 7, b = y + 26 + 11 + f * (ALTO + 2) + 3; g.fill(a, b + 1, a + 4, b + 3, AMARILLO); g.fill(a + 1, b, a + 3, b + 4, AMARILLO);
    }
}
