package bufona.client;

import bufona.Bufona;
import bufona.Orden;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** K: en cuatro patas. I: cambia de personaje. Se pueden cambiar en Controles. */
public final class Teclas {
    public static KeyMapping gata, modelo;
    private Teclas() { }
    public static KeyMapping[] crear(KeyMapping.Category c) { gata = new KeyMapping("key.amiga_bufona.cuatro_patas", InputConstants.KEY_K, c); modelo = new KeyMapping("key.amiga_bufona.modelo", InputConstants.KEY_I, c); return new KeyMapping[]{gata, modelo}; }
    public static void tick(Minecraft m) {
        boolean g = false, o = false; while (gata.consumeClick()) g = true; while (modelo.consumeClick()) o = true; if (m.player == null || m.level == null) return;
        if (g) Bufona.alServidor.accept(new Orden(Orden.GATA)); if (o) Bufona.alServidor.accept(new Orden(Orden.MODELO));
    }
}
