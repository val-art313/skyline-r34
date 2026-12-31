package pergamino.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import pergamino.Pergamino;

/** Lo que queda en la pantalla sin tener el panel abierto: la lista fijada y el bloque que se esta por poner. */
public final class Hud {
    /** Para la prueba. */ public static int filas;
    private Hud() { }
    public static void dibujar(GuiGraphicsExtractor g) {
        filas = 0; Minecraft m = Minecraft.getInstance(); Obra o = Cliente.obra; if (m.player == null || m.level == null || o == null || m.gui.screen() != null && !(m.gui.screen() instanceof net.minecraft.client.gui.screens.ChatScreen)) return; Font f = m.font; if (Cliente.fijada) lista(g, f, o); if (Cliente.instante && Pergamino.lleva(m.player)) mira(g, f, m);
    }
    private static void lista(GuiGraphicsExtractor g, Font f, Obra o) {
        List<Obra.Material> l = Cliente.materiales().stream().filter(x -> x.falta() > 0).toList(); int entran = Math.max(1, (g.guiHeight() - 96) / 17), n = Math.min(entran, l.size()), largo = 150; for (Obra.Material q : l.subList(0, n)) largo = Math.max(largo, 34 + f.width(new ItemStack(q.item()).getHoverName()) + f.width(Cliente.tengo(q.item()) + "/" + q.falta())); int w = Math.min(largo, Math.max(150, g.guiWidth() * 9 / 20)), x = g.guiWidth() - w - 4, h = 27 + (n == 0 ? 12 : n * 17) + (l.size() > n ? 10 : 0), y = Math.max(30, (g.guiHeight() - h) / 2 - 10); filas = n;
        g.fillGradient(x, y, x + w, y + h, 0x9A431A80, 0xA6200A44); g.outline(x, y, w, h, 0xC0B57BFF); String t = o.plano.nombre; while (t.length() > 1 && f.width(t) > w - 40) t = t.substring(0, t.length() - 1); g.text(f, t, x + 5, y + 4, 0xFFF6EDFF, true); String p = o.total() == 0 ? "0%" : (int) (o.hechos() * 100L / o.total()) + "%"; g.text(f, p, x + w - 5 - f.width(p), y + 4, 0xFFD5B4FF, true); int b = y + 15; g.fill(x + 5, b, x + w - 5, b + 5, 0xB0100322); int k = o.total() == 0 ? 0 : (int) ((w - 12) * (long) o.hechos() / o.total()); if (k > 0) g.fillGradient(x + 6, b + 1, x + 6 + k, b + 4, 0xFFD9A8FF, 0xFF8E4BEA); b += 9;
        if (n == 0) { g.text(f, Cliente.texto(o.mirado() ? "completa" : "mirando"), x + 5, b + 1, 0xFF9CF7A8, true); return; }
        for (int i = 0; i < n; i++, b += 17) { Obra.Material q = l.get(i); ItemStack s = new ItemStack(q.item()); int tengo = Cliente.tengo(q.item()); g.item(s, x + 4, b); String c = tengo + "/" + q.falta(); int cw = f.width(c); g.text(f, c, x + w - 5 - cw, b + 4, tengo >= q.falta() ? 0xFF9CF7A8 : tengo > 0 ? 0xFFFFD884 : 0xFFFF8A96, true); String e = s.getHoverName().getString(); while (e.length() > 1 && f.width(e) > w - 32 - cw) e = e.substring(0, e.length() - 1); g.text(f, e, x + 23, b + 4, 0xFFF6EDFF, false); }
        if (l.size() > n) g.text(f, Cliente.texto("y_mas", l.size() - n), x + 5, b + 1, 0xFFD5B4FF, false);
    }
    /** Al lado de la mira: que bloque pide el plano ahi. */
    private static void mira(GuiGraphicsExtractor g, Font f, Minecraft m) {
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2; g.blit(Pergamino.id("textures/gui/iconos.png"), x - 16, y - 5, x - 7, y + 4, 2 / 8F, 3 / 8F, 1 / 4F, 2 / 4F); Cliente.Blanco b = Cliente.blanco; if (b == null) return; ItemStack s = new ItemStack(b.item()); String e = s.getHoverName().getString(), c = m.player.hasInfiniteMaterials() ? "" : "x" + Cliente.tengo(b.item()); int w = 25 + f.width(e) + (c.isEmpty() ? 0 : f.width(c) + 6), a = x - w / 2, h = y + 14; g.fillGradient(a, h, a + w, h + 18, 0x9A431A80, 0xA6200A44); g.outline(a, h, w, 18, b.tiene() ? 0xC0B57BFF : 0xFFFF8A96); g.item(s, a + 2, h + 1); g.text(f, e, a + 21, h + 5, 0xFFF6EDFF, true); if (!c.isEmpty()) g.text(f, c, a + w - 4 - f.width(c), h + 5, b.tiene() ? 0xFF9CF7A8 : 0xFFFF8A96, true);
    }
}
