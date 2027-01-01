package agujero;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lo que comparten los tres monstruos: un estado que ve el jugador (0 es lo normal), cuanto lleva en el y un descanso entre habilidades. */
public abstract class Monstruo extends Monster implements DelSueno {
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(Monstruo.class, EntityDataSerializers.INT), PRESA = SynchedEntityData.defineId(Monstruo.class, EntityDataSerializers.INT);
    /** Para el dibujo: en que estaba antes y cuando cambio. */ public int antes, cambio = -100; protected int va, descanso = 40;
    protected Monstruo(EntityType<? extends Monstruo> t, Level l) { super(t, l); xpReward = 0; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ESTADO, 0); b.define(PRESA, -1); }
    public int estado() { return entityData.get(ESTADO); } public int presa() { return entityData.get(PRESA); }
    /** Cambia de estado aunque una prueba lo haya dejado quieto. */ public void pasar(int e, LivingEntity v) { entityData.set(ESTADO, e); entityData.set(PRESA, v == null ? -1 : v.getId()); va = 0; }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> d) { if (ESTADO.equals(d) && level().isClientSide()) { antes = visto; cambio = tickCount; visto = estado(); } super.onSyncedDataUpdated(d); }
    private int visto;
    @Override protected void customServerAiStep(ServerLevel n) { super.customServerAiStep(n); if (termino(n, this)) return; va++; if (descanso > 0) descanso--; LivingEntity v = getTarget(); if (v != null && !v.isAlive()) v = null; actuar(n, v); }
    /** Cada tick, con la presa o null. */ protected abstract void actuar(ServerLevel n, LivingEntity v);
    /** Le cambia la velocidad a alguien y se lo avisa si es un jugador. */
    public static void tirar(LivingEntity v, Vec3 d) { v.setDeltaMovement(d); v.syncVelocity = true; v.resetFallDistance(); if (v instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p)); }
    protected void sonar(String s, float v, float tono) { playSound(Agujero.sonido(s), v, tono); }
    protected abstract String voz();
    @Override public boolean isSensitiveToWater() { return false; } @Override protected SoundEvent getAmbientSound() { return Agujero.sonido(voz()); } @Override protected SoundEvent getHurtSound(DamageSource s) { return Agujero.sonido(voz()); } @Override protected SoundEvent getDeathSound() { return Agujero.sonido("devorado_muere"); }
}
