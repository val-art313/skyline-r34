package apagon;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La mascota de la vieja compania de luz. Espera sentada y solo se mueve cuando nadie la mira. */
public class Inquilino extends PathfinderMob {
    public static final int SENTADO = 0, PARADO = 1, CAZA = 2, GOLPEA = 3, AGARRA = 4;
    private static final EntityDataAccessor<Integer> MODO = SynchedEntityData.defineId(Inquilino.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Boolean> VISTO = SynchedEntityData.defineId(Inquilino.class, EntityDataSerializers.BOOLEAN);
    private UUID victima; private BlockPos generador; private int nivel = 1, vida, sentado, miradas, golpes, trabado, busca, agarre, luz, pasos; private boolean vio; private Vec3 ultimo; private BlockPos puerta;
    // lado del jugador: lo que usa el dibujo
    public float fase, faseO, anda, andaO, sienta = 1, sientaO = 1, caza, cazaO, golpe, golpeO, agarra, agarraO, tiembla;

    public Inquilino(EntityType<? extends Inquilino> t, Level l) { super(t, l); getNavigation().setCanOpenDoors(true); getNavigation().setCanFloat(true); setPersistenceRequired(); }
    public static AttributeSupplier.Builder atributos() { return createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 1.1); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(MODO, SENTADO); b.define(VISTO, false); }
    @Override protected void registerGoals() { }
    public int modo() { return entityData.get(MODO); } public boolean visto() { return entityData.get(VISTO); } void modo(int m) { if (modo() != m) entityData.set(MODO, m); }
    public boolean esDe(Entity e) { return e.getUUID().equals(victima); } public int nivel() { return nivel; }

    /** Lo trae para ese jugador. nivel: cuantos apagones lleva; g: el generador que hay que volver a prender (null adentro del cuarto). */
    public static Inquilino traer(ServerPlayer j, Vec3 v, float giro, int nivel, BlockPos g) {
        ServerLevel n = j.level(); Inquilino i = new Inquilino(Apagon.inquilino.get(), n); i.victima = j.getUUID(); i.nivel = nivel; i.generador = g; i.snapTo(v.x, v.y, v.z, giro, 0); i.setYBodyRot(giro); i.setYHeadRot(giro); return n.addFreshEntity(i) ? i : null;
    }
    public static Inquilino de(ServerPlayer j) { for (Inquilino i : j.level().getEntitiesOfClass(Inquilino.class, j.getBoundingBox().inflate(96, 64, 96))) if (i.esDe(j) && !i.isRemoved()) return i; return null; }
    /** Alguno lo tenia a la vista cuando se metio en el ropero. */
    static boolean loVio(ServerPlayer j) { Inquilino i = de(j); return i != null && i.modo() != SENTADO && i.distanceTo(j) < 9 && i.hasLineOfSight(j); }

