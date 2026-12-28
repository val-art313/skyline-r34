package taladro.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import taladro.Pista;
import taladro.Taladradora;

/** Tablero: modo, direccion, altura, bloques rotos y las teclas. */
public final class Hud {
    private Hud() { }
    private static String tecla(KeyMapping k) { return k.getTranslatedKeyMessage().getString().toUpperCase(); }
    public static void draw(GuiGraphicsExtractor g) {
        Taladradora t = TaladroClient.manejando(); Minecraft m = Minecraft.getInstance(); if (t == null || m.gui.screen() instanceof ModosScreen) return; Font f = m.font; if (t.modo().pone()) { poner(g, t, m, f); return; } boolean on = t.es(Taladradora.PRENDIDA), traba = t.es(Taladradora.TRABADA); Direction d = t.dir(); Marca a = TaladroClient.marca(t); var o = m.options;
        Component[] ayuda = on ? new Component[]{c("hud.apagar", tecla(TaladroClient.broca)), c("hud.modos", tecla(TaladroClient.modos)), c("hud.girar", tecla(o.keyLeft), tecla(o.keyRight)), c("hud.subir", tecla(o.keyJump)), c("hud.bajar", tecla(o.keySprint)), c("hud.avanzar", tecla(o.keyUp), tecla(o.keyDown))} : new Component[]{c("hud.prender", tecla(TaladroClient.broca)), c("hud.modos", tecla(TaladroClient.modos))};
        int lado = Math.max(40, 13 + (int) Math.ceil(f.width(t.modo().toString()) * 1.6F)), w = Math.max(112, lado + 7 + f.width(c(traba ? "hud.trabada" : on ? "hud.prendida" : "hud.apagada"))); for (Component l : ayuda) w = Math.max(w, f.width(l) + 14); boolean doble = t.modo().doble(); var mat = doble ? TaladroClient.material(t) : null; int mas = doble ? 20 : 0; if (doble) w = Math.max(w, f.width(mat.getBlock().getName()) + 34); int h = 45 + mas + ayuda.length * 10, x = g.guiWidth() - w - 6, y = g.guiHeight() - h - (g.guiWidth() - w - 6 < g.guiWidth() / 2 + 100 ? 48 : 6) /* que no tape la barra */, borde = traba ? 0xFFE03020 : on ? 0xFFFF9A1F : 0xFF7A6E60;
        g.fill(x, y, x + w, y + h, 0xB8161310); g.fill(x, y, x + 2, y + h, borde); g.pose().pushMatrix(); g.pose().translate(x + 7, y + 5); g.pose().scale(1.6F); g.text(f, t.modo().toString(), 0, 0, 0xFFFFC24A); g.pose().popMatrix();
        g.text(f, c(traba ? "hud.trabada" : on ? "hud.prendida" : "hud.apagada"), x + lado, y + 8, traba ? 0xFFFF7060 : on ? 0xFFFFD9A0 : 0xFFB8AEA2); g.text(f, Component.empty().append(c("dir." + d.getName())).append("   Y " + (int) Math.floor(t.getY())), x + 7, y + 21, 0xFFE8E0D6); g.text(f, c("hud.rotos", t.rotos()).copy().append(t.es(Taladradora.LLENO) ? "  !" : ""), x + 7, y + 31, t.es(Taladradora.LLENO) ? 0xFFFF7060 : 0xFFA89C8C);
        if (doble) { g.item(new net.minecraft.world.item.ItemStack(mat.getBlock()), x + 7, y + 44); g.text(f, mat.getBlock().getName(), x + 27, y + 48, Pista.sirve(mat) ? 0xFF9CF08A : 0xFFFF7060); }
        if (t.avance() > 0) { g.fill(x + 2, y + 42, x + w, y + 43, 0x40FFFFFF); g.fill(x + 2, y + 42, x + 2 + (int) ((w - 2) * t.avance()), y + 43, 0xFFFF7A1C); } for (int i = 0; i < ayuda.length; i++) g.text(f, ayuda[i], x + 7, y + 45 + mas + i * 10, 0xFFCFC4B6);
    }
    private static void poner(GuiGraphicsExtractor g, Taladradora t, Minecraft m, Font f) {
        boolean on = t.es(Taladradora.PONE); var e = TaladroClient.material(t); boolean sirve = Pista.sirve(e); var o = m.options; Component[] ayuda = on ? new Component[]{c("hud.parar", tecla(TaladroClient.broca)), c("hud.modos", tecla(TaladroClient.modos)), c("hud.girar", tecla(o.keyLeft), tecla(o.keyRight)), c("hud.avanzar", tecla(o.keyUp), tecla(o.keyDown))} : new Component[]{c("hud.poner", tecla(TaladroClient.broca)), c("hud.modos", tecla(TaladroClient.modos)), c("hud.cambiar")};
        Component nombre = e.getBlock().getName(), estado = c(on ? "hud.poniendo" : "hud.parada"), abajo = !sirve ? c("hud.no_sirve") : e.is(Pista.VALIOSOS) ? c("hud.gasta") : c("hud.puestos", t.puestos()); int w = Math.max(Math.max(112, f.width(estado) + 38), Math.max(f.width(nombre) + 34, f.width(abajo) + 14)); for (Component l : ayuda) w = Math.max(w, f.width(l) + 14); int h = 53 + ayuda.length * 10, x = g.guiWidth() - w - 6, y = g.guiHeight() - h - (x < g.guiWidth() / 2 + 100 ? 48 : 6);
        g.fill(x, y, x + w, y + h, 0xB8161310); g.fill(x, y, x + 2, y + h, !sirve ? 0xFFE03020 : on ? 0xFF5CE060 : 0xFF7A6E60); g.pose().pushMatrix(); g.pose().translate(x + 7, y + 5); g.pose().scale(1.6F); g.text(f, t.modo().toString(), 0, 0, 0xFF9CF08A); g.pose().popMatrix(); g.text(f, estado, x + 32, y + 8, on ? 0xFFC8FFC0 : 0xFFB8AEA2);
        g.item(new net.minecraft.world.item.ItemStack(e.getBlock()), x + 7, y + 21); g.text(f, nombre, x + 27, y + 25, sirve ? 0xFFE8E0D6 : 0xFFFF7060); g.text(f, abajo.copy().append(t.es(Taladradora.LLENO) ? "  !" : ""), x + 7, y + 40, !sirve || t.es(Taladradora.LLENO) ? 0xFFFF7060 : 0xFFA89C8C); for (int i = 0; i < ayuda.length; i++) g.text(f, ayuda[i], x + 7, y + 52 + i * 10, 0xFFCFC4B6);
    }
    private static Component c(String k, Object... a) { return Component.translatable("taladradora." + k, a); }
}
