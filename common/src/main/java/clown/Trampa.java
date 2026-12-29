package clown;

import clown.core.Rata;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** La caja que atrapa a los mobs fuertes: se arma alrededor, le clavan espadas de luz y se rompe. */
public class Trampa extends Suelta {
    public static final int ARMA = 20, APUNTA = 20, CLAVA = 28, MATA = 54, ROMPE = 60, FIN = 88; public static final float PASO = 1.9F;
    private static final EntityDataAccessor<Float> ANCHO = SynchedEntityData.defineId(Trampa.class, EntityDataSerializers.FLOAT), ALTO = SynchedEntityData.defineId(Trampa.class, EntityDataSerializers.FLOAT); private static final EntityDataAccessor<Integer> ROTA = SynchedEntityData.defineId(Trampa.class, EntityDataSerializers.INT), PRESA = SynchedEntityData.defineId(Trampa.class, EntityDataSerializers.INT);
    private Mob mob; public int edad, rota = -1;
    public Trampa(EntityType<? extends Trampa> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ANCHO, 1.4F); b.define(ALTO, 2F); b.define(ROTA, 0); b.define(PRESA, -1); }
    void presa(Mob m) { mob = m; entityData.set(PRESA, m.getId()); float w = Math.max(1.35F, m.getBbWidth() * 1.48F + .15F); entityData.set(ANCHO, w); entityData.set(ALTO, Math.max(w * .85F, m.getBbHeight() * 1.12F + .15F)); }
    public Mob presa() { return mob; } public float ancho() { return entityData.get(ANCHO); } public float alto() { return entityData.get(ALTO); } public boolean termino() { return entityData.get(ROTA) != 0; }
    /** Cliente: mobs adentro de una caja cerrada. No se dibujan, asi no se asoman; cuando se rompe, ya no estan. */
    private static final java.util.Map<Integer, Long> TAPADOS = new java.util.HashMap<>();
    public static boolean tapado(net.minecraft.world.entity.Entity e) { if (TAPADOS.isEmpty() || !(e instanceof Mob)) return false; Long t = TAPADOS.get(e.getId()); if (t == null) return false; long d = t - e.level().getGameTime(); if (d < 0 || d > 5) { TAPADOS.remove(e.getId()); return false; } return true; }
    @Override public int tarda() { return FIN - ROMPE; }
    static boolean atrapado(LivingEntity e) { for (Trampa t : e.level().getEntitiesOfClass(Trampa.class, e.getBoundingBox().inflate(1.5))) if (t.mob == e && !t.termino()) return true; return false; }

    /** Cuanto saca una espada de diamante con Filo I (7 + 1), contando la armadura del mob. */
    static final float ESPADA = 8;
    /** Hacen falta mas de tres golpes? A esos los agarra la caja. */
    public static boolean fuerte(LivingEntity e, DamageSource s) { float g = CombatRules.getDamageAfterAbsorb(e, ESPADA, s, e.getArmorValue(), (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS)); return e.getHealth() + e.getAbsorptionAmount() > g * 3 + .001F; }

    @Override public void tick() {
        super.tick(); if (isRemoved()) return; edad++; if (level().isClientSide()) { if (termino()) rota++; if (edad >= ARMA - 2 && (!termino() || edad >= MATA)) TAPADOS.put(entityData.get(PRESA), level().getGameTime() + 3); return; } if (!(level() instanceof ServerLevel n)) return;
        if (termino()) { if (++rota > FIN - ROMPE) discard(); return; }
        if (edad == 1) Stand.suena(this, "arma", 1, .95F); boolean vive = mob != null && mob.isAlive() && mob.level() == level();
        if (!vive && edad < MATA || sale()) { romper(n); return; }
        if (vive) { mob.stopRiding(); mob.setDeltaMovement(0, 0, 0); mob.setPos(getX(), getY(), getZ()); mob.getNavigation().stop(); mob.setTarget(null); mob.resetFallDistance(); }
        for (int k = 0; k < Rata.ESPADAS; k++) if (edad == Math.round(CLAVA + k * PASO) + 2) { if (k % 2 == 0) Stand.suena(this, "luz", .7F, .9F + k * .035F); n.sendParticles(ParticleTypes.END_ROD, getX(), getY() + alto() * .5, getZ(), 3, ancho() * .5, alto() * .3, ancho() * .5, .04); }
        if (edad == MATA && vive && duenio() instanceof ServerPlayer p) { mob.hurtServer(n, damageSources().playerAttack(p), 100000); if (mob.isAlive()) mob.kill(n); n.sendParticles(ParticleTypes.END_ROD, getX(), getY() + alto() * .5, getZ(), 30, ancho() * .4, alto() * .35, ancho() * .4, .14); }
        if (edad >= ROMPE) romper(n);
    }
    private void romper(ServerLevel n) { entityData.set(ROTA, 1); rota = 0; Stand.suena(this, "rompe", 1, 1); n.sendParticles(ParticleTypes.POOF, getX(), getY() + alto() * .5, getZ(), 16, ancho() * .4, alto() * .3, ancho() * .4, .03); }
}
