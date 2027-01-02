package novia.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import novia.*;
import novia.core.Gesto;

/** Charlar con Agostina: ella se sigue viendo arriba, y abajo esta lo que dice y lo que se puede hacer. */
public final class CharlaScreen extends Screen {
    private static final Identifier RETRATOS = Amor.id("textures/gui/retratos.png"); private static final int H = 112, CARA = 92;
    private final Novia n; private boolean ropas, sentada, mano; private int x, y, w, edad;
    public CharlaScreen(Novia n) { super(Component.translatable("entity.agostina.agostina")); this.n = n; }
    public static boolean abiertaCon(Novia n) { return Minecraft.getInstance().gui.screen() instanceof CharlaScreen s && s.n == n; }
    @Override public boolean isPauseScreen() { return false; }
    private static Component tx(String k) { return Component.translatable("agostina.boton." + k); }
    private void pide(int que, int dato, boolean cierra) { Amor.alServidor.accept(new Orden(que, dato)); if (cierra) onClose(); }
    @Override protected void init() {
        w = Math.min(430, width - 8); x = (width - w) / 2; y = height - H - 6; sentada = n.sentada(); mano = n.deLaMano(); int in = x + CARA + 16, an = (w - CARA - 22 - 9) / 4, f = y + 54; if (ropas) { for (int i = 0; i < Novia.ROPAS; i++) { int k = i; pon(in, f, an, i, tx("ropa" + i), n.ropa() == k, () -> { pide(Orden.ROPA, k, false); ropas = false; rebuildWidgets(); }); } pon(in, f, an, 11, tx("volver"), false, () -> { ropas = false; rebuildWidgets(); }); return; }
        pon(in, f, an, 0, tx("charlar"), false, () -> pide(Orden.CHARLA, 0, false)); pon(in, f, an, 1, tx("lindo"), false, () -> pide(Orden.LINDO, 0, false)); pon(in, f, an, 2, tx("recuerdo"), false, () -> pide(Orden.RECUERDO, 0, false)); pon(in, f, an, 3, tx("bailar"), false, () -> pide(Orden.BAILE, 0, true));
        pon(in, f, an, 4, tx("abrazo"), false, () -> pide(Orden.ABRAZO, 0, true)); pon(in, f, an, 5, tx("beso"), false, () -> pide(Orden.BESO, 0, true)); pon(in, f, an, 6, tx("flor"), false, () -> pide(Orden.FLOR, 0, false)); pon(in, f, an, 7, tx(mano ? "soltar" : "mano"), mano, () -> pide(Orden.MANO, 0, true));
        pon(in, f, an, 8, tx(sentada ? "veni" : "quedate"), sentada, () -> pide(Orden.QUEDATE, 0, false)); pon(in, f, an, 9, tx("ropa"), false, () -> { ropas = true; rebuildWidgets(); }); pon(in, f, an, 11, tx("cerrar"), false, this::onClose);
    }
    private void pon(int in, int f, int an, int i, Component t, boolean m, Runnable r) { addRenderableWidget(new Boton(in + i % 4 * (an + 3), f + i / 4 * 18, an, 16, t, m, r)); }
    @Override public void tick() { super.tick(); edad++; if (n.isRemoved() || minecraft.player == null || minecraft.player.distanceToSqr(n) > 144) onClose(); else if (sentada != n.sentada() || mano != n.deLaMano()) rebuildWidgets(); }
    /** Que cara pone: fila la ropa, columna la expresion. */
    private int cara() { Gesto g = n.haciendo; if (n.habla() && n.fraseT / 3 % 2 == 0) return 4; if (g == Gesto.BESO_VOLADOR) return 3; if (g == Gesto.RIE || g == Gesto.SALUDA || g == Gesto.CORAZON || g == Gesto.GIRA || g == Gesto.RECIBE_FLOR) return 2; return edad % 83 < 4 ? 1 : n.fraseT < n.fraseDura ? 5 : 0; }
    @Override public void extractBackground(GuiGraphicsExtractor g) {
        g.fill(x - 2, y - 2, x + w + 2, y + H + 2, 0xFF7A2C4B); g.fill(x - 1, y - 1, x + w + 1, y + H + 1, 0xFFFFB3CB); g.fillGradient(x, y, x + w, y + H, 0xF04A1F36, 0xF0331527); g.fill(x + 6, y + 6, x + 8 + CARA, y + 8 + CARA, 0xFFFFB3CB); g.fillGradient(x + 7, y + 7, x + 7 + CARA, y + 7 + CARA, 0xFFFFD6E2, 0xFFF2A2BE);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int c = cara(), r = n.ropa(), in = x + CARA + 16, an = w - CARA - 22; g.blit(RETRATOS, x + 7, y + 7, x + 7 + CARA, y + 7 + CARA, c / 6F, (c + 1) / 6F, r / 6F, (r + 1) / 6F); g.text(font, title, in, y + 7, 0xFFFFB3CB, true);
        int a = n.carinio(), cx = x + w - 6 - 10 * 9; for (int i = 0; i < 10; i++) corazon(g, cx + i * 9, y + 7, a >= (i + 1) * 10 ? 2 : a >= i * 10 + 5 ? 1 : 0);
        g.fill(in, y + 18, in + an, y + 50, 0xFFFFF8FA); String t = n.fraseT < 9999 ? n.frase.substring(0, Math.min(n.frase.length(), n.fraseT * 2)) : Component.translatable("agostina.que_hacemos").getString(); int k = 0; for (var l : font.split(Component.literal(t), an - 10)) { if (k > 2) break; g.text(font, l, in + 5, y + 20 + 10 * k++, 0xFF4A2438, false); }
        super.extractRenderState(g);
    }
    /** 0 vacio, 1 por la mitad, 2 lleno. */
    private static void corazon(GuiGraphicsExtractor g, int x, int y, int que) { String[] f = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."}; for (int j = 0; j < 6; j++) for (int i = 0; i < 7; i++) if (f[j].charAt(i) == '#') g.fill(x + i, y + j, x + i + 1, y + j + 1, que == 2 || que == 1 && i < 4 ? j == 1 && i == 1 ? 0xFFFFD0DC : 0xFFFF4F79 : 0xFF6E3A50); }
}
