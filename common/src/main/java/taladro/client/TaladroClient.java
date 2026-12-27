package taladro.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.WeakHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import taladro.Boton;
import taladro.Taladradora;
import taladro.Taladros;

/** Lado del jugador: teclas, sonidos y el area marcada. */
public final class TaladroClient {
    public static KeyMapping broca, apagar, modos; private static final WeakHashMap<Taladradora, Sonidos> SONIDOS = new WeakHashMap<>(); private static Marca marca; private static Taladradora mia;
    private TaladroClient() { }
    /** Crea las teclas. Cada modloader las registra a su manera. */
    public static KeyMapping[] teclas(KeyMapping.Category c) { broca = new KeyMapping("key.taladradora.broca", InputConstants.KEY_V, c); apagar = new KeyMapping("key.taladradora.apagar", InputConstants.KEY_R, c); modos = new KeyMapping("key.taladradora.modos", InputConstants.KEY_N, c); return new KeyMapping[]{broca, apagar, modos}; }
    public static void init() { Taladradora.enCliente = t -> { Minecraft m = Minecraft.getInstance(); if (m.player != null && t.distanceToSqr(m.player) < 64 * 64) SONIDOS.computeIfAbsent(t, Sonidos::new).tick(); else SONIDOS.remove(t); }; }
    public static Taladradora manejando() { var p = Minecraft.getInstance().player; return p != null && p.getVehicle() instanceof Taladradora t && t.getFirstPassenger() == p ? t : null; }
    public static Marca marca(Taladradora t) { return t == mia ? marca : null; }
    public static void tick(Minecraft m) {
        boolean b = false, r = false, o = false; while (broca.consumeClick()) b = true; while (apagar.consumeClick()) r = true; while (modos.consumeClick()) o = true; mia = manejando(); if (mia == null) { marca = null; if (m.gui.screen() instanceof ModosScreen) m.gui.setScreen(null); return; }
        boolean on = mia.es(Taladradora.PRENDIDA); if (on ? r : b) Taladros.alServidor.accept(new Boton(Boton.BROCA, on ? 0 : 1)); if (o && m.gui.screen() == null) m.gui.setScreen(new ModosScreen()); marca = new Marca(mia);
    }
}
