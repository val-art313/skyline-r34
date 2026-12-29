package ajedrez.client;

import ajedrez.TableroEntity;
import ajedrez.core.Posicion;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** El peon llego al fondo: en que se convierte. */
public final class CoronaScreen extends Screen {
    private final TableroEntity t; private final int a, b;
    CoronaScreen(TableroEntity t, int a, int b) { super(AjedrezClient.texto("corona")); this.t = t; this.a = a; this.b = b; }
    @Override public boolean isPauseScreen() { return false; }
    @Override protected void init() { int[] q = {Posicion.DAMA, Posicion.TORRE, Posicion.ALFIL, Posicion.CABALLO}; int x = width / 2 - 146, y = height / 2 - 6; for (int i = 0; i < 4; i++) { int p = q[i]; addRenderableWidget(new Boton(x + i * 74, y, 70, 24, AjedrezClient.texto("pieza." + p), null, 0, null, () -> { AjedrezClient.corona(t, a, b, p); onClose(); })); } }
    @Override public void tick() { super.tick(); if (minecraft.player == null || t.isRemoved() || !t.mirada.miTurno(minecraft.player)) onClose(); }
    @Override public void extractBackground(GuiGraphicsExtractor g) { PelusaScreen.marco(g, width / 2 - 158, height / 2 - 36, 316, 72); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) { super.extractRenderState(g); g.text(font, title, (width - font.width(title)) / 2, height / 2 - 26, 0xFFFFE3A0, true); }
}
