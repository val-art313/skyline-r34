package r34;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import r34.core.BlockGround;
import r34.core.CarModel;
import r34.core.CarPhysics;
import r34.core.CarSpec;
import r34.core.GroundShadow;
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
    private static final EntityDataAccessor<Float> SNOW = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> COVER = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SAND = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RED = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GEAR = SynchedEntityData.defineId(R34Entity.class, EntityDataSerializers.INT);

    /** Que auto es: medidas, motor y asientos. */ public final CarSpec spec;

    /** Escalon que sube, en metros del auto: un bloque entero (0,66) si; una valla o dos bloques, no. */ public static final double CLIMB = .80;
    private static final double K = CarModel.SCALE; // la fisica y las medidas de abajo van en metros del auto; el mundo, en bloques
    public final CarPhysics physics;
    private final LevelBlocks blocks; private final BlockGround ground; private final ScaledGround scaled; private final CarPhysics.Input input = new CarPhysics.Input();
    /** Suciedad 0..1: nieve que levantan las ruedas, nieve que cae encima, arena, y cuanto de esa arena es roja. */ private float snow, cover, sand, red;
    /** Le esta lloviendo encima. */ public boolean rainOn;
    private boolean ready, wasLocal, hornHeld; private int still; private float hits; /** Apero: 0 plegado, 1 trabajando. */ public float toolNow, toolO; private final Tiller tiller = new Tiller(this); private int sinceHit;
    // solo para dibujar
    public final float[] spin = new float[4], spinO = new float[4], susp = new float[4], suspO = new float[4];
    public float rollO, rollNow, steerO, steerNow, wipe, wipeO, wet, wetO; private double wipeClock; private int wipeSide;

    public R34Entity(EntityType<? extends R34Entity> type, Level level, CarSpec spec) { super(type, level); this.spec = spec; this.physics = new CarPhysics(spec); this.blocksBuilding = true; this.blocks = new LevelBlocks(level); this.ground = new BlockGround(blocks); this.scaled = new ScaledGround(ground); physics.cell = 1 / K; physics.climb = CLIMB; }

    /** Entra el auto donde esta, sin quedar metido en una pared ni en otro auto. */
    boolean hasRoom() {
        for (int i = -3; i <= 3; i++) { Vec3 v = local(0, 0, (i < 0 ? -spec.rear : spec.front) * i / 3.0); double w = (spec.halfWidth - .1) * K * .72; if (!level().noCollision(this, new AABB(v.x - w, getY() + 1.1, v.z - w, v.x + w, getY() + spec.tall - .1, v.z + w))) return false; }
        return level().getEntitiesOfClass(R34Entity.class, getBoundingBox(), e -> e != this).isEmpty();
    }
    public void place(double x, double y, double z, float yaw) { setPos(x, y, z); setYRot(yaw); setXRot(0); setOldPosAndRot(); ready = false; box(); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ROLL, 0F); b.define(STEER, 0F); b.define(RPM, 0F); b.define(SPEED, 0F); b.define(SLIP, 0F); b.define(DARK, 0F); b.define(SNOW, 0F); b.define(COVER, 0F); b.define(SAND, 0F); b.define(RED, 0F); b.define(FLAGS, 0); b.define(GEAR, 1);
    }
    @Override protected void readAdditionalSaveData(ValueInput in) { entityData.set(FLAGS, in.getIntOr("luces", 0) & 3 | (in.getIntOr("apero", 0) != 0 ? DrivePayload.TOOL : 0)); toolNow = toolO = toolDown() ? 1 : 0; hits = 0; snow = in.getFloatOr("nieve", 0); cover = in.getFloatOr("nieve_encima", 0); sand = in.getFloatOr("arena", 0); red = in.getFloatOr("arena_roja", 0); syncDirt(true); }
    @Override protected void addAdditionalSaveData(ValueOutput out) { out.putInt("luces", flags() & 3); if (spec.tool) out.putInt("apero", toolDown() ? 1 : 0); out.putFloat("nieve", snow); out.putFloat("nieve_encima", cover); out.putFloat("arena", sand); out.putFloat("arena_roja", red); }

    public float rpm() { return isLocalDriver() ? (float) physics.rpm : entityData.get(RPM); }
    /** m/s, negativo en marcha atras. */ public float speed() { return isLocalDriver() ? (float) physics.forward() : entityData.get(SPEED); }
    public float slip() { return isLocalDriver() ? slipNow() : entityData.get(SLIP); }
    public int gear() { return isLocalDriver() ? physics.gear : entityData.get(GEAR); }
    public int flags() { return entityData.get(FLAGS); }
    public float dark() { return entityData.get(DARK); }
    public float snow() { return entityData.get(SNOW); } public float cover() { return entityData.get(COVER); } public float sand() { return entityData.get(SAND); } public float red() { return entityData.get(RED); }
    public boolean toolDown() { return spec.tool && (flags() & DrivePayload.TOOL) != 0; }
    /** Palas y azadas clavadas en la tierra. */ public boolean working() { return toolNow > .97f; }
    public boolean engineOn() { return (flags() & DrivePayload.ENGINE) != 0; }
    public boolean isLocalDriver() { return level().isClientSide() && driver != null && !getPassengers().isEmpty() && driver.isLocal(getPassengers().get(0)); }
    private float slipNow() { double s = 0; for (int i = 0; i < 4; i++) if (physics.contact[i]) s = Math.max(s, physics.slip[i]); return Math.hypot(physics.vx, physics.vz) < 2 ? 0 : (float) Math.min(2, Math.max(0, s - .8)); }

    /** Los demas jugadores y los acompanantes reciben la posicion en mensajes sueltos: se reparte en tres ticks, como los botes. Sin esto el auto saltaba a mitad de un cuadro. */
    @Override protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }

    // ------------------------------------------------------------------------------------------------ tick
    @Override public void tick() {
        super.tick();
        rollO = rollNow; steerO = steerNow; wipeO = wipe; wetO = wet; for (int i = 0; i < 4; i++) { spinO[i] = spin[i]; suspO[i] = susp[i]; }
        if (spec.tool) toolTick();
        boolean local = isLocalDriver();
        if (level().isClientSide()) { if (local) driveLocal(); else followServer(); animate(); wasLocal = local; if (driver != null) driver.clientTick(this); }
        else serverTick();
        box();
    }

    /** El apero tarda dos segundos y medio en abrirse y bajar. */
    private void toolTick() {
        boolean down = toolDown(); if (tickCount <= 2 && level().isClientSide()) toolNow = down ? 1 : 0; toolO = toolNow; float to = down ? 1 : 0; toolNow = to > toolNow ? Math.min(1, toolNow + .02f) : Math.max(0, toolNow - .02f);
        physics.toolOpen = toolNow; physics.toolWork = working();
    }
    /** Copia posicion y velocidad de la entidad a la fisica. */
    private void syncPhysics(float speed) {
        CarPhysics p = physics; p.yaw = -Math.toRadians(getYRot()); p.pitch = Math.toRadians(getXRot()); p.setModel(getX() / K, getY() / K, getZ() / K); p.roll = Math.toRadians(entityData.get(ROLL));
        p.vx = Math.sin(p.yaw) * speed; p.vz = Math.cos(p.yaw) * speed; p.vy = 0; p.wYaw = p.wPitch = p.wRoll = 0; for (int i = 0; i < 4; i++) p.wheelW[i] = speed / spec.wheelR; ready = true;
    }
    /** Ticks que estuvo esperando terreno (para la prueba). */
    public int held;
    /** Si esta cargado el terreno donde va a estar (con la trompa) dentro de t segundos. */
    private boolean loaded(double t) {
        double v = Math.hypot(physics.vx, physics.vz), d = t <= 0 || v < .01 ? 0 : v * t * K + 4; double x = getX() + (d == 0 ? 0 : physics.vx / v * d), z = getZ() + (d == 0 ? 0 : physics.vz / v * d);
        return level().getChunkSource().hasChunk((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }
    private void slow(double k) { physics.vx *= k; physics.vz *= k; for (int i = 0; i < 4; i++) physics.wheelW[i] *= k; }
    private void simulate() {
        // Nunca se entra en terreno sin cargar: el auto caeria al vacio y el juego lo borraria de la pantalla hasta que llegue. Si falta mas adelante, afloja de a poco.
        if (!loaded(0) || !loaded(.13)) { slow(.6); setDeltaMovement(0, 0, 0); held++; return; }
        if (!loaded(.35) || !loaded(.7)) slow(.93);
        boolean water = !level().getFluidState(BlockPos.containing(getX(), getY() + .8, getZ())).isEmpty();
        input.rain = level().isRainingAt(BlockPos.containing(getX(), getY() + 2.2, getZ()));
        if (water) { input.throttle = 0; physics.vx *= .90; physics.vz *= .90; physics.vy = Math.max(physics.vy * .85, -2.5); }
        ground.begin(getY()); physics.tick(input, scaled);
        if (!Double.isFinite(physics.x + physics.y + physics.z + physics.yaw + physics.vx)) { syncPhysics(0); return; }
        setPos(physics.modelX() * K, physics.modelY() * K, physics.modelZ() * K); setYRot((float) -Math.toDegrees(physics.yaw)); setXRot((float) Math.toDegrees(physics.pitch));
        setDeltaMovement(physics.vx * K / 20, physics.vy * K / 20, physics.vz * K / 20);
    }
    private void driveLocal() {
        if (!wasLocal) { Entity who = getPassengers().get(0); who.setYRot(getYRot()); who.setXRot(4); who.setYHeadRot(getYRot()); who.yRotO = getYRot(); who.xRotO = 4; } // al subir se mira hacia adelante
        if (!wasLocal) getInterpolation().cancel();
        if (!wasLocal || !ready) syncPhysics(entityData.get(SPEED));
        driver.read(this, input); simulate();
        int f = driver.flags() | DrivePayload.ENGINE; if (physics.gear > 0 ? input.brake > 0 || input.handbrake : input.throttle > 0) f |= DrivePayload.BRAKE; if (physics.gear < 0) f |= DrivePayload.REVERSE;
        rollNow = (float) Math.toDegrees(physics.roll); steerNow = (float) physics.steer; entityData.set(FLAGS, f); entityData.set(ROLL, rollNow); entityData.set(STEER, steerNow);
        for (int i = 0; i < 4; i++) { spin[i] = (float) physics.spin[i] * (i < 2 ? spec.frontSpin : 1); susp[i] = physics.contact[i] ? (float) (physics.comp[i] - .0945) * .6f : -.05f; }
        R34.sendToServer.accept(new DrivePayload(getId(), getX(), getY(), getZ(), getYRot(), getXRot(), rollNow, steerNow, (float) physics.rpm, (float) physics.forward(), slipNow(), (float) physics.lastImpact, physics.gear, f));
    }
    private void followServer() {
        ready = false; rollNow += (entityData.get(ROLL) - rollNow) * .5f; steerNow += (entityData.get(STEER) - steerNow) * .5f;
        float s = entityData.get(SPEED) / (float) spec.wheelR / 20; for (int i = 0; i < 4; i++) { spin[i] += i < 2 ? s * spec.frontSpin : s; susp[i] *= .7f; }
    }
    /** Luz del lugar (bloques y cielo, 0..15) y penumbra, suavizadas: si no, el auto entero cambia de brillo de golpe en cada bloque que avanza. */
    public float blockLight, blockLightO, skyLight = -1, skyLightO, darkNow, darkO; public int lod = -1; public final GroundShadow shadow = new GroundShadow(); private double sx = Double.NaN, sy, sz;
    private void surroundings() {
        float b = 0, s = 0; int n = 0; double w = spec.halfWidth * .7; for (int i = 0; i < 5; i++) { Vec3 v = i == 4 ? local(0, 1, 0) : local(i % 2 == 0 ? w : -w, 1, i < 2 ? spec.front * .6 : spec.rear * .6); BlockPos p = BlockPos.containing(v.x, v.y, v.z); if (level().getBlockState(p).isSolidRender()) continue; b += level().getBrightness(LightLayer.BLOCK, p); s += level().getBrightness(LightLayer.SKY, p); n++; }
        if (n > 0) { b /= n; s /= n; } else { b = blockLight; s = Math.max(0, skyLight); }
        boolean first = skyLight < 0; if (first) { blockLight = b; skyLight = s; darkNow = dark(); } blockLightO = blockLight; skyLightO = skyLight; darkO = darkNow; blockLight += (b - blockLight) * .22f; skyLight += (s - skyLight) * .22f; darkNow += (dark() - darkNow) * .12f;
        // el piso bajo la sombra: cuando se mueve, y cada tanto por si cambiaron los bloques
        double dx = getX() - sx, dy = getY() - sy, dz = getZ() - sz; if (!(dx * dx + dy * dy + dz * dz < 1e-6) || (tickCount + getId()) % 10 == 0 || working()) { sx = getX(); sy = getY(); sz = getZ(); ground.begin(getY()); shadow.update(sx, sy, sz, ground::height); }
    }
    private void animate() {
        surroundings();
        boolean rain = rainOn = level().isRainingAt(BlockPos.containing(getX(), getY() + 2.3, getZ())); wet += rain ? (1 - wet) * .02f : -Math.min(wet, .005f); if (wet > .995f) wet = 1;
        boolean run = engineOn() && rain; if (run || wipe > .01f) { wipeClock += .5 / 20 * Math.PI * 2 * .9; float w = (float) (.5 - .5 * Math.cos(wipeClock)); int side = w > .5f ? 1 : 0; if (side != wipeSide) { wipeSide = side; level().playLocalSound(getX(), getY() + 1, getZ(), R34.sound("escobilla"), SoundSource.NEUTRAL, .25F, side == 1 ? 1F : .9F, false); } if (!run && w < .02f) { w = 0; wipeClock = 0; } wipe = w; }
        dust(); if (spec.exhaust != null) smoke(); if (working()) soil();
        // humo de las gomas y agua que levantan
        float slip = slip(), v = Math.abs(speed()); double yaw = -Math.toRadians(getYRot()), sy = Math.sin(yaw), cy = Math.cos(yaw);
        if (slip > .35f || rain && v > 8) for (int i = 0; i < 2; i++) { double lx = (i == 0 ? spec.track : -spec.track) * K, lz = (spec.axleR - .12) * K, x = getX() + lx * cy + lz * sy, z = getZ() - lx * sy + lz * cy;
            if (rain && v > 8) level().addParticle(ParticleTypes.SPLASH, x + random.nextGaussian() * .15, getY() + .1, z + random.nextGaussian() * .15, -sy * v * .03, .1, -cy * v * .03);
            else if (random.nextFloat() < slip) level().addParticle(ParticleTypes.CLOUD, x, getY() + .15, z, random.nextGaussian() * .02, .02, random.nextGaussian() * .02); }
    }
    /** Humo del escape: mas cuando el motor hace fuerza. */
    private void smoke() {
        if (!engineOn()) return; float r = rpm(), push = Math.max(0, r - rpmO) / 90 + (working() && Math.abs(speed()) > .5f ? .35f : 0); rpmO += (r - rpmO) * .3f; if (random.nextFloat() > .10f + push) return; double[] e = spec.exhaust; Vec3 v = local(e[0], e[1], e[2]);
        level().addParticle(push > .3f && random.nextFloat() < push ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, v.x, v.y, v.z, getDeltaMovement().x * .5, .06, getDeltaMovement().z * .5);
    }
    private float rpmO;
    /** Tierra que levantan las palas y las azadas. */
    private void soil() {
        float v = speed(); if (v < .3f) return; int n = Math.min(14, 4 + (int) (v * 2.2f));
        for (int i = 0; i < n; i++) { double x = (random.nextDouble() * 2 - 1) * spec.toolHalf / K; Vec3 p = local(x, 0, random.nextInt(3) == 0 ? spec.shovelZ + .1 : spec.hoeZ + .05); BlockPos g = Tiller.ground(level(), p.x, getY(), p.y, p.z); if (g == null) continue; var s = level().getBlockState(g); if (!Tiller.soft(s)) continue;
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), p.x, g.getY() + 1.05, p.z, random.nextGaussian() * .04, .12 + random.nextFloat() * .10, random.nextGaussian() * .04); }
    }
    /** Nieve o arena que tiran las ruedas para atras. */
    private void dust() {
        float v = Math.abs(speed()); if (v < 3) return; double yaw = -Math.toRadians(getYRot()), sy = Math.sin(yaw), cy = Math.cos(yaw), dir = Math.signum(speed());
        for (int i = 0; i < 4; i++) { if (random.nextFloat() > v / 14 + slip() * .5f) continue; double lx = (i % 2 == 0 ? spec.track : -spec.track) * K, lz = (i < 2 ? spec.axleF : spec.axleR) * K - .15, x = getX() + lx * cy + lz * sy, z = getZ() - lx * sy + lz * cy; int d = blocks.dirt(x, getY(), z); if (d == 0) continue;
            BlockParticleOption p = new BlockParticleOption(ParticleTypes.FALLING_DUST, (d == 1 ? Blocks.SNOW_BLOCK : d == 2 ? Blocks.SAND : Blocks.RED_SAND).defaultBlockState());
            for (int k = 0; k < 3; k++) { double back = random.nextFloat() * 1.2; level().addParticle(p, x + random.nextGaussian() * .2 - sy * dir * back, getY() + .1 + random.nextFloat() * (.25 + v * .035), z + random.nextGaussian() * .2 - cy * dir * back, 0, 0, 0); } }
    }
    /** Se ensucia al andar por nieve o arena y cuando le nieva encima; se lava con lluvia o agua. */
    private void dirtTick(ServerLevel level) {
        float v = Math.min(Math.abs(entityData.get(SPEED)) / 12, 1.4f); double yaw = -Math.toRadians(getYRot()), sy = Math.sin(yaw) * 1.3 * K, cy = Math.cos(yaw) * 1.3 * K; boolean onSnow = false;
        for (int i = -1; i <= 1; i += 2) { int d = blocks.dirt(getX() + sy * i, getY(), getZ() + cy * i); if (d == 1) { onSnow = true; snow += (1 - snow) * .0014f * v; sand -= sand * .0006f * v; } else if (d > 0) { red += ((d == 3 ? 1 : 0) - red) * (sand < .02f ? 1 : .004f * v); sand += (1 - sand) * .0014f * v; } }
        BlockPos up = BlockPos.containing(getX(), getY() + 2.3, getZ()); Biome.Precipitation sky = level.precipitationAt(up);
        if (sky == Biome.Precipitation.SNOW) cover += (1 - cover) * .0012f; else { cover -= .0003f + .0006f * v; if (!onSnow) snow -= .00022f; }
        float wash = sky == Biome.Precipitation.RAIN ? .0025f : 0; if (level.getFluidState(BlockPos.containing(getX(), getY() + .4, getZ())).isEmpty() == false) wash = .02f;
        snow = clean(snow, wash); cover = clean(cover, wash * 2); sand = clean(sand, wash); if (tickCount % 5 == 0) syncDirt(false);
    }
    private static float clean(float a, float k) { return Math.max(0, Math.min(1, a - k)); }
    private void syncDirt(boolean all) { dirt(SNOW, snow, all); dirt(COVER, cover, all); dirt(SAND, sand, all); dirt(RED, red, all); }
    private void dirt(EntityDataAccessor<Float> k, float v, boolean all) { if (all || Math.abs(entityData.get(k) - v) > .012f || v == 0 && entityData.get(k) != 0) entityData.set(k, v); }
    /** Para pruebas y comandos. */ public void setDirt(float snow, float cover, float sand, float red) { this.snow = snow; this.cover = cover; this.sand = sand; this.red = red; syncDirt(true); }
    private void serverTick() {
        ServerLevel level = (ServerLevel) level(); boolean driven = !getPassengers().isEmpty() && getPassengers().get(0) instanceof Player;
        if (!driven) {
            if (!ready) syncPhysics(entityData.get(SPEED));
            input.throttle = 0; input.brake = 0; input.steer = 0; input.handbrake = true;
            // estacionado y quieto descansa: revisa el piso dos veces por segundo, asi muchos autos no pesan
            if (still < 40 || (tickCount + getId()) % 10 == 0) { double ox = getX(), oy = getY(), oz = getZ(); simulate(); still = distanceToSqr(ox, oy, oz) < 1e-7 ? still + 1 : 0; }
            set(ROLL, (float) Math.toDegrees(physics.roll)); set(STEER, (float) physics.steer); set(SPEED, (float) physics.forward()); set(RPM, 0F); set(SLIP, 0F); entityData.set(GEAR, 1);
            entityData.set(FLAGS, flags() & (3 | DrivePayload.TOOL));
        } else { ready = false; still = 0; }
        if (tickCount % 20 == 0) set(DARK, (float) Math.clamp((13 - level.getMaxLocalRawBrightness(BlockPos.containing(getX(), getY() + 2.3, getZ()))) / 9.0, 0, 1));
        dirtTick(level);
        if (sinceHit++ > 60) hits = 0;
        for (Entity e : getPassengers()) if (e instanceof Player p) camera(p, true);
        runOver(level); if (spec.tool) { if (driven && working() && getPassengers().get(0) instanceof ServerPlayer p) tiller.tick(level, p, entityData.get(SPEED)); else tiller.reset(); }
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
            if (Math.abs(lx) > (spec.halfWidth + .05) * K + m || lz > (spec.front + .15) * K + m || lz < (spec.rear - .12) * K - m || e.getY() > getY() + 1.9) continue;
            e.hurtServer(level, damageSources().generic(), Math.min(30, (Math.abs(v) - 3) * .9F)); e.push(sy * v * .05, .28, cy * v * .05); }
    }

    // ------------------------------------------------------------------------------------------------ pasajeros
    /** En el servidor no hay "controlador": asi Minecraft no aplica su chequeo de botes, que rebotaria al auto en las rampas. */
    @Override public LivingEntity getControllingPassenger() { return isLocalDriver() && getPassengers().get(0) instanceof LivingEntity l ? l : null; }
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < spec.seats.length; }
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
        int i = getPassengers().indexOf(e); if (i < 0) return; double[] s = spec.seats[Math.min(i, spec.seats.length - 1)]; Vec3 eye = local(s[0], s[1], s[2]);
        move.accept(e, eye.x, eye.y - e.getEyeHeight(), eye.z);
        float turn = getYRot() - yRotO; if (Math.abs(turn) < 90) { e.setYRot(e.getYRot() + turn); e.setYHeadRot(e.getYHeadRot() + turn); } e.setYBodyRot(getYRot());
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        int seat = getPassengers().indexOf(e); double door = Math.copySign(spec.halfWidth + .65, spec.seats[Math.max(0, Math.min(seat, spec.seats.length - 1))][0]); double[] sides = {door, -door}; // cada uno baja por su puerta
        for (double x : sides) for (double dy : new double[]{.05, .6, 1.05, -.5}) { Vec3 v = local(x, 0, -.3); v = new Vec3(v.x, getY() + dy, v.z); double w = e.getBbWidth() * .5; if (level().noCollision(e, new AABB(v.x - w, v.y, v.z - w, v.x + w, v.y + e.getBbHeight(), v.z + w))) return v; }
        return new Vec3(getX(), getY() + 2.05, getZ());
    }
    /** Mientras viaja: la camara de atras se aleja, porque el auto mide 7 bloques de largo. */
    private void camera(Player p, boolean on) { modify(p.getAttribute(Attributes.CAMERA_DISTANCE), "camara", spec.camera, on); }
    private static void modify(AttributeInstance a, String id, double v, boolean on) { if (a == null) return; if (!on) a.removeModifier(R34.id(id)); else if (!a.hasModifier(R34.id(id))) a.addTransientModifier(new AttributeModifier(R34.id(id), v, AttributeModifier.Operation.ADD_VALUE)); }
    @Override protected void removePassenger(Entity e) { super.removePassenger(e); if (!level().isClientSide() && e instanceof Player p) camera(p, false); }

    /** Columna del mundo que tapa el techo: para que no llueva adentro de la cabina. */
    public boolean covers(double x, double z) { double yaw = -Math.toRadians(getYRot()), s = Math.sin(yaw), c = Math.cos(yaw), dx = x - getX(), dz = z - getZ(); return Math.abs(dx * c - dz * s) < 1.05 * K && Math.abs(dx * s + dz * c + .3 * K) < 1.9 * K; }

    // ------------------------------------------------------------------------------------------------ resto
    /** Caja alineada a los ejes que encierra al auto girado: sirve para apuntarle y para que no desaparezca de la vista. */
    private void box() { double y = -Math.toRadians(getYRot()), s = Math.abs(Math.sin(y)), c = Math.abs(Math.cos(y)), w = spec.halfWidth + .02, l = (spec.front - spec.rear) * .5 + .02, m = (spec.front + spec.rear) * .5 * K, hx = (c * w + s * l) * K, hz = (s * w + c * l) * K, x = getX() + Math.sin(y) * m, z = getZ() + Math.cos(y) * m; setBoundingBox(new AABB(x - hx, getY(), z - hz, x + hx, getY() + spec.tall, z + hz)); }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isRemoved() || !(source.getEntity() instanceof Player p) || p.getVehicle() == this) return false;
        boolean free = p.hasInfiniteMaterials(); hits += amount; sinceHit = 0;
        if (free || hits >= 10) { ejectPassengers(); if (!free) spawnAtLocation(level, new ItemStack(R34.keyOf(spec).get())); discard(); }
        return true;
    }
}
