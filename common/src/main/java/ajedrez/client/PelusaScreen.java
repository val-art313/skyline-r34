package ajedrez.client;

import ajedrez.*;
import ajedrez.core.*;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Hablar con Pelusa: elegir la dificultad, o ver la partida que se esta jugando. */
public final class PelusaScreen extends Screen {
    private static final Identifier CARA = Ajedrez.id("textures/gui/pelusa.png"); private static final int W = 336, H = 208; private static int color; // 0 blancas, 1 negras, 2 al azar
    private final TableroEntity t; private int x, y; private boolean jugaba, seguro;
    public PelusaScreen(TableroEntity t) { super(AjedrezClient.texto("titulo")); this.t = t; }
    @Override public boolean isPauseScreen() { return false; }
    private boolean mio() { return minecraft.player != null && t.esDe(minecraft.player); }
    @Override protected void init() {
        x = (width - W) / 2; y = Math.max(2, (height - H) / 2); jugaba = t.jugando(); int in = x + 118, w = W - 130;
        if (!jugaba) {
            for (int i = 0; i < 3; i++) { int k = i; addRenderableWidget(new Boton(in + i * 69, y + 72, 67, 18, AjedrezClient.texto("color." + i), null, 0, () -> color == k, () -> color = k)); }
            int[] c = {0xFF6FCF6A, 0xFFF0B63C, 0xFFE2503F}; for (int i = 0; i < 3; i++) { int k = i; addRenderableWidget(new Boton(in, y + 97 + i * 33, w, 30, AjedrezClient.texto("nivel." + i), AjedrezClient.texto("nivel." + i + ".que"), c[i], null, () -> { AjedrezClient.pedir(t, Accion.EMPEZAR, k, color); onClose(); })); }
            addRenderableWidget(new Boton(x + 10, y + 181, 98, 18, AjedrezClient.texto("guia"), null, 0xFF3F8CFF, null, () -> minecraft.gui.setScreen(new GuiaScreen(this))));
        } else {
            boolean m = mio(); Boton r = addRenderableWidget(new Boton(x + 10, y + 118, 98, 18, AjedrezClient.texto("reclamar"), null, 0, null, () -> { AjedrezClient.pedir(t, Accion.RECLAMAR, 0, 0); onClose(); })); r.active = m && t.mirada.partida.reclamo() != null;
            Boton o = addRenderableWidget(new Boton(x + 10, y + 139, 98, 18, AjedrezClient.texto("tablas"), null, 0, null, () -> { AjedrezClient.pedir(t, Accion.TABLAS, 0, 0); onClose(); })); o.active = m && t.mirada.miTurno(minecraft.player);
            Boton a = addRenderableWidget(new Boton(x + 10, y + 160, 98, 18, AjedrezClient.texto(seguro ? "seguro" : "abandonar"), null, seguro ? 0xFFE2503F : 0, null, () -> { if (seguro) { AjedrezClient.pedir(t, Accion.ABANDONAR, 0, 0); onClose(); } else { seguro = true; rebuildWidgets(); } })); a.active = m;
            addRenderableWidget(new Boton(x + 10, y + 181, 98, 18, AjedrezClient.texto(AjedrezClient.ayudas ? "ayudas_si" : "ayudas_no"), null, 0, null, () -> { AjedrezClient.ayudas = !AjedrezClient.ayudas; rebuildWidgets(); })); int m2 = (w - 4) / 2; addRenderableWidget(new Boton(in + m2 + 4, y + 181, m2, 18, AjedrezClient.texto("volver"), null, 0, null, this::onClose)); addRenderableWidget(new Boton(in, y + 181, m2, 18, AjedrezClient.texto("guia"), null, 0, null, () -> minecraft.gui.setScreen(new GuiaScreen(this))));
            Boton c = addRenderableWidget(new Boton(in, y + 160, m2, 18, AjedrezClient.texto("consejo"), null, 0xFF3F8CFF, null, () -> { AjedrezClient.pedir(t, Accion.CONSEJO, 0, 0); onClose(); })); c.active = m && t.mirada.miTurno(minecraft.player); Boton d = addRenderableWidget(new Boton(in + m2 + 4, y + 160, m2, 18, AjedrezClient.texto("deshacer"), null, 0, null, () -> { AjedrezClient.pedir(t, Accion.DESHACER, 0, 0); onClose(); })); d.active = c.active && t.deshace() && t.mirada.partida.jugadas.size() > (t.negras() ? 2 : 1);
        }
    }
    @Override public void tick() { super.tick(); if (t.isRemoved() || minecraft.player == null || minecraft.player.distanceToSqr(t) > 100) onClose(); else if (jugaba != t.jugando()) { seguro = false; rebuildWidgets(); } }
    static void marco(GuiGraphicsExtractor g, int x, int y, int w, int h) { g.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF1B100A); g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFC99A45); g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF1B100A); g.fillGradient(x, y, x + w, y + h, 0xFF3A2317, 0xFF26160E); }
    @Override public void extractBackground(GuiGraphicsExtractor g) { marco(g, x, y, W, H); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        g.fill(x + 9, y + 9, x + 109, y + 109, 0xFFC99A45); g.blit(CARA, x + 10, y + 10, x + 108, y + 108, 0, 1, 0, 1); int in = x + 118, w = W - 130; Partida p = t.mirada.partida;
        if (!jugaba) {
            g.fill(in, y + 10, in + w, y + 58, 0xFFFFFDF8); for (int i = 0; i < 5; i++) g.fill(in - 5 + i, y + 24 + i, in - 4 + i, y + 34 - i, 0xFFFFFDF8); boolean otra = t.hubo() && p.termino(); g.textWithWordWrap(font, AjedrezClient.texto(otra ? "pregunta_otra" : "pregunta"), in + 7, y + 16, w - 12, 0xFF33261F, false); g.text(font, AjedrezClient.texto("con"), in, y + 62, 0xFFD9BE98, false);
            if (otra) { Component f = fin(p); int k = 0; for (var l : font.split(f, 98)) g.text(font, l, x + 10, y + 118 + 10 * k++, 0xFFFFE3A0, false); } else { int k = 0; for (var l : font.split(AjedrezClient.texto("como"), 98)) g.text(font, l, x + 10, y + 118 + 10 * k++, 0xFFD9BE98, false); }
        } else {
            g.text(font, AjedrezClient.texto("contra", t.nombre()), in, y + 12, 0xFFFFF4DE, true); g.text(font, AjedrezClient.texto("nivel." + t.nivel()).copy().append(" - ").append(AjedrezClient.texto(p.pos.turnoNegro == t.negras() ? "turno_tuyo" : "turno_pelusa")), in, y + 24, 0xFFD9BE98, false); g.fill(in, y + 38, in + w, y + 155, 0xFF170D08);
            List<String> n = p.notas; int filas = (n.size() + 1) / 2, de = Math.max(0, filas - 11); if (n.isEmpty()) g.text(font, AjedrezClient.texto("sin_jugadas"), in + 6, y + 44, 0xFF8B7B6D, false); for (int i = de; i < filas; i++) { int yy = y + 43 + (i - de) * 10; g.text(font, (i + 1) + ".", in + 6, yy, 0xFF8B7B6D, false); g.text(font, n.get(i * 2), in + 36, yy, 0xFFFFF4DE, false); if (i * 2 + 1 < n.size()) g.text(font, n.get(i * 2 + 1), in + 110, yy, 0xFFFFF4DE, false); }
            if (p.pos.jaque()) g.text(font, AjedrezClient.texto("jaque"), in + w - font.width(AjedrezClient.texto("jaque")), y + 24, 0xFFFF6B5A, true);
        }
        super.extractRenderState(g);
    }
    /** Como termino la ultima partida. */
    private Component fin(Partida p) { String q = p.gano() < 0 ? "empate" : p.gano() == 1 == t.negras() ? "ganaste" : "gano_pelusa"; return AjedrezClient.texto("fin." + q).copy().append(" ").append(AjedrezClient.texto("fin." + p.fin().name().toLowerCase(java.util.Locale.ROOT))); }
}
