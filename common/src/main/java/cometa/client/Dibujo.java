package cometa.client;

import cometa.Cometa;
import cometa.Tabla;
import cometa.core.Animo;
import cometa.core.Cinta;
import cometa.core.Giro;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Lo que cada tabla tiene en el juego de cada uno: animacion, estela, particulas y sonidos. */
public final class Dibujo {
    public final Animo animo = new Animo(); public final Cinta cinta = new Cinta(); private final Animo.Datos datos = new Animo.Datos(); private final Animo.Cuadro q = new Animo.Cuadro(); private final Tabla t; private Vec3 antes; private float giroAntes; private int truco, desde; private boolean visto, turboAntes; private final Lazo[] lazos = new Lazo[2]; public int ticks;
    Dibujo(Tabla t) { this.t = t; truco = t.truco(); }
    public int trucoActual() { return datos.truco; }

    void tick() {
        Vec3 p = t.position(); float g = t.getYRot(); if (antes == null || antes.distanceToSqr(p) > 100) { antes = p; giroAntes = g; cinta.borrar(); } Vec3 d = p.subtract(antes); double r = Math.toRadians(g); ticks++;
        datos.avance = (float) (-Math.sin(r) * d.x + Math.cos(r) * d.z); datos.sube = (float) d.y; datos.giro = Mth.wrapDegrees(g - giroAntes); antes = p; giroAntes = g; datos.alguien = t.isVehicle(); datos.turbo = t.es(Tabla.TURBO); datos.freno = t.es(Tabla.FRENO); datos.sentado = t.es(Tabla.SENTADO); datos.acelera = t.es(Tabla.ACELERA);
        if (t.truco() != truco) { truco = t.truco(); datos.truco = truco & 255; desde = 0; } if (datos.truco != 0 && ++desde > Animo.dura(datos.truco)) datos.truco = 0; datos.desdeTruco = desde; if (!datos.alguien) datos.truco = 0;
        animo.tick(datos); animo.cuadro(1, q); double[][] m = marco(q, p.x, p.y + Tabla.CENTRO, p.z, g); cinta.agregar(m[0][0], m[0][1], m[0][2], m[1][0], m[1][1], m[1][2], m[2][0], m[2][1], m[2][2], fuerza()); particulas(m, d); sonidos();
    }
    public float fuerza() { return fuerza(1); } public float fuerza(float p) { return Math.min(1, animo.fuerza(p) * .75F + Math.min(.25F, animo.vel(p) * .6F)); }
    /** Cola de la tabla en el mundo, y hacia donde quedan su izquierda y su arriba. */
    static double[][] marco(Animo.Cuadro q, double x, double y, double z, float giro) {
        Giro v = Giro.y(-giro), r = v.por(q.tabla); return new double[][]{{x + v.px(q.tx, q.ty, q.tz) + r.px(0, .03F, -1.38F), y + q.ty + r.py(0, .03F, -1.38F), z + v.pz(q.tx, q.ty, q.tz) + r.pz(0, .03F, -1.38F)}, {r.a, r.d, r.g}, {r.b, r.e, r.h}};
    }

