package arena;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Copia de arena del jugador: lo sigue y pelea a su lado. */
public class Doble extends PathfinderMob {
    public static final int DURA = 1800, TARDA = 22; private static final EntityDataAccessor<Integer> DUENIO = SynchedEntityData.defineId(Doble.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Boolean> SALE = SynchedEntityData.defineId(Doble.class, EntityDataSerializers.BOOLEAN);
    private int salida; public float hay, hayO;
    public Doble(EntityType<? extends Doble> t, Level l) { super(t, l); }
    static AttributeSupplier.Builder atributos() { return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, .34).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, .4).add(Attributes.ARMOR, 6); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(DUENIO, -1); b.define(SALE, false); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true)); }
    void duenio(Player p) { entityData.set(DUENIO, p.getId()); } public Player duenio() { return level().getEntity(entityData.get(DUENIO)) instanceof Player p ? p : null; }
    public void salir() { entityData.set(SALE, true); } public boolean sale() { return entityData.get(SALE); } public float hay(float pt) { return hayO + (hay - hayO) * pt; }
    @Override public void tick() {
        super.tick(); if (level().isClientSide()) { hayO = hay; hay = Math.clamp(hay + (sale() || isDeadOrDying() ? -1F : 1F) / (isDeadOrDying() ? 16 : TARDA), 0, 1); return; } if (isRemoved() || !(level() instanceof ServerLevel n)) return;
        Player p = duenio(); if (p == null || !p.isAlive() || p.level() != n) { discard(); return; } if (tickCount > DURA || !Arena.lleva(p)) salir(); if (sale() || tickCount < TARDA) { setTarget(null); getNavigation().stop(); if (sale() && ++salida > TARDA + 2) discard(); return; }
        if (tickCount % 10 == 0) { LivingEntity r = Golem.elegir(n, p, this, 18); if (r != getTarget()) setTarget(r); } double d = distanceToSqr(p);
        if (d > 28 * 28) { snapTo(p.getX(), p.getY(), p.getZ(), getYRot(), 0); getNavigation().stop(); } else if (getTarget() == null && tickCount % 10 == 0) { if (d > 12) getNavigation().moveTo(p, 1.15); else if (d < 6) getNavigation().stop(); }
        if (tickCount % 40 == 0 && getHealth() < getMaxHealth()) heal(1);
    }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { return s.getEntity() != duenio() && !(s.getEntity() instanceof Doble) && tickCount >= TARDA && super.hurtServer(n, s, a); }
    @Override public boolean canAttack(LivingEntity e) { return e != duenio() && super.canAttack(e); }
    @Override public boolean removeWhenFarAway(double d) { return false; } @Override public void checkDespawn() { } @Override public boolean canUsePortal(boolean b) { return false; } @Override public boolean causeFallDamage(double d, float f, DamageSource s) { return false; }
}
