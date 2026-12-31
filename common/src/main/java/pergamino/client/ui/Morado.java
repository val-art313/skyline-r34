package pergamino.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import pergamino.Pergamino;
import pergamino.client.Cliente;

/** Lo que comparten las pantallas: el panel morado medio transparente, con las espirales del pergamino. */
abstract class Morado extends Screen {
    static final Identifier ESPIRALES = Pergamino.id("textures/gui/espirales.png"), ICONOS = Pergamino.id("textures/gui/iconos.png");
    static final int IZQ = 0, DER = 1, SUBE = 2, BAJA = 3, NORTE = 4, SUR = 5, ESTE = 6, OESTE = 7, LISTA = 8, PIN = 9, RAYO = 10, PINCEL = 11, ESPEJO = 12, TRAER = 13, CAPAS = 14, GUARDAR = 15, CARPETA = 16, QUITAR = 17, OJO = 18, CUBO = 19, BUSCAR = 20;
    static final int BLANCO = 0xFFF6EDFF, LILA = 0xFFD5B4FF, APAGADO = 0xFF9C86BA, VERDE = 0xFF9CF7A8, ROJO = 0xFFFF8A96, AMARILLO = 0xFFFFD884;
    /** Cuanto lo corrio el jugador arrastrando el titulo. */ static int corridoX, corridoY;
    int x, y, w, h; private boolean arrastra; private double desdeX, desdeY;
    Morado(String titulo) { super(Cliente.texto(titulo)); }
    static Component t(String k, Object... a) { return Cliente.texto(k, a); }

    void medir(int ancho, int alto) { w = Math.min(ancho, width - 4); h = Math.min(alto, height - 4); corridoX = Math.clamp(corridoX, -(width - w) / 2, (width - w) / 2); corridoY = Math.clamp(corridoY, -(height - h) / 2, (height - h) / 2); x = (width - w) / 2 + corridoX; y = (height - h) / 2 + corridoY; }
    @Override public boolean isPauseScreen() { return false; }
    /** Sin desenfoque: atras se tiene que ver como se mueve la construccion. */
    @Override public void extractBackground(GuiGraphicsExtractor g) { fondo(g); }
    void fondo(GuiGraphicsExtractor g) {
        g.fill(x + 2, y - 1, x + w - 2, y, 0xFFB57BFF); g.fill(x + 2, y + h, x + w - 2, y + h + 1, 0xFF7A3FD0); g.fill(x - 1, y + 2, x, y + h - 2, 0xFF9A5CEB); g.fill(x + w, y + 2, x + w + 1, y + h - 2, 0xFF9A5CEB); for (int k : new int[]{0, 1}) { int a = k == 0 ? x : x + w - 2, b = k == 0 ? x : x + w - 1; g.fill(a, y, a + 2, y + 1, 0xFFB57BFF); g.fill(b, y + 1, b + 1, y + 2, 0xFFB57BFF); g.fill(a, y + h - 1, a + 2, y + h, 0xFF7A3FD0); g.fill(b, y + h - 2, b + 1, y + h - 1, 0xFF7A3FD0); }
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xA6431A80, 0xB2200A44); g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1); for (int i = 0; i < w; i += 128) for (int j = 0; j < h; j += 192) g.blit(Pergamino.id("textures/gui/espirales_suave.png"), x + i, y + j, x + i + 128, y + j + 192, 0, 1, 0, 1); g.disableScissor();
        g.fillGradient(x + 1, y + 1, x + w - 1, y + 19, 0x90A060FF, 0x406A2FC0); g.fill(x + 1, y + 19, x + w - 1, y + 20, 0xC0B57BFF); g.text(font, getTitle(), x + 8, y + 6, BLANCO, true);
    }
    static void icono(GuiGraphicsExtractor g, int i, int x, int y, int lado) { float a = i % 8 / 8F, b = i / 8 / 4F; g.blit(ICONOS, x, y, x + lado, y + lado, a, a + 1 / 8F, b, b + 1 / 4F); }
    void hueco(GuiGraphicsExtractor g, int x, int y, int w, int h) { g.fill(x, y, x + w, y + h, 0x80100322); g.outline(x, y, w, h, 0x909A5CEB); }
    void barra(GuiGraphicsExtractor g, int x, int y, int w, int h, float k) { g.fill(x, y, x + w, y + h, 0xB0100322); int n = (int) ((w - 2) * Math.clamp(k, 0F, 1F)); if (n > 0) g.fillGradient(x + 1, y + 1, x + 1 + n, y + h - 1, 0xFFD9A8FF, 0xFF8E4BEA); g.outline(x, y, w, h, 0xC0B57BFF); }
    /** Corta un texto para que entre. */
    String corto(String s, int ancho) { if (font.width(s) <= ancho) return s; while (s.length() > 1 && font.width(s + "...") > ancho) s = s.substring(0, s.length() - 1); return s + "..."; }
    static String miles(long n) { return String.format(java.util.Locale.ROOT, "%,d", n).replace(',', '.'); }

    boolean escribiendo() { return getFocused() instanceof EditBox e && e.canConsumeInput(); }
    @Override public boolean keyPressed(KeyEvent e) { if (!escribiendo() && Cliente.panel.matches(e)) { minecraft.gui.setScreen(null); return true; } return super.keyPressed(e); }

    // ---- mover el panel agarrandolo del titulo
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean doble) { if (super.mouseClicked(e, doble)) return true; if (e.isLeftMouse() && e.x() >= x && e.x() < x + w && e.y() >= y && e.y() < y + 19) { arrastra = true; desdeX = e.x() - corridoX; desdeY = e.y() - corridoY; return true; } return false; }
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { arrastra = false; return super.mouseReleased(e); }
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) { if (!arrastra) return super.mouseDragged(e, dx, dy); int a = (int) (e.x() - desdeX), b = (int) (e.y() - desdeY); if (a != corridoX || b != corridoY) { corridoX = a; corridoY = b; rebuildWidgets(); } return true; }
}
