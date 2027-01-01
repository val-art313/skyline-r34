package cuerpovivo.cliente;

import cuerpovivo.CuerpoVivo;
import cuerpovivo.Hace;
import cuerpovivo.nucleo.Datos;
import cuerpovivo.nucleo.Giro;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Agarrarse de un borde, correrse de costado y subir. Mueve solamente al jugador de esta computadora. */
public final class Trepar {
    /** Los pies cuelgan a esta distancia por debajo del borde. */
    public static final double LARGO = 1.75;
    private static final int SUBIDA = 13;
    public static int estado = Datos.LIBRE;
    public static Direction pared = Direction.NORTH;
    public static double borde;
    public static float costado;
    private static int tics, descanso, enAire, aviso;
    private static double desde;
    private static boolean espacioAntes;
    /** Recien subido: el espacio que venia apretado no hace saltar hasta soltarlo. Caminar se puede enseguida. */
    public static boolean frenaSalto;
    private Trepar() { }

    /** Mientras esta agarrado las teclas de caminar no mueven los pies. */
    public static boolean agarrado() { return estado != Datos.LIBRE; }
    static void olvidar() { estado = Datos.LIBRE; costado = 0; tics = 0; frenaSalto = false; }

    static void tick(Minecraft m) {
        LocalPlayer p = m.player; Options o = m.options;
        boolean teclas = m.gui.screen() == null, espacio = teclas && o.keyJump.isDown(), toca = espacio && !espacioAntes; espacioAntes = espacio;
        if (!o.keyJump.isDown()) frenaSalto = false;
        if (descanso > 0) descanso--;
        boolean puede = Config.trepar && p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying && !p.isFallFlying() && !p.isInWater() && !p.isInLava() && !p.isSleeping() && !p.isSwimming() && !Convive.garras(p) && !Convive.sinPeso(p) && !(p.onClimbable() && !agarrado());
        if (!puede) { soltar(0); enAire = 0; return; }
        enAire = p.onGround() ? 0 : enAire + 1; tics++;
        switch (estado) {
            case Datos.CUELGA -> colgado(p, o, teclas, toca);
            case Datos.TREPA -> subiendo(p, o, teclas && o.keyShift.isDown());
            default -> buscar(p, teclas && o.keyUp.isDown() && !o.keyShift.isDown(), espacio);
        }
        if (agarrado() && ++aviso >= 6) avisar();
    }

