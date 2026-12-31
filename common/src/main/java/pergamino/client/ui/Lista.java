package pergamino.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

/** Una lista que se desplaza con la rueda o con la barra. */
final class Lista extends AbstractWidget {
    interface Dibujo { void fila(GuiGraphicsExtractor g, int i, int x, int y, int w, int h, boolean sobre); }
    interface Toque { void fila(int i, boolean doble); }
    private final int fila; private final Dibujo dibujo; private final Toque toque; int cuantas; private double va; private boolean barra;
    Lista(int x, int y, int w, int h, int fila, Dibujo d, Toque t) { super(x, y, w, h, Component.empty()); this.fila = fila; dibujo = d; toque = t; }
    private double maximo() { return Math.max(0, cuantas * fila - (height - 2)); } double va() { return va; } void va(double v) { va = Math.clamp(v, 0, maximo()); }
    private int alto() { return Math.max(12, (int) ((height - 2) * (double) (height - 2) / Math.max(1, cuantas * fila))); }
    @Override protected void extractWidgetRenderState(GuiGraphicsExtractor g) {
        va(va); int x = getX(), y = getY(); g.fill(x, y, x + width, y + height, 0x80100322); g.outline(x, y, width, height, 0x909A5CEB); boolean mas = maximo() > 0; int w = width - (mas ? 9 : 2); g.enableScissor(x + 1, y + 1, x + width - 1, y + height - 1); int en = isHovered() && g.mouseX() < x + 1 + w ? (int) ((g.mouseY() - y - 1 + va) / fila) : -1;
        for (int i = (int) (va / fila); i < cuantas; i++) { int b = y + 1 + i * fila - (int) va; if (b > y + height) break; dibujo.fila(g, i, x + 1, b, w, fila, i == en); } g.disableScissor();
        if (mas) { int a = x + width - 7, l = alto(), b = y + 1 + (int) ((height - 2 - l) * va / maximo()); g.fill(a, y + 1, a + 6, y + height - 1, 0x60100322); g.fillGradient(a + 1, b, a + 5, b + l, barra ? 0xFFF0DCFF : 0xFFC58CFF, 0xFF8E4BEA); }
    }
    @Override public boolean mouseScrolled(double a, double b, double c, double d) { if (!isMouseOver(a, b)) return false; va(va - d * fila * 1.5); return true; }
    @Override public void onClick(MouseButtonEvent e, boolean doble) { if (maximo() > 0 && e.x() >= getX() + width - 8) { barra = true; arrastrar(e.y()); return; } int i = (int) ((e.y() - getY() - 1 + va) / fila); if (i >= 0 && i < cuantas && toque != null) { AbstractWidget.playButtonClickSound(net.minecraft.client.Minecraft.getInstance().getSoundManager()); toque.fila(i, doble); } }
    private void arrastrar(double y) { int l = alto(); va((y - getY() - 1 - l / 2.0) / Math.max(1, height - 2 - l) * maximo()); }
    @Override protected void onDrag(MouseButtonEvent e, double dx, double dy) { if (barra) arrastrar(e.y()); }
    @Override public void onRelease(MouseButtonEvent e) { barra = false; }
    @Override public void playDownSound(SoundManager s) { }
    @Override protected void updateWidgetNarration(NarrationElementOutput o) { }
}
