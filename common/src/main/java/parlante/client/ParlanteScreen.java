package parlante.client;

import java.util.Locale;
import java.util.UUID;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import parlante.Ajustes;
import parlante.Mensajes;
import parlante.ParlanteEntity;
import parlante.Parlantes;
import parlante.core.Medio;
import parlante.core.Programas;
import parlante.core.Red;

/** La interfaz: el link, los botones de reproduccion, el volumen y la pantalla. */
public final class ParlanteScreen extends Screen {
    private static final int ANCHO = 312, ALTO = 206, FONDO = 0xF0141A26, BORDE = 0xFF5B8296, CLARO = 0xFFE8EEF4, GRIS = 0xFF93A3B5, AZUL = 0xFF6FA8C4, ROJO = 0xFFFF6B6B, VERDE = 0xFF7BD88F;
    private final int donde; private EditBox link; private Button sonar, repetir, calidad, modo, bajar, quitar; private Button[] saltos; private Barra barra, volumen, tamano; private String puesto; private int x, y, dedo; private double buscado = -1; private long hasta; private Component error;

    public ParlanteScreen(int donde) { super(ParlanteClient.texto("titulo")); this.donde = donde; }
    @Override public boolean isPauseScreen() { return false; }

    /** Numero del parlante que se esta tocando; null si ya no esta. */
    private UUID id() {
        Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null) return null;
        if (donde >= 0) { if (!(mc.level.getEntity(donde) instanceof ParlanteEntity e) || e.isRemoved() || mc.player.distanceToSqr(e) > 81) return null; ParlanteClient.Uno u = ParlanteClient.de(donde); return u == null ? new UUID(0, 0) : u.estado.id(); }
        Inventory v = mc.player.getInventory(); ItemStack s = v.getItem(-1 - donde); if (!s.is(Parlantes.item.get())) return null; UUID i = Ajustes.idDe(s); return i == null ? new UUID(0, 0) : i;
    }
    private ParlanteClient.Uno uno() { return ParlanteClient.de(id()); }
    private void mandar(int que, double v, String u) { UUID i = id(); ParlanteClient.Uno n = uno(); if (i != null) Parlantes.alServidor.accept(new Mensajes.Accion(donde, i, que, n == null ? 0 : n.estado.version(), v, u)); }

    @Override protected void init() {
        x = (width - ANCHO) / 2; y = Math.max(2, (height - ALTO) / 2); String antes = link == null ? null : link.getValue(); int in = x + 12, w = ANCHO - 24;
        link = addRenderableWidget(new EditBox(font, in, y + 38, w - 124, 18, ParlanteClient.texto("link"))); link.setMaxLength(2000); link.setHint(ParlanteClient.texto("link_ejemplo")); if (antes != null) link.setValue(antes);
        boton("pegar", in + w - 120, y + 37, 48, b -> { link.setValue(minecraft.keyboardHandler.getClipboard().strip()); link.moveCursorToEnd(false); error = null; }); boton("reproducir", in + w - 68, y + 37, 68, b -> poner());
        barra = addRenderableWidget(new Barra(in, y + 88, w, 12, AZUL, v -> "", true, v -> { ParlanteClient.Uno u = uno(); if (u != null && u.medio.duracion() > 0) saltar(v * u.medio.duracion()); }));
        saltos = new Button[]{boton("-30s", in, y + 116, 36, b -> mover(-30)), boton("-10s", in + 39, y + 116, 36, b -> mover(-10)), boton("+10s", in + 165, y + 116, 36, b -> mover(10)), boton("+30s", in + 204, y + 116, 36, b -> mover(30))};
        sonar = boton("seguir", in + 78, y + 116, 84, b -> { ParlanteClient.Uno u = uno(); if (u != null) { if (u.estado.sonando()) mandar(Mensajes.PAUSAR, u.medio.posicion(), ""); else mandar(Mensajes.SONAR, 0, ""); } }); quitar = boton("quitar", in + 243, y + 116, 45, b -> { mandar(Mensajes.QUITAR, 0, ""); link.setValue(""); puesto = ""; });
        boton("-", in, y + 142, 20, b -> subir(-.1)); volumen = addRenderableWidget(new Barra(in + 24, y + 145, 100, 14, VERDE, v -> ParlanteClient.texto("volumen", Math.round(v * 100)).getString(), false, v -> mandar(Mensajes.VOLUMEN, v, ""))); boton("+", in + 128, y + 142, 20, b -> subir(.1));
        repetir = boton("repetir_no", in + 156, y + 142, 86, b -> { ParlanteClient.Uno u = uno(); if (u != null) mandar(Mensajes.REPETIR, u.estado.repetir() ? 0 : 1, ""); });
        boton("-", in, y + 168, 20, b -> agrandar(-.5)); tamano = addRenderableWidget(new Barra(in + 24, y + 171, 100, 14, 0xFFC9A66B, v -> ParlanteClient.texto("pantalla", String.format(Locale.ROOT, "%.1f", metros(v))).getString(), false, v -> mandar(Mensajes.PANTALLA, metros(v), ""))); boton("+", in + 128, y + 168, 20, b -> agrandar(.5));
        calidad = boton("calidad", in + 246, y + 142, 42, b -> Opciones.otraCalidad()); modo = boton("modo." + Opciones.MODOS[Opciones.modo], in + 156, y + 168, 132, b -> Opciones.otroModo()); bajar = addRenderableWidget(Button.builder(ParlanteClient.texto("bajar"), b -> ParlanteClient.programas.bajar()).bounds(x + ANCHO / 2 - 75, y + 158, 150, 20).build()); mirar(); setInitialFocus(link);
    }
    private Button boton(String t, int bx, int by, int w, Button.OnPress p) { return addRenderableWidget(Button.builder(t.matches("[-+].*") ? Component.literal(t) : ParlanteClient.texto(t), p).bounds(bx, by, w, 20).build()); }
    private static double metros(double v) { return Math.round((Ajustes.MINIMA + v * (Ajustes.MAXIMA - Ajustes.MINIMA)) * 2) / 2.0; }
    private void poner() { String u = Red.limpiar(link.getValue()); if (u == null) { error = ParlanteClient.texto("no_es_link"); return; } error = null; buscado = -1; link.setValue(u); puesto = u; mandar(Mensajes.PONER, 0, u); }
    private void saltar(double s) { buscado = s; hasta = System.currentTimeMillis() + 1500; mandar(Mensajes.SALTAR, s, ""); }
    private void mover(double s) { ParlanteClient.Uno u = uno(); if (u == null) return; double a = Math.max(0, (buscado >= 0 ? buscado : u.medio.posicion()) + s), d = u.medio.duracion(); saltar(d > 0 ? Math.min(a, Math.max(0, d - 1)) : a); }
    private void subir(double s) { ParlanteClient.Uno u = uno(); if (u != null) mandar(Mensajes.VOLUMEN, Math.round((u.estado.volumen() + s) * 10) / 10.0, ""); }
    private void agrandar(double s) { ParlanteClient.Uno u = uno(); if (u != null) mandar(Mensajes.PANTALLA, u.estado.pantalla() + s, ""); }

    @Override public void tick() { super.tick(); dedo++; if (id() == null) { onClose(); return; } mirar(); }
    private void mirar() {
        ParlanteClient.Uno u = uno(); boolean listo = ParlanteClient.programas.listo(), hay = listo && u != null && !u.estado.url().isEmpty(), anda = hay && !u.medio.vivo() && !u.medio.imagen() && u.medio.estado() != Medio.Estado.ERROR;
        for (var c : children()) if (c instanceof AbstractWidget w) w.setVisible(listo == (w != bajar)); if (!listo) { bajar.active = ParlanteClient.programas.estado != Programas.Estado.BAJANDO; return; }
        if (u != null && puesto == null) { puesto = u.estado.url(); if (link.getValue().isEmpty()) link.setValue(puesto); } if (buscado >= 0 && System.currentTimeMillis() > hasta && (u == null || u.medio.estado() != Medio.Estado.CARGANDO && u.medio.estado() != Medio.Estado.BUSCANDO)) buscado = -1;
        for (Button b : saltos) b.active = anda; barra.active = anda && u.medio.duracion() > 0; sonar.active = quitar.active = hay; if (u == null) return; sonar.setMessage(ParlanteClient.texto(u.estado.sonando() ? "pausar" : "seguir")); repetir.setMessage(ParlanteClient.texto(u.estado.repetir() ? "repetir_si" : "repetir_no")); calidad.setMessage(ParlanteClient.texto("calidad", Opciones.calidad)); modo.setMessage(ParlanteClient.texto("modo." + Opciones.MODOS[Opciones.modo]));
        double d = u.medio.duracion(); barra.mostrar(d > 0 ? (buscado >= 0 ? buscado : u.medio.posicion()) / d : u.medio.vivo() ? 1 : 0); volumen.mostrar(u.estado.volumen()); tamano.mostrar((u.estado.pantalla() - Ajustes.MINIMA) / (Ajustes.MAXIMA - Ajustes.MINIMA));
    }
    @Override public boolean keyPressed(KeyEvent e) { if (link.isFocused() && (e.key() == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || e.key() == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER)) { poner(); return true; } return super.keyPressed(e); }

    @Override public void extractBackground(GuiGraphicsExtractor g) { g.fill(x - 1, y - 1, x + ANCHO + 1, y + ALTO + 1, BORDE); g.fill(x, y, x + ANCHO, y + ALTO, 0xFF000000 | FONDO); g.fillGradient(x, y, x + ANCHO, y + 24, 0xFF2B4152, 0xFF1A2534); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g); int in = x + 12, w = ANCHO - 24; g.text(font, title, in, y + 8, CLARO, false); Programas p = ParlanteClient.programas; ParlanteClient.Uno u = uno();
        if (!p.listo()) {
            g.textWithWordWrap(font, ParlanteClient.texto("faltan"), in, y + 36, w, CLARO, false); boolean b = p.estado == Programas.Estado.BAJANDO; if (b) { g.fill(in, y + 138, in + w, y + 146, 0xFF0B0F17); g.fill(in, y + 138, in + (int) (w * p.avance), y + 146, VERDE); centro(g, ParlanteClient.texto("bajando_que", p.paso, Math.round(p.avance * 100)), y + 126, GRIS); } else if (p.estado == Programas.Estado.ERROR) centro(g, ParlanteClient.texto("bajar_mal", p.error), y + 138, ROJO); return;
        }
        g.text(font, ParlanteClient.texto("link"), in, y + 28, GRIS, false); if (u == null) return; Medio m = u.medio; boolean hay = !u.estado.url().isEmpty(); String der = donde >= 0 ? "en_piso" : "en_mano"; Component l = ParlanteClient.texto(der); g.text(font, l, x + ANCHO - 12 - font.width(l), y + 8, GRIS, false);
        Component e; int c = GRIS; if (error != null) { e = error; c = ROJO; } else if (!hay) e = ParlanteClient.texto("sin_nada"); else switch (m.estado()) {
            case BUSCANDO, CARGANDO -> { e = ParlanteClient.texto("cargando").copy().append(".".repeat(dedo / 6 % 4)); c = AZUL; } case ERROR -> { e = ParlanteClient.texto("falla." + m.clave); c = ROJO; }
            case SONANDO -> { e = ParlanteClient.texto(m.vivo() ? "en_vivo" : m.imagen() ? "imagen" : "sonando"); c = m.vivo() ? ROJO : VERDE; } case FIN -> e = ParlanteClient.texto("termino"); default -> e = ParlanteClient.texto(u.estado.sonando() ? "cargando" : "pausado"); }
        g.text(font, corto(e.getString(), w), in, y + 74, c, false); String t = !hay ? "" : m.estado() == Medio.Estado.ERROR ? m.detalle : m.titulo().isEmpty() ? u.estado.url() : m.titulo(); g.text(font, corto(t, w), in, y + 62, CLARO, false);
        if (hay && !m.imagen() && m.estado() != Medio.Estado.ERROR) { String s = tiempo(buscado >= 0 ? buscado : m.posicion()) + (m.duracion() > 0 ? " / " + tiempo(m.duracion()) : ""); g.text(font, s, in + w - font.width(s), y + 74, GRIS, false); }
        if (donde < 0) centro(g, ParlanteClient.texto("solo_audio"), y + 192, GRIS); else centro(g, ParlanteClient.texto("agarrar"), y + 192, GRIS);
    }
    private void centro(GuiGraphicsExtractor g, Component c, int cy, int color) { String s = corto(c.getString(), ANCHO - 16); g.text(font, s, x + (ANCHO - font.width(s)) / 2, cy, color, false); }
    private String corto(String s, int w) { s = s.replaceAll("[\\p{Cntrl}\u00a7]", " "); if (font.width(s) <= w) return s; return font.plainSubstrByWidth(s, w - font.width("...")) + "..."; }
    static String tiempo(double s) { long t = (long) Math.max(0, s); return t >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60) : String.format(Locale.ROOT, "%d:%02d", t / 60, t % 60); }

    /** Una barra para arrastrar: el tiempo, el volumen o el tamano. */
    private final class Barra extends AbstractSliderButton {
        private final int color; private final DoubleFunction<String> texto; private final boolean alSoltar; private final DoubleConsumer cambia; private boolean agarrada; private long toque;
        Barra(int x, int y, int w, int h, int color, DoubleFunction<String> texto, boolean alSoltar, DoubleConsumer cambia) { super(x, y, w, h, Component.empty(), 0); this.color = color; this.texto = texto; this.alSoltar = alSoltar; this.cambia = cambia; }
        /** El valor que dice el servidor, salvo que se este moviendo la barra. */ void mostrar(double v) { if (!agarrada && System.currentTimeMillis() - toque > 400) value = Math.max(0, Math.min(1, v)); }
        @Override protected void updateMessage() { setMessage(Component.literal(texto.apply(value))); }
        @Override protected void applyValue() { toque = System.currentTimeMillis(); if (!alSoltar || !agarrada) cambia.accept(value); }
        @Override public void onClick(MouseButtonEvent e, boolean doble) { agarrada = true; super.onClick(e, doble); }
        @Override public void onRelease(MouseButtonEvent e) { super.onRelease(e); if (agarrada) { agarrada = false; toque = System.currentTimeMillis(); if (alSoltar) cambia.accept(value); } }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g) {
            int a = getX(), b = getY(), w = getWidth(), h = getHeight(), n = (int) (w * value); boolean on = isActive(), sobre = on && (isHovered() || agarrada); g.fill(a, b, a + w, b + h, sobre ? 0xFF9DB7C6 : 0xFF34465A); g.fill(a + 1, b + 1, a + w - 1, b + h - 1, 0xFF0B0F17);
            if (n > 1) g.fill(a + 1, b + 1, a + Math.min(w - 1, n), b + h - 1, on ? color : 0xFF47566A); if (on && alSoltar) g.fill(Math.max(a, Math.min(a + w - 3, a + n - 1)), b - 1, Math.max(a, Math.min(a + w - 3, a + n - 1)) + 3, b + h + 1, 0xFFFFFFFF); String s = texto.apply(value); if (!s.isEmpty()) g.text(font, s, a + (w - font.width(s)) / 2, b + (h - 8) / 2, 0xFFFFFFFF, true); if (agarrada && alSoltar) { ParlanteClient.Uno u = uno(); if (u != null && u.medio.duracion() > 0) { String t = tiempo(value * u.medio.duracion()); g.text(font, t, Math.max(a, Math.min(a + w - font.width(t), a + n - font.width(t) / 2)), b + h + 3, 0xFFFFFFFF, true); } }
        }
    }
}
