package novia.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import novia.*;

/** Lado del jugador: las teclas y abrir la charla. G abrazo, B beso, J de la mano; se cambian en Controles. */
public final class Cliente {
    public static KeyMapping abrazo, beso, mano; private static Object mundo;
    private Cliente() { }
    public static KeyMapping[] crear(KeyMapping.Category c) { abrazo = new KeyMapping("key.agostina.abrazo", InputConstants.KEY_G, c); beso = new KeyMapping("key.agostina.beso", InputConstants.KEY_B, c); mano = new KeyMapping("key.agostina.mano", InputConstants.KEY_J, c); Amor.abrir = n -> Minecraft.getInstance().gui.setScreen(new CharlaScreen(n)); return new KeyMapping[]{abrazo, beso, mano}; }
    private static boolean toco(KeyMapping k) { boolean b = false; while (k.consumeClick()) b = true; return b; }
    public static void tick(Minecraft m) {
        boolean a = toco(abrazo), b = toco(beso), c = toco(mano); if (m.player == null || m.level == null) { mundo = null; return; } if (mundo == null) { mundo = m.level; Frases.carpeta = m.gameDirectory.toPath(); Frases.cargar(); }
        if (a) Amor.alServidor.accept(new Orden(Orden.ABRAZO, 0)); if (b) Amor.alServidor.accept(new Orden(Orden.BESO, 0)); if (c) Amor.alServidor.accept(new Orden(Orden.MANO, 0));
    }
}
