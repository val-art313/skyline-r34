package pergamino.client.ui;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Boton morado con dibujo. Puede quedar prendido, y tener el dibujo arriba o al costado. */
public final class Boton extends AbstractButton {
    /** Para que la prueba lo encuentre. */ public final String clave;
    private final int icono; private final boolean arriba; private final Runnable hace; private Supplier<Component> texto; private BooleanSupplier prendido = () -> false, sirve = () -> true;
    Boton(String clave, int x, int y, int w, int h, int icono, boolean arriba, Runnable hace) { super(x, y, w, h, Morado.t(clave)); this.clave = clave; this.icono = icono; this.arriba = arriba; this.hace = hace; Component a = Morado.t(clave + ".que"); if (!a.getString().endsWith(".que")) { setTooltip(Tooltip.create(a)); setTooltipDelay(java.time.Duration.ofMillis(700)); } }
    Boton texto(Supplier<Component> t) { texto = t; setMessage(t.get()); return this; } Boton prendido(BooleanSupplier p) { prendido = p; return this; } Boton sirve(BooleanSupplier p) { sirve = p; active = p.getAsBoolean(); return this; }
    @Override public void onPress(InputWithModifiers i) { hace.run(); }
    @Override protected void extractContents(GuiGraphicsExtractor g) {
        active = sirve.getAsBoolean(); if (texto != null) setMessage(texto.get()); int x = getX(), y = getY(), w = getWidth(), h = getHeight(); boolean p = prendido.getAsBoolean(), s = active && (isHovered() || isFocused()); Font f = Minecraft.getInstance().font;
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0x60301A50 : p ? 0xE0B26BFF : s ? 0xD08A4CE0 : 0xA05F2DAE, !active ? 0x60241040 : p ? 0xE07C3BDC : s ? 0xD05F2DB4 : 0xA03C1A78); int c = !active ? 0x605F4488 : s || p ? 0xFFEBD6FF : 0xC0A56BF2; g.fill(x + 1, y, x + w - 1, y + 1, c); g.fill(x + 1, y + h - 1, x + w - 1, y + h, c); g.fill(x, y + 1, x + 1, y + h - 1, c); g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
        int t = active ? Morado.BLANCO : Morado.APAGADO; String m = getMessage().getString();
        if (arriba) { int l = Math.min(18, h - 14); Morado.icono(g, icono, x + (w - l) / 2, y + 4, l); g.text(f, m, x + (w - f.width(m)) / 2, y + h - 11, t, true); }
        else if (icono < 0) g.text(f, m, x + (w - f.width(m)) / 2, y + (h - 8) / 2, t, true); else if (m.isEmpty()) { int l = Math.min(w, h) - 4; Morado.icono(g, icono, x + (w - l) / 2, y + (h - l) / 2, l); } else { int l = Math.min(14, h - 3); Morado.icono(g, icono, x + 4, y + (h - l) / 2, l); g.text(f, m, x + 22, y + (h - 8) / 2, t, true); }
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
}
