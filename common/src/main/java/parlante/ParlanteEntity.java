package parlante;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** El parlante apoyado en el piso. Clic derecho: interfaz. Agachado y clic derecho, o un golpe: agarrarlo. */
public class ParlanteEntity extends Entity {
    private Ajustes ajustes = new Ajustes(); /** Solo en el cliente: no es un parlante, es la pantalla de uno (existe solo para dibujarla cerca del jugador). */ public java.util.UUID pantallaDe;
    public ParlanteEntity(EntityType<? extends ParlanteEntity> tipo, Level nivel) { super(tipo, nivel); }

    /** Solo en el servidor. */ public Ajustes ajustes() { return ajustes; }
    void ajustes(Ajustes a) { ajustes = a; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { }
    @Override protected void addAdditionalSaveData(ValueOutput o) { o.store("parlante", CompoundTag.CODEC, ajustes.guardar(Central.ahora())); }
    @Override protected void readAdditionalSaveData(ValueInput i) { i.read("parlante", CompoundTag.CODEC).ifPresent(t -> ajustes = Ajustes.leer(t, Central.ahora())); }
    @Override public boolean isPickable() { return !isRemoved() && pantallaDe == null; }
    @Override public boolean canBeCollidedWith(Entity otro) { return false; }
    @Override public boolean isAttackable() { return pantallaDe == null; }
    @Override protected double getDefaultGravity() { return .04; }
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    @Override public ItemStack getPickResult() { return new ItemStack(Parlantes.item.get()); }
    /** La pantalla se tiene que ver de lejos aunque el parlante sea chico. */
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 110 * 110; }

    @Override public void tick() {
        super.tick(); if (level().isClientSide()) return;
        Vec3 v = getDeltaMovement(); if (!onGround() || v.horizontalDistanceSqr() > 1e-5 || (tickCount + getId()) % 10 == 0) { applyGravity(); if (isInWater()) setDeltaMovement(getDeltaMovement().multiply(.8, .8, .8)); move(MoverType.SELF, getDeltaMovement()); setDeltaMovement(getDeltaMovement().multiply(onGround() ? .5 : .98, onGround() ? 0 : .98, onGround() ? .5 : .98)); }
        if (!Central.anotar(ajustes, Mensajes.PISO, this)) { ajustes = Ajustes.leer(ajustes.guardar(Central.ahora()), Central.ahora()); ajustes.id = java.util.UUID.randomUUID(); ajustes.sonando = false; Central.anotar(ajustes, Mensajes.PISO, this); }
    }
    @Override public InteractionResult interact(Player p, InteractionHand mano, Vec3 en) {
        if (p.isSecondaryUseActive()) { if (p instanceof ServerPlayer s) agarrar(s, mano); return InteractionResult.SUCCESS; }
        if (level().isClientSide()) Parlantes.abrir.accept(getId()); return InteractionResult.SUCCESS;
    }
    @Override public boolean hurtServer(ServerLevel nivel, DamageSource s, float cuanto) {
        if (isRemoved()) return false; if (s.getEntity() instanceof ServerPlayer p && s.getDirectEntity() == p) { if (!p.mayBuild()) return false; agarrar(p, InteractionHand.MAIN_HAND); return true; } return false;
    }
    private void agarrar(ServerPlayer p, InteractionHand mano) {
        if (isRemoved()) return; ItemStack i = new ItemStack(Parlantes.item.get()); ajustes.escribir(i, Central.ahora()); Central.soltar(ajustes.id);
        discard(); if (p.getItemInHand(mano).isEmpty()) p.setItemInHand(mano, i); else if (!p.getInventory().add(i)) spawnAtLocation((ServerLevel) level(), i);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .4F, 1.1F);
    }
}
