package r34.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import r34.R34;
import r34.R34Entity;

/** Mezcla tres grabaciones del motor segun las vueltas, mas turbo, gomas, rodadura y la lluvia contra el techo para quien viaja adentro. */
final class EngineSounds {
    private static final class Loop extends AbstractTickableSoundInstance {
        private final R34Entity car; private final boolean cabin; float vol, pit = 1; int idle;
        Loop(R34Entity car, String name) { super(R34.sound(name), name.equals("lluvia_cabina") ? SoundSource.WEATHER : SoundSource.NEUTRAL, SoundInstance.createUnseededRandom()); this.car = car; cabin = name.equals("lluvia_cabina"); looping = true; delay = 0; volume = .001F; pitch = 1; relative = cabin; attenuation = cabin ? Attenuation.NONE : Attenuation.LINEAR; move(); }
        private void move() { if (cabin) { x = y = z = 0; return; } x = car.getX(); y = car.getY() + .6; z = car.getZ(); }
        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() { if (car.isRemoved() || ++idle > 40) { stop(); return; } move(); if (cabin) R34Client.cabinRain = vol; volume = Math.max(.0001F, volume + (vol - volume) * (cabin ? .12F : .5F)); pitch = Math.max(.5F, Math.min(2F, pit)); }
    }
    private static final String[] NAMES = {"_bajo", "_medio", "_alto", "turbo", "derrape", "rodadura", "lluvia_cabina", "agua_ruedas", "tierra"};
    private final java.lang.ref.WeakReference<R34Entity> ref; private final Loop[] loops = new Loop[NAMES.length]; private boolean was; private int since; private float load, boost, last, rpm = 950;
    EngineSounds(R34Entity car) { ref = new java.lang.ref.WeakReference<>(car); was = car.engineOn(); since = was ? 100 : 0; }

    private static float sm(float a, float b, float x) { float t = Math.max(0, Math.min(1, (x - a) / (b - a))); return t * t * (3 - 2 * t); }
    void tick(float throttle) {
        R34Entity car = ref.get(); if (car == null) return; Minecraft mc = Minecraft.getInstance(); boolean on = car.engineOn();
        if (on && !was) { since = 0; play(car, "arranque", 1F, 1F); } was = on; since++;
        float r = Math.max(900, car.rpm()), rising = Math.max(0, Math.min(1, (r - last) / 90 + .35f)); last = r; float th = throttle >= 0 ? throttle : rising; load += (th - load) * .35f; rpm += (r - rpm) * .7f; r = rpm;
        boolean rich = car.spec.turbo && boost > .55f && th < .2f; boost += (th * sm(2600, 4800, r) - boost) * (rich ? 1 : .12f); if (rich) play(car, "descarga", .7F, .95F + .1F * (r / 8000)); if (rich) boost = 0;
        float fade = on ? sm(14, 34, since) : 0, lo = 1 - sm(1450, 2100, r), hi = sm(3700, 5200, r), mid = Math.max(0, 1 - lo - hi), g = fade * (.38f + .62f * load), v = Math.abs(car.speed()); boolean inside = mc.player != null && mc.player.getVehicle() == car; float cab = inside ? .62f : 1; // adentro el motor llega mas apagado
        set(car, mc, 0, lo * fade * .42f * cab, r / 1000); set(car, mc, 1, mid * g * .95f * cab, r / 3000); set(car, mc, 2, hi * g * 1.1f * cab, r / 6000); set(car, mc, 3, car.spec.turbo ? fade * boost * .22f : 0, .6f + r / 8000 * .8f);
        set(car, mc, 4, Math.min(1, car.slip() * .8f), .85f + Math.min(.3f, v * .008f)); set(car, mc, 5, sm(2, 45, v) * .7f, .7f + v * .012f);
        // andando, la lluvia pega mas fuerte en el parabrisas
        set(car, mc, 6, inside && car.rainOn ? .78f + .22f * sm(4, 32, v) : 0, 1); set(car, mc, 7, car.rainOn && !inside ? sm(3, 25, v) * .8f : 0, .8f + Math.min(.5f, v * .012f));
        set(car, mc, 8, car.working() ? sm(.3f, 4, v) * .9f : 0, .8f + Math.min(.4f, v * .05f)); // palas y azadas cortando la tierra
    }
    private void set(R34Entity car, Minecraft mc, int i, float vol, float pitch) {
        Loop l = loops[i]; if (l != null && l.isStopped()) l = loops[i] = null; if (l == null) { if (vol < .01f) return; l = loops[i] = new Loop(car, i < 3 ? car.spec.motor + NAMES[i] : NAMES[i]); l.pit = pitch; mc.getSoundManager().play(l); } l.idle = 0; l.vol = vol; l.pit = pitch;
    }
    private static void play(R34Entity car, String n, float v, float p) { car.level().playLocalSound(car.getX(), car.getY() + .5, car.getZ(), R34.sound(n), SoundSource.NEUTRAL, v, p, false); }
}
