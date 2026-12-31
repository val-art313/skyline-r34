package pergamino.client.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import pergamino.client.Cliente;
import pergamino.core.Escritor;
import pergamino.core.Plano;

/** Ponerle nombre a lo que se marco en el mundo y guardarlo. */
public final class GuardarScreen extends Morado {
    private EditBox caja; private String nombre = "", falla = "";
    public GuardarScreen() { super("guardar.titulo"); }
    @Override protected void init() {
        medir(250, 104); caja = new EditBox(font, x + 8, y + 44, w - 16, 18, t("nombre")); caja.setMaxLength(48); caja.setHint(t("nombre")); caja.setValue(nombre); caja.setResponder(s -> { nombre = s; falla = ""; }); addRenderableWidget(caja); setInitialFocus(caja); int a = (w - 20) / 2; addRenderableWidget(new Boton("guardar.si", x + 8, y + h - 26, a, 18, GUARDAR, false, this::guardar).sirve(() -> !limpio().isEmpty())); addRenderableWidget(new Boton("cancelar", x + 12 + a, y + h - 26, a, 18, QUITAR, false, this::onClose));
    }
    private String limpio() { return nombre.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "").strip().replaceAll("^\\.+", ""); }
    @Override public void onClose() { Cliente.marca = null; minecraft.gui.setScreen(null); }
    @Override void fondo(GuiGraphicsExtractor g) { super.fondo(g); Cliente.Marca m = Cliente.marca; if (m == null || m.a == null || m.b == null) return; BlockPos a = m.a, b = m.b; g.text(font, t("guardar.medida", Math.abs(a.getX() - b.getX()) + 1, Math.abs(a.getY() - b.getY()) + 1, Math.abs(a.getZ() - b.getZ()) + 1), x + 8, y + 28, LILA, false); if (!falla.isEmpty()) g.text(font, t(falla), x + 8, y + 65, ROJO, false); }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent e) { if (e.key() == 257 || e.key() == 335) { guardar(); return true; } return super.keyPressed(e); }
    private void guardar() {
        String n = limpio(); Cliente.Marca m = Cliente.marca; if (n.isEmpty() || m == null || minecraft.level == null || minecraft.player == null) return; BlockPos a = m.a, b = m.b; if ((Math.abs((long) a.getX() - b.getX()) + 1) * (Math.abs(a.getY() - b.getY()) + 1) * (Math.abs((long) a.getZ() - b.getZ()) + 1) > Plano.MAXIMO / 8) { falla = "falla.grande"; return; } Path p = Cliente.carpeta.resolve(n + ".litematic"); if (Files.exists(p)) { falla = "guardar.existe"; return; }
        try { int k = Escritor.guardar(minecraft.level, a, b, n, minecraft.player.getName().getString(), p); if (k == 0) { Files.deleteIfExists(p); falla = "falla.vacio"; return; } Cliente.marca = null; minecraft.gui.setScreen(null); Cliente.aviso(t("guardada", n, miles(k))); } catch (IOException e) { Cliente.LOG.warn("No se pudo guardar {}", p, e); falla = "guardar.no"; }
    }
}
