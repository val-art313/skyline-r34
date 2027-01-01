package agujero.client;

import agujero.Agujero;
import agujero.Aviso;
import agujero.nucleo.Fases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/** Lado del jugador: por donde va el evento, los sonidos, el temblor y lo que se vuela. */
public final class Cliente {
    private static int hora = -1, pulso = -1, atento, abre = -1, lluvia; private static float tiembla, tiemblaO; private static Zumbido zumbido; private static boolean aca;
    private static final java.util.Set<Integer> APAGADAS = new java.util.HashSet<>(); private static net.minecraft.client.KeyMapping tecla; /** Lo completa cada modloader. */ public static Runnable pedir = () -> { };
    public static boolean prendida(int id) { return !APAGADAS.contains(id); }
    /** La X (se puede cambiar en los controles). */ public static net.minecraft.client.KeyMapping tecla(net.minecraft.client.KeyMapping.Category c) { return tecla = new net.minecraft.client.KeyMapping("key.agujero_negro.armadura", com.mojang.blaze3d.platform.InputConstants.KEY_X, c); } public static net.minecraft.client.KeyMapping tecla() { return tecla; }
    private Cliente() { }
    /** Por donde va, o -1 si no hay evento en este mundo. */ public static float ahora(float pt) { return hora < 0 || !aca ? -1 : Math.max(0, hora - 1 + pt); }
    public static int hora() { return hora; }
    /** De 1 a 0 despues de cada tiron. */ public static float pulso(float pt) { if (pulso < 0) return 0; float k = (pulso + pt) / 26; return k >= 1 ? 0 : (1 - k) * (1 - k); }
    public static float temblor(float pt) { return tiemblaO + (tiembla - tiemblaO) * pt; }
    /** Ticks desde que se desperto, o -1. */ public static float despierta(float pt) { return abre < 0 ? -1 : abre - 1 + pt; }
    public static int atento() { return atento; } public static int lluvia() { return lluvia; }
    private static void sonar(Minecraft m, String n, float v, float tono) { m.getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(Agujero.sonido(n)), tono, v)); }

    public static void recibir(Aviso a) {
        Minecraft m = Minecraft.getInstance(); switch (a.que()) {
            case Aviso.HORA -> { if (a.valor() < 0 || hora < 0 || Math.abs(a.valor() - hora) > 6) hora = a.valor(); if (hora < 0) { pulso = -1; atento = 0; } }
            case Aviso.OJO -> { atento = a.valor(); sonar(m, "aviso", .9F, 1); } case Aviso.PULSO -> { pulso = 0; atento = 0; tiembla = Math.max(tiembla, 1.5F); sonar(m, "pulso", 1, .95F + m.level.getRandom().nextFloat() * .1F); Escombro.rafaga(m, 26); }
            case Aviso.DESPIERTA -> { abre = 0; tiembla = 0; if (m.gui.screen() != null) m.gui.setScreen(null); sonar(m, "despertar", 1, 1); } case Aviso.TIEMBLA -> tiembla = Math.max(tiembla, a.valor() / 100F * 3.2F); case Aviso.ARMADURA -> { if ((a.valor() & 1) == 1) APAGADAS.remove(a.valor() >> 1); else APAGADAS.add(a.valor() >> 1); } default -> lluvia = 110;
        }
    }
    public static void tick(Minecraft m) {
        LocalPlayer p = m.player; if (p == null || m.level == null) { APAGADAS.clear(); hora = -1; abre = -1; tiembla = tiemblaO = 0; pulso = -1; zumbido = null; return; } if (m.isPaused()) return; while (tecla != null && tecla.consumeClick()) if (agujero.Poder.cuantas(p) > 0) pedir.run(); aca = m.level.dimension() == Level.OVERWORLD; tiemblaO = tiembla; tiembla *= .9F; if (tiembla < .01F) tiembla = 0; if (atento > 0) atento--; if (lluvia > 0) lluvia--; if (pulso >= 0 && ++pulso > 30) pulso = -1; if (abre >= 0 && ++abre > 130) abre = -1;
        if (hora < 0) return; hora++; if (!aca) return; float f = Fases.fuerza(hora);
        if (hora == Fases.LLEGA) m.getMusicManager().stopPlaying(); if (hora == Fases.ABRE) { sonar(m, "apertura", 1, 1); tiembla = 4; } if (hora == Fases.TRAGA) sonar(m, "colapso", 1, 1); if (hora > Fases.TRAGA) tiembla = Math.max(tiembla, .4F + 2.2F * (hora - Fases.TRAGA) / (Fases.FIN - Fases.TRAGA));
        if (hora > 500 && (zumbido == null || zumbido.isStopped() || hora % 40 == 0 && !m.getSoundManager().isActive(zumbido))) { zumbido = new Zumbido(); m.getSoundManager().play(zumbido); } if (f > 0) { tiembla = Math.max(tiembla, .07F * f); Escombro.tick(m, f); }
    }
    /** El zumbido grave de fondo. Se corta en el silencio de antes de que se abra. */
    static float volumen() { float t = ahora(1); return t < 0 ? 0 : t < Fases.LLEGA ? .45F * Fases.entre(t, 500, Fases.LLEGA - 60) : t < Fases.ABRE ? 0 : .35F + .5F * Fases.fuerza(t); }
}
