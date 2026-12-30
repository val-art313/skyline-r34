package apagon.client;

import apagon.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Lo que va encima de la pantalla. */
public final class Hud {
    private static final Identifier FOCO = Apagon.id("textures/gui/foco.png"), REJAS = Apagon.id("textures/gui/rejas.png"), RUIDO = Apagon.id("textures/gui/ruido.png"), LINEAS = Apagon.id("textures/gui/lineas.png");
    private Hud() { }
    private static Component c(String k, Object... a) { return Component.translatable("apagon." + k, a); }
    private static void centro(GuiGraphicsExtractor g, Font f, Component t, int y, int color) { g.text(f, t, (g.guiWidth() - f.width(t)) / 2, y, color, true); }
    private static void ruido(GuiGraphicsExtractor g, int w, int h, long t) { float a = (t * 37 % 64) / 64F, b = (t * 53 % 64) / 64F; for (int x = 0; x < w; x += 128) for (int y = 0; y < h; y += 128) g.blit(RUIDO, x, y, x + 128, y + 128, a, a + 1, b, b + 1); }

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft m = Minecraft.getInstance(); if (m.player == null || m.level == null) return; int w = g.guiWidth(), h = g.guiHeight(); Font f = m.font; long t = System.currentTimeMillis() / 50;
        if (Vigilancia.mirando()) { camara(g, f, w, h, t); return; } boolean primera = m.options.getCameraType() == CameraType.FIRST_PERSON; Escondite e = Escondite.de(m.player); if (e != null) ropero(g, m, f, e, w, h, primera);
        ItemStack l = Linterna.enMano(m.player); if (l != null && primera && e == null) { if (Linterna.alumbra(m.player)) g.blit(FOCO, 0, 0, w, h, 0, 1, 0, 1); int s = Linterna.DURA - 1 - l.getDamageValue(), x = w - 34, y = h - 18; float k = s / (Linterna.DURA - 1F); int color = k < .15F ? 0xFFFF4A3A : k < .4F ? 0xFFFFC24A : 0xFF9CE88A; g.fill(x, y, x + 24, y + 11, 0xC0101010); g.fill(x + 24, y + 3, x + 26, y + 8, 0xC0101010); for (int i = 0; i < 4; i++) if (k > i / 4F) g.fill(x + 2 + i * 5 + i / 2, y + 2, x + 6 + i * 5 + i / 2, y + 9, color); }
        float q = ApagonClient.miedo; if (q > .05F && ApagonClient.susto == 0) { int a = (int) (110 * q * (.75 + .25 * Math.sin(t * .5))); borde(g, w, h, a, 0x300000); }
        if (ApagonClient.susto > 0) { int k = ApagonClient.susto; if (k > 33 || k % 9 == 0) ruido(g, w, h, t); borde(g, w, h, 120, 0x400000); if (k < 5) g.fill(0, 0, w, h, (int) (255 * (1 - k / 5F)) << 24); } if (ApagonClient.negro > 0) g.fill(0, 0, w, h, Math.min(255, ApagonClient.negro * 18) << 24);
    }
    private static void borde(GuiGraphicsExtractor g, int w, int h, int a, int rgb) { int n = h / 3, on = Math.min(255, a) << 24 | rgb, off = rgb; g.fillGradient(0, 0, w, n, on, off); g.fillGradient(0, h - n, w, h, off, on); for (int i = 0; i < n; i += 4) { int k = (int) (Math.min(255, a) * (1 - i / (float) n)) << 24 | rgb; g.fill(i, 0, i + 4, h, k); g.fill(w - i - 4, 0, w - i, h, k); } }
    /** Las rejillas de la puerta y el aire que queda. */
    private static void ropero(GuiGraphicsExtractor g, Minecraft m, Font f, Escondite e, int w, int h, boolean primera) {
        if (primera) g.blit(REJAS, 0, 0, w, h, 0, 1, 0, 1); int n = 120, x = (w - n) / 2, y = h - 62; float k = e.aire() / (float) Escondite.AIRE_MAX, r = e.ruido() / (float) Escondite.RUIDO_MAX;
        centro(g, f, c("ropero.aguantar", m.options.keyJump.getTranslatedKeyMessage(), m.options.keyShift.getTranslatedKeyMessage()), y - 24, 0xFFE8E0D0); g.text(f, c("ropero.aire"), x, y - 10, 0xFFB8D8F0, true); g.fill(x - 1, y - 1, x + n + 1, y + 5, 0xC0000000); g.fill(x, y, x + (int) (n * k), y + 4, k < .25F ? 0xFFFF6A5A : 0xFF7CC8F8); g.text(f, c("ropero.ruido"), x, y + 8, 0xFFF0C0A0, true); g.fill(x - 1, y + 17, x + n + 1, y + 23, 0xC0000000); g.fill(x, y + 18, x + (int) (n * r), y + 22, r > .6F ? 0xFFFF3A2A : 0xFFFFA040);
    }
    private static void camara(GuiGraphicsExtractor g, Font f, int w, int h, long t) {
        boolean s = Vigilancia.senal(); if (!s) { g.fill(0, 0, w, h, 0xFF050607); ruido(g, w, h, t); g.fill(0, 0, w, h, 0x80050607); centro(g, f, c("camara.sin_senal"), h / 2 - 4, 0xFFE8E8E8); } else { g.fill(0, 0, w, h, 0x30204028); if (Vigilancia.corte > 0) ruido(g, w, h, t); }
        for (int x = 0; x < w; x += 128) for (int y = 0; y < h; y += 128) g.blit(LINEAS, x, y, x + 128, y + 128, 0, 1, 0, 1); int b = (int) (t * 3 % (h + 60)) - 60; g.fillGradient(0, b, w, b + 60, 0x00FFFFFF, 0x12FFFFFF); borde(g, w, h, 120, 0x000000);
        g.text(f, c("camara.titulo", Vigilancia.cual() + 1, Vigilancia.cuantas()), 14, 12, 0xFFE8F4E8, true); if (t / 10 % 2 == 0) g.fill(w - 52, 13, w - 46, 19, 0xFFFF2A20); g.text(f, "REC", w - 42, 12, 0xFFE8F4E8, true); int k = Vigilancia.tiempo() / 20; g.text(f, String.format("%02d:%02d", k / 60, k % 60), w - 42, 24, 0xFFB8C8B8, true); var o = Minecraft.getInstance().options; centro(g, f, c("camara.ayuda", o.keyAttack.getTranslatedKeyMessage(), o.keyUse.getTranslatedKeyMessage(), o.keyShift.getTranslatedKeyMessage()), h - 20, 0xFFB8C8B8);
    }
}
