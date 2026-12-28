package taladro.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import taladro.Boton;
import taladro.Modo;
import taladro.Taladradora;
import taladro.Taladros;

/** Menu para elegir el tamano del corte. */
public final class ModosScreen extends Screen {
    private static final int LADO = 46, PASO = 50, POR_FILA = 6; private int x, y, ancho, alto;
    public ModosScreen() { super(Component.translatable("taladradora.modos")); }
    @Override public boolean isPauseScreen() { return false; }
    @Override protected void init() {
        int filas = (Modo.TODOS.length + POR_FILA - 1) / POR_FILA; ancho = POR_FILA * PASO + 16; alto = filas * PASO + 46; x = (width - ancho) / 2; y = Math.max(2, (height - alto) / 2);
        for (int i = 0; i < Modo.TODOS.length; i++) { int f = i / POR_FILA, enFila = Math.min(POR_FILA, Modo.TODOS.length - f * POR_FILA); addRenderableWidget(new Tarjeta(Modo.MENU[i], x + ancho / 2 - (enFila * PASO - 4) / 2 + (i % POR_FILA) * PASO, y + 24 + f * PASO)); }
    }
    @Override public boolean keyPressed(KeyEvent e) { if (TaladroClient.modos.matches(e)) { onClose(); return true; } return super.keyPressed(e); }
    @Override public void extractBackground(GuiGraphicsExtractor g) { g.fill(x, y, x + ancho, y + alto, 0xE0161310); g.outline(x, y, ancho, alto, 0xFFE8931C); g.centeredText(font, title, x + ancho / 2, y + 9, 0xFFFFC24A); int sobre = -1; for (var e : children()) if (e instanceof Tarjeta t && t.isHovered()) sobre = t.modo; g.centeredText(font, Component.translatable(sobre == Modo.PONER ? "taladradora.modos.poner" : sobre == Modo.HONDO ? "taladradora.modos.hondo" : sobre == Modo.DOBLE ? "taladradora.modos.doble" : "taladradora.modos.ayuda"), x + ancho / 2, y + alto - 14, 0xFFA89C8C); }
    private static final class Tarjeta extends Button {
        private final int modo;
        Tarjeta(int modo, int x, int y) { super(x, y, LADO, LADO, modo == Modo.PONER ? Component.translatable("taladradora.modo.poner") : Component.literal(Modo.de(modo).toString()), b -> { Taladros.alServidor.accept(new Boton(Boton.MODO, modo)); net.minecraft.client.Minecraft.getInstance().gui.setScreen(null); }, DEFAULT_NARRATION); this.modo = modo; }
        @Override protected void extractContents(GuiGraphicsExtractor g) {
            Taladradora t = TaladroClient.manejando(); boolean es = t != null && t.numeroModo() == modo, sobre = isHovered() || isFocused(); int x = getX(), y = getY(); g.fill(x, y, x + LADO, y + LADO, es ? 0xFF5A3A10 : sobre ? 0xFF3A322A : 0xFF26201B); g.outline(x, y, LADO, LADO, es ? 0xFFFFB52E : sobre ? 0xFFD9C8B0 : 0xFF4A4038);
            Modo m = Modo.de(modo); if (m.hondo()) for (int j = 0; j < 10; j++) g.fill(x + LADO / 2 - 2, y + 3 + j * 3, x + LADO / 2 + 2, y + 5 + j * 3, j == 0 ? es ? 0xFF8CFF7A : 0xFF4FA83E : es ? 0xFFB98A5A : 0xFF8A6240); else dibujar(g, m, es, x, y);
            g.centeredText(net.minecraft.client.Minecraft.getInstance().font, getMessage(), x + LADO / 2, y + 35, es ? 0xFFFFE2A8 : 0xFFE8E0D6);
        }
        private static void dibujar(GuiGraphicsExtractor g, Modo m, boolean es, int x, int y) {
            int c = m.doble() ? 3 : m.gigante() ? 2 : m.pone() ? 4 : 6, w = m.ancho() * c, h = m.alto() * c, x0 = x + (LADO - w) / 2, y0 = y + 2 + (30 - h) / 2; for (int i = 0; i < m.ancho(); i++) for (int j = 0; j < m.alto(); j++) g.fill(x0 + i * c, y0 + j * c, x0 + i * c + c - 1, y0 + j * c + c - 1, m.pone() || m.doble() && j == m.alto() - 1 ? es ? 0xFF8CFF7A : 0xFF4FA83E : es ? 0xFFFFC24A : 0xFFD07F1E);
        }
    }
}
