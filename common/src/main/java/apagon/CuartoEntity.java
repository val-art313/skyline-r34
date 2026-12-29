package apagon;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Dibuja el cuarto de hotel entero. Las paredes que frenan son bloques de barrera. */
public class CuartoEntity extends Entity {
    /** Fusibles puestos: tres abren la puerta. */ private static final EntityDataAccessor<Integer> PUESTOS = SynchedEntityData.defineId(CuartoEntity.class, EntityDataSerializers.INT);
    public CuartoEntity(EntityType<? extends CuartoEntity> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(PUESTOS, 0); }
    public int puestos() { return entityData.get(PUESTOS); } void puestos(int n) { entityData.set(PUESTOS, n); }
    @Override public void tick() { }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { return false; } @Override protected void readAdditionalSaveData(ValueInput i) { } @Override protected void addAdditionalSaveData(ValueOutput o) { } @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 64 * 64; }
}
