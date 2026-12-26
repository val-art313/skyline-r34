package r34;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import r34.core.BlockGround;
import r34.core.CarModel;
import r34.core.CarPhysics;
import r34.core.ScaledGround;

/**
 * El auto. Quien maneja simula la fisica en su propia computadora (respuesta inmediata) y manda el resultado al servidor;
 * sin conductor la simula el servidor. Los demas jugadores reciben posicion y estado sincronizados.
 */
public class R34Entity extends Entity {
    /** Lo que decide el cliente que maneja: pedales, volante, luces. */
    public interface Driver { boolean isLocal(Entity passenger); void read(R34Entity car, CarPhysics.Input in); int flags(); void clientTick(R34Entity car); }
    public static Driver driver; // solo existe en el cliente

    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STEER = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RPM = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SLIP = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DARK = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GEAR = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.INT);

    /** Asientos: conductor a la derecha. Metros en ejes del auto (x izquierda, z adelante); y es la altura de los ojos. */
    private static final double[][] SEATS = {{-.37, 1.03, -.28}, {.37, 1.03, -.28}, {-.33, .98, -.95}, {.33, .98, -.95}};

    private static final double K = CarModel.SCALE; // la fisica y las medidas de abajo van en metros del auto; el mundo, en bloques
    public final CarPhysics physics = new CarPhysics();
    private final BlockGround ground; private final ScaledGround scaled; private final CarPhysics.Input input = new CarPhysics.Input();
    private boolean ready, wasLocal, hornHeld; private float hits; private int sinceHit;
    // solo para dibujar
    public final float[] spin = new float[4], spinO = new float[4], susp = new float[4], suspO = new float[4];
    public float rollO, rollNow, steerO, steerNow, wipe, wipeO, wet, wetO; private double wipeClock; private int wipeSide;

    public R34Entity(EntityType<? extends R34Entity> type, Level level) { super(type, level); this.blocksBuilding = true; this.ground = new BlockGround(new LevelBlocks(level)); this.scaled = new ScaledGround(ground); physics.cell = 1 / K; physics.climb = .56; /* sube losas y escaleras; un bloque entero lo frena */ }

    public void place(double x, double y, double z, float yaw) { setPos(x, y, z); setYRot(yaw); setXRot(0); setOldPosAndRot(); ready = false; box(); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ROLL, 0F); b.define(STEER, 0F); b.define(RPM, 0F); b.define(SPEED, 0F); b.define(SLIP, 0F); b.define(DARK, 0F); b.define(FLAGS, 0); b.define(GEAR, 1);
    }
    @Override protected void readAdditionalSaveData(ValueInput in) { entityData.set(FLAGS, in.getIntOr("luces", 0) & 3); hits = 0; }
    @Override protected void addAdditionalSaveData(ValueOutput out) { out.putInt("luces", flags() & 3); }

    public float rpm() { return isLocalDriver() ? (float) physics.rpm : entityData.get(RPM); }
    /** m/s, negativo en marcha atras. */ public float speed() { return isLocalDriver() ? (float) physics.forward() : entityData.get(SPEED); }
    public float slip() { return isLocalDriver() ? slipNow() : entityData.get(SLIP); }
    public int gear() { return isLocalDriver() ? physics.gear : entityData.get(GEAR); }
    public int flags() { return entityData.get(FLAGS); }
    public float dark() { return entityData.get(DARK); }
    public boolean engineOn() { return (flags() & DrivePayload.ENGINE) != 0; }
    public boolean isLocalDriver() { return level().isClientSide() && driver != null && !getPassengers().isEmpty() && driver.isLocal(getPassengers().get(0)); }
    private float slipNow() { double s = 0; for (int i = 0; i < 4; i++) if (physics.contact[i]) s = Math.max(s, physics.slip[i]); return Math.hypot(physics.vx, physics.vz) < 2 ? 0 : (float) Math.min(2, Math.max(0, s - .8)); }

    // ------------------------------------------------------------------------------------------------ tick
    @Override public void tick() {
        super.tick();
        rollO = rollNow; steerO = steerNow; wipeO = wipe; wetO = wet; for (int i = 0; i < 4; i++) { spinO[i] = spin[i]; suspO[i] = susp[i]; }
        boolean local = isLocalDriver();
        if (level().isClientSide()) { if (local) driveLocal(); else followServer(); animate(); wasLocal = local; if (driver != null) driver.clientTick(this); }
        else serverTick();
        box();
    }

    /** Copia posicion y velocidad de la entidad a la fisica. */
    private void syncPhysics(float speed) {
        CarPhysics p = physics; p.x = getX() / K; p.y = getY() / K; p.z = getZ() / K; p.yaw = -Math.toRadians(getYRot()); p.pitch = Math.toRadians(getXRot()); p.roll = Math.toRadians(entityData.get(ROLL));
        p.vx = Math.sin(p.yaw) * speed; p.vz = Math.cos(p.yaw) * speed; p.vy = 0; p.wYaw = p.wPitch = p.wRoll = 0; for (int i = 0; i < 4; i++) p.wheelW[i] = speed / CarPhysics.R; ready = true;
    }
    private void simulate() {
        // sin el terreno cargado no se simula: el auto caeria al vacio
        if (!level().getChunkSource().hasChunk((int) Math.floor(physics.x * K) >> 4, (int) Math.floor(physics.z * K) >> 4)) return;
        boolean water = !level().getFluidState(BlockPos.containing(getX(), getY() + .8, getZ())).isEmpty();
        input.rain = level().isRainingAt(BlockPos.containing(getX(), getY() + 2.2, getZ()));
        if (water) { input.throttle = 0; physics.vx *= .90; physics.vz *= .90; physics.vy = Math.max(physics.vy * .85, -2.5); }
        ground.begin(getY()); physics.tick(input, scaled);
        if (!Double.isFinite(physics.x + physics.y + physics.z + physics.yaw + physics.vx)) { syncPhysics(0); return; }
        setPos(physics.x * K, physics.y * K, physics.z * K); setYRot((float) -Math.toDegrees(physics.yaw)); setXRot((float) Math.toDegrees(physics.pitch));
        setDeltaMovement(physics.vx * K / 20, physics.vy * K / 20, physics.vz * K / 20);
    }
    private void driveLocal() {
        if (!wasLocal) { Entity who = getPassengers().get(0); who.setYRot(getYRot()); who.setXRot(4); who.setYHeadRot(getYRot()); who.yRotO = getYRot(); who.xRotO = 4; } // al subir se mira hacia adelante
        if (!wasLocal || !ready) syncPhysics(entityData.get(SPEED));
        driver.read(this, input); simulate();
        int f = driver.flags() | DrivePayload.ENGINE; if (physics.gear > 0 ? input.brake > 0 || input.handbrake : input.throttle > 0) f |= DrivePayload.BRAKE; if (physics.gear < 0) f |= DrivePayload.REVERSE;
        rollNow = (float) Math.toDegrees(physics.roll); steerNow = (float) physics.steer; entityData.set(FLAGS, f); entityData.set(ROLL, rollNow); entityData.set(STEER, steerNow);
        for (int i = 0; i < 4; i++) { spin[i] = (float) physics.spin[i]; susp[i] = physics.contact[i] ? (float) (physics.comp[i] - .0945) * .6f : -.05f; }
        R34.sendToServer.accept(new DrivePayload(getId(), getX(), getY(), getZ(), getYRot(), getXRot(), rollNow, steerNow, (float) physics.rpm, (float) physics.forward(), slipNow(), (float) physics.lastImpact, physics.gear, f));
    }
    private void followServer() {
        ready = false; rollNow += (entityData.get(ROLL) - rollNow) * .5f; steerNow += (entityData.get(STEER) - steerNow) * .5f;
        float s = entityData.get(SPEED) / (float) CarPhysics.R / 20; for (int i = 0; i < 4; i++) { spin[i] += s; susp[i] *= .7f; }
    }
    private void animate() {
        boolean rain = level().isRainingAt(BlockPos.containing(getX(), getY() + 2.3, getZ())); wet += rain ? (1 - wet) * .02f : -Math.min(wet, .005f); if (wet > .995f) wet = 1;
        boolean run = engineOn() && rain; if (run || wipe > .01f) { wipeClock += .5 / 20 * Math.PI * 2 * .9; float w = (float) (.5 - .5 * Math.cos(wipeClock)); int side = w > .5f ? 1 : 0; if (side != wipeSide) { wipeSide = side; level().playLocalSound(getX(), getY() + 1, getZ(), R34.sound("escobilla"), SoundSource.NEUTRAL, .25F, side == 1 ? 1F : .9F, false); } if (!run && w < .02f) { w = 0; wipeClock = 0; } wipe = w; }
        // humo de las gomas y agua que levantan
        float slip = slip(), v = Math.abs(speed()); double yaw = -Math.toRadians(getYRot()), sy = Math.sin(yaw), cy = Math.cos(yaw);
        if (slip > .35f || rain && v > 8) for (int i = 0; i < 2; i++) { double lx = (i == 0 ? .74 : -.74) * K, lz = -1.4 * K, x = getX() + lx * cy + lz * sy, z = getZ() - lx * sy + lz * cy;
            if (rain && v > 8) level().addParticle(ParticleTypes.SPLASH, x + random.nextGaussian() * .15, getY() + .1, z + random.nextGaussian() * .15, -sy * v * .03, .1, -cy * v * .03);
            else if (random.nextFloat() < slip) level().addParticle(ParticleTypes.CLOUD, x, getY() + .15, z, random.nextGaussian() * .02, .02, random.nextGaussian() * .02); }
    }
    private void serverTick() {
        ServerLevel level = (ServerLevel) level(); boolean driven = !getPassengers().isEmpty() && getPassengers().get(0) instanceof Player;
        if (!driven) {
            if (!ready) syncPhysics(entityData.get(SPEED));
            input.throttle = 0; input.brake = 0; input.steer = 0; input.handbrake = true; simulate();
            set(ROLL, (float) Math.toDegrees(physics.roll)); set(STEER, (float) physics.steer); set(SPEED, (float) physics.forward()); set(RPM, 0F); set(SLIP, 0F); entityData.set(GEAR, 1);
            entityData.set(FLAGS, flags() & 3);
        } else ready = false;
        if (tickCount % 20 == 0) set(DARK, (float) Math.clamp((13 - level.getMaxLocalRawBrightness(BlockPos.containing(getX(), getY() + 2.3, getZ()))) / 9.0, 0, 1));
        if (sinceHit++ > 60) hits = 0;
        for (Entity e : getPassengers()) if (e instanceof Player p) camera(p, true);
        runOver(level);
        if (getY() < level.getMinY() - 64) discard();
    }
    private void set(EntityDataAccessor<Float> k, float v) { if (Math.abs(entityData.get(k) - v) > .002f) entityData.set(k, v); }

    /** Llega del cliente que maneja. */
    void acceptDriver(DrivePayload p, ServerPlayer player) {
        if (getPassengers().isEmpty() || getPassengers().get(0) != player || !p.finite()) return;
        if (distanceToSqr(p.x(), p.y(), p.z()) > 40 * 40) return; // mas que esto no es manejar
        setPos(p.x(), p.y(), p.z()); setYRot(p.yaw()); setXRot(p.pitch()); setDeltaMovement(-Math.sin(Math.toRadians(p.yaw())) * p.speed() * K / 20, 0, Math.cos(Math.toRadians(p.yaw())) * p.speed() * K / 20);
        set(ROLL, p.roll()); set(STEER, p.steer()); set(RPM, p.rpm()); set(SPEED, p.speed()); set(SLIP, p.slip()); entityData.set(GEAR, p.gear()); entityData.set(FLAGS, p.flags()); box();
        boolean horn = (p.flags() & DrivePayload.HORN) != 0; if (horn && !hornHeld) level().playSound(null, getX(), getY() + .5, getZ(), R34.sound("bocina"), SoundSource.NEUTRAL, 2F, 1F); hornHeld = horn;
        if (p.impact() > 3) level().playSound(null, getX(), getY() + .5, getZ(), R34.sound("choque"), SoundSource.NEUTRAL, Math.min(2F, p.impact() * .08F), 1.15F - Math.min(.35F, p.impact() * .015F));
    }
    /** Atropellar: dano segun la velocidad, y empuja. */
    private void runOver(ServerLevel level) {
        float v = entityData.get(SPEED); if (Math.abs(v) < 5) return; double yaw = -Math.toRadians(getYRot()), sy = Math.sin(yaw), cy = Math.cos(yaw);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(.6))) { if (e.getVehicle() == this || e.isPassenger()) continue; double dx = e.getX() - getX(), dz = e.getZ() - getZ(), lx = dx * cy - dz * sy, lz = dx * sy + dz * cy, m = e.getBbWidth() * .5;
            if (Math.abs(lx) > .95 * K + m || lz > 2.45 * K + m || lz < -2.4 * K - m || e.getY() > getY() + 1.9) continue;
            e.hurtServer(level, damageSources().generic(), Math.min(30, (Math.abs(v) - 3) * .9F)); e.push(sy * v * .05, .28, cy * v * .05); }
    }

    // ------------------------------------------------------------------------------------------------ pasajeros
    /** En el servidor no hay "controlador": asi Minecraft no aplica su chequeo de botes, que rebotaria al auto en las rampas. */
    @Override public LivingEntity getControllingPassenger() { return isLocalDriver() && getPassengers().get(0) instanceof LivingEntity l ? l : null; }
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < SEATS.length; }
    @Override public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player.isShiftKeyDown() || player.getVehicle() == this) return InteractionResult.PASS;
        if (!level().isClientSide()) return player.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        return InteractionResult.SUCCESS;
    }
    private Vec3 local(double x, double y, double z) {
        x *= K; y *= K; z *= K; double yaw = -Math.toRadians(getYRot()), p = Math.toRadians(getXRot()), r = Math.toRadians(level().isClientSide() ? rollNow : entityData.get(ROLL));
        double x1 = x * Math.cos(r) - y * Math.sin(r), y1 = x * Math.sin(r) + y * Math.cos(r), y2 = y1 * Math.cos(p) - z * Math.sin(p), z2 = y1 * Math.sin(p) + z * Math.cos(p);
        return new Vec3(getX() + x1 * Math.cos(yaw) + z2 * Math.sin(yaw), getY() + y2, getZ() - x1 * Math.sin(yaw) + z2 * Math.cos(yaw));
    }
    @Override protected void positionRider(Entity e, MoveFunction move) {
        int i = getPassengers().indexOf(e); if (i < 0) return; double[] s = SEATS[Math.min(i, SEATS.length - 1)]; Vec3 eye = local(s[0], s[1], s[2]);
        move.accept(e, eye.x, eye.y - e.getEyeHeight(), eye.z);
        float turn = getYRot() - yRotO; if (Math.abs(turn) < 90) { e.setYRot(e.getYRot() + turn); e.setYHeadRot(e.getYHeadRot() + turn); } e.setYBodyRot(getYRot());
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        int seat = getPassengers().indexOf(e); double[] sides = seat == 1 || seat == 3 ? new double[]{1.55, -1.55} : new double[]{-1.55, 1.55};
        for (double x : sides) for (double dy : new double[]{.05, .6, 1.05, -.5}) { Vec3 v = local(x, 0, -.3); v = new Vec3(v.x, getY() + dy, v.z); double w = e.getBbWidth() * .5; if (level().noCollision(e, new AABB(v.x - w, v.y, v.z - w, v.x + w, v.y + e.getBbHeight(), v.z + w))) return v; }
        return new Vec3(getX(), getY() + 2.05, getZ());
    }
    /** Mientras viaja: la camara de atras se aleja, porque el auto mide 7 bloques de largo. */
    private static void camera(Player p, boolean on) { modify(p.getAttribute(Attributes.CAMERA_DISTANCE), "camara", 5, on); }
    private static void modify(AttributeInstance a, String id, double v, boolean on) { if (a == null) return; if (!on) a.removeModifier(R34.id(id)); else if (!a.hasModifier(R34.id(id))) a.addTransientModifier(new AttributeModifier(R34.id(id), v, AttributeModifier.Operation.ADD_VALUE)); }
    @Override protected void removePassenger(Entity e) { super.removePassenger(e); if (!level().isClientSide() && e instanceof Player p) camera(p, false); }

    /** Columna del mundo que tapa el techo: para que no llueva adentro de la cabina. */
    public boolean covers(double x, double z) { double yaw = -Math.toRadians(getYRot()), s = Math.sin(yaw), c = Math.cos(yaw), dx = x - getX(), dz = z - getZ(); return Math.abs(dx * c - dz * s) < 1.05 * K && Math.abs(dx * s + dz * c + .3 * K) < 1.9 * K; }

    // ------------------------------------------------------------------------------------------------ resto
    /** Caja alineada a los ejes que encierra al auto girado: sirve para apuntarle y para que no desaparezca de la vista. */
    private void box() { double y = -Math.toRadians(getYRot()), s = Math.abs(Math.sin(y)), c = Math.abs(Math.cos(y)), hx = (c * .92 + s * 2.3) * K, hz = (s * .92 + c * 2.3) * K; setBoundingBox(new AABB(getX() - hx, getY(), getZ() - hz, getX() + hx, getY() + 2, getZ() + hz)); }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isRemoved() || !(source.getEntity() instanceof Player p) || p.getVehicle() == this) return false;
        boolean free = p.hasInfiniteMaterials(); hits += amount; sinceHit = 0;
        if (free || hits >= 10) { ejectPassengers(); if (!free) spawnAtLocation(level, new ItemStack(R34.item.get())); discard(); }
        return true;
    }
}
