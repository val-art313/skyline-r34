package clown;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Cosa del stand con duenio: no se guarda, no choca y no se puede golpear. Entra y sale de a poco. */
public abstract class Suelta extends Entity {
    private static final EntityDataAccessor<Integer> DUENIO = SynchedEntityData.defineId(Suelta.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Boolean> SALE = SynchedEntityData.defineId(Suelta.class, EntityDataSerializers.BOOLEAN);
    protected int salida; /** Cuanto hay de la figura, de 0 a 1 (en el cliente). */ public float hay, hayO;
    protected Suelta(EntityType<?> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(DUENIO, -1); b.define(SALE, false); }
    @Override protected void readAdditionalSaveData(ValueInput i) { } @Override protected void addAdditionalSaveData(ValueOutput o) { }
    public void duenio(Player p) { entityData.set(DUENIO, p.getId()); } public Player duenio() { return level().getEntity(entityData.get(DUENIO)) instanceof Player p ? p : null; }
    public void salir() { entityData.set(SALE, true); } public boolean sale() { return entityData.get(SALE); }
    /** Ticks que tarda en aparecer y en irse. */ public abstract int tarda();
    @Override public void tick() {
        super.tick(); if (level().isClientSide()) { hayO = hay; hay = Math.clamp(hay + (sale() ? -1F : 1F) / tarda(), 0, 1); }
        else { Player p = duenio(); if (p == null || !p.isAlive() || p.level() != level()) { discard(); return; } if (!Stand.lleva(p)) salir(); if (sale() && ++salida > tarda() + 2) discard(); }
    }
    public float hay(float pt) { return hayO + (hay - hayO) * pt; }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { return false; }
    @Override public boolean isPickable() { return false; } @Override public boolean isPushable() { return false; } @Override public void push(Entity e) { }
    @Override public boolean canUsePortal(boolean b) { return false; } @Override public boolean displayFireAnimation() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }
}
