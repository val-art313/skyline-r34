package ajedrez.client;

import ajedrez.Ajedrez;
import ajedrez.core.Posicion;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** Como se juega, para quien nunca jugo: una hoja por pieza, con un tablerito que muestra a donde puede ir. */
public final class GuiaScreen extends Screen {
    private static final Identifier PIEZAS = Ajedrez.id("textures/gui/piezas.png"); private static final int W = 336, H = 208, C = 16; private static int hoja;
    /** Posicion y casilla de la pieza que se explica. */
    private static final String[][] HOJAS = {{"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - -", ""}, {"4k3/8/8/8/8/3p4/4P3/4K3 w - -", "e2"}, {"4k3/3p4/8/8/3R4/8/8/6K1 w - -", "d4"}, {"4k3/6p1/8/8/3B4/8/8/7K w - -", "d4"}, {"6k1/3p4/8/8/3Q4/8/8/6K1 w - -", "d4"}, {"4k3/8/2p5/8/3N4/8/8/6K1 w - -", "d4"}, {"4k3/8/8/8/3K4/8/8/8 w - -", "d4"},
        {"4k3/8/8/8/8/8/8/R3K2R w KQ -", "e1"}, {"3R2k1/5ppp/8/8/8/8/8/6K1 b - -", "g8"}, {"k7/4P3/8/3pP3/8/8/8/4K3 w - d6", "e5"}, {"k7/2Q5/1K6/8/8/8/8/8 b - -", ""}, {"r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq -", ""}};
    private final Screen antes; private int x, y;
    public GuiaScreen(Screen antes) { super(AjedrezClient.texto("guia")); this.antes = antes; }
    @Override public boolean isPauseScreen() { return false; } @Override public void onClose() { minecraft.gui.setScreen(antes); }
    @Override protected void init() {
        x = (width - W) / 2; y = Math.max(2, (height - H) / 2); Boton a = addRenderableWidget(new Boton(x + 150, y + 180, 56, 18, AjedrezClient.texto("anterior"), null, 0, null, () -> { hoja--; rebuildWidgets(); })), b = addRenderableWidget(new Boton(x + 210, y + 180, 56, 18, AjedrezClient.texto("siguiente"), null, 0xFF3F8CFF, null, () -> { hoja++; rebuildWidgets(); })); a.active = hoja > 0; b.active = hoja < HOJAS.length - 1; addRenderableWidget(new Boton(x + 270, y + 180, 56, 18, AjedrezClient.texto("volver"), null, 0, null, this::onClose));
    }
    @Override public void extractBackground(GuiGraphicsExtractor g) { PelusaScreen.marco(g, x, y, W, H); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int bx = x + 10, by = y + 28; g.text(font, AjedrezClient.texto("guia." + hoja), x + 10, y + 11, 0xFFFFE3A0, true); String n = (hoja + 1) + "/" + HOJAS.length; g.text(font, n, x + W - 10 - font.width(n), y + 11, 0xFFD9BE98, false); Posicion p = new Posicion(HOJAS[hoja][0]); int e = HOJAS[hoja][1].isEmpty() ? -1 : Posicion.casilla(HOJAS[hoja][1]);
        g.fill(bx - 1, by - 1, bx + C * 8 + 1, by + C * 8 + 1, 0xFFC99A45); for (int s = 0; s < 64; s++) { int a = bx + (s & 7) * C, b = by + (7 - (s >> 3)) * C; g.fill(a, b, a + C, b + C, s == e ? 0xFF5BC46A : ((s & 7) + (s >> 3) & 1) == 0 ? 0xFF8A5A3A : 0xFFEBDDC2); int q = p.t[s]; if (q != 0) { float u = ((q & 7) - 1) / 6F, v = q >= 8 ? .5F : 0; g.blit(PIEZAS, a, b, a + C, b + C, u, u + 1 / 6F, v, v + .5F); } }
        if (e >= 0) for (int j : p.legales()) if (Posicion.desde(j) == e) { int s = Posicion.hasta(j), a = bx + (s & 7) * C, b = by + (7 - (s >> 3)) * C; if (p.comida(j) != 0) g.outline(a, b, C, C, 0xFFE0402A); else g.fill(a + 5, b + 5, a + C - 5, b + C - 5, 0xFF2FA84A); }
        if (e >= 0 && hoja != 8) { g.fill(bx, by + 134, bx + 6, by + 140, 0xFF2FA84A); g.text(font, AjedrezClient.texto("guia.va"), bx + 10, by + 133, 0xFFD9BE98, false); g.outline(bx, by + 145, 6, 6, 0xFFE0402A); g.text(font, AjedrezClient.texto("guia.come"), bx + 10, by + 144, 0xFFD9BE98, false); }
        g.textWithWordWrap(font, AjedrezClient.texto("guia." + hoja + ".que"), x + 150, y + 30, W - 160, 0xFFFFF4DE, false); super.extractRenderState(g);
    }
}
