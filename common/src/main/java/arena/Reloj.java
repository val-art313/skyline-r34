package arena;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/** Reloj de arena que envuelve a un mob, lo deja quieto y se cierra por la cintura. */
public class Reloj extends Suelta {
    public static final int CIERRA = 28, APRIETA = 36; private static final EntityDataAccessor<Integer> PRESA = SynchedEntityData.defineId(Reloj.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Float> ANCHO = SynchedEntityData.defineId(Reloj.class, EntityDataSerializers.FLOAT), ALTO = SynchedEntityData.defineId(Reloj.class, EntityDataSerializers.FLOAT);
    private Mob mob; public float aprieta, aprietaO; public int edad;
    public Reloj(EntityType<? extends Reloj> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PRESA, -1); b.define(ANCHO, .6F); b.define(ALTO, 1.8F); }
    void presa(Mob m) { mob = m; entityData.set(PRESA, m.getId()); entityData.set(ANCHO, m.getBbWidth()); entityData.set(ALTO, m.getBbHeight()); } public LivingEntity presa() { return mob; }
    public float ancho() { return entityData.get(ANCHO); } public float alto() { return entityData.get(ALTO); } public boolean termino() { return sale() || edad > APRIETA; }
    @Override public int tarda() { return 14; }
    @Override public void tick() {
        super.tick(); edad++; if (level().isClientSide()) { aprietaO = aprieta; aprieta = Math.clamp((edad - CIERRA) / (float) (APRIETA - CIERRA), 0, 1); return; } if (isRemoved() || sale()) return;
        if (mob == null || !mob.isAlive() || mob.level() != level()) { salir(); return; }
        mob.setDeltaMovement(0, 0, 0); mob.setPos(getX(), getY(), getZ()); mob.getNavigation().stop(); mob.setTarget(null); mob.resetFallDistance();
        if (edad >= APRIETA && level() instanceof ServerLevel n && duenio() instanceof ServerPlayer p) { Manto.suena(mob, SoundEvents.MACE_SMASH_GROUND, 1, .8F); Manto.polvo(n, getX(), getY() + alto() * .5, getZ(), 45, ancho() + .3); mob.hurtServer(n, damageSources().playerAttack(p), 10000); salir(); }
    }
}