    /** Lo ve quien tiene los ojos hacia el, sin paredes en el medio y con algo de luz: en lo oscuro total, mirarlo no alcanza. */
    private boolean loMiran(ServerLevel n) {
        for (ServerPlayer p : n.players()) {
            if (p.isSpectator() || Escondite.de(p) != null) continue; double d = p.distanceTo(this); if (d > 44) continue; Vec3 o = p.getEyePosition(), m = p.getLookAngle();
            for (double y : new double[]{2.2, 1.3, .4}) { Vec3 t = position().add(0, y, 0), a = t.subtract(o); double c = a.normalize().dot(m); if (c < .62 || !(claro(n) || d < 2.6 || c > .86 && d < Linterna.ALCANCE && Linterna.alumbra(p))) continue; if (n.clip(new ClipContext(o, t, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) return true; }
        } return false;
    }
    private boolean claro(ServerLevel n) { return n.getBrightness(LightLayer.BLOCK, blockPosition().above()) > 4 || n.getMaxLocalRawBrightness(blockPosition().above()) > 4; }

    @Override protected void customServerAiStep(ServerLevel n) {
        super.customServerAiStep(n); vida++; ServerPlayer j = victima != null && n.getPlayerByUUID(victima) instanceof ServerPlayer p ? p : null;
        if (victima == null) { if (modo() == SENTADO) return; modo(SENTADO); return; } // el que se pone con /summon es solo un adorno
        if (j == null || !j.isAlive() || j.isSpectator() || distanceToSqr(j) > 90 * 90) { discard(); return; }
        if (modo() == AGARRA) { agarrar(n, j); return; }
        if (generador != null && vida % 10 == 0) { luz = Red.anda(n, generador) ? luz + 1 : 0; if (luz >= 3) { irse(n, j, "apagon.volvio"); return; } } if (vida > (generador == null ? 12000 : 20 * (150 + 20 * Math.min(nivel, 5)))) { irse(n, j, "apagon.se_fue"); return; }
        boolean v = loMiran(n); if (v != visto()) entityData.set(VISTO, v); if (v) miradas++;
        if (modo() == SENTADO) { getNavigation().stop(); if (!v && (miradas > 15 || ++sentado > 300 - 40 * Math.min(nivel, 5))) { modo(PARADO); Efectos.sonar(n, position(), "risa", .7F, .9F); } return; }
        Escondite e = Escondite.de(j); if (e != null) { buscar(n, j, e, v); return; } vio = false; busca = 0;
        if (v) { quieto(); return; } if (puerta != null && golpear(n)) return;
        double d = distanceTo(j); if (d < 1.55 && Math.abs(getY() - j.getY()) < 2.2 && !j.isCreative()) { modo(AGARRA); agarre = 0; return; }
        modo(d < 7 || j.isSprinting() && d < 20 || nivel > 3 ? CAZA : PARADO); ir(n, j.position(), (modo() == CAZA ? 1.15 : .8) + .06 * Math.min(nivel, 5)); ultimo = j.position();
    }
    private void quieto() { getNavigation().stop(); setDeltaMovement(0, getDeltaMovement().y, 0); setSpeed(0); golpes = 0; }
    private void ir(ServerLevel n, Vec3 a, double rapido) {
        if (vida % 6 == 0 || getNavigation().isDone()) { boolean va = getNavigation().moveTo(a.x, a.y, a.z, rapido); trabado = va && !getNavigation().isStuck() ? 0 : trabado + 1; } if (horizontalDistance(a) > .4) getLookControl().setLookAt(a.x, a.y + 1.4, a.z, 30, 30);
        if (getDeltaMovement().horizontalDistanceSqr() > .001 && ++pasos % 9 == 0) Efectos.sonar(n, position(), "paso", .8F, .85F + random.nextFloat() * .2F); BlockPos p = puertaAdelante(n); if (p != null) { puerta = p; golpes = 0; }
        // sin camino: aparece mas cerca, siempre donde nadie lo este mirando
        if (trabado > 14) { trabado = 0; ServerPlayer j = (ServerPlayer) n.getPlayerByUUID(victima); Vec3 v = Director.lugar(n, j, 5, 12, true); if (v != null && generador != null) snapTo(v.x, v.y, v.z, getYRot(), 0); }
    }
    private double horizontalDistance(Vec3 a) { return Math.sqrt((a.x - getX()) * (a.x - getX()) + (a.z - getZ()) * (a.z - getZ())); }
    /** Una puerta de madera cerrada justo adelante. */
    private BlockPos puertaAdelante(ServerLevel n) {
        double a = Math.toRadians(yBodyRot); for (double k : new double[]{.3, .9, 1.3}) for (int y = 0; y < 2; y++) { BlockPos p = BlockPos.containing(getX() - Math.sin(a) * k, getY() + .2 + y, getZ() + Math.cos(a) * k); BlockState s = n.getBlockState(p); if (DoorBlock.isWoodenDoor(s) && !s.getValue(DoorBlock.OPEN)) return p.immutable(); } return null;
    }
    /** Golpea antes de entrar: cuantos mas apagones, menos avisa. */
    private boolean golpear(ServerLevel n) {
        BlockState s = n.getBlockState(puerta); if (!DoorBlock.isWoodenDoor(s) || s.getValue(DoorBlock.OPEN) || puerta.distToCenterSqr(getX(), getY() + 1, getZ()) > 9) { puerta = null; return false; } modo(GOLPEA); getNavigation().stop(); getLookControl().setLookAt(puerta.getX() + .5, puerta.getY() + .8, puerta.getZ() + .5);
        if (++golpes % 22 == 1) { Efectos.sonar(n, Vec3.atCenterOf(puerta), "golpe", 1.6F, .9F + random.nextFloat() * .15F); n.levelEvent(null, 1019, puerta, 0); } if (golpes < 22 * Math.max(1, 5 - nivel)) return true; ((DoorBlock) s.getBlock()).setOpen(this, n, s, puerta, true); puerta = null; return false;
    }
    /** Esta en un ropero: va hasta donde lo vio por ultima vez y escucha. */
    private void buscar(ServerLevel n, ServerPlayer j, Escondite e, boolean v) {
        if (!vio) { vio = true; busca = 0; if (e.lovieron) ultimo = e.position(); } if (++busca > 20 * 35) { irse(n, j, "apagon.escapaste"); return; } if (v) { quieto(); return; } if (puerta != null && golpear(n)) return; double d = distanceTo(e); modo(PARADO); Vec3 f = Vec3.atLowerCornerOf(e.mira().getUnitVec3i()), frente = e.position().add(f.scale(1.3));
        if (e.lovieron && busca > 30) { if (d > 2.2) ir(n, frente, 1.1); else if (busca > 70) { sacar(n, j, e); return; } return; }
        // da vueltas alrededor y cada tanto se para justo adelante
        int k = busca / 90 % 3; Vec3 a = k == 1 ? frente : e.position().add(f.scale(2.4)).add(new Vec3(-f.z, 0, f.x).scale(k == 0 ? 2.4 : -2.4)); if (busca < 60 && ultimo != null) a = ultimo; if (horizontalDistance(a) > .9) ir(n, a, .75); else { getNavigation().stop(); getLookControl().setLookAt(e.getX(), e.getY() + 1.5, e.getZ(), 10, 30); }
        if (d < 4.2 && busca % 4 == 0 && !e.aguanta && e.oir(e.jadea() ? 6 : d < 2.4 ? 3 : 1)) sacar(n, j, e);
    }
    private void sacar(ServerLevel n, ServerPlayer j, Escondite e) { n.playSound(null, e.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1, .8F); j.stopRiding(); modo(AGARRA); agarre = 0; }

    /** Lo agarra de frente y se lo lleva. */
    private void agarrar(ServerLevel n, ServerPlayer j) {
        getNavigation().stop(); setDeltaMovement(Vec3.ZERO); if (j.isCreative()) { discard(); return; } double a = Math.toRadians(j.getYRot());
        if (agarre == 0) { Vec3 p = j.position(); if (j.isPassenger()) j.stopRiding(); snapTo(p.x - Math.sin(a) * 1.05, p.y, p.z + Math.cos(a) * 1.05, j.getYRot() + 180, 0); setYBodyRot(getYRot()); setYHeadRot(getYRot()); setNoGravity(true); noPhysics = true; entityData.set(VISTO, false); Apagon.alCliente.accept(j, new Aviso(Aviso.SUSTO, getId())); n.playSound(null, j.getX(), j.getY(), j.getZ(), Apagon.sonido("susto"), SoundSource.HOSTILE, 1, 1); }
        j.setDeltaMovement(Vec3.ZERO); if (++agarre < 38) return; discard(); if (generador == null) Cuarto.atrapado(j); else Cuarto.llevar(j);
    }
    void irse(ServerLevel n, ServerPlayer j, String aviso) { n.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.4, getZ(), 40, .3, .8, .3, .3); n.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.2, getZ(), 20, .25, .7, .25, .02); Efectos.sonar(n, position(), "chispa", 1.2F, .7F); if (aviso != null) j.sendSystemMessage(net.minecraft.network.chat.Component.translatable(aviso).withStyle(net.minecraft.ChatFormatting.YELLOW)); Director.paso(j); discard(); }

