package r34.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import r34.DrivePayload;
import r34.R34Entity;

/** Tablero: velocidad, marcha, cuentavueltas y testigos. */
public final class Hud {
    private Hud() { }
    public static void draw(GuiGraphicsExtractor g) {
        R34Entity car = R34Client.driving(); if (car == null) return; Font font = Minecraft.getInstance().font; int w = 118, h = 46, x = g.guiWidth() - w - 8, y = g.guiHeight() - h - (g.guiWidth() < 450 ? 52 : 8) /* pantalla angosta: por encima de la barra */, f = car.flags();
        g.fill(x, y, x + w, y + h, 0x90101418); g.fill(x, y, x + w, y + 1, 0xFF2F6BFF);
        String kmh = String.valueOf(Math.round(Math.abs(car.speed()) * 3.6f)); g.pose().pushMatrix(); g.pose().translate(x + 8, y + 7); g.pose().scale(2.2f); g.text(font, kmh, 0, 0, 0xFFFFFFFF); g.pose().popMatrix();
        g.text(font, "km/h", x + 10 + (int) (font.width(kmh) * 2.2f), y + 16, 0xFF9AA7B8); String gear = car.gear() < 0 ? "R" : Math.abs(car.speed()) < .4f ? "N" : String.valueOf(car.gear()); g.pose().pushMatrix(); g.pose().translate(x + w - 18, y + 7); g.pose().scale(2f); g.text(font, gear, 0, 0, 0xFFFFC24A); g.pose().popMatrix();
        int bx = x + 8, by = y + 30, n = 34; float r = car.rpm() / 9000f; for (int i = 0; i < n; i++) { float k = (i + 1f) / n; int c = k > .87f ? 0xFFFF3B30 : k > .74f ? 0xFFFFB020 : 0xFF45C8FF; g.fill(bx + i * 3, by, bx + i * 3 + 2, by + 5, k <= r ? c : c & 0xFFFFFF | 0x30000000); }
        lamp(g, x + 8, y + 39, (f & DrivePayload.LEFT) != 0 && car.tickCount % 14 < 7, 0xFF3BE06A); lamp(g, x + w - 14, y + 39, (f & DrivePayload.RIGHT) != 0 && car.tickCount % 14 < 7, 0xFF3BE06A); lamp(g, x + w / 2 - 12, y + 39, (f & DrivePayload.LOW) != 0, 0xFF3BE06A); lamp(g, x + w / 2 + 6, y + 39, (f & DrivePayload.HIGH) != 0, 0xFF4A8BFF);
    }
    private static void lamp(GuiGraphicsExtractor g, int x, int y, boolean on, int c) { g.fill(x, y, x + 6, y + 3, on ? c : 0x40FFFFFF); }
}
