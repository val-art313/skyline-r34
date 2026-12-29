package clown;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Sigue a quien lleva el stand: decide en el servidor la caja de payaso, el sombrero, las trampas y a quien llama. */
public class Nucleo extends Suelta {
    /** Lo que tarda en armarse y en romperse. */ public static final int ARMA = 26, ROMPE = 32; public static final double MEDIO = 1.5;
    private static final EntityDataAccessor<Boolean> CAJA = SynchedEntityData.defineId(Nucleo.class, EntityDataSerializers.BOOLEAN); private static final EntityDataAccessor<Integer> TOQUES = SynchedEntityData.defineId(Nucleo.class, EntityDataSerializers.INT);
    /** Cliente: ticks armandose, ticks rompiendose (o -1), sacudon. */ public int arma, rompe = -1, sacude; private int visto; public Vec3 lugar; private boolean antes;
    private int ticks, dentro, espera; private Vec3 ancla; private ClownRat rata; private Sombrero sombrero;
    public Nucleo(EntityType<? extends Nucleo> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CAJA, false); b.define(TOQUES, 0); }
    public boolean caja() { return entityData.get(CAJA); } public ClownRat rata() { return rata; } public Sombrero sombrero() { return sombrero; } public int dentro() { return dentro; }
    @Override public int tarda() { return ROMPE; }

    @Override public void tick() {
        super.tick(); Player p = duenio(); if (p == null || isRemoved()) return; setPos(p.getX(), p.getY(), p.getZ()); ticks++; if (level() instanceof ServerLevel n) { if (p instanceof ServerPlayer s) servidor(n, s); return; }
        ((Portador) p).clown$nucleo(this); boolean c = caja(); if (c) { p.setDeltaMovement(0, 0, 0); if (!antes) { arma = 0; rompe = -1; } arma++; lugar = p.position(); } else if (antes) rompe = 0; else if (rompe >= 0 && ++rompe > ROMPE) rompe = -1; antes = c; int q = entityData.get(TOQUES); if (q != visto) { visto = q; sacude = 8; } else if (sacude > 0) sacude--;
    }
    private void servidor(ServerLevel n, ServerPlayer p) {
        if (rata != null && rata.isRemoved()) rata = null; if (sombrero != null && (sombrero.isRemoved() || sombrero.sale())) sombrero = null; if (espera > 0) espera--; if (sale()) { if (caja()) abrir(p); return; } if (!caja()) return; dentro++;
        // clavado en su lugar, sano y sin que nada lo moleste
        p.setDeltaMovement(0, 0, 0); if (p.isPassenger()) p.stopRiding(); double d = p.position().distanceTo(ancla); if (d > 3) ancla = p.position(); else if (d > .05) p.teleportTo(ancla.x, ancla.y, ancla.z); p.resetFallDistance(); p.clearFire(); p.setAirSupply(p.getMaxAirSupply()); p.setTicksFrozen(0);
        if (ticks % 4 == 0 && p.getHealth() < p.getMaxHealth()) { p.heal(1); if (ticks % 8 == 0) n.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 3.4, p.getZ(), 1, .7, .1, .7, 0); }
        // en la caja no se puede meter nadie
        for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(3, 1, 3), Mob::isAlive)) { double dx = o.getX() - p.getX(), dz = o.getZ() - p.getZ(), r = MEDIO + o.getBbWidth() / 2 + .05, l = Math.max(.05, Math.hypot(dx, dz)); if (Math.max(Math.abs(dx), Math.abs(dz)) < r && o.getY() < p.getY() + 3) o.setDeltaMovement(dx / l * .35, o.onGround() ? .08 : o.getDeltaMovement().y, dz / l * .35); }
        if (sombrero == null) poner(n, p); if (dentro > ARMA && dentro % 10 == 0) atrapar(n, p);
    }
    private void poner(ServerLevel n, ServerPlayer p) { Sombrero s = new Sombrero(Stand.sombrero.get(), n); s.duenio(p); Vec3 e = p.getEyePosition(); s.snapTo(e.x, e.y, e.z); n.addFreshEntity(s); sombrero = s; }
    private void cerrar(ServerLevel n, ServerPlayer p) {
        p.stopRiding(); double y = p.onGround() ? Double.NaN : Piso.bajo(n, p.getX(), p.getY(), p.getZ(), 6); if (!Double.isNaN(y) && y < p.getY() - .01) p.teleportTo(p.getX(), y, p.getZ()); ancla = p.position(); dentro = 0; entityData.set(CAJA, true); poner(n, p); Stand.suena(p, "arma", 1, .85F); n.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + .1, p.getZ(), 14, 1, .05, 1, .01);
    }
    private void abrir(ServerPlayer p) { entityData.set(CAJA, false); if (sombrero != null) sombrero.salir(); sombrero = null; Stand.suena(p, "rompe", 1, .85F); if (level() instanceof ServerLevel n) n.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1.2, p.getZ(), 24, 1.1, .9, 1.1, .03); }
    /** Le pegan a la caja: el jugador no siente nada. */
    public boolean ataja(ServerPlayer p, DamageSource s) { if (!caja() || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false; if (s.getEntity() != null && s.getEntity() != p && dentro > 4) { entityData.set(TOQUES, entityData.get(TOQUES) + 1); Stand.suena(p, "globo", .5F, .55F); } return true; }

    /** Agarra de a uno, hasta tres a la vez, a los que aguantan mas de tres golpes de espada de diamante con Filo I. */
    private void atrapar(ServerLevel n, ServerPlayer p) {
        List<Trampa> ya = n.getEntitiesOfClass(Trampa.class, p.getBoundingBox().inflate(24), r -> r.duenio() == p); if (ya.stream().filter(r -> !r.termino()).count() >= 3) return; Mob m = null; DamageSource s = damageSources().playerAttack(p);
        for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(9, 5, 9), o -> ClownRat.enemigo(o, p) && !ClownRat.jefe(o))) if (Trampa.fuerte(o, s) && ya.stream().noneMatch(r -> r.presa() == o) && (m == null || o.distanceToSqr(p) < m.distanceToSqr(p))) m = o; if (m == null) return;
        Trampa r = new Trampa(Stand.trampa.get(), n); r.duenio(p); r.presa(m); double y = Piso.bajo(n, m.getX(), m.getY(), m.getZ(), 4); r.snapTo(m.getX(), Double.isNaN(y) ? m.getY() : y, m.getZ()); n.addFreshEntity(r);
    }
    void orden(Orden o, ServerPlayer p) {
        if (!(level() instanceof ServerLevel n) || sale() || !o.sano()) return;
        switch (o.que()) {
            case Orden.CAJA -> { if (espera > 0) return; espera = 10; if (caja()) abrir(p); else if (!p.isSleeping()) cerrar(n, p); }
            case Orden.STAND -> { if (rata != null) { if (rata.fase() == ClownRat.LISTO) rata.salir(); return; } llamar(n, p); }
            case Orden.LUGAR -> { if (sombrero != null) sombrero.lugar(o, p); }
            default -> { }
        }
    }
    private void llamar(ServerLevel n, ServerPlayer p) {
        ClownRat r = new ClownRat(Stand.rata.get(), n); double g = Math.toRadians(p.getYRot()), l = caja() ? 2.6 : 1.7; Vec3 q = p.position(); boolean va = false;
        for (double a : new double[]{0, .7, -.7, 1.5, -1.5, 3.1}) { Vec3 d = p.position().add(-Math.sin(g + a) * l, 0, Math.cos(g + a) * l); double y = Piso.bajo(n, d.x, d.y + .6, d.z, 5); if (Double.isNaN(y)) y = d.y; r.snapTo(d.x, y, d.z, p.getYRot() + 180, 0); if (n.noCollision(r, r.getBoundingBox().deflate(.1))) { va = true; break; } }
        if (!va) r.snapTo(q.x, q.y, q.z, p.getYRot() + 180, 0); r.duenio(p); n.addFreshEntity(r); rata = r;
    }
}
