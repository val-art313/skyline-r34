package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El lugar de adentro del ropero. Con la tecla de saltar se aguanta la respiracion. */
public class Escondite extends Entity {
    public static final int AIRE_MAX = 200, RUIDO_MAX = 60;
    private static final EntityDataAccessor<Integer> AIRE = SynchedEntityData.defineId(Escondite.class, EntityDataSerializers.INT), RUIDO = SynchedEntityData.defineId(Escondite.class, EntityDataSerializers.INT), MIRA = SynchedEntityData.defineId(Escondite.class, EntityDataSerializers.INT);
    private int jadeo, sonar; public boolean aguanta, lovieron;
    public Escondite(EntityType<? extends Escondite> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(AIRE, AIRE_MAX); b.define(RUIDO, 0); b.define(MIRA, 0); }
    public int aire() { return entityData.get(AIRE); } public int ruido() { return entityData.get(RUIDO); } public Direction mira() { return Direction.from2DDataValue(entityData.get(MIRA)); }
    public static Escondite de(Entity e) { return e != null && e.getVehicle() instanceof Escondite x ? x : null; }

    static void meter(ServerLevel w, BlockPos b, Direction d, ServerPlayer j) {
        Escondite e = new Escondite(Apagon.escondite.get(), w); e.entityData.set(MIRA, d.get2DDataValue()); e.snapTo(b.getX() + .5, b.getY() + .06, b.getZ() + .5, d.toYRot(), 0); if (!w.addFreshEntity(e)) return; e.lovieron = Inquilino.loVio(j);
        j.teleportTo(w, j.getX(), j.getY(), j.getZ(), java.util.Set.of(), d.toYRot(), 0, false); j.startRiding(e, true, true); w.playSound(null, b, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, .8F, .8F);
    }
    @Override public void tick() {
        super.tick(); if (!(level() instanceof ServerLevel w)) return; if (!(getFirstPassenger() instanceof ServerPlayer j) || !(w.getBlockState(blockPosition()).getBlock() instanceof RoperoBlock)) { ejectPassengers(); discard(); return; } int g = w.getBlockState(blockPosition()).getValue(Aparato.MIRA).get2DDataValue(); if (g != entityData.get(MIRA)) entityData.set(MIRA, g);
        int a = aire(); if (jadeo > 0) { jadeo--; aguanta = false; } else aguanta = j.getLastClientInput().jump() && a > 0; a = Math.clamp(a + (aguanta ? -1 : 1), 0, AIRE_MAX); if (a == 0 && jadeo == 0) { jadeo = 70; w.playSound(null, getX(), getY() + 1, getZ(), Apagon.sonido("jadeo"), SoundSource.PLAYERS, 1, 1); oir(30); }
        if (tickCount == 2) j.sendOverlayMessage(net.minecraft.network.chat.Component.empty()); /* las teclas ya las dice el mod */ if (a != aire()) entityData.set(AIRE, a); if (!aguanta && jadeo == 0 && ++sonar % 50 == 1) w.playSound(null, getX(), getY() + 1, getZ(), Apagon.sonido("respira"), SoundSource.PLAYERS, .5F, 1); if (tickCount % 4 == 0 && ruido() > 0 && aguanta) entityData.set(RUIDO, ruido() - 1);
    }
    /** El Inquilino oyo algo. True si ya sabe donde esta. */
    boolean oir(int n) { int r = Math.min(RUIDO_MAX, ruido() + n); entityData.set(RUIDO, r); return r >= RUIDO_MAX; }
    boolean jadea() { return jadeo > 0; }
    @Override protected void positionRider(Entity e, Entity.MoveFunction m) { m.accept(e, getX(), getY() + .02, getZ()); }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) { Direction d = mira(); return new Vec3(getX() + d.getStepX() * .95, getY(), getZ() + d.getStepZ() * .95); }
    @Override protected void removePassenger(Entity e) { super.removePassenger(e); if (!level().isClientSide()) level().playSound(null, getX(), getY(), getZ(), SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, .7F, .8F); }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { return false; } @Override protected void readAdditionalSaveData(ValueInput i) { } @Override protected void addAdditionalSaveData(ValueOutput o) { } @Override public boolean shouldRenderAtSqrDistance(double d) { return false; }
}
