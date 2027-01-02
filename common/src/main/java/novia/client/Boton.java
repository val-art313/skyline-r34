package novia.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Boton rosa de la charla. */
final class Boton extends AbstractButton {
    private final Runnable hace; private final boolean marcado;
    Boton(int x, int y, int w, int h, Component t, boolean marcado, Runnable hace) { super(x, y, w, h, t); this.hace = hace; this.marcado = marcado; }
    @Override public void onPress(InputWithModifiers i) { hace.run(); }
    @Override protected void extractContents(GuiGraphicsExtractor g) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight(); boolean s = active && (isHovered() || isFocused()); Font f = Minecraft.getInstance().font; g.fill(x + 1, y, x + w - 1, y + h, s ? 0xFFFFFFFF : marcado ? 0xFFFFD9E6 : 0xFFC9587F); g.fill(x, y + 1, x + w, y + h - 1, s ? 0xFFFFFFFF : marcado ? 0xFFFFD9E6 : 0xFFC9587F);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0xFF6A4A56 : marcado ? 0xFFF59ABB : s ? 0xFFF07FA6 : 0xFFDB6A92, !active ? 0xFF5C3F4A : marcado ? 0xFFE27FA4 : s ? 0xFFD9608A : 0xFFB94A73); g.text(f, getMessage(), x + (w - f.width(getMessage())) / 2, y + (h - 8) / 2, active ? 0xFFFFFFFF : 0xFFB59AA4, true);
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
}
