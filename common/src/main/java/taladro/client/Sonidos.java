package taladro.client;

import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import taladro.Taladradora;
import taladro.Taladros;

/** El motor y la broca: dos grabaciones en lazo que siguen a la maquina. */
final class Sonidos {
    private static final class Lazo extends AbstractTickableSoundInstance {
        private final Taladradora t; float quiere, tono = 1; int solo;
        Lazo(Taladradora t, String n) { super(Taladros.sonido(n), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom()); this.t = t; looping = true; delay = 0; volume = .001F; pitch = 1; mover(); }
        private void mover() { Vec3 p = t.adelante(1); x = p.x; y = p.y; z = p.z; }
        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() { if (t.isRemoved() || ++solo > 40) { stop(); return; } mover(); volume = Math.max(.0001F, volume + (quiere - volume) * .3F); pitch = Math.max(.5F, Math.min(2, pitch + (tono - pitch) * .3F)); }
    }
    private final WeakReference<Taladradora> de; private int corte; private final Lazo[] lazos = new Lazo[2]; Sonidos(Taladradora t) { de = new WeakReference<>(t); }
    void tick() {
        Taladradora t = de.get(); if (t == null) return; boolean gira = t.es(Taladradora.GIRA), marcha = t.es(Taladradora.MARCHA), corta; if (t.avance() > 0) corte = 12; else if (corte > 0) corte--; corta = corte > 0; /* entre capa y capa no baja el sonido */ float chica = 1.35F - .35F * t.escala; // la chica suena mas aguda
        poner(t, 0, "motor", t.isVehicle() ? marcha || gira ? .55F : .35F : 0, (marcha ? 1.12F : .9F) * chica); poner(t, 1, "taladrar", gira ? corta ? .75F : .28F : 0, (corta ? .95F : 1.12F) * chica);
    }
    private void poner(Taladradora t, int i, String n, float vol, float tono) { Lazo l = lazos[i]; if (l != null && l.isStopped()) l = lazos[i] = null; if (l == null) { if (vol < .01F) return; l = lazos[i] = new Lazo(t, n); Minecraft.getInstance().getSoundManager().play(l); } l.solo = 0; l.quiere = vol; l.tono = tono; }
}
