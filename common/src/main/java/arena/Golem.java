package arena;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Samurai gigante de arena. Se arma alrededor del jugador, lo sube al pecho y el jugador lo maneja con sus teclas de siempre. No rompe bloques. */
public class Golem extends Suelta {
    public static final int DURA = 1800, GOLPE = 18, PEGA = 9; public static final float ESCALA = 1.2F, DANIO = 16; /** Altura del pecho. */ public static final double PECHO = 4.55 * ESCALA;
    private static final EntityDataAccessor<Integer> MANO = SynchedEntityData.defineId(Golem.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Boolean> AIRE = SynchedEntityData.defineId(Golem.class, EntityDataSerializers.BOOLEAN);
    private int golpe, espera, cuenta, pedido, vistoMano; private double cae; private Vec3 vel = Vec3.ZERO, meta, suave; private boolean propio;
    /** Cliente: tick del golpe en marcha, o -1. */ public int tira = -1; public float giro, giroO, paso, pasoO, anda, andaO, salta, saltaO;
    public int golpes() { return cuenta; }
    public Golem(EntityType<? extends Golem> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(MANO, 0); b.define(AIRE, false); }
    /** 0 sablazo, 1 punio izquierdo, 2 sable con las dos manos. */ public int mano() { return entityData.get(MANO) & 3; }
    @Override public int tarda() { return 36; }

    // ------------------------------------------------------------------------------------------------ terreno
    /** Los arboles no lo frenan. */
    private boolean firme(BlockPos b) { var s = level().getBlockState(b); return !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && !s.getCollisionShape(level(), b).isEmpty(); }
    /** Altura del piso, buscando desde un escalon arriba. */
    private double piso(double x, double y, double z) {
        double m = -1e9; for (int q = 0; q < 5; q++) { int bx = Mth.floor(x + (q == 1 ? .7 : q == 2 ? -.7 : 0)), bz = Mth.floor(z + (q == 3 ? .7 : q == 4 ? -.7 : 0)), y0 = Mth.floor(y + .01); BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            for (int k = y0 + 2; k > y0 - 40; k--) { b.set(bx, k, bz); boolean f = firme(b), a = !f && !level().getBlockState(b).getFluidState().isEmpty(); if (!f && !a) continue; b.set(bx, k + 1, bz); if (firme(b)) continue; m = Math.max(m, a ? k + .9 : k + level().getBlockState(b.set(bx, k, bz)).getCollisionShape(level(), b).max(net.minecraft.core.Direction.Axis.Y)); break; } } return m;
    }
    /** Hay lugar para el cuerpo? De las rodillas para abajo sube solo. */
    private boolean entra(double x, double y, double z) { BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); for (int i = Mth.floor(x - .9); i <= Mth.floor(x + .9); i++) for (int k = Mth.floor(z - .9); k <= Mth.floor(z + .9); k++) for (int j = Mth.floor(y + 3.05); j <= Mth.floor(y + 7); j++) if (firme(b.set(i, j, k))) return false; return true; }

