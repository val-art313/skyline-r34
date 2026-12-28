package cometa;

import cometa.core.Animo;
import cometa.core.Vuelo;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * La tabla voladora. Quien va arriba la mueve en su propio juego (como un bote), asi responde al instante; el servidor comprueba los choques y se lo cuenta a los demas.
 * Sin nadie arriba flota cerca del piso, y si el duenio la llama va volando hasta el.
 */
public class Tabla extends Entity {
    /** Alto del centro de la tabla sobre la posicion de la entidad. */ public static final double CENTRO = .2;
    public static final int TURBO = 1, FRENO = 2, SENTADO = 4, ACELERA = 8;
    private static final EntityDataAccessor<Integer> MARCHA = SynchedEntityData.defineId(Tabla.class, EntityDataSerializers.INT), TRUCO = SynchedEntityData.defineId(Tabla.class, EntityDataSerializers.INT);
    private static final EntityDimensions CON_GENTE = EntityDimensions.scalable(.9F, 1.95F), SOLA = EntityDimensions.scalable(1.3F, .45F);
    /** Lo completa el cliente: lee las teclas de quien maneja. */ public interface Mando { void leer(Tabla t, Vuelo.Teclas k); } public static Mando mando = (t, k) -> { };
    /** Lo completa el cliente: animacion, estela, sonidos y particulas. */ public static java.util.function.Consumer<Tabla> enCliente = t -> { };

    /** Lo que se dibuja (solo en el cliente). */ public Object dibujo;
    private final Vuelo vuelo = new Vuelo(); private final Vuelo.Teclas teclas = new Vuelo.Teclas(); private UUID duenio; private int llamada, choque; private Vec3 puesto, meta, suave, antes; private float metaGiro, giraVista;
    /** Lo que A y D giran la vista en este tick. Se aplica al final del tick: si se hace antes, el juego olvida el angulo anterior y la camara avanza a saltos. */ public float giraVista() { float g = giraVista; giraVista = 0; return g; }

    public Tabla(EntityType<? extends Tabla> tipo, Level nivel) { super(tipo, nivel); setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(MARCHA, 0); b.define(TRUCO, 0); }
    @Override protected void addAdditionalSaveData(ValueOutput o) { if (duenio != null) o.store("duenio", UUIDUtil.CODEC, duenio); }
    @Override protected void readAdditionalSaveData(ValueInput i) { duenio = i.read("duenio", UUIDUtil.CODEC).orElse(null); }

    // ------------------------------------------------------------------------------------------------ estado
    public boolean es(int f) { return (entityData.get(MARCHA) & f) != 0; } public int marcha() { return entityData.get(MARCHA); }
    /** El truco en marcha: abajo cual es y arriba un contador, para notar cuando se repite el mismo. */ public int truco() { return entityData.get(TRUCO); }
    public void duenio(Player p) { duenio = p.getUUID(); } public boolean es(Player p) { return p.getUUID().equals(duenio); }
    public Vuelo vuelo() { return vuelo; }
    void orden(Orden o, ServerPlayer p) {
        if (o.que() == Orden.MARCHA) entityData.set(MARCHA, o.valor() & 15);
        else if (o.que() == Orden.TRUCO && Animo.dura(o.valor()) > 0) { entityData.set(TRUCO, (truco() & ~255) + 256 | o.valor()); level().playSound(null, getX(), getY(), getZ(), Cometa.sonido("truco"), SoundSource.PLAYERS, .8F, .95F + random.nextFloat() * .1F); }
    }

