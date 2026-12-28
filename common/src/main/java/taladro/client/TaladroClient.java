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
    public static KeyMapping broca, modos; private static final WeakHashMap<Taladradora, Sonidos> SONIDOS = new WeakHashMap<>(); private static Marca marca; private static Taladradora mia;
    private TaladroClient() { }
    /** Crea las teclas. Cada modloader las registra a su manera. */
    public static KeyMapping[] teclas(KeyMapping.Category c) { broca = new KeyMapping("key.taladradora.prender", InputConstants.KEY_R, c); /* en la 1.0.0 era "broca" con la V: con otro nombre, el juego no recupera la tecla vieja */ modos = new KeyMapping("key.taladradora.modos", InputConstants.KEY_N, c); return new KeyMapping[]{broca, modos}; }
    public static void init() { Taladradora.enCliente = t -> { Minecraft m = Minecraft.getInstance(); if (m.player != null && t.distanceToSqr(m.player) < 64 * 64) SONIDOS.computeIfAbsent(t, Sonidos::new).tick(); else SONIDOS.remove(t); }; }
    public static Taladradora manejando() { var p = Minecraft.getInstance().player; return p != null && p.getVehicle() instanceof Taladradora t && t.getFirstPassenger() == p ? t : null; }
    /** 1 si esta parada y 0 si anda: con la broca apagada, la marca pegada a los bloques solo se ve al frenar; andando la acompana un marco. */ private static float quieta, quietaO; static float quieta(float pt) { return mia == null || mia.es(Taladradora.PRENDIDA) || mia.modo().pone() ? 1 : quietaO + (quieta - quietaO) * pt; }
    public static Marca marca(Taladradora t) { return t == mia ? marca : null; }
    /** El bloque que se va a poner: el que esta cargado o, antes de empezar, el de la mano. */
    public static net.minecraft.world.level.block.state.BlockState material(Taladradora t) { var p = Minecraft.getInstance().player; var e = t.es(Taladradora.PONE | Taladradora.PRENDIDA) || p == null ? null : taladro.Pista.deMano(p.getMainHandItem()); return e == null ? t.material() : e; }
    public static void tick(Minecraft m) {
        boolean b = false, o = false; while (broca.consumeClick()) b = !b; while (modos.consumeClick()) o = true; mia = manejando(); if (mia == null) { marca = null; if (m.gui.screen() instanceof ModosScreen) m.gui.setScreen(null); return; }
        boolean on = mia.es(Taladradora.PRENDIDA | Taladradora.PONE); if (b) Taladros.alServidor.accept(new Boton(Boton.BROCA, on ? 0 : 1)); if (o && m.gui.screen() == null) m.gui.setScreen(new ModosScreen()); marca = new Marca(mia); boolean anda = mia.es(Taladradora.MARCHA) || Math.abs(net.minecraft.util.Mth.wrapDegrees(mia.giro - mia.giroO)) > .3F; quietaO = quieta; quieta += ((anda ? 0 : 1) - quieta) * .3F;
    }
}
