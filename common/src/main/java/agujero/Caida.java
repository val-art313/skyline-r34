package agujero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Algo que baja del cielo. Esta parado en su destino y solo el dibujo viene desde arriba, por eso se ve parejo aunque haya demora. */
public class Caida extends Entity {
    public static final int COFRE = 0, METEORITO = 1;
    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(Caida.class, EntityDataSerializers.INT), DURA = SynchedEntityData.defineId(Caida.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DX = SynchedEntityData.defineId(Caida.class, EntityDataSerializers.FLOAT), DY = SynchedEntityData.defineId(Caida.class, EntityDataSerializers.FLOAT), DZ = SynchedEntityData.defineId(Caida.class, EntityDataSerializers.FLOAT);
    private boolean llego;
    public Caida(EntityType<? extends Caida> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(TIPO, COFRE); b.define(DURA, 100); b.define(DX, 0F); b.define(DY, 90F); b.define(DZ, 0F); }
    static Caida tirar(ServerLevel n, BlockPos b, int tipo, RandomSource r) {
        Caida c = new Caida(Agujero.caida.get(), n); c.snapTo(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); c.entityData.set(TIPO, tipo); if (tipo == METEORITO) { double a = r.nextDouble() * Math.PI * 2, k = 55 + r.nextInt(35); c.entityData.set(DURA, 64 + r.nextInt(14)); c.entityData.set(DX, (float) (Math.cos(a) * k)); c.entityData.set(DY, 110F + r.nextInt(30)); c.entityData.set(DZ, (float) (Math.sin(a) * k)); } else { c.entityData.set(DURA, 110); c.entityData.set(DY, 95F); }
        if (!n.addFreshEntity(c)) return null; n.playSound(null, c.getX(), c.getY() + 12, c.getZ(), Agujero.sonido(tipo == COFRE ? "cofre_cae" : "meteorito"), SoundSource.BLOCKS, tipo == COFRE ? 2.5F : 6, .95F + r.nextFloat() * .1F); return c;
    }
    public int tipo() { return entityData.get(TIPO); } public boolean llego() { return llego; } public BlockPos destino() { return BlockPos.containing(getX(), getY() + .1, getZ()); }
    /** Cuanto le falta: el desvio desde el destino. El meteorito acelera; el cofre frena antes de apoyarse. */
    public Vec3 falta(float t) { float k = Math.clamp(t / entityData.get(DURA), 0, 1); double f = tipo() == METEORITO ? 1 - Math.pow(k, 1.25) : Math.pow(1 - k, 1.9); return new Vec3(entityData.get(DX) * f, entityData.get(DY) * f, entityData.get(DZ) * f); }
    public Vec3 rumbo() { return new Vec3(-entityData.get(DX), -entityData.get(DY), -entityData.get(DZ)).normalize(); }
    public float parte(float t) { return Math.clamp(t / entityData.get(DURA), 0, 1); }
    @Override public void tick() {
        super.tick(); if (level().isClientSide()) { estela(); return; } if (tickCount >= entityData.get(DURA) && !llego) { llego = true; discard(); }
    }
    private void estela() {
        Vec3 p = position().add(falta(tickCount)); for (int i = 0; i < (tipo() == METEORITO ? 5 : 2); i++) { double x = p.x + random.nextGaussian() * .5, y = p.y + .6 + random.nextGaussian() * .4, z = p.z + random.nextGaussian() * .5; if (tipo() == METEORITO) { level().addAlwaysVisibleParticle(random.nextInt(3) == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.FLAME, true, x, y, z, random.nextGaussian() * .03, .05, random.nextGaussian() * .03); } else level().addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x, y, z, 0, .02, 0); }
    }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float f) { return false; }
    @Override protected void readAdditionalSaveData(ValueInput i) { } @Override protected void addAdditionalSaveData(ValueOutput o) { }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 260 * 260; }
}
