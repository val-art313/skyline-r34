package arena;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Golem gigante: se desliza sobre su remolino, sigue al jugador y pega con las manos. No rompe bloques. */
public class Golem extends Suelta {
    public static final int DURA = 1200, GOLPE = 20, PEGA = 10; public static final float ESCALA = 1.25F, DANIO = 16;
    private static final EntityDataAccessor<Integer> MANO = SynchedEntityData.defineId(Golem.class, EntityDataSerializers.INT);
    private LivingEntity rival; private Vec3 punto; private int golpe, espera, cuenta, pedido; private int vistoMano; /** Cliente: tick del golpe en marcha, o -1. */ public int tira = -1; public float giro, giroO; private double sube;
    public Golem(EntityType<? extends Golem> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(MANO, 0); }
    /** 0 derecha, 1 izquierda, 2 las dos. */ public int mano() { return entityData.get(MANO) & 3; }
    @Override public int tarda() { return 36; }
    void apoyar() { setPos(getX(), piso(getX(), getY() + 1, getZ()), getZ()); }
    /** Altura del piso, buscando desde un poco arriba. */
    private double piso(double x, double y, double z) {
        BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); int bx = Mth.floor(x), bz = Mth.floor(z), y0 = Mth.floor(y); for (int k = y0 + 3; k > y0 - 24; k--) { b.set(bx, k, bz); var s = level().getBlockState(b); if (s.getCollisionShape(level(), b).isEmpty() && s.getFluidState().isEmpty()) continue; b.set(bx, k + 1, bz); if (level().getBlockState(b).getCollisionShape(level(), b).isEmpty()) return k + 1; } return y;
    }
    void pedir(ServerPlayer p) { if (golpe > 0 || sale() || hayServidor() < tarda()) return; Vec3 o = p.getEyePosition(), d = p.getLookAngle(); punto = o.add(d.scale(14)); for (int i = 2; i < 40; i++) { Vec3 q = o.add(d.scale(i * .6)); if (!level().getBlockState(BlockPos.containing(q)).getCollisionShape(level(), BlockPos.containing(q)).isEmpty()) { punto = q; break; } } pedido = 60; }
    private int hayServidor() { return tickCount; }

    @Override public void tick() {
        super.tick(); if (isRemoved()) return; if (level().isClientSide()) { giroO = giro; giro = giroO + Mth.wrapDegrees(getYRot() - giroO) * .35F; if (tickCount < 3) giro = giroO = getYRot(); int m = entityData.get(MANO); if (m != vistoMano) { vistoMano = m; if (m != 0) tira = 0; } else if (tira >= 0 && ++tira > GOLPE) tira = -1; return; }
        Player p = duenio(); if (p == null || !(level() instanceof ServerLevel n)) return; if (tickCount > DURA) salir(); if (sale() || tickCount < tarda()) return; if (espera > 0) espera--; if (pedido > 0) pedido--;
        if (tickCount % 10 == 0 || rival != null && !rival.isAlive()) rival = buscar(n, p);
        Vec3 meta = pedido > 0 && punto != null ? punto : rival != null ? rival.position() : null; double corta = 4.6;
        if (meta == null) { double g = Math.toRadians(p.getYRot()); meta = p.position().add(Math.sin(g) * 5, 0, -Math.cos(g) * 5); corta = 2.5; }
        Vec3 d = new Vec3(meta.x - getX(), 0, meta.z - getZ()); double l = d.length();
        if (distanceToSqr(p) > 45 * 45) { snapTo(p.getX() - 4, p.getY(), p.getZ(), getYRot(), 0); apoyar(); return; }
        if (l > .1) { float q = (float) Math.toDegrees(Math.atan2(-d.x, d.z)); setYRot(getYRot() + Math.clamp(Mth.wrapDegrees(q - getYRot()), -14, 14)); }
        double x = getX(), z = getZ(); if (l > corta && golpe == 0) { double v = Math.min(.42, (l - corta) * .15 + .05); x += d.x / l * v; z += d.z / l * v; }
        double y = getY(), py = piso(x, y, z); sube = Math.clamp((py - y) * .3, -.6, .6); setPos(x, Math.abs(py - y) < .02 ? py : y + sube, z);
        boolean cerca = pedido > 0 ? l < 6 : rival != null && l < 6.2 && Math.abs(rival.getY() - getY()) < 9;
        if (golpe == 0 && espera == 0 && cerca) { int c = ++cuenta; entityData.set(MANO, (entityData.get(MANO) & ~3) + 4 | (c % 3 == 0 ? 2 : c % 3 - 1)); golpe = 1; Manto.suena(p, SoundEvents.IRON_GOLEM_ATTACK, 1, .5F); }
        else if (golpe > 0) { if (golpe == PEGA) pegar(n, p, pedido > 0 ? punto : rival != null ? rival.position() : null); if (++golpe > GOLPE) { golpe = 0; espera = 4; pedido = 0; } }
    }
    private void pegar(ServerLevel n, Player p, Vec3 q) {
        double g = Math.toRadians(getYRot()); if (q == null) q = position().add(-Math.sin(g) * 4.6, 0, Math.cos(g) * 4.6); double r = mano() == 2 ? 4 : 2.8; Vec3 c = q; Manto.polvo(n, q.x, q.y + .3, q.z, mano() == 2 ? 120 : 70, r); n.playSound(null, q.x, q.y, q.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, net.minecraft.sounds.SoundSource.PLAYERS, 1.4F, .7F);
        for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 3, r), e -> hostil(e, p))) { e.hurtServer(n, damageSources().playerAttack(p), DANIO); Vec3 f = e.position().subtract(position()); double l = Math.max(.1, Math.hypot(f.x, f.z)); e.push(f.x / l * .9, .55, f.z / l * .9); }
    }
    private boolean hostil(LivingEntity e, Player p) { return e.isAlive() && e != p && !(e instanceof Doble) && (e instanceof Enemy || e == rival || e instanceof Mob m && m.getTarget() == p); }
    static LivingEntity elegir(ServerLevel n, Player p, net.minecraft.world.entity.Entity yo, double r) {
        LivingEntity u = p.getLastHurtMob(); if (u != null && u.isAlive() && p.tickCount - p.getLastHurtMobTimestamp() < 200 && !(u instanceof Doble) && u != p && !(u instanceof Player) && u.distanceToSqr(p) < r * r * 2) return u;
        LivingEntity a = p.getLastHurtByMob(); if (a != null && a.isAlive() && !(a instanceof Doble) && !(a instanceof Player) && a.distanceToSqr(p) < r * r * 2) return a; LivingEntity m = null; double d = 1e9;
        for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(r, r * .5, r), o -> o.isAlive() && (o instanceof Enemy || o.getTarget() == p) && !(o instanceof Doble))) { double k = o.distanceToSqr(yo) - (o.getTarget() == p ? 60 : 0); if (k < d) { d = k; m = o; } } return m;
    }
    private LivingEntity buscar(ServerLevel n, Player p) { return elegir(n, p, this, 24); }
}
