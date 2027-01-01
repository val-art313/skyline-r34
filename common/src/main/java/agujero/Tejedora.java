package agujero;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** La de seis patas. Trepa paredes, envenena, y desde lejos te engancha con una hebra y te arrastra. */
public class Tejedora extends Monstruo {
    public static final int TIRA = 1;
    public Tejedora(EntityType<? extends Tejedora> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder atributos() { return createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, .28).add(Attributes.ATTACK_DAMAGE, 3.5).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, .5); }
    @Override protected void registerGoals() { goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true)); goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .8)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false)); }
    @Override protected PathNavigation createNavigation(Level l) { return new WallClimberNavigation(this, l); } @Override public boolean onClimbable() { return horizontalCollision; }
    @Override protected String voz() { return "tejedora"; }
    @Override public boolean doHurtTarget(ServerLevel n, Entity e) { boolean b = super.doHurtTarget(n, e); if (b && e instanceof LivingEntity v) v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0)); return b; }
    @Override protected void actuar(ServerLevel n, LivingEntity v) {
        if (estado() == 0) { if (v != null && descanso <= 0 && distanceTo(v) > 4.5 && distanceTo(v) < 18 && hasLineOfSight(v)) pasar(TIRA, v); return; }
        getNavigation().stop(); if (v != null) getLookControl().setLookAt(v, 60, 60); if (v == null || va > 32 || !hasLineOfSight(v)) { pasar(0, null); descanso = 70 + random.nextInt(50); return; } if (va == 9) { sonar("hebra", 1.6F, 1); v.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 2)); }
        if (va >= 11 && va % 4 == 0) { Vec3 d = position().subtract(v.position()); double l = d.length(); if (l > 2.6) tirar(v, v.getDeltaMovement().scale(.4).add(d.x / l * .5, .1 + Math.clamp(d.y * .05, 0, .3), d.z / l * .5)); Vec3 c = v.getBoundingBox().getCenter(); n.sendParticles(ParticleTypes.WHITE_ASH, c.x, c.y, c.z, 8, .3, .5, .3, .01); }
    }
}