    // ------------------------------------------------------------------------------------------------ tick
    void pedir() { if (golpe == 0 && !sale() && tickCount >= tarda()) pedido = 8; }
    @Override public void tick() {
        if (!level().isClientSide() && duenio() == null) ejectPassengers();
        super.tick(); if (isRemoved()) return; if (level().isClientSide()) { cliente(); return; }
        Player p = duenio(); if (!(p instanceof ServerPlayer sp) || !(level() instanceof ServerLevel n)) return; p.resetFallDistance(); if (tickCount > DURA || p.getVehicle() != this || tickCount > 10 && sp.getLastClientInput().shift()) salir();
        double x = getX(), y = getY(), z = getZ(); boolean manda = !sale() && tickCount >= tarda(); Input i = sp.getLastClientInput(); Vec3 q = Vec3.ZERO;
        if (manda) {
            setYRot(getYRot() + Math.clamp(Mth.wrapDegrees(p.getYRot() - getYRot()), -13, 13)); double f = (i.forward() ? 1 : 0) - (i.backward() ? .6 : 0), l = (i.left() ? .8 : 0) - (i.right() ? .8 : 0), g = Math.toRadians(p.getYRot()), v = (i.sprint() && f > 0 ? .62 : .36) * (golpe > 0 ? .45 : 1); q = new Vec3(-Math.sin(g) * f + Math.cos(g) * l, 0, Math.cos(g) * f + Math.sin(g) * l); if (q.lengthSqr() > 1) q = q.normalize(); q = q.scale(v);
        }
        vel = vel.lerp(q, .3); if (entra(x + vel.x, y, z)) x += vel.x; else vel = new Vec3(0, 0, vel.z); if (entra(x, y, z + vel.z)) z += vel.z; else vel = new Vec3(vel.x, 0, 0);
        double s = piso(x, y, z); if (s < -1e8) s = y - 40;
        if (cae == 0 && y - s < .05) { if (manda && i.jump()) { cae = 1.15; n.playSound(null, x, y, z, SoundEvents.WARDEN_DIG, SoundSource.PLAYERS, 1, 1.3F); y += cae; } else y = s; }
        else if (s > y) { y = Math.min(s, y + .5); if (y >= s) cae = 0; }
        else { cae = Math.max(-2.2, cae - .1); if (cae > 0 && !entra(x, y + cae, z)) cae = 0; y += cae; if (y <= s) { y = s; if (cae < -.8 && manda) { Manto.polvo(n, x, y + .2, z, 140, 4); n.playSound(null, x, y, z, SoundEvents.MACE_SMASH_GROUND, SoundSource.PLAYERS, 1.3F, .6F); daniar(n, p, new Vec3(x, y, z), 4.5, 8, false); } cae = 0; } }
        setPos(x, y, z); boolean aire = cae != 0; if (entityData.get(AIRE) != aire) entityData.set(AIRE, aire); if (y < n.getMinY() - 20) { salir(); }
        if (manda && !aire && vel.horizontalDistanceSqr() > .02 && tickCount % (i.sprint() ? 7 : 11) == 0) { n.playSound(null, x, y, z, SoundEvents.WARDEN_STEP, SoundSource.PLAYERS, .8F, .8F); Manto.polvo(n, x, y + .1, z, 10, 1.4); }
        if (espera > 0) espera--; if (pedido > 0) pedido--; if (!manda) return;
        if (golpe == 0 && espera == 0 && pedido > 0) { int c = cuenta++ % 3; entityData.set(MANO, (entityData.get(MANO) & ~3) + 4 | c); golpe = 1; pedido = 0; Manto.suena(p, SoundEvents.IRON_GOLEM_ATTACK, 1, c == 1 ? .5F : .8F); }
        else if (golpe > 0) { if (golpe == PEGA) pegar(n, p); if (++golpe > GOLPE) { golpe = 0; espera = 0; } }
    }
    /** La posicion llega de a saltos: se suaviza, porque la camara va arriba. */
    private void cliente() {
        if (suave == null) { suave = position(); if (meta == null) meta = suave; } Vec3 a = suave; suave = suave.distanceToSqr(meta) > 100 ? meta : suave.lerp(meta, .6); propio = true; setPos(suave.x, suave.y, suave.z); setOldPosAndRot(a, yRotO, 0); propio = false;
        giroO = giro; giro = giroO + Mth.wrapDegrees(getYRot() - giroO) * .45F; if (tickCount < 3) giro = giroO = getYRot(); boolean aire = entityData.get(AIRE); double v = Math.hypot(suave.x - a.x, suave.z - a.z), g = Math.toRadians(giro), av = -Math.sin(g) * (suave.x - a.x) + Math.cos(g) * (suave.z - a.z);
        pasoO = paso; paso += (float) (v * .62) * (av < -.02 ? -1 : 1); andaO = anda; anda += ((aire ? 0 : (float) Math.min(1, v * 3)) - anda) * .3F; saltaO = salta; salta += ((aire ? 1 : 0) - salta) * .3F;
        int m = entityData.get(MANO); if (m != vistoMano) { vistoMano = m; if (m != 0) tira = 0; } else if (tira >= 0 && ++tira > GOLPE) tira = -1;
    }
    /** Lo que manda el servidor queda como meta: si se aplicara enseguida, entre un cuadro y otro se veria un parpadeo. */
    @Override public void setPos(double x, double y, double z) { if (level() != null && level().isClientSide() && suave != null && !propio) meta = new Vec3(x, y, z); else super.setPos(x, y, z); }
    private void pegar(ServerLevel n, Player p) {
        double g = Math.toRadians(getYRot()); int m = mano(); Vec3 d = new Vec3(-Math.sin(g), 0, Math.cos(g)), c = position().add(d.scale(m == 0 ? 4.6 : m == 1 ? 3.6 : 6.2)); double r = m == 0 ? 5 : m == 1 ? 2.8 : 4; Manto.polvo(n, c.x, c.y + .4, c.z, m == 2 ? 140 : 50, r);
        n.playSound(null, c.x, c.y, c.z, m == 2 ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_AIR, SoundSource.PLAYERS, 1.3F, m == 1 ? .7F : 1); daniar(n, p, c, r, m == 2 ? DANIO * 1.5F : DANIO, true);
    }
    private void daniar(ServerLevel n, Player p, Vec3 c, double r, float cuanto, boolean delante) {
        double g = Math.toRadians(getYRot()); for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 7, r), e -> hostil(e, p))) { Vec3 f = e.position().subtract(position()); if (e.getY() < getY() - 3 || delante && -Math.sin(g) * f.x + Math.cos(g) * f.z < -.8) continue; e.hurtServer(n, damageSources().playerAttack(p), cuanto); double l = Math.max(.1, Math.hypot(f.x, f.z)); e.push(f.x / l * .9, .5, f.z / l * .9); }
    }
    /** Lo maneja una persona: le pega a cualquier mob, menos a sus mascotas y a su doble. */
    private boolean hostil(LivingEntity e, Player p) { return e.isAlive() && e != p && !(e instanceof Doble) && !(e instanceof Player) && !(e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()); }

    // ------------------------------------------------------------------------------------------------ quien va adentro
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().isEmpty() && e == duenio(); }
    /** Sube al pecho mientras se arma y baja al piso mientras se deshace. */
    @Override protected void positionRider(Entity e, Entity.MoveFunction f) { if (!hasPassenger(e)) return; float h = level().isClientSide() ? hay : sale() ? 1 - salida / (float) tarda() : tickCount / (float) tarda(); h = Math.clamp((h - .2F) / .7F, 0, 1); f.accept(e, getX(), getY() + .05 + (PECHO - .9) * h * h * (3 - 2 * h), getZ()); }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) { return new Vec3(getX(), getY() + .05, getZ()); }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean dismountsUnderwater() { return false; }

    // ------------------------------------------------------------------------------------------------ a quien ayuda el doble
    static LivingEntity elegir(ServerLevel n, Player p, Entity yo, double r) {
        LivingEntity u = p.getLastHurtMob(); if (u != null && u.isAlive() && p.tickCount - p.getLastHurtMobTimestamp() < 200 && !(u instanceof Doble) && u != p && !(u instanceof Player) && u.distanceToSqr(p) < r * r * 2) return u;
        LivingEntity a = p.getLastHurtByMob(); if (a != null && a.isAlive() && !(a instanceof Doble) && !(a instanceof Player) && a.distanceToSqr(p) < r * r * 2) return a; LivingEntity m = null; double d = 1e9;
        for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(r, r * .5, r), o -> o.isAlive() && (o instanceof Enemy || o.getTarget() == p) && !(o instanceof Doble))) { double k = o.distanceToSqr(yo) - (o.getTarget() == p ? 60 : 0); if (k < d) { d = k; m = o; } } return m;
    }
}
