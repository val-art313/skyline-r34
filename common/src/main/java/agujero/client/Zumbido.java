package agujero.client;

import agujero.Agujero;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

final class Zumbido extends AbstractTickableSoundInstance {
    Zumbido() { super(Agujero.sonido("zumbido"), SoundSource.AMBIENT, SoundInstance.createUnseededRandom()); looping = true; delay = 0; volume = .01F; pitch = 1; relative = true; attenuation = SoundInstance.Attenuation.NONE; }
    @Override public boolean canStartSilent() { return true; }
    @Override public void tick() { float v = Cliente.volumen(); volume += (v - volume) * (v < volume ? .3F : .05F); if (Cliente.hora() < 0 && volume < .01F) stop(); }
}
