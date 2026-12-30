package movi.client;

import movi.Movi;
import movi.Orden;
import movi.core.Animo;
import movi.mixin.PlayerAcceso;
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

/** Colgarse de los bordes, trepar, resbalar por la pared y saltar desde ella. Solo mueve al jugador propio. */
public final class Acrobacia {
    /** Los pies cuelgan a esta distancia del borde. */
    public static final double CUELGA = 1.95;
    public static int cuerpo = Animo.LIBRE; public static Direction hacia = Direction.NORTH; public static double borde; public static float costado;
    private static boolean saltoAntes, soltoSalto; private static int tics, espera, aire, aguante = 40, avisado; private static Direction ultima; private static double cima;
    private Acrobacia() { }
    /** El juego no mueve al jugador: lo mueve esto. */
    public static boolean fijo() { return cuerpo == Animo.CUELGA || cuerpo == Animo.TREPA; }
    public static float giro() { return hacia.toYRot(); }
    static void nada() { cuerpo = Animo.LIBRE; costado = 0; ultima = null; tics = 0; }

    static void tick(Minecraft m) {
        LocalPlayer p = m.player; Options o = m.options; boolean salto = o.keyJump.isDown(), toca = salto && !saltoAntes; saltoAntes = salto; if (!salto) soltoSalto = true; if (espera > 0) espera--;
        if (p.isSpectator() || p.isPassenger() || p.getAbilities().flying || p.isFallFlying() || p.isInWater() || p.isInLava() || p.onClimbable() && cuerpo != Animo.TREPA || p.isSleeping() || !p.isAlive() || p.isSwimming()) { soltar(p, 0); aire = 0; return; }
        if (p.onGround() && cuerpo != Animo.TREPA) { soltar(p, 0); aguante = 40; ultima = null; aire = 0; return; } aire++;
        boolean ade = o.keyUp.isDown(), baja = o.keyShift.isDown(); Vec3 v = p.getDeltaMovement(); tics++;
        switch (cuerpo) {
            case Animo.CUELGA -> {
                double b = busca(p, p.position(), hacia); if (Double.isNaN(b) && tics > 1) { soltar(p, 8); return; } if (!Double.isNaN(b)) borde = b;
                if (baja) { soltar(p, 14); return; } double mira = Math.toRadians(p.getYRot() - giro()); if (toca && Math.cos(mira) < -.2) { saltar(p, hacia); return; }
                if ((toca || salto && ade && tics > 9) && cabe(p, hacia, borde)) { cuerpo = Animo.TREPA; tics = 0; cima = borde; costado = 0; p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, .7F, .8F); avisar(true); return; }
                float l = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0); if (Math.cos(mira) < 0) l = -l; Direction iz = hacia.getCounterClockWise(); double dx = 0, dz = 0;
                if (l != 0) { Vec3 q = p.position().add(iz.getStepX() * l * .32, 0, iz.getStepZ() * l * .32); double b2 = busca(p, q, hacia); if (!Double.isNaN(b2) && Math.abs(b2 - borde) < .02) { dx = iz.getStepX() * l * .06; dz = iz.getStepZ() * l * .06; } else l = 0; } costado = -l;
                p.setDeltaMovement(dx + hacia.getStepX() * .03, Math.clamp((borde - CUELGA - p.getY()) * .5, -.3, .3), dz + hacia.getStepZ() * .03); p.resetFallDistance(); if (l != 0 && tics % 9 == 0) p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, .3F, 1.1F);
            }
            case Animo.TREPA -> {
                double falta = cima - p.getY(); p.resetFallDistance(); if (tics > 34 || baja && falta > 1 || falta > 2.3) { soltar(p, 10); return; }
                if (falta > -.005) { double s = tics < 3 ? .09 : tics < 7 ? .2 : .23; p.setDeltaMovement(hacia.getStepX() * (falta < .3 ? .06 : .02), Math.min(s, falta + .03), hacia.getStepZ() * (falta < .3 ? .06 : .02)); }
                else { p.setDeltaMovement(hacia.getStepX() * .17, 0, hacia.getStepZ() * .17); if (p.onGround() && !hueco(p)) { p.setDeltaMovement(hacia.getStepX() * .08, -.05, hacia.getStepZ() * .08); soltar(p, 6); return; } }
            }
            default -> {
                Direction d = p.getDirection(); boolean toco = pared(p, d, .1);
                if (Config.trepar && espera == 0 && ade && !baja && aire > 2 && v.y < .16 && (salto || v.y < -.3)) { double b = busca(p, p.position(), d); if (!Double.isNaN(b) && b - p.getY() <= 2.12 && b - p.getY() > 1.2 && cabe(p, d, b)) { cuerpo = Animo.CUELGA; hacia = d; borde = b; tics = 0; costado = 0; soltoSalto = false; p.setDeltaMovement(d.getStepX() * .08, 0, d.getStepZ() * .08); p.setSprinting(false); p.resetFallDistance(); p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, .8F, .9F); polvo(p, d, 1.9, 4); avisar(true); return; } }
                if (Config.paredes && toca && aire > 3) { Direction w = toco ? d : null; if (w == null) for (Direction x : Direction.values()) if (x.getAxis().isHorizontal() && x != ultima && pared(p, x, .2)) { w = x; break; } if (w != null && w != ultima) { saltar(p, w); return; } }
                if (Config.paredes && toco && ade && !baja && v.y < -.12 && aguante > 0) { if (cuerpo != Animo.PARED) { cuerpo = Animo.PARED; tics = 0; hacia = d; avisar(true); } hacia = d; aguante--; double y = Math.max(v.y, aguante > 12 ? -.15 : -.15 - (12 - aguante) * .03); p.setDeltaMovement(v.x, y, v.z); p.fallDistance = Math.min(p.fallDistance, 2); if (tics % 4 == 0) { polvo(p, d, .2, 2); polvo(p, d, 1.5, 1); } if (tics % 6 == 1) p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, .35F, .6F); } else if (cuerpo == Animo.PARED) soltar(p, 0);
            }
        }
        if (cuerpo != Animo.LIBRE && ++avisado >= 6) avisar(false);
    }
    private static void saltar(LocalPlayer p, Direction w) {
        soltar(p, 7); double a = Math.toRadians(p.getYRot()), lx = -Math.sin(a), lz = Math.cos(a), e = lx * w.getStepX() + lz * w.getStepZ(); if (e > 0) { lx -= e * w.getStepX(); lz -= e * w.getStepZ(); }
        p.setDeltaMovement(-w.getStepX() * .3 + lx * .16, .5, -w.getStepZ() * .3 + lz * .16); ultima = w; aire = 1; aguante = Math.max(aguante, 24); p.resetFallDistance(); ((PlayerAcceso) p).movi$vuelo(0); polvo(p, w, .3, 8); p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, .8F, .7F); p.playSound(SoundEvents.PLAYER_ATTACK_WEAK, .35F, 1.3F); Cliente.impulso(p); Movi.alServidor.accept(new Orden(Orden.SALTO, 0, w.toYRot(), 0));
    }
    private static void soltar(LocalPlayer p, int e) { if (cuerpo != Animo.LIBRE) { cuerpo = Animo.LIBRE; costado = 0; espera = e; Movi.alServidor.accept(new Orden(Orden.CUERPO, Animo.LIBRE, 0, 0)); } }
    private static void avisar(boolean ya) { avisado = 0; Movi.alServidor.accept(new Orden(Orden.CUERPO, cuerpo, giro(), cuerpo == Animo.TREPA ? cima : borde)); }
    private static boolean pared(LocalPlayer p, Direction d, double l) { AABB b = p.getBoundingBox(); return !p.level().noBlockCollision(p, b.setMinY(b.minY + .4).setMaxY(b.minY + 1.4).deflate(.02, 0, .02).move(d.getStepX() * (l + .02), 0, d.getStepZ() * (l + .02))); }
    /** Todavia tiene los pies en el aire, sin nada debajo del centro. */
    private static boolean hueco(LocalPlayer p) { Vec3 c = p.position(); return p.level().noBlockCollision(p, new AABB(c.x - .05, c.y - .3, c.z - .05, c.x + .05, c.y - .01, c.z + .05)); }
    /** Altura del borde que se alcanza con las manos desde ese lugar, o NaN. */
    private static double busca(LocalPlayer p, Vec3 c, Direction d) {
        double x = c.x + d.getStepX() * .52, z = c.z + d.getStepZ() * .52, y = c.y, top = Double.NaN; AABB q = new AABB(x - .14, y + 1.15, z - .14, x + .14, y + 2.25, z + .14); for (VoxelShape s : p.level().getBlockCollisions(p, q)) { double t = Double.NEGATIVE_INFINITY; for (AABB b : s.toAabbs()) if (b.intersects(q)) t = Math.max(t, b.maxY); if (t > Double.NEGATIVE_INFINITY && (Double.isNaN(top) || t > top)) top = t; }
        if (Double.isNaN(top) || top > y + 2.25 || !p.level().noBlockCollision(p, new AABB(x - .14, top + .01, z - .14, x + .14, top + .5, z + .14))) return Double.NaN; AABB b = p.getBoundingBox().move(c.x - p.getX(), 0, c.z - p.getZ()); return p.level().noBlockCollision(p, b.setMinY(top - .3).setMaxY(top - .05).deflate(.05, 0, .05).move(d.getStepX() * .3, 0, d.getStepZ() * .3)) ? Double.NaN : top;
    }
    /** Arriba del borde hay lugar para pararse (o al menos agacharse). */
    private static boolean cabe(LocalPlayer p, Direction d, double t) { double r = p.getBbWidth() / 2 - .02, x = p.getX() + d.getStepX() * .6, z = p.getZ() + d.getStepZ() * .6; return p.level().noBlockCollision(p, new AABB(x - r, t + .02, z - r, x + r, t + 1.48, z + r)) && p.level().noBlockCollision(p, new AABB(p.getX() - r, p.getY() + .1, p.getZ() - r, p.getX() + r, t + 1.48, p.getZ() + r)); }
    private static void polvo(LocalPlayer p, Direction d, double alto, int n) {
        Vec3 c = p.position().add(d.getStepX() * .36, alto, d.getStepZ() * .36); BlockState s = p.level().getBlockState(BlockPos.containing(c.x + d.getStepX() * .2, c.y - .05, c.z + d.getStepZ() * .2)); if (s.isAir()) return;
        for (int i = 0; i < n; i++) p.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), c.x - d.getStepX() * .06 + (p.getRandom().nextDouble() - .5) * .5 * Math.abs(d.getStepZ()), c.y + p.getRandom().nextDouble() * .2, c.z - d.getStepZ() * .06 + (p.getRandom().nextDouble() - .5) * .5 * Math.abs(d.getStepX()), -d.getStepX() * .05, .02, -d.getStepZ() * .05);
    }
}
