package apagon.client;

import apagon.Aparato;
import apagon.Apagon;
import apagon.NodoBE;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;

/** Un sonido en lazo pegado a un aparato: el motor del generador o la estatica de la tele. */
final class Lazo extends AbstractTickableSoundInstance {
    private final NodoBE b; private final float tope;
    Lazo(NodoBE b, String n, float tope) { super(Apagon.sonido(n), SoundSource.BLOCKS, SoundInstance.createUnseededRandom()); this.b = b; this.tope = tope; BlockPos p = b.getBlockPos(); x = p.getX() + .5; y = p.getY() + .5; z = p.getZ() + .5; looping = true; delay = 0; volume = .01F; pitch = 1; }
    @Override public boolean canStartSilent() { return true; }
    @Override public void tick() { boolean on = !b.isRemoved() && b.getBlockState().hasProperty(Aparato.ACTIVO) && b.getBlockState().getValue(Aparato.ACTIVO); volume += ((on ? tope : 0) - volume) * .25F; pitch += ((on ? 1 : .6F) - pitch) * .2F; if (!on && volume < .01F || b.isRemoved()) stop(); }
}
