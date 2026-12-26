package portales.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import portales.Mensajes;

/** Lo que se ve en pantalla mientras el jugador esta fuera del cuerpo, y el destello al cruzar. */
public final class HudAstral {
    private HudAstral() { }
    public static void draw(GuiGraphicsExtractor g) {
        int w = g.guiWidth(), h = g.guiHeight(); if (PortalesClient.flash > 0) g.fill(0, 0, w, h, PortalesClient.flash * 20 << 24 | 0xB77BFF);
        Mensajes.Estado s = PortalesClient.state; if (!s.active()) return; Font f = Minecraft.getInstance().font; float in = Math.min(1, PortalesClient.astral / 12F); boolean hurt = PortalesClient.hurt > 0;
        edges(g, w, h, hurt ? (int) (60 + PortalesClient.hurt * 10) : (int) (44 * in), hurt ? 0xE01030 : 0x7A22E8);
        Component title = Component.translatable("portales_arcanos.astral"), help = Component.translatable("portales_arcanos.paso" + s.stage()), back = Component.translatable("portales_arcanos.volver");
        center(g, f, title, w, 12, 0xFFE9CCFF); center(g, f, help, w, 25, 0xFFFFFFFF); if (s.stage() < 2) center(g, f, back, w, 37, 0xFFB9A6CC);
        int cx = w / 2, cy = h / 2, c = s.stage() == 0 ? 0xFFD58CFF : 0xFFF4E0FF; if (s.stage() < 2) { g.fill(cx - 7, cy, cx - 3, cy + 1, c); g.fill(cx + 4, cy, cx + 8, cy + 1, c); g.fill(cx, cy - 7, cx + 1, cy - 3, c); g.fill(cx, cy + 4, cx + 1, cy + 8, c); g.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF); }
        int bw = 118, x = w / 2 - bw / 2, y = h - 40; float k = s.max() <= 0 ? 0 : Math.max(0, Math.min(1, s.health() / s.max())); String far = s.distance() < 0 ? "" : " - " + Math.round(s.distance()) + " m";
        Component body = Component.translatable(hurt ? "portales_arcanos.ataque" : "portales_arcanos.cuerpo").append(far); g.fill(x - 6, y - 14, x + bw + 6, y + 11, 0x90140A20); center(g, f, body, w, y - 10, hurt ? 0xFFFF6B7A : 0xFFE9CCFF); g.fill(x, y + 1, x + bw, y + 6, 0xFF2A1638); g.fill(x, y + 1, x + Math.round(bw * k), y + 6, k < .35F ? 0xFFFF3B52 : 0xFFB45CFF); g.fill(x, y + 1, x + Math.round(bw * k), y + 2, 0x60FFFFFF);
    }
    private static void center(GuiGraphicsExtractor g, Font f, Component t, int w, int y, int c) { String s = t.getString(); g.text(f, s, (w - f.width(s)) / 2, y, c, true); }
    private static void edges(GuiGraphicsExtractor g, int w, int h, int a, int rgb) { int n = Math.min(w, h) / 5, on = Math.min(255, a) << 24 | rgb, off = rgb; g.fillGradient(0, 0, w, n, on, off); g.fillGradient(0, h - n, w, h, off, on); int step = 4; for (int i = 0; i < n; i += step) { int c = (int) (Math.min(255, a) * (1 - i / (float) n)) << 24 | rgb; g.fill(i, 0, i + step, h, c); g.fill(w - i - step, 0, w - i, h, c); } }
}
