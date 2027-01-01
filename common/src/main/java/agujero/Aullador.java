package agujero;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El que vuela. Da vueltas arriba, se tira en picada y te levanta, o pega un chillido que empuja y oscurece. */
public class Aullador extends Monstruo {
    public static final int PICADA = 1, CHILLA = 2; private final int lado; private double vuelta;
    public Aullador(EntityType<? extends Aullador> t, Level l) { super(t, l); setNoGravity(true); lado = random.nextBoolean() ? 1 : -1; vuelta = random.nextDouble() * 6.28; }
    public static AttributeSupplier.Builder atributos() { return createMonsterAttributes().add(Attributes.MAX_HEALTH, 18).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 48); }
    @Override protected void registerGoals() { targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false)); }
    @Override protected String voz() { return "aullador"; }
    @Override public void travel(Vec3 v) { move(MoverType.SELF, getDeltaMovement()); } @Override public boolean onClimbable() { return false; }
    @Override public boolean causeFallDamage(double d, float f, net.minecraft.world.damagesource.DamageSource s) { return false; }
    private void ir(Vec3 a, double v, double giro) { Vec3 d = a.subtract(position()); double l = d.length(); if (l > .05) setDeltaMovement(getDeltaMovement().lerp(d.scale(Math.min(v, l * .2 + .05) / l), giro)); }
    private void mirar(Vec3 d) { if (d.horizontalDistanceSqr() < 1e-4) return; float y = (float) (Mth.atan2(d.z, d.x) * 57.2958) - 90; setYRot(Mth.rotLerp(.25F, getYRot(), y)); yBodyRot = yHeadRot = getYRot(); setXRot((float) -(Mth.atan2(d.y, d.horizontalDistance()) * 57.2958)); }
    @Override protected void actuar(ServerLevel n, LivingEntity v) {
        resetFallDistance(); if (v == null) { if (estado() != 0) pasar(0, null); vuelta += .03 * lado; setDeltaMovement(getDeltaMovement().lerp(new Vec3(Math.cos(vuelta) * .25, 0, Math.sin(vuelta) * .25), .1)); mirar(getDeltaMovement()); return; }
        Vec3 o = v.getEyePosition(), yo = getBoundingBox().getCenter(), d = o.subtract(yo);
        switch (estado()) {
            case PICADA -> { ir(o.add(0, -.7, 0), .78, .3); mirar(getDeltaMovement()); if (va % 3 == 0) n.sendParticles(ParticleTypes.SMOKE, yo.x, yo.y, yo.z, 3, .4, .2, .4, .01);
                if (d.length() < 2.1) { doHurtTarget(n, v); tirar(v, new Vec3(getDeltaMovement().x * .5, .74, getDeltaMovement().z * .5)); setDeltaMovement(new Vec3(getDeltaMovement().x, .5, getDeltaMovement().z)); pasar(0, null); descanso = 70 + random.nextInt(50); } else if (va > 55 || horizontalCollision && va > 12) { pasar(0, null); descanso = 50; } }
            case CHILLA -> { setDeltaMovement(getDeltaMovement().scale(.8)); mirar(d); if (va == 7) { sonar("chillido", 3, .95F + random.nextFloat() * .1F); Vec3 p = d.normalize(); for (int i = 1; i < 12; i++) { Vec3 q = yo.add(p.scale(i * 1.3)); n.sendParticles(ParticleTypes.SONIC_BOOM, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
                    for (LivingEntity w : n.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), w -> w instanceof Player && hasLineOfSight(w))) { if (w instanceof Player q && (q.isCreative() || q.isSpectator())) continue; w.hurtServer(n, damageSources().sonicBoom(this), 2); w.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70)); w.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1)); Vec3 e = w.position().subtract(position()).multiply(1, 0, 1).normalize(); tirar(w, new Vec3(e.x * .9, .38, e.z * .9)); } } if (va > 24) { pasar(0, null); descanso = 80 + random.nextInt(60); } }
            default -> { vuelta += .045 * lado; ir(v.position().add(Math.cos(vuelta) * 9, 7 + Math.sin(tickCount * .05) * 1.5, Math.sin(vuelta) * 9), .42, .08); mirar(getDeltaMovement()); if (horizontalCollision) setDeltaMovement(getDeltaMovement().add(0, .15, 0)); if (descanso <= 0 && hasLineOfSight(v)) pasar(d.length() < 17 && random.nextInt(5) < 2 ? CHILLA : PICADA, v); }
        }
    }
}
