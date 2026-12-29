package ajedrez.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Boton de madera con borde dorado; puede llevar una segunda linea y quedar marcado. */
final class Boton extends AbstractButton {
    private final Runnable hace; private final Component abajo; private final BooleanSupplier marcado; private final int color;
    Boton(int x, int y, int w, int h, Component t, Component abajo, int color, BooleanSupplier marcado, Runnable hace) { super(x, y, w, h, t); this.hace = hace; this.abajo = abajo; this.marcado = marcado; this.color = color; }
    @Override public void onPress(InputWithModifiers i) { hace.run(); }
    @Override protected void extractContents(GuiGraphicsExtractor g) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight(); boolean m = marcado != null && marcado.getAsBoolean(), s = active && (isHovered() || isFocused()); Font f = Minecraft.getInstance().font; g.fill(x, y, x + w, y + h, !active ? 0xFF4A3D35 : s ? 0xFFFFE3A0 : m ? 0xFFFFD36B : 0xFF8A6335); g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0xFF2A221D : m ? 0xFF7A5A2A : s ? 0xFF6B432A : 0xFF50301E, !active ? 0xFF241D19 : m ? 0xFF5A3F1C : s ? 0xFF4F2F1D : 0xFF3A2215);
        if (color != 0 && active) g.fill(x + 1, y + 1, x + 4, y + h - 1, color); int c = active ? 0xFFFFF4DE : 0xFF8B7B6D; if (abajo == null) g.text(f, getMessage(), x + (w - f.width(getMessage())) / 2, y + (h - 8) / 2, c, true); else { g.text(f, getMessage(), x + 11, y + h / 2 - 10, c, true); g.text(f, abajo, x + 11, y + h / 2 + 2, active ? 0xFFD9BE98 : 0xFF75675B, false); }
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
}