    // ------------------------------------------------------------------------------------------------ tick
    @Override public void tick() {
        super.tick(); antes = position();
        if (isLocalInstanceAuthoritative() && level().isClientSide()) manejar(); else if (level() instanceof ServerLevel n) servidor(n); else seguir();
        if (level().isClientSide()) enCliente.accept(this);
    }
    /** En el juego de quien maneja. */
    private void manejar() {
        puesto = null; teclas.limpiar(); mando.leer(this, teclas); Entity p = getFirstPassenger(); if (p == null) return;
        entorno(vuelo); vuelo.tick(teclas, p.getYRot(), p.getXRot(), getYRot()); giraVista = vuelo.gira;
        setYRot(vuelo.giro); setXRot(0); Vec3 v = new Vec3(vuelo.vx, vuelo.vy, vuelo.vz); setDeltaMovement(v); Vec3 a = position(); move(MoverType.SELF, v); Vec3 real = position().subtract(a); vuelo.choco(real.x, real.y, real.z);
    }
    /** Mira el piso, el agua y si hay un escalon adelante. */
    private void entorno(Vuelo u) {
        double x = getX(), y = getY(), z = getZ(); u.piso = Math.max(piso(x, y, z), piso(x + u.vx * 2, y, z + u.vz * 2)); u.piso = Double.isNaN(u.piso) ? 99 : y - u.piso; u.moja = isInWater() || isInLava(); u.escalon = false;
        double h = Math.sqrt(u.vx * u.vx + u.vz * u.vz); double r = Math.toRadians(u.giro), dx = h > .05 ? u.vx / h : -Math.sin(r), dz = h > .05 ? u.vz / h : Math.cos(r); AABB b = getBoundingBox(); double lejos = .35 + h * 2;
        if (!level().noCollision(this, b.move(dx * lejos, 0, dz * lejos))) u.escalon = level().noCollision(this, b.move(dx * lejos, 1.15, dz * lejos)) && level().noCollision(this, b.move(0, .4, 0));
        u.techo = getY() > level().getMaxY() + 200;
    }
    /** Altura del piso, del agua o de la lava; NaN si no hay nada cerca. */
    private double piso(double x, double y, double z) {
        BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); int bx = Mth.floor(x), bz = Mth.floor(z);
        for (int k = Mth.floor(y + .3); k >= Mth.floor(y) - 4; k--) { b.set(bx, k, bz); BlockState e = level().getBlockState(b); if (e.isAir()) continue; VoxelShape f = e.getCollisionShape(level(), b); if (!f.isEmpty()) { double t = k + f.max(net.minecraft.core.Direction.Axis.Y); if (t <= y + .31) return t; } if (!e.getFluidState().isEmpty()) return k + .9; } return Double.NaN;
    }
    /** En el juego de los demas: el servidor manda la posicion y aca se suaviza. */
    private void seguir() {
        Vec3 p = position(); if (suave == null || puesto == null) { suave = meta = p; metaGiro = getYRot(); } else if (!p.equals(puesto)) meta = p; if (Math.abs(Mth.wrapDegrees(getYRot() - vuelo.giro)) > .01F) metaGiro = getYRot();
        Vec3 a = suave; float g0 = puesto == null ? getYRot() : vuelo.giro; suave = suave.distanceToSqr(meta) > 400 ? meta : suave.lerp(meta, .5); float g = g0 + Mth.wrapDegrees(metaGiro - g0) * .5F; setPos(suave.x, suave.y, suave.z); setYRot(g); setOldPosAndRot(a, g0, 0); setXRot(0); puesto = position(); vuelo.giro = g; vuelo.quieta();
    }
    private void servidor(ServerLevel n) {
        if (getY() < n.getMinY() - 64) { salvar(n); return; }
        if (getFirstPassenger() instanceof ServerPlayer p) {
            if (!p.isAlive()) { p.stopRiding(); return; } llamada = 0; duenio = p.getUUID(); p.resetFallDistance(); resetFallDistance(); Vec3 v = puesto == null ? Vec3.ZERO : position().subtract(puesto); puesto = position(); if (choque > 0) choque--; double r = v.length();
            if (es(TURBO) && r > .8 && r < 8 && choque == 0) embestir(n, p, v); return;
        }
        puesto = null; if (marcha() != 0) entityData.set(MARCHA, 0); if (llamada > 0) { venir(n); return; } Vec3 v = getDeltaMovement(); double piso = piso(getX(), getY(), getZ()), alto = Double.isNaN(piso) ? 99 : getY() - piso;
        double sube = isInWater() || isInLava() ? .08 : alto > .55 ? -.025 : alto < .4 ? .012 : 0; v = new Vec3(v.x * .88, Math.max(-.35, (v.y + sube) * (alto < 1 ? .7 : .97)), v.z * .88); if (v.lengthSqr() < 1e-6) v = Vec3.ZERO; setDeltaMovement(v); if (v != Vec3.ZERO) move(MoverType.SELF, v);
    }
    /** Nunca se pierde en el vacio: vuelve a quien la usaba. */
    private void salvar(ServerLevel n) { ServerPlayer p = duenio == null ? null : n.getServer().getPlayerList().getPlayer(duenio); ejectPassengers(); if (p != null) dar(p, false); discard(); }
    /** A toda velocidad se lleva puestos a los monstruos, y solo a los monstruos. */
    private void embestir(ServerLevel n, ServerPlayer p, Vec3 v) {
        for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(v.scale(-1)).inflate(.7, .2, .7))) if (e instanceof Enemy && e.isAlive() && !e.isPassengerOfSameVehicle(this)) { e.hurtServer(n, damageSources().playerAttack(p), 9); e.push(v.x * .8, .45, v.z * .8); choque = 4; }
    }

    // ------------------------------------------------------------------------------------------------ llamarla
    static void llamar(ServerPlayer p) {
        if (p.isPassenger()) return; ServerLevel n = (ServerLevel) p.level(); Tabla t = null; for (Tabla o : n.getEntitiesOfClass(Tabla.class, p.getBoundingBox().inflate(160))) if (o.es(p) && !o.isVehicle() && (t == null || o.distanceToSqr(p) < t.distanceToSqr(p))) t = o;
        if (t != null) { t.llamada = 200; n.playSound(null, p.getX(), p.getY(), p.getZ(), Cometa.sonido("subir"), SoundSource.PLAYERS, .7F, 1.25F); p.sendOverlayMessage(Component.translatable("tabla_cometa.viene")); return; }
        InteractionHand m = p.getMainHandItem().is(Cometa.item.get()) ? InteractionHand.MAIN_HAND : p.getOffhandItem().is(Cometa.item.get()) ? InteractionHand.OFF_HAND : null; if (m != null) { TablaItem.montar(n, p, p.getItemInHand(m)); return; }
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) { ItemStack s = p.getInventory().getItem(k); if (s.is(Cometa.item.get())) { TablaItem.montar(n, p, s); return; } } p.sendOverlayMessage(Component.translatable("tabla_cometa.no_hay"));
    }
    private void venir(ServerLevel n) {
        ServerPlayer p = duenio == null ? null : n.getServer().getPlayerList().getPlayer(duenio); llamada--; if (p == null || p.level() != n || p.isSpectator()) { llamada = 0; noPhysics = false; return; }
        double g = Math.toRadians(p.getYRot()); Vec3 a = p.position().add(-Math.cos(g) * 1.3 - Math.sin(g) * .5, .35, -Math.sin(g) * 1.3 + Math.cos(g) * .5), d = a.subtract(position()); double l = d.length();
        if (l < .35 || llamada == 0) { llamada = 0; noPhysics = false; setDeltaMovement(Vec3.ZERO); if (!n.noCollision(this)) setPos(p.getX(), p.getY() + .1, p.getZ()); entityData.set(MARCHA, 0); return; }
        noPhysics = true; double v = Math.min(l, Math.min(2.2, .18 + l * .16)); Vec3 q = position().add(d.scale(v / l)); double alza = l > 4 ? .12 : 0; setPos(q.x, q.y + alza, q.z); float yaw = l > 2.5 ? (float) Math.toDegrees(Math.atan2(-d.x, d.z)) : p.getYRot(); setYRot(Mth.wrapDegrees(getYRot() + Mth.wrapDegrees(yaw - getYRot()) * .3F)); int m = v > 1 ? TURBO : 0; if (m != marcha()) entityData.set(MARCHA, m);
    }

    // ------------------------------------------------------------------------------------------------ subirse y bajarse
    /** Vuelve a ser un objeto: a la mano si esta libre, si no al inventario, y si no hay lugar al piso. */
    void dar(ServerPlayer p, boolean enMano) {
        ItemStack s = getPickResult(); if (!p.isAlive()) { spawnAtLocation((ServerLevel) level(), s); return; } if (p.hasInfiniteMaterials() && p.getInventory().countItem(Cometa.item.get()) > 0) return;
        if (enMano && p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, s); else if (!p.addItem(s)) spawnAtLocation((ServerLevel) level(), s);
    }
    @Override protected void removePassenger(Entity e) {
        super.removePassenger(e); refreshDimensions(); if (!(level() instanceof ServerLevel n) || !(e instanceof ServerPlayer p) || isRemoved() || p.hasDisconnected() || p.isChangingDimension()) return;
        // si se baja en el aire cae despacio hasta tocar el piso
        double alto = 0; BlockPos.MutableBlockPos b = blockPosition().mutable(); while (alto < 300 && b.getY() > n.getMinY() && n.getBlockState(b).getCollisionShape(n, b).isEmpty()) { b.move(0, -1, 0); alto++; } if (alto > 3 && !p.getAbilities().mayfly) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30 + (int) (alto * 9), 0, true, false, false));
        p.resetFallDistance(); n.playSound(null, getX(), getY(), getZ(), Cometa.sonido("guardar"), SoundSource.PLAYERS, .8F, 1); dar(p, true); discard();
    }
    @Override protected void addPassenger(Entity e) { super.addPassenger(e); llamada = 0; noPhysics = false; refreshDimensions(); vuelo.empezar(getYRot()); if (level().isClientSide()) puesto = null; }
    @Override public EntityDimensions getDimensions(Pose p) { return isVehicle() ? CON_GENTE : SOLA; }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) { return new Vec3(getX(), getY() + CENTRO, getZ()); }
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().isEmpty() && e instanceof Player; }
    @Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
    @Override protected void positionRider(Entity e, Entity.MoveFunction f) { if (hasPassenger(e)) f.accept(e, getX(), getY() + CENTRO + Animo.CUBIERTA, getZ()); }
    @Override public InteractionResult interact(Player p, InteractionHand mano, Vec3 en) {
        if (isVehicle() || p.isPassenger()) return InteractionResult.PASS; if (level().isClientSide()) return InteractionResult.SUCCESS; if (!(p instanceof ServerPlayer s)) return InteractionResult.PASS;
        if (p.isSecondaryUseActive()) { n().playSound(null, getX(), getY(), getZ(), Cometa.sonido("guardar"), SoundSource.PLAYERS, .8F, 1); dar(s, true); discard(); return InteractionResult.SUCCESS; } return subir(s) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    /** Sube a alguien, si le entra la cabeza. */
    boolean subir(ServerPlayer p) {
        if (!level().noCollision(this, CON_GENTE.makeBoundingBox(position()).deflate(.02))) { boolean bien = false; for (double y = -.4; y <= .5 && !bien; y += .1) if (level().noCollision(this, CON_GENTE.makeBoundingBox(position().add(0, y, 0)))) { setPos(getX(), getY() + y, getZ()); bien = true; } if (!bien) { p.sendOverlayMessage(Component.translatable("tabla_cometa.sin_lugar")); return false; } }
        if (!p.startRiding(this)) return false; n().playSound(null, getX(), getY(), getZ(), Cometa.sonido("subir"), SoundSource.PLAYERS, .8F, 1); return true;
    }
    private ServerLevel n() { return (ServerLevel) level(); }

    // ------------------------------------------------------------------------------------------------ varios
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) {
        if (isRemoved() || isVehicle() || !(s.getEntity() instanceof ServerPlayer p) || !p.mayBuild()) return false; if (!p.hasInfiniteMaterials()) spawnAtLocation(n, getPickResult()); n.playSound(null, getX(), getY(), getZ(), Cometa.sonido("guardar"), SoundSource.PLAYERS, .8F, 1); discard(); return true;
    }
    @Override public ItemStack getPickResult() { return new ItemStack(Cometa.item.get()); }
    @Override public boolean isPickable() { return !isRemoved() && !isVehicle(); }
    @Override public boolean isPushable() { return false; } @Override public void push(Entity e) { }
    @Override public boolean isFlyingVehicle() { return true; } @Override public boolean dismountsUnderwater() { return false; }
    @Override public boolean displayFireAnimation() { return false; } @Override public void onAboveBubbleColumn(boolean abajo, BlockPos p) { }
    @Override protected void checkFallDamage(boolean piso, BlockState e, BlockPos p) { resetFallDistance(); }
    /** Por los portales se pasa a pie: con alguien arriba el juego la desarmaria a mitad de camino. */ @Override public boolean canUsePortal(boolean b) { return false; }
    /** Solo en el juego de quien maneja: lo que va haciendo, sin esperar la vuelta del servidor. */ public void marcha(int m) { if (m != marcha()) entityData.set(MARCHA, m); }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 192 * 192; }
}
