package agujero.client;

import agujero.nucleo.Fases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Lo que va encima de la pantalla: el destello, los avisos y los parpados al despertar. */
public final class Hud {
    private Hud() { }
    private static void centro(GuiGraphicsExtractor g, Font f, Component t, int y, int color) { g.text(f, t, (g.guiWidth() - f.width(t)) / 2, y, color, true); }
    private static void borde(GuiGraphicsExtractor g, int w, int h, int a, int rgb) { if (a < 2) return; int n = h / 3, on = Math.min(255, a) << 24 | rgb; g.fillGradient(0, 0, w, n, on, rgb); g.fillGradient(0, h - n, w, h, rgb, on); for (int i = 0; i < n; i += 4) { int k = (int) (Math.min(255, a) * (1 - i / (float) n)) << 24 | rgb; g.fill(i, 0, i + 4, h, k); g.fill(w - i - 4, 0, w - i, h, k); } }
    private static int negro(float k, int rgb) { return (int) (255 * Math.clamp(k, 0, 1)) << 24 | rgb; }
    public static void draw(GuiGraphicsExtractor g) {
        Minecraft m = Minecraft.getInstance(); if (m.player == null || m.level == null) return; int w = g.guiWidth(), h = g.guiHeight(); Font f = m.font; float pt = g.partialTicks(), t = Cliente.ahora(pt);
        if (Cliente.tecla() != null && !m.player.isSpectator() && m.gui.screen() == null && agujero.Poder.cuantas(m.player) > 0) { boolean si = Cliente.prendida(m.player.getId()); Component k = Cliente.tecla().getTranslatedKeyMessage(); int x = w / 2 + 98, y = h - 15, l = f.width(k) + 6; g.fill(x, y - 3, x + l, y + 10, si ? 0xC0E0560F : 0xA0302A34); g.fill(x + 1, y - 2, x + l - 1, y + 9, 0xD0141017); g.text(f, k, x + 3, y, si ? 0xFFFFC35A : 0xFF857A88, true); }
        if (t >= 0) {
            if (t >= Fases.ABRE) { borde(g, w, h, (int) (34 * Fases.fuerza(t) + 130 * Cliente.pulso(pt)), 0xB03008); float d = (t - Fases.ABRE) / 40; if (d < 1) g.fill(0, 0, w, h, negro((1 - d) * (1 - d) * .9F, 0xFFC890)); } if (t > Fases.TRAGA) g.fill(0, 0, w, h, negro((t - Fases.TRAGA - 90) / 80F, 0));
            int a = Cliente.atento(); if (a > 0) { borde(g, w, h, (int) (70 + 50 * Math.sin(a * .55)), 0xFF5010); centro(g, f, Component.translatable("agujero_negro.agachate", m.options.keyShift.getTranslatedKeyMessage()), h / 2 + 34, a / 4 % 2 == 0 ? 0xFFFFE0B0 : 0xFFFF8A3C); }
        }
        if (Cliente.lluvia() > 0) { int a = Math.min(255, Cliente.lluvia() * 8); if (a > 10) centro(g, f, Component.translatable("agujero_negro.lluvia"), h / 4, a << 24 | 0xFFB060); }
        float d = Cliente.despierta(pt); if (d >= 0) parpados(g, w, h, d);
    }
    /** Negro, un parpadeo corto, y se abren de a poco. */
    private static void parpados(GuiGraphicsExtractor g, int w, int h, float d) {
        float k = d < 34 ? 0 : d < 50 ? .34F * (float) Math.sin((d - 34) / 16 * Math.PI) : Fases.entre(d, 54, 104); if (k >= 1) return; int alto = (int) (h / 2F * (1 - k)) + 1, n = h / 7; g.fill(0, 0, w, alto, 0xFF000000); g.fill(0, h - alto, w, h, 0xFF000000); g.fillGradient(0, alto, w, alto + n, 0xFF000000, 0); g.fillGradient(0, h - alto - n, w, h - alto, 0, 0xFF000000); g.fill(0, 0, w, h, negro(.55F * (1 - k), 0));
    }
}