    private void particulas(double[][] m, Vec3 d) {
        Level l = t.level(); RandomSource a = l.getRandom(); float f = animo.fuerza(); boolean turbo = datos.turbo && animo.vel() > .9F; double x = m[0][0], y = m[0][1], z = m[0][2];
        if (turbo && !turboAntes) { for (int k = 0; k < 26; k++) { double g = k / 26.0 * Math.PI * 2, c = Math.cos(g) * .28, s = Math.sin(g) * .28; l.addParticle(ParticleTypes.FLAME, x, y, z, m[1][0] * c + m[2][0] * s - d.x * .1, m[1][1] * c + m[2][1] * s, m[1][2] * c + m[2][2] * s - d.z * .1); } l.playLocalSound(t.getX(), t.getY(), t.getZ(), Cometa.sonido("turbo"), SoundSource.PLAYERS, .9F, 1, false); } turboAntes = turbo;
        for (int k = 0; k < 3; k++) if (a.nextFloat() < f * .8F) { double u = 1.15 + a.nextDouble(), h = (a.nextDouble() - .5) * .6; /* atras de donde se dibuja la tabla y lejos del ojo: si no, aparecen de golpe encima y titilan */ if (cercaDelOjo(x - d.x * u, y - d.y * u, z - d.z * u)) continue; l.addParticle(turbo && k == 0 ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME, x - d.x * u + m[1][0] * h, y - d.y * u + (a.nextDouble() - .5) * .15, z - d.z * u + m[1][2] * h, d.x * .12 + (a.nextDouble() - .5) * .04, d.y * .12 + (a.nextDouble() - .5) * .04, d.z * .12 + (a.nextDouble() - .5) * .04); }
        if (animo.vel() < .3F) return; BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); for (int k = 0; k < 3; k++) { b.set(Mth.floor(x), Mth.floor(t.getY() + .1) - k, Mth.floor(z)); BlockState e = l.getBlockState(b); if (e.isAir()) continue; double alto = b.getY() + (e.getFluidState().isEmpty() ? 1 : .9); if (t.getY() - alto > 1.3) break;
            if (!e.getFluidState().isEmpty()) for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2 + f * 4; j++) l.addParticle(e.getFluidState().is(net.minecraft.tags.FluidTags.LAVA) ? ParticleTypes.LAVA : ParticleTypes.SPLASH, x + m[1][0] * .35 * s, alto + .05, z + m[1][2] * .35 * s, m[1][0] * s * .3, .25, m[1][2] * s * .3); else if (f > .2F && a.nextFloat() < f) l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, e), x + (a.nextDouble() - .5) * .6, alto + .05, z + (a.nextDouble() - .5) * .6, -d.x * .1, .12, -d.z * .1); break; }
    }

    private static boolean cercaDelOjo(double x, double y, double z) { var e = Minecraft.getInstance().getCameraEntity(); return e != null && ojo(e).distanceToSqr(x, y, z) < 9; }
    /** Donde esta la camara, mas o menos: en tercera persona, cuatro bloques atras de los ojos. */ private static Vec3 ojo(net.minecraft.world.entity.Entity e) { var c = Minecraft.getInstance().options.getCameraType(); Vec3 v = e.getEyePosition(); return c.isFirstPerson() ? v : v.add(e.getViewVector(1).scale(c.isMirrored() ? 4 : -4)); }

    // ---------------------------------------------------------------- sonidos en lazo
    private static final class Lazo extends AbstractTickableSoundInstance {
        private final Tabla t; float quiere, tono = 1; int solo;
        Lazo(Tabla t, String n) { super(Cometa.sonido(n), SoundSource.PLAYERS, SoundInstance.createUnseededRandom()); this.t = t; looping = true; delay = 0; volume = .001F; pitch = 1; x = t.getX(); y = t.getY(); z = t.getZ(); }
        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() { if (t.isRemoved() || ++solo > 40) { stop(); return; } x = t.getX(); y = t.getY(); z = t.getZ(); volume = Math.max(.0001F, volume + (quiere - volume) * .2F); pitch = Math.max(.5F, Math.min(2, pitch + (tono - pitch) * .2F)); }
    }
    private void sonidos() { float f = animo.fuerza(); lazo(0, "zumbido", datos.alguien ? .30F + .15F * f : .10F, .85F + .45F * f); lazo(1, "viento", f * .7F, .8F + .4F * f + Math.abs(animo.curva()) * .1F); }
    private void lazo(int i, String n, float vol, float tono) { Lazo l = lazos[i]; if (l != null && l.isStopped()) l = lazos[i] = null; if (l == null) { if (vol < .02F) return; l = lazos[i] = new Lazo(t, n); Minecraft.getInstance().getSoundManager().play(l); } l.solo = 0; l.quiere = vol; l.tono = tono; }
}