    // ---- no se lo puede lastimar: los golpes suenan a lata
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { discard(); return true; } if (s.getEntity() instanceof Player) { n.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.HOSTILE, .6F, 1.6F); if (modo() == SENTADO) miradas += 20; } return false; }
    @Override public boolean isPushable() { return false; } @Override protected void pushEntities() { } @Override public boolean canBeLeashed() { return false; } @Override public boolean canUsePortal(boolean b) { return false; } @Override public void checkDespawn() { } @Override public boolean removeWhenFarAway(double d) { return false; } @Override public boolean causeFallDamage(double d, float f, DamageSource s) { return false; } @Override public boolean isAffectedByPotions() { return false; }

    // ---- lado del jugador
    @Override public void tick() {
        super.tick(); if (!level().isClientSide()) return; faseO = fase; andaO = anda; sientaO = sienta; cazaO = caza; golpeO = golpe; agarraO = agarra; int m = modo(); boolean v = visto() && m != AGARRA; double d = Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo)); if (v) return; // mirado, ni una pestania
        fase += (float) Math.min(.6, d * 2.6) + .012F; anda += (Math.clamp((float) d * 9, 0, 1) - anda) * .4F; sienta += Math.clamp((m == SENTADO ? 1 : 0) - sienta, -.09F, .09F); caza += Math.clamp((m == CAZA ? 1 : 0) - caza, -.12F, .12F); golpe = m == GOLPEA ? golpe + 1 : 0; if (m == GOLPEA) golpeO = golpe - 1; agarra += Math.clamp((m == AGARRA ? 1 : 0) - agarra, -.2F, .34F);
    }
}
