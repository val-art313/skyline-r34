package portales;

import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** El cuerpo que queda en el piso haciendo el conjuro mientras el jugador vuela. Lo que le pase, le pasa al jugador. */
public class Cuerpo extends LivingEntity {
    private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(Cuerpo.class, EntityDataSerializers.STRING);
    /** 0 dibujando el circulo, 1 abriendo los brazos. */ private static final EntityDataAccessor<Integer> GESTURE = SynchedEntityData.defineId(Cuerpo.class, EntityDataSerializers.INT);
    private UUID owner; Astral session; boolean safe;

    public Cuerpo(EntityType<? extends Cuerpo> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(OWNER, ""); b.define(GESTURE, 0); }
    public void setOwner(UUID id) { entityData.set(OWNER, id.toString()); }
    public UUID owner() { if (owner == null) { String s = entityData.get(OWNER); if (!s.isEmpty()) try { owner = UUID.fromString(s); } catch (IllegalArgumentException e) { return null; } } return owner; }
    public int gesture() { return entityData.get(GESTURE); }
    public void setGesture(int g) { entityData.set(GESTURE, g); }
    @Override public HumanoidArm getMainArm() { return HumanoidArm.RIGHT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PLAYER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PLAYER_DEATH; }
    @Override protected boolean isImmobile() { return true; }
    @Override public boolean shouldDropExperience() { return false; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (session == null || !session.active()) { discard(); return; }
        if (tickCount % 10 == 0) lure();
    }
    /** Los monstruos cercanos lo ven como si fuera el jugador. */
    private void lure() {
        if (safe) return;
        for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(20, 8, 20))) {
            if (!(m instanceof Enemy) || m instanceof NeutralMob || !m.isAlive()) continue;
            LivingEntity t = m.getTarget(); if (t != null && t.isAlive() && !t.isSpectator()) continue;
            if (m.canAttack(this) && m.hasLineOfSight(this)) m.setTarget(this);
        }
    }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (session == null || safe) return false;
        boolean hit = super.hurtServer(level, source, amount);
        if (hit && session != null) session.onBodyHurt();
        return hit;
    }
    @Override public void die(DamageSource source) { Astral s = session; if (s != null) s.onBodyDeath(source); else discard(); }
}