    private static void buscar(LocalPlayer p, boolean adelante, boolean espacio) {
        Vec3 v = p.getDeltaMovement(); if (descanso > 0 || !adelante || enAire < 3 || v.y > .16 || !espacio && v.y > -.3) return;
        Direction d = p.getDirection(); double b = altura(p, p.position(), d), falta = b - p.getY();
        if (Double.isNaN(b) || falta < 1.2 || falta > 2.12 || !entra(p, d, b)) return;
        estado = Datos.CUELGA; pared = d; borde = b; tics = 0; costado = 0; p.setSprinting(false); p.resetFallDistance();
        p.setDeltaMovement(d.getStepX() * .08, v.y * .3, d.getStepZ() * .08); p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), .8F, .9F); polvo(p, 5); avisar();
    }

    private static void colgado(LocalPlayer p, Options o, boolean teclas, boolean toca) {
        double b = altura(p, p.position(), pared); if (Double.isNaN(b)) { if (tics > 1) soltar(8); return; }
        borde = b; if (teclas && o.keyShift.isDown() || p.onGround() && tics > 4) { soltar(14); return; }
        double mira = Math.cos(Math.toRadians(p.getYRot() - pared.toYRot()));
        if (toca && mira < -.2) { // de espaldas a la pared: se tira para afuera
            soltar(10); p.setDeltaMovement(-pared.getStepX() * .28, .42, -pared.getStepZ() * .28); p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), .8F, .7F); return;
        }
        if (toca && entra(p, pared, b)) { estado = Datos.TREPA; tics = 0; desde = p.getY(); costado = 0; p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), .7F, .75F); avisar(); return; }
        float l = !teclas ? 0 : (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0); if (mira < 0) l = -l;
        Direction iz = pared.getCounterClockWise(); double x = 0, z = 0;
        if (l != 0) {
            double b2 = altura(p, p.position().add(iz.getStepX() * l * .32, 0, iz.getStepZ() * l * .32), pared);
            if (!Double.isNaN(b2) && Math.abs(b2 - b) < .02) { x = iz.getStepX() * l * .062; z = iz.getStepZ() * l * .062; } else l = 0;
        }
        costado = -l; p.resetFallDistance(); p.setDeltaMovement(x + pared.getStepX() * .03, Math.clamp((b - LARGO - p.getY()) * .4, -.25, .25), z + pared.getStepZ() * .03);
        if (l != 0 && tics % 8 == 0) { p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), .3F, 1.1F); polvo(p, 1); }
    }

    /** Sube siguiendo una curva: arranca con esfuerzo, se empuja y apoya suave. */
    private static void subiendo(LocalPlayer p, Options o, boolean baja) {
        double falta = borde - p.getY(); p.resetFallDistance();
        if (tics > 32 || falta > 2.3 || baja && falta > 1) { soltar(10); return; }
        boolean pisa = p.onGround() && falta < .01; // apenas pisa el borde ya no se lo levanta mas
        boolean camina = o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown();
        if (pisa && apoyado(p, 0) && (camina || apoyado(p, -.3) || !apoyado(p, .3) || p.horizontalCollision)) { // sin teclas se queda quieto en el bloque; con W ya sale caminando
            double v = o.keyUp.isDown() ? .1 : 0; p.setDeltaMovement(pared.getStepX() * v, -.05, pared.getStepZ() * v); frenaSalto = o.keyJump.isDown(); soltar(5);
        } else if (!pisa && falta > -.004) {
            double meta = desde + (borde + .02 - desde) * Giro.suave(Math.min(1, tics / (float) SUBIDA)), sube = Math.clamp(meta - p.getY(), .015, .34), h = falta < .4 ? .12 : .02;
            if (tics >= SUBIDA) sube = Math.min(.2, falta + .02);
            p.setDeltaMovement(pared.getStepX() * h, sube, pared.getStepZ() * h); if (tics == 5) polvo(p, 4);
        } else { // baja apenas para apoyar los pies: si queda flotando nunca toca el piso y sigue de largo
            boolean sobre = !p.level().noBlockCollision(p, p.getBoundingBox().deflate(.01, 0, .01).move(0, -.06, 0));
            p.setDeltaMovement(pared.getStepX() * .16, sobre ? -.06 : 0, pared.getStepZ() * .16);
        }
    }

    private static void soltar(int pausa) { if (!agarrado()) return; estado = Datos.LIBRE; costado = 0; tics = 0; descanso = pausa; avisar(); }
    private static void avisar() { aviso = 0; CuerpoVivo.alServidor.accept(new Hace(Hace.BORDE, estado, 0, pared.toYRot(), borde)); }

    private static boolean apoyado(LocalPlayer p, double mas) { Vec3 c = p.position().add(pared.getStepX() * mas, 0, pared.getStepZ() * mas); return !p.level().noBlockCollision(p, new AABB(c.x - .05, c.y - .3, c.z - .05, c.x + .05, c.y - .01, c.z + .05)); }
    /** Altura del borde al que llegan las manos parado en ese lugar, o NaN si no hay de donde agarrarse. */
    private static double altura(LocalPlayer p, Vec3 c, Direction d) {
        double x = c.x + d.getStepX() * .52, z = c.z + d.getStepZ() * .52, top = Double.NaN, techo = c.y + 2.25; AABB q = new AABB(x - .14, c.y + 1.15, z - .14, x + .14, techo, z + .14);
        for (VoxelShape s : p.level().getBlockCollisions(p, q)) for (AABB b : s.toAabbs()) if (b.intersects(q) && !(b.maxY <= top)) top = b.maxY;
        if (Double.isNaN(top) || top > techo || !p.level().noBlockCollision(p, new AABB(x - .14, top + .01, z - .14, x + .14, top + .5, z + .14))) return Double.NaN;
        AABB cara = p.getBoundingBox().move(c.x - p.getX(), 0, c.z - p.getZ()).setMinY(top - .3).setMaxY(top - .05).deflate(.05, 0, .05).move(d.getStepX() * .3, 0, d.getStepZ() * .3);
        return p.level().noBlockCollision(p, cara) ? Double.NaN : top;
    }
    /** Hay lugar para subir y para quedar arriba, aunque sea agachado. */
    private static boolean entra(LocalPlayer p, Direction d, double t) {
        double r = p.getBbWidth() / 2 - .02, x = p.getX() + d.getStepX() * .6, z = p.getZ() + d.getStepZ() * .6;
        return p.level().noBlockCollision(p, new AABB(x - r, t + .02, z - r, x + r, t + 1.48, z + r)) && p.level().noBlockCollision(p, new AABB(p.getX() - r, p.getY() + .1, p.getZ() - r, p.getX() + r, t + 1.48, p.getZ() + r));
    }
    private static void polvo(LocalPlayer p, int n) {
        double x = p.getX() + pared.getStepX() * .36, z = p.getZ() + pared.getStepZ() * .36; BlockState s = p.level().getBlockState(BlockPos.containing(x + pared.getStepX() * .2, borde - .05, z + pared.getStepZ() * .2)); if (s.isAir()) return;
        for (int i = 0; i < n; i++) { double a = (p.getRandom().nextDouble() - .5) * .7; p.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), x + a * Math.abs(pared.getStepZ()), borde - .1, z + a * Math.abs(pared.getStepX()), 0, .02, 0); }
    }
}
