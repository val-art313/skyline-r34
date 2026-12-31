package pergamino.client.ui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import pergamino.client.Cliente;
import pergamino.client.Obra;

/** Todo lo que hace falta para la construccion, y cuanto se tiene encima. */
public final class MaterialesScreen extends Morado {
    private static boolean soloFalta; private List<Obra.Material> ve = List.of(); private Lista lista; private double va;
    public MaterialesScreen() { super("materiales.titulo"); }
    @Override protected void init() {
        medir(380, 226); int x0 = x + 8, y0 = y + 26, b = y + h - 26, a = (w - 16 - 8) / 3; lista = addRenderableWidget(new Lista(x0, y0 + 24, w - 16, h - 26 - 24 - 31, 20, this::fila, null)); actualizar(); lista.va(va);
        addRenderableWidget(new Boton("solo", x0, b, a, 18, OJO, false, () -> { soloFalta = !soloFalta; lista.va(0); actualizar(); }).prendido(() -> soloFalta)); addRenderableWidget(new Boton("fijar", x0 + a + 4, b, a, 18, PIN, false, () -> { Cliente.fijada = !Cliente.fijada; Cliente.guardarAjustes(); }).texto(() -> t("fijar.es", t(Cliente.fijada ? "si" : "no"))).prendido(() -> Cliente.fijada)); addRenderableWidget(new Boton("volver", x0 + (a + 4) * 2, b, w - 16 - (a + 4) * 2, 18, -1, false, this::onClose));
    }
    private void actualizar() { List<Obra.Material> l = Cliente.materiales(); ve = soloFalta ? l.stream().filter(m -> m.falta() > 0).toList() : l; if (lista != null) lista.cuantas = ve.size(); }
    @Override public void onClose() { minecraft.gui.setScreen(new PanelScreen()); }
    @Override void fondo(GuiGraphicsExtractor g) {
        super.fondo(g); actualizar(); if (lista != null) va = lista.va(); Obra o = Cliente.obra; if (o == null) return; int x0 = x + 8, y0 = y + 26; g.text(font, corto(o.plano.nombre, w / 2 - 12), x0, y0 + 1, BLANCO, true); barra(g, x0 + w / 2, y0, w / 2 - 16, 10, o.total() == 0 ? 0 : (float) o.hechos() / o.total()); String p = miles(o.hechos()) + " / " + miles(o.total()) + "  (" + PanelScreen.porcentaje(o) + ")"; g.text(font, p, x0 + w / 2 + (w / 2 - 16 - font.width(p)) / 2, y0 + 1, 0xFFFFFFFF, true);
        int d = x0 + w - 16 - 10; String a = t("columna.total").getString(), b = t("columna.falta").getString(), c = t("columna.tengo").getString(); g.text(font, a, d - font.width(a), y0 + 14, LILA, false); g.text(font, b, d - 62 - font.width(b), y0 + 14, LILA, false); g.text(font, c, d - 136 - font.width(c), y0 + 14, LILA, false); g.text(font, t("columna.material"), x0 + 4, y0 + 14, LILA, false); if (ve.isEmpty()) { String s = t(o.mirado() ? "completa" : "mirando").getString(); g.text(font, s, x + (w - font.width(s)) / 2, y + h / 2, VERDE, true); }
    }
    private void fila(GuiGraphicsExtractor g, int i, int x, int y, int w, int h, boolean sobre) {
        Obra.Material m = ve.get(i); ItemStack s = new ItemStack(m.item()); int n = Cliente.tengo(m.item()), d = this.x + this.w - 18; if (sobre) g.fill(x, y, x + w, y + h, 0x40B57BFF); else if (i % 2 == 1) g.fill(x, y, x + w, y + h, 0x18B57BFF); g.item(s, x + 3, y + 2); String a = miles(m.total()), b = m.falta() == 0 ? t("listo").getString() : miles(m.falta()), c = miles(n); boolean alcanza = n >= m.falta();
        g.text(font, corto(s.getHoverName().getString(), d - 172 - x - 24), x + 24, y + 6, BLANCO, false); g.text(font, a, d - font.width(a), y + 6, LILA, false); g.text(font, b, d - 62 - font.width(b), y + 6, m.falta() == 0 ? VERDE : alcanza ? AMARILLO : ROJO, false); g.text(font, c, d - 136 - font.width(c), y + 6, alcanza ? VERDE : BLANCO, false);
        if (sobre && m.falta() > 0) { int k = s.getMaxStackSize(); g.setTooltipForNextFrame(font, k > 1 && m.falta() > k ? t("pilas", m.falta() / k, m.falta() % k) : t("sueltos", m.falta()), g.mouseX(), g.mouseY()); }
    }
}
