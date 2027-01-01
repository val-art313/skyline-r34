package agujero;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El de los brazos filosos. Toma envion, se lanza y gira cortando todo; los cortes sangran. Desvia casi todas las flechas. */
public class Cuchillas extends Monstruo {
    public static final int ENVION = 1, SALTA = 2, GIRA = 3;
    public Cuchillas(EntityType<? extends Cuchillas> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder atributos() { return createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, .33).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1); }
    @Override protected void registerGoals() { goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true)); goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .7)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true)); }
    @Override protected String voz() { return "cuchillas"; }
    private void sangra(LivingEntity v) { v.addEffect(new MobEffectInstance(MobEffects.WITHER, 70, 0)); }
    @Override public boolean doHurtTarget(ServerLevel n, Entity e) { boolean b = super.doHurtTarget(n, e); if (b && e instanceof LivingEntity v && random.nextInt(3) == 0) sangra(v); return b; }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float f) { if (s.getDirectEntity() instanceof Projectile && random.nextInt(4) > 0) { playSound(SoundEvents.ANVIL_LAND, .35F, 1.9F); n.sendParticles(ParticleTypes.CRIT, getX(), getY(1) - .8, getZ(), 12, .3, .3, .3, .3); return false; } return super.hurtServer(n, s, f); }
    @Override protected void actuar(ServerLevel n, LivingEntity v) {
        switch (estado()) {
            case ENVION -> { getNavigation().stop(); if (v != null) getLookControl().setLookAt(v, 60, 60); if (va < 11) return; if (v == null) { pasar(0, null); return; } Vec3 d = v.position().subtract(position()); double l = Math.max(.1, d.horizontalDistance()), k = Math.min(1.35, .32 + l * .115); setDeltaMovement(d.x / l * k, .3 + Math.clamp(d.y * .08, 0, .4), d.z / l * k); sonar("tajo", 1, .8F); pasar(SALTA, v); }
            case SALTA -> { if (v != null && distanceTo(v) < 3 || va > 5 && onGround() || va > 24) { pasar(GIRA, v); sonar("tajo", 1.2F, 1.1F); } }
            case GIRA -> { getNavigation().stop(); setDeltaMovement(getDeltaMovement().multiply(.8, 1, .8)); if (va == 3 || va == 11) { Vec3 c = position(); n.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y + 1.2, c.z, 6, 1.3, .2, 1.3, 0); for (Player p : n.getEntitiesOfClass(Player.class, getBoundingBox().inflate(2.3, .6, 2.3), p -> !p.isSpectator() && !p.isCreative())) if (p.hurtServer(n, damageSources().mobAttack(this), 4)) sangra(p); } if (va == 9) sonar("tajo", 1.2F, 1.25F); if (va > 17) { pasar(0, null); descanso = 90 + random.nextInt(60); } }
            default -> { if (v != null && descanso <= 0 && onGround() && distanceTo(v) > 3.5 && distanceTo(v) < 13 && hasLineOfSight(v)) pasar(ENVION, v); }
        }
    }
}
