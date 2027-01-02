package novia;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import novia.core.Figura;
import novia.core.Fisica;
import novia.core.Gesto;

/** Agostina: acompania a su novio, charla, lo abraza, baila y se acuerda de cuando se conocieron. */
public class Novia extends PathfinderMob {
    public static final int ROPAS = 5, UNIFORME = 4, LLENO = 100;
    private static final EntityDataAccessor<Integer> ROPA = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.INT), CARINIO = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.INT), /** seccion << 20 | numero, y arriba un contador para que dos iguales se noten. */ FRASE = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.INT), /** El novio, para que su pantalla lo sepa. */ DE = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SENTADA = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.BOOLEAN), MANO = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.BOOLEAN), PEGADA = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> GIRO = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.FLOAT);
    private static final byte EVENTO = 90; private static final Map<UUID, Novia> TODAS = new HashMap<>();
    /** Segundos, mas o menos, entre una cosa y otra que hace sola. La prueba los cambia. */ public static int charlaCada = 75, mimoCada = 150, florCada = 420;

    private UUID duenio; private Gesto gesto = Gesto.NADA, yendo = Gesto.NADA; private int t, plazo, contador, callada = 300, quieto, sinTimbre, trabada, marcada, recuerdo = -1, curada, mimo, flor; private double vuelta;
    private final int[] turno = new int[Frases.De.values().length]; private Vec3 ancla = Vec3.ZERO, antes = Vec3.ZERO, anda = Vec3.ZERO, marca, pisada = Vec3.ZERO; private boolean estaba = true, saludo; private double altoAntes; private int ropaPropia;
    // lado del jugador: lo que usa el dibujo
    public float sienta, sientaO, aire, aireO, mano, manoO, agacha, agachaO; public Gesto haciendo = Gesto.NADA; public int gestoT = -1, fraseT = 9999, fraseDura; public String frase = ""; private int fraseVista = -1; public final Fisica fisica = new Fisica();

    public Novia(EntityType<? extends Novia> t, Level l) { super(t, l); getNavigation().setCanOpenDoors(true); getNavigation().setCanFloat(true); }
    public static AttributeSupplier.Builder atributos() { return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, .32).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 1); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ROPA, 0); b.define(CARINIO, 0); b.define(FRASE, -1); b.define(DE, -1); b.define(SENTADA, false); b.define(MANO, false); b.define(PEGADA, false); b.define(GIRO, 0F); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(1, new OpenDoorGoal(this, true)); }

    // ---- de quien es
    /** La de este jugador, si esta en su mismo mundo. */
    public static Novia de(ServerPlayer p) { Novia n = TODAS.get(p.getUUID()); if (n == null) return null; if (n.isRemoved() || n.level() != p.level()) { TODAS.remove(p.getUUID()); if (!n.isRemoved()) n.discard(); return null; } return n; }
    /** La que tiene, o una nueva a su lado. Null si no hay donde ponerla. */
    public static Novia asegurar(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator()) return null; Novia n = de(p); if (n != null) return n; ServerLevel m = p.level(); n = new Novia(Amor.novia.get(), m); Vec3 v = n.lugar(p); if (v == null) return null;
        n.duenio = p.getUUID(); n.ropaPropia = Math.floorMod(TimbreItem.dato(p, "ropa"), ROPAS); n.entityData.set(ROPA, n.ropaPropia); n.entityData.set(CARINIO, Math.clamp(TimbreItem.dato(p, "amor"), 0, LLENO)); n.entityData.set(DE, p.getId()); n.ancla = p.position(); n.antes = p.position(); n.contador = n.random.nextInt(64); for (int i = 0; i < n.turno.length; i++) n.turno[i] = n.random.nextInt(1000);
        n.mimo = mimoCada * 20; n.flor = florCada * 10; n.snapTo(v.x, v.y, v.z, hacia(v, p.position()), 0); n.setYBodyRot(n.getYRot()); n.setYHeadRot(n.getYRot()); if (!m.addFreshEntity(n)) return null; TODAS.put(p.getUUID(), n); n.brillos(); return n;
    }
    public ServerPlayer duenio() { return duenio != null && level() instanceof ServerLevel n && n.getPlayerByUUID(duenio) instanceof ServerPlayer p ? p : null; }
    /** Sirve de los dos lados. */ public boolean esDe(Entity e) { return e != null && (level().isClientSide() ? e.getId() == entityData.get(DE) : e.getUUID().equals(duenio)); }
    public int ropa() { return entityData.get(ROPA); } public int carinio() { return entityData.get(CARINIO); } public boolean sentada() { return entityData.get(SENTADA); } public boolean deLaMano() { return entityData.get(MANO); } public boolean pegada() { return entityData.get(PEGADA); } public float giro() { return entityData.get(GIRO); }
    public Gesto gesto() { return gesto; } public boolean recordando() { return recuerdo >= 0; }
    private void brillos() { if (level() instanceof ServerLevel n) { n.sendParticles(ParticleTypes.POOF, getX(), getY() + .8, getZ(), 10, .25, .5, .25, .02); n.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.3, getZ(), 5, .45, .4, .45, 0); } }
    private static float hacia(Vec3 a, Vec3 b) { return (float) Math.toDegrees(Math.atan2(a.x - b.x, b.z - a.z)); }

    // ---- lo que le piden
    public void despedir() { brillos(); discard(); }
    /** Vuelve al lado del jugador y lo sigue. */
    public void llamar() { ServerPlayer p = duenio(); if (p == null) return; cortar(); entityData.set(SENTADA, false); if (distanceToSqr(p) > 36) traer(p); else getNavigation().moveTo(p, 1.2); hacer(Gesto.SALUDA); decir(Frases.De.SALUDO); }
    public void pedir(ServerPlayer p, int que, int dato) {
        if (distanceToSqr(p) > 144) { if (que != Orden.MANO) { llamar(); return; } } if (recuerdo >= 0 && que != Orden.RECUERDO) terminarRecuerdo(p); quieto = 0;
        switch (que) {
            case Orden.CHARLA -> { if (ocupada()) return; decir(Frases.De.CHARLA); hacer(random.nextInt(4) == 0 ? Gesto.RIE : Gesto.CHARLA); querer(p, 1); }
            case Orden.LINDO -> { if (ocupada()) return; decir(Frases.De.LINDO); hacer(random.nextBoolean() ? Gesto.CORAZON : Gesto.TIMIDA); corazones(p, 6, .5); querer(p, 1); }
            case Orden.RECUERDO -> { if (recuerdo < 0) { cortar(); ropa(UNIFORME); recuerdo = 0; } else recuerdo = (recuerdo / RENGLON + 1) * RENGLON; }
            case Orden.ABRAZO, Orden.BESO, Orden.BAILE -> ir(p, que == Orden.ABRAZO ? Gesto.ABRAZO : que == Orden.BESO ? Gesto.BESO : Gesto.BAILE);
            case Orden.FLOR -> flor(p);
            case Orden.MANO -> { cortar(); boolean m = !deLaMano(); entityData.set(SENTADA, false); entityData.set(MANO, m); if (distanceToSqr(p) > 64) traer(p); decir(m ? Frases.De.MANO : Frases.De.SUELTA); if (m) querer(p, 1); }
            case Orden.QUEDATE -> { cortar(); boolean s = !sentada(); getNavigation().stop(); entityData.set(MANO, false); entityData.set(GIRO, hacia(position(), p.position())); entityData.set(SENTADA, s); decir(s ? Frases.De.TE_ESPERA : Frases.De.TE_SIGUE); }
            case Orden.ROPA -> { cortar(); ropaPropia = Math.floorMod(dato, ROPAS); ropa(ropaPropia); TimbreItem.guardar(p, "ropa", ropaPropia); decir(Frases.De.values()[Frases.De.ROPA0.ordinal() + ropaPropia]); hacer(Gesto.GIRA); }
            default -> { }
        }
    }
    private void ropa(int r) { if (ropa() == r) return; entityData.set(ROPA, r); if (level() instanceof ServerLevel n) n.sendParticles(ParticleTypes.POOF, getX(), getY() + .8, getZ(), 12, .3, .5, .3, .01); }
    private boolean ocupada() { return gesto.pegada() || yendo != Gesto.NADA; }
    /** Deja lo que estaba haciendo. */ private void cortar() { if (gesto != Gesto.NADA) hacer(Gesto.NADA); yendo = Gesto.NADA; if (recuerdo >= 0) { recuerdo = -1; ropa(ropaPropia); } }
    private void hacer(Gesto g) { gesto = g; t = 0; level().broadcastEntityEvent(this, (byte) (EVENTO + g.ordinal())); }
    private void decir(Frases.De d) { decir(d, turno[d.ordinal()]++); }
    private void decir(Frases.De d, int n) { contador = (contador + 1) & 31; entityData.set(FRASE, contador << 26 | d.ordinal() << 20 | (n & 0xFFFFF)); callada = charlaCada * 20 + random.nextInt(Math.max(1, charlaCada * 20)); }
    /** Cada mimo suma: cada corazon de la pantalla son diez. */
    private void querer(ServerPlayer p, int n) { int a = carinio(), b = Math.min(LLENO, a + n); if (a == b) return; entityData.set(CARINIO, b); TimbreItem.guardar(p, "amor", b); if (b / 10 > a / 10) { corazones(p, 14, .7); if (b == LLENO) { decir(Frases.De.TODO_EL_AMOR); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1)); } } }
    private void corazones(ServerPlayer p, int n, double ancho) { if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.HEART, getX(), getY() + (sentada() ? 1.5 : 2.5), getZ(), n, ancho, .3, ancho, 0); }
    private void flor(ServerPlayer p) {
        if (ocupada()) return; Inventory v = p.getInventory(); ItemStack s = p.getMainHandItem().is(Amor.FLORES) ? p.getMainHandItem() : ItemStack.EMPTY; for (int i = 0; i < v.getContainerSize() && s.isEmpty(); i++) if (v.getItem(i).is(Amor.FLORES)) s = v.getItem(i);
        if (s.isEmpty()) { decir(Frases.De.SIN_FLOR); hacer(Gesto.RIE); return; } s.consume(1, p); decir(Frases.De.FLOR); hacer(Gesto.RECIBE_FLOR); corazones(p, 8, .5); querer(p, 5);
    }
    /** Para abrazar, besar o bailar se acerca primero. */
    private void ir(ServerPlayer p, Gesto g) { if (ocupada()) return; if (sentada() || p.isPassenger() || p.isSleeping()) { tirar(p); return; } if (gesto != Gesto.NADA) hacer(Gesto.NADA); yendo = g; plazo = 100; }
    /** Si no puede llegar, le tira un beso. */ private void tirar(ServerPlayer p) { yendo = Gesto.NADA; decir(Frases.De.BESO); hacer(Gesto.BESO_VOLADOR); }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (h != InteractionHand.MAIN_HAND) return InteractionResult.PASS; if (level().isClientSide()) { if (esDe(p) && !(p.getItemInHand(h).is(Amor.FLORES))) Amor.abrir.accept(this); return InteractionResult.SUCCESS; }
        if (p instanceof ServerPlayer j) { if (!esDe(p)) hacer(Gesto.SALUDA); else if (p.getItemInHand(h).is(Amor.FLORES)) flor(j); else if (gesto == Gesto.NADA && yendo == Gesto.NADA && recuerdo < 0) { hacer(Gesto.SALUDA); decir(Frases.De.SALUDO); } } return InteractionResult.SUCCESS;
    }

    // ---- cada tick
    @Override public void tick() {
        super.tick(); if (isRemoved()) return; setBoundingBox(makeBoundingBox(position())); if (level().isClientSide()) { verse(); return; } ServerPlayer p = duenio(); if (p == null) { discard(); return; } if (!p.isAlive() || p.isSpectator()) { despedir(); return; }
        entityData.set(PEGADA, gesto.pegada() || yendo != Gesto.NADA); entityData.set(DE, p.getId()); empujon(p); if (tickCount % 10 == 0) { sinTimbre = TimbreItem.lleva(p) ? 0 : sinTimbre + 1; if (sinTimbre > 6) despedir(); }
    }
    @Override protected void customServerAiStep(ServerLevel n) {
        super.customServerAiStep(n); ServerPlayer p = duenio(); if (p == null) return; double d = Math.sqrt(distanceToSqr(p)); Vec3 paso = p.position().subtract(antes); antes = p.position(); if (paso.lengthSqr() > 1) paso = Vec3.ZERO; anda = anda.scale(.7).add(paso.x * .3, 0, paso.z * .3);
        if (ancla.distanceToSqr(p.position()) > 4) { ancla = p.position(); quieto = 0; } else quieto++; if (curada > 0) curada--;
        if (!saludo && tickCount > 6) { saludo = true; if (n.dimension() == Level.NETHER) decir(Frases.De.NETHER); else if (n.dimension() == Level.END) decir(Frases.De.END); else decir(Frases.De.SALUDO); hacer(Gesto.SALUDA); }
        if (gesto != Gesto.NADA) { t++; durante(n, p, d); if (t >= gesto.dura) gesto = Gesto.NADA; } if (recuerdo >= 0) recordar(n, p);
        saltar(p, d); sola(n, p, d); if (isInWall() && tickCount % 10 == 0 && !sentada()) traer(p);
        if (sentada()) { getNavigation().stop(); if (d < 12) mirar(p); if (!onGround() && !isInWater() && getDeltaMovement().y < -.5) entityData.set(SENTADA, false); return; }
        if (gesto.pegada()) { getNavigation().stop(); return; } if (d > 22) { yendo = Gesto.NADA; if (traer(p)) decir(Frases.De.VUELVE); return; } if (yendo != Gesto.NADA) { acercarse(p); return; }
        if (d < 12) mirar(p); if (recuerdo >= 0 && d < 7 || gesto != Gesto.NADA && d < 6 && !deLaMano()) { getNavigation().stop(); return; } if (deLaMano()) caminarJuntos(p, d); else seguir(p, d);
    }
    /** Lo que pasa durante un gesto. */
    private void durante(ServerLevel n, ServerPlayer p, double d) {
        switch (gesto) {
            case ABRAZO -> { quedarse(p, .74); if (t == 14) { decir(Frases.De.ABRAZO); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1), this); querer(p, 2); } if (t > 12 && t % 12 == 0) n.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.3, getZ(), 2, .5, .2, .5, 0); }
            case BESO -> { quedarse(p, .92); if (t == Gesto.TOCA) { n.playSound(null, getX(), getY() + 1.5, getZ(), Amor.BESO, getSoundSource(), .8F, .96F + random.nextFloat() * .1F); Vec3 o = p.position().add(position()).scale(.5); n.sendParticles(ParticleTypes.HEART, o.x, getY() + 2.3, o.z, 5, .45, .15, .45, 0); querer(p, 2); } if (t == 30) decir(Frases.De.BESO); }
            case BESO_VOLADOR -> { if (t == Gesto.TOCA) { n.playSound(null, getX(), getY() + 1.5, getZ(), Amor.BESO, getSoundSource(), .7F, 1.1F); Vec3 a = new Vec3(getX(), getY() + (sentada() ? 1.3 : 2.1), getZ()), l = p.getEyePosition().subtract(a); double w = Math.max(.1, l.length()); for (double k = .6; k < w - .4; k += .5) { Vec3 v = a.add(l.scale(k / w)); n.sendParticles(ParticleTypes.HEART, v.x, v.y, v.z, 1, .05, .05, .05, 0); } } }
            case BAILE -> { bailar(p); if (t == 1) n.playSound(null, this, Amor.BAILE, getSoundSource(), 1, 1); if (t == 20) decir(Frases.De.BAILE); if (t % 16 == 0) n.sendParticles(t % 32 == 0 ? ParticleTypes.HEART : ParticleTypes.NOTE, getX(), getY() + 2.6, getZ(), 2, .6, .25, .6, t % 32 == 0 ? 0 : 1); if (t == gesto.dura - 1) { querer(p, 4); yendo = Gesto.BESO; plazo = 60; } }
            case DA_FLOR -> { if (t == 40) { ItemStack s = new ItemStack(Items.POPPY); if (!p.getInventory().add(s)) spawnAtLocation(n, s); corazones(p, 5, .4); } }
            case RECEPCION -> { if (t == 42 || t == 52) n.playSound(null, getX(), getY() + 1, getZ(), Amor.TIMBRE, getSoundSource(), .6F, 1); }
            default -> { }
        }
        if (gesto.pegada() && (d > (gesto == Gesto.BAILE ? 3.6 : 2.5) || p.isPassenger() || p.isSleeping())) hacer(Gesto.NADA);
    }

    // ---- el recuerdo de como se conocieron: se pone el uniforme y lo cuenta entero
    private static final int RENGLON = 96; private static final Gesto[] ESCENA = {Gesto.TIMIDA, Gesto.RECEPCION, Gesto.CHARLA, Gesto.RECEPCION, Gesto.RIE, Gesto.CORAZON, Gesto.BESO_VOLADOR};
    private void recordar(ServerLevel n, ServerPlayer p) {
        if (recuerdo >= RENGLON * ESCENA.length) { terminarRecuerdo(p); querer(p, 3); return; } if (recuerdo % RENGLON == 0) { int k = recuerdo / RENGLON; decir(Frases.De.RECUERDO, k); hacer(ESCENA[k]); if (k == 5) corazones(p, 10, .6); } recuerdo++; if (distanceToSqr(p) > 196) terminarRecuerdo(p);
    }
    private void terminarRecuerdo(ServerPlayer p) { recuerdo = -1; ropa(ropaPropia); }

    // ---- lo que hace por su cuenta
    private void sola(ServerLevel n, ServerPlayer p, double d) {
        if (d > 10 || ocupada() || gesto != Gesto.NADA || recuerdo >= 0) return; if (p.getHealth() <= p.getMaxHealth() * .35F && curada == 0) { curada = 900; decir(Frases.De.HERIDO); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1), this); corazones(p, 6, .5); return; }
        if (mimo > 0) mimo--; if (flor > 0) flor--; if (callada > 0) callada--; boolean calma = quieto > 100 && p.hurtTime == 0 && p.tickCount - p.getLastHurtByMobTimestamp() > 200;
        if (calma && flor == 0 && d < 5 && !sentada()) { flor = florCada * 20 + random.nextInt(florCada * 10 + 1); decir(Frases.De.DA_FLOR); hacer(Gesto.DA_FLOR); return; }
        if (calma && mimo == 0 && d < 6) { mimo = mimoCada * 20 + random.nextInt(mimoCada * 10 + 1); ir(p, random.nextInt(3) == 0 ? Gesto.ABRAZO : Gesto.BESO); return; }
        if (callada == 0) { decir(momento(n)); if (quieto > 20) hacer(random.nextInt(5) == 0 ? Gesto.RIE : Gesto.CHARLA); }
    }
    /** De que habla segun la hora y el clima. */
    private Frases.De momento(ServerLevel n) {
        if (random.nextInt(3) == 0) return random.nextInt(3) == 0 ? Frases.De.LINDO : Frases.De.CHARLA; if (n.dimension() == Level.NETHER) return Frases.De.NETHER; if (n.dimension() == Level.END) return Frases.De.END; if (n.isRaining()) return Frases.De.LLUVIA;
        long h = Math.floorMod(n.getOverworldClockTime(), 24000L); return h > 11300 && h < 13200 ? Frases.De.ATARDECER : h >= 13200 && h < 22800 ? Frases.De.NOCHE : h >= 22800 || h < 3500 ? Frases.De.DIA : Frases.De.CHARLA;
    }
    private void mirar(Entity e) { getLookControl().setLookAt(e.getX(), e.getEyeY() + (sentada() ? .17 : -.67), e.getZ(), 20, 30); }
    /** Si salta el jugador, ella tambien. */
    private void saltar(ServerPlayer p, double d) { boolean s = p.onGround(); if (estaba && !s && p.getY() - altoAntes > .1 && d < 6 && onGround() && !sentada() && !ocupada() && gesto == Gesto.NADA && !p.getAbilities().flying && level().noBlockCollision(this, getBoundingBox().inflate(-.05).expandTowards(0, .9, 0))) jumpFromGround(); estaba = s; altoAntes = p.getY(); }

    // ---- su altura
    private boolean camina;
    /** Ocupa lo que se ve. Para moverse usa una caja de menos de 2 bloques: asi pasa por las puertas, agachandose. */
    @Override protected AABB makeBoundingBox(Vec3 v) { if (camina || entityData == null) return super.makeBoundingBox(v); double h = sentada() ? 1.65 : Figura.ALTO; return new AABB(v.x - .3, v.y, v.z - .3, v.x + .3, v.y + h, v.z + .3); }
    @Override public void move(MoverType t, Vec3 v) { camina = true; try { setBoundingBox(makeBoundingBox(position())); super.move(t, v); } finally { camina = false; setBoundingBox(makeBoundingBox(position())); } }
    /** A que altura esta el techo mas bajo, donde esta y un paso adelante. */
    private double techo() {
        double t = 3.4, x = getX() - xo, z = getZ() - zo, l = Math.sqrt(x * x + z * z); if (l > .03) { x *= .8 / l; z *= .8 / l; } else x = z = 0;
        for (int k = 0; k < 3; k++) for (int s = 1; s <= 3; s++) { BlockPos b = BlockPos.containing(getX() + x * (k - .7), getY() + .3 + s, getZ() + z * (k - .7)); VoxelShape f = level().getBlockState(b).getCollisionShape(level(), b); if (f.isEmpty()) continue; double y = b.getY() + f.min(Direction.Axis.Y) - getY(); if (y > 1.5) t = Math.min(t, y); } return t;
    }

    // ---- moverse
    /** Un pasito. El poquito hacia abajo es para que el juego sepa que sigue parada en el piso. */
    private void deslizar(double x, double z) { move(MoverType.SELF, new Vec3(x, onGround() ? -.03 : 0, z)); }
    private void seguir(ServerPlayer p, double d) {
        boolean corre = anda.lengthSqr() > .015; if (d < 2.6 && !corre) { getNavigation().stop(); trabada = 0; marca = null; return; }
        // sin camino (una torre, un pozo): si en dos segundos no se acerco, aparece al lado
        if (d < 5) marca = null; else if (marca == null) { marca = position(); marcada = tickCount; } else if (tickCount - marcada > 40) { boolean q = marca.distanceToSqr(position()) < 2.5; marca = position(); marcada = tickCount; if (q && traer(p)) return; }
        if (d < 3.8 && !corre && getNavigation().isDone() || tickCount % (corre ? 4 : 8) != 0) return;
        double g = Math.toRadians(p.getYRot()); Vec3 al = p.position().add(Math.cos(g) * 1.7, 0, Math.sin(g) * 1.7).add(anda.scale(14)), f = piso(level(), BlockPos.containing(al)); // al costado, asi se la ve
        double rapido = d > 6 || anda.lengthSqr() > .05 ? 1.35 : corre ? 1.1 : .9; boolean va = f != null && getNavigation().moveTo(f.x, f.y, f.z, rapido) || getNavigation().moveTo(p, rapido); trabada = va && !getNavigation().isStuck() ? 0 : trabada + 1; if (trabada > 4 && d > 6 || trabada > 12) { trabada = 0; traer(p); }
    }
    /** De la mano: pegada a su izquierda, al mismo paso. */
    private void caminarJuntos(ServerPlayer p, double d) {
        double g = Math.toRadians(p.getYRot()); Vec3 al = p.position().add(Math.cos(g) * .88, 0, Math.sin(g) * .88).add(anda.scale(1.2)); double x = al.x - getX(), z = al.z - getZ(), h = Math.sqrt(x * x + z * z);
        if (h > 2.6 || Math.abs(getY() - p.getY()) > 1.6) { seguir(p, Math.max(d, 4)); return; } getNavigation().stop(); marca = null; if (h > .04) { double k = Math.min(h, Math.max(.16, anda.length() * 1.6 + .06)) / h; deslizar(x * k, z * k); } float q = Mth.rotLerp(.35F, getYRot(), p.getYRot()); setYRot(q); setYBodyRot(q);
    }
    /** Adelante del jugador si hay lugar; si no, del lado en que ya esta. */
    private Vec3 frente(ServerPlayer p, double l) {
        double g = Math.toRadians(p.getYRot()); Vec3 v = p.position().add(-Math.sin(g) * l, 0, Math.cos(g) * l); if (entra(v)) return v; Vec3 o = position().subtract(p.position()).multiply(1, 0, 1); if (o.lengthSqr() > .01) { v = p.position().add(o.normalize().scale(l)); if (entra(v)) return v; } return null;
    }
    private boolean entra(Vec3 v) { return level().noBlockCollision(this, new AABB(v.x - .28, v.y + .05, v.z - .28, v.x + .28, v.y + 1.74, v.z + .28)) && !level().noBlockCollision(this, new AABB(v.x - .2, v.y - .6, v.z - .2, v.x + .2, v.y, v.z + .2)); }
    private void acercarse(ServerPlayer p) {
        double l = yendo == Gesto.BAILE ? 1.35 : yendo == Gesto.BESO ? .92 : .74; Vec3 q = frente(p, l); if (q == null || --plazo <= 0 || p.isPassenger() || p.isSleeping()) { tirar(p); return; } mirar(p); double x = q.x - getX(), z = q.z - getZ(), h = Math.sqrt(x * x + z * z);
        if (h > 1.2 || Math.abs(getY() - p.getY()) > 1.2) { if (tickCount % 5 == 0) getNavigation().moveTo(q.x, q.y, q.z, 1.1); return; } getNavigation().stop(); double k = Math.min(1, .17 / Math.max(h, 1e-4)); deslizar(x * k, z * k); girar(p); if (h < .1 && onGround()) { Gesto y = yendo; yendo = Gesto.NADA; vuelta = Math.atan2(getX() - p.getX(), getZ() - p.getZ()); hacer(y); }
    }
    private void girar(ServerPlayer p) { float g = hacia(position(), p.position()); setYRot(g); setYBodyRot(g); }
    /** Se queda a esa distancia, mirandolo. */
    private void quedarse(ServerPlayer p, double l) { Vec3 o = position().subtract(p.position()).multiply(1, 0, 1); double h = o.length(); if (h > .05 && Math.abs(h - l) > .03) deslizar(o.x * (l - h) / h * .5, o.z * (l - h) / h * .5); setDeltaMovement(0, getDeltaMovement().y, 0); girar(p); mirar(p); }
    /** Da vueltas despacio alrededor de el. */
    private void bailar(ServerPlayer p) { double a = vuelta + .026 * arranca(t); Vec3 v = p.position().add(Math.sin(a) * 1.35, 0, Math.cos(a) * 1.35); if (entra(v)) vuelta = a; else v = p.position().add(Math.sin(vuelta) * 1.35, 0, Math.cos(vuelta) * 1.35); Vec3 o = v.subtract(position()).multiply(1, 0, 1); double h = o.length(); if (h > .005) deslizar(o.x * Math.min(1, .2 / h), o.z * Math.min(1, .2 / h)); setDeltaMovement(0, getDeltaMovement().y, 0); girar(p); mirar(p); }
    private static double arranca(int t) { return Math.min(1, t / 20.0); }
    /** Aparece al lado del jugador, si hay lugar. */
    private boolean traer(ServerPlayer p) { Vec3 v = lugar(p); if (v == null) return false; getNavigation().stop(); snapTo(v.x, v.y, v.z, hacia(v, p.position()), 0); setDeltaMovement(Vec3.ZERO); fallDistance = 0; return true; }
    /** Un lugar con piso y sin paredes cerca de el, mejor si esta adelante y a la vista. */
    private Vec3 lugar(ServerPlayer p) {
        Level l = p.level(); BlockPos o = p.blockPosition(); double g = Math.toRadians(p.getYRot()); Vec3 ideal = p.position().add(-Math.sin(g) * 1.7 + Math.cos(g) * .9, 0, Math.cos(g) * 1.7 + Math.sin(g) * .9), ojos = p.getEyePosition(), m = null; double mejor = 1e9;
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, -4, -3), o.offset(3, 1, 3))) { Vec3 v = piso(l, b); if (v == null || v.distanceToSqr(p.position().x, v.y, p.position().z) < .8) continue; double k = v.distanceToSqr(ideal) + Math.abs(v.y - p.getY()) * 2; if (k > mejor) continue; if (l.clip(new ClipContext(ojos, v.add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) k += 30; if (k < mejor) { mejor = k; m = v; } }
        return m;
    }
    /** Si se puede parar en este bloque, los pies. */
    private Vec3 piso(Level l, BlockPos b) {
        BlockPos a = b.below(); BlockState s = l.getBlockState(a); VoxelShape f = s.getCollisionShape(l, a); if (f.isEmpty() || !l.getFluidState(b).isEmpty() || !l.getFluidState(a).isEmpty()) return null; double y = a.getY() + f.max(Direction.Axis.Y); if (y > b.getY() + .01) return null;
        Vec3 v = new Vec3(b.getX() + .5, y, b.getZ() + .5); return l.noCollision(this, new AABB(v.x - .3, y + .01, v.z - .3, v.x + .3, y + 1.74, v.z + .3)) ? v : null;
    }
    /** El jugador camina contra ella: se corre a su paso, sin que la atraviese. */
    private void empujon(ServerPlayer p) {
        Vec3 m = p.position().subtract(pisada); pisada = p.position(); if (!isPushable() || p.isPassenger() || m.horizontalDistanceSqr() > 1 || Math.abs(p.getY() - getY()) > 1.5) return; double x = getX() - p.getX(), z = getZ() - p.getZ(), l = Math.sqrt(x * x + z * z); if (l > .65 || l < .05) return;
        double f = (m.x * x + m.z * z) / l; if (f < .02) return; f = Math.min(.45, f + (.65 - l) * .4); deslizar(x / l * f, z / l * f);
    }
    @Override public boolean isPushable() { return isAlive() && !pegada() && !deLaMano() && !sentada(); }
    @Override protected void doPush(Entity e) { }

    // ---- nada la lastima
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) despedir(); else if (esDe(s.getEntity()) && s.getDirectEntity() == s.getEntity() && !ocupada() && gesto == Gesto.NADA && recuerdo < 0) { decir(Frases.De.GOLPE); hacer(Gesto.RIE); } return false; }
    @Override protected void onBelowWorld() { ServerPlayer p = duenio(); if (p == null || !traer(p)) discard(); }
    @Override public boolean canBeSeenAsEnemy() { return false; } @Override public boolean canBeHitByProjectile() { return false; } @Override public boolean canBeLeashed() { return false; } @Override public boolean isAffectedByPotions() { return false; } @Override public boolean canUsePortal(boolean b) { return false; } @Override public boolean canAttack(LivingEntity e) { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; } @Override public void checkDespawn() { } @Override public boolean causeFallDamage(double d, float f, DamageSource s) { return false; }
    @Override public void onRemoval(Entity.RemovalReason r) { super.onRemoval(r); if (duenio != null) TODAS.remove(duenio, this); }

    // ---- lado del jugador
    @Override public void handleEntityEvent(byte b) { int g = b - EVENTO; if (g >= 0 && g < Gesto.values().length) { haciendo = Gesto.de(g); gestoT = g == 0 ? -1 : 0; } else super.handleEntityEvent(b); }
    private void verse() {
        int f = entityData.get(FRASE); if (f != fraseVista) { fraseVista = f; if (f != -1) { frase = Frases.decir(Frases.De.values()[Math.min(f >> 20 & 63, Frases.De.values().length - 1)], f & 0xFFFFF); fraseT = 0; fraseDura = 56 + frase.length() * 2; } } if (fraseT < 9999) fraseT++;
        if (gestoT >= 0 && ++gestoT >= haciendo.dura) { gestoT = -1; haciendo = Gesto.NADA; } sientaO = sienta; sienta = Math.clamp(sienta + (sentada() ? .1F : -.14F), 0, 1); agachaO = agacha; agacha += Math.clamp((sentada() ? 0 : (float) Math.clamp((Figura.ALTO + .03 - techo()) / .5, 0, 1)) - agacha, -.12F, .25F); manoO = mano; mano = Math.clamp(mano + (deLaMano() && !sentada() && gestoT < 0 ? .12F : -.16F), 0, 1);
        aireO = aire; aire = Math.clamp(aire + (!onGround() && !isInWater() && !sentada() && !onClimbable() && Math.abs(getY() - yo) > .06 ? .25F : -.25F), 0, 1);
        double x = getX() - xo, z = getZ() - zo, g = Math.toRadians(yBodyRot); if (sienta > 0) fisica.quieta(); else fisica.paso((float) (getY() - yo), (float) (-Math.sin(g) * x + Math.cos(g) * z), (float) (-Math.cos(g) * x - Math.sin(g) * z), Mth.wrapDegrees(yBodyRot - yBodyRotO), onGround() || isInWater());
    }
    public boolean habla() { return fraseT < Math.min(fraseDura, frase.length() + 8); }
}
