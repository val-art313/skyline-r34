package agujero;

import agujero.nucleo.Fases;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Alguien que el agujero ya se trago. Atrae a los que tiene cerca. Solo existe mientras dura el evento. */
public class Devorado extends Monster {
    public Devorado(EntityType<? extends Devorado> t, Level l) { super(t, l); xpReward = 0; }
    public static AttributeSupplier.Builder atributos() { return createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.MOVEMENT_SPEED, .25).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1); }
    @Override protected void registerGoals() { goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true)); goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .8)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true)); }
    @Override protected void customServerAiStep(ServerLevel n) {
        super.customServerAiStep(n); int t = Estado.de(n.getServer()).hora; if (!Fases.abierto(t) && !isNoAi()) { discard(); return; } LivingEntity v = getTarget(); if (v == null || tickCount % 5 != 0) return; double d = distanceTo(v); if (d > 11 || d < 2.2 || !hasLineOfSight(v)) return;
        Vec3 h = position().subtract(v.position()).normalize().scale(.1 * (1 - d / 16)); v.addDeltaMovement(new Vec3(h.x, .01, h.z)); if (v instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p)); Vec3 o = v.getBoundingBox().getCenter(); n.sendParticles(ParticleTypes.REVERSE_PORTAL, o.x, o.y, o.z, 3, .3, .5, .3, .02);
    }
    @Override public void aiStep() { super.aiStep(); if (level().isClientSide() && random.nextInt(3) == 0) level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE, getRandomX(.5), getRandomY(), getRandomZ(.5), 0, .05, 0); }
    @Override public boolean isSensitiveToWater() { return false; }
    @Override protected SoundEvent getAmbientSound() { return Agujero.sonido("devorado"); } @Override protected SoundEvent getHurtSound(DamageSource s) { return Agujero.sonido("devorado"); } @Override protected SoundEvent getDeathSound() { return Agujero.sonido("devorado_muere"); }
}
