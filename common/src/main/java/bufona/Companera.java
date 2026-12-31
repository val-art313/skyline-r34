package bufona;

import bufona.core.Animo;
import bufona.core.Fisica;
import bufona.core.Modelo;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La amiga: acompania a su duenio, lo defiende, y cuando el se queda quieto cerca de una cama se sienta a brincar. */
public class Companera extends PathfinderMob {
    private static final EntityDataAccessor<Integer> MODO = SynchedEntityData.defineId(Companera.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> GIRO = SynchedEntityData.defineId(Companera.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MODELO = SynchedEntityData.defineId(Companera.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GATA = SynchedEntityData.defineId(Companera.class, EntityDataSerializers.BOOLEAN);
    /** Va a dar un beso o lo esta dando: ahi no se empujan. */ private static final EntityDataAccessor<Boolean> PEGADA = SynchedEntityData.defineId(Companera.class, EntityDataSerializers.BOOLEAN);
    private static final byte SALUDA = 101, BESA = 102, TIRA = 103;
    /** Ticks quieto para que busque una cama, cada cuanto busca, y a que distancia. */ public static final int QUIETO = 60, BUSCA = 30, RADIO = 7;
    /** Cuanto se mete desde el borde del colchon. */ private static final double BORDE = .06;
    private static final Map<UUID, Companera> TODAS = new HashMap<>();

    /** Un lugar para sentarse: donde, mirando para que lado, y de que lado de la cama se sube. */
    private record Asiento(BlockPos cama, Vec3 punto, float giro, int modo, BlockPos lado) { }

    /** Un beso porque si: uno cada tantos segundos en promedio, si el jugador esta quieto al lado. */ public static int cada = 90;
    /** Negativo: yendo a darle el beso; positivo: besando. */ private int beso, besoTira; private boolean besoIzq;
    /** La voz: cuanto falta para poder hablar de nuevo, hace cuanto que corren juntos, y lo ultimo que dijo. */ private int callada, corriendo, seguidos, hablando, turno; public SoundEvent dijo, sono; public int frases;
    private UUID duenio; private Asiento asiento; private boolean sentada, manual, espera; private int plazo, descanso, sinCascabel, trabada; private Vec3 ancla = Vec3.ZERO; private int quieto, marcada; private boolean estaba = true; private double altoAntes; private Vec3 marca, antes = Vec3.ZERO, anda = Vec3.ZERO;
    // lado del jugador: lo que usa el dibujo
    public float sienta, sientaO, aire, aireO, agacha, agachaO, gatea, gateaO, salto = 1; public int modoVisto, tiempo, saludo = -1, besoT = -1; public boolean besoVuela; public final Fisica fisica = new Fisica(); public float sube; private int brinco = -1;

    public Companera(EntityType<? extends Companera> t, Level l) { super(t, l); getNavigation().setCanOpenDoors(true); getNavigation().setCanFloat(true); }
    public static AttributeSupplier.Builder atributos() { return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ATTACK_KNOCKBACK, .5).add(Attributes.MOVEMENT_SPEED, .32).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 1); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(MODO, Animo.PARADA); b.define(GIRO, 0F); b.define(MODELO, 0); b.define(GATA, false); b.define(PEGADA, false); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(1, new OpenDoorGoal(this, true)); goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true)); }

    // ---- quien es de quien
    /** La de este jugador, si esta en su mismo mundo. */
    public static Companera de(ServerPlayer p) { Companera c = TODAS.get(p.getUUID()); if (c == null) return null; if (c.isRemoved() || c.level() != p.level()) { TODAS.remove(p.getUUID()); if (!c.isRemoved()) c.discard(); return null; } return c; }
    /** La que tiene, o una nueva a su lado. Null si no hay donde ponerla. */
    public static Companera asegurar(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator()) return null; Companera c = de(p); if (c != null) return c;
        ServerLevel n = p.level(); c = new Companera(Bufona.companera.get(), n); Vec3 v = c.lugar(p); if (v == null) return null;
        c.duenio = p.getUUID(); c.entityData.set(MODELO, Math.floorMod(CascabelItem.dato(p, "modelo"), Modelo.CUANTOS)); c.entityData.set(GATA, CascabelItem.dato(p, "gata") == 1); c.ancla = p.position(); c.snapTo(v.x, v.y, v.z, hacia(v, p.position()), 0); c.setYBodyRot(c.getYRot()); c.setYHeadRot(c.getYRot()); if (!n.addFreshEntity(c)) return null;
        TODAS.put(p.getUUID(), c); c.humo(); n.broadcastEntityEvent(c, SALUDA); return c;
    }
    public ServerPlayer duenio() { return duenio != null && level() instanceof ServerLevel n && n.getPlayerByUUID(duenio) instanceof ServerPlayer p ? p : null; }
    public boolean esDe(Entity e) { return e != null && e.getUUID().equals(duenio); }
    public int modo() { return entityData.get(MODO); } public float giro() { return entityData.get(GIRO); }
    public Modelo modelo() { return Modelo.de(entityData.get(MODELO)); } public int numero() { return entityData.get(MODELO); } public boolean gata() { return entityData.get(GATA); }
    /** El personaje que sigue; despues del ultimo vuelve el primero. */
    public void cambiar(ServerPlayer p) { int m = (numero() + 1) % Modelo.CUANTOS; entityData.set(MODELO, m); CascabelItem.guardar(p, m, gata()); humo(); }
    /** Se pone en cuatro patas o se para. Devuelve si quedo en cuatro patas. */
    public boolean gatear(ServerPlayer p) { boolean g = !gata(); entityData.set(GATA, g); CascabelItem.guardar(p, numero(), g); return g; }
    public boolean enCama() { return sentada; } public boolean espera() { return espera; }
    private void humo() { if (level() instanceof ServerLevel n) n.sendParticles(ParticleTypes.POOF, getX(), getY() + .9, getZ(), 14, .25, .5, .25, .02); }
    private static float hacia(Vec3 a, Vec3 b) { return (float) Math.toDegrees(Math.atan2(a.x - b.x, b.z - a.z)); }

    // ---- lo que le pide el jugador
    public void despedir() { humo(); discard(); }
    /** Vuelve al lado del jugador y lo sigue. */
    public void llamar() { ServerPlayer p = duenio(); if (p == null) return; espera = false; beso = 0; levantarse(false); descanso = 200; if (distanceToSqr(p) > 36) traer(p); else getNavigation().moveTo(p, 1.2); level().broadcastEntityEvent(this, SALUDA); }
    /** Va a sentarse a esa cama. */
    public boolean aLaCama(BlockPos b, boolean pedida) {
        Asiento a = asientoEn(b, duenio()); if (a == null) return false; beso = 0; levantarse(false); espera = false; asiento = a; manual = pedida; plazo = 200; trabada = 0; setTarget(null); caminarAlAsiento(); return true;
    }
    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (h != InteractionHand.MAIN_HAND) return InteractionResult.PASS; if (!(level() instanceof ServerLevel n)) return InteractionResult.SUCCESS; n.broadcastEntityEvent(this, SALUDA); if (!(p instanceof ServerPlayer j) || !esDe(p)) return InteractionResult.SUCCESS;
        if (sentada || asiento != null) { levantarse(true); descanso = 600; j.sendOverlayMessage(Component.translatable("amiga_bufona.te_sigue")); return InteractionResult.SUCCESS; }
        beso = 0; espera = !espera; getNavigation().stop(); setTarget(null); entityData.set(GIRO, hacia(position(), p.position())); entityData.set(MODO, espera ? Animo.PISO : Animo.PARADA); j.sendOverlayMessage(Component.translatable(espera ? "amiga_bufona.te_espera" : "amiga_bufona.te_sigue")); return InteractionResult.SUCCESS;
    }

    // ---- cada tick
    @Override public void tick() {
        super.tick(); if (isRemoved()) return; if (!level().isClientSide()) entityData.set(PEGADA, beso != 0); setBoundingBox(makeBoundingBox(position())); if (level().isClientSide()) { verse(); return; }
        ServerPlayer p = duenio(); if (p == null) { discard(); return; } if (!p.isAlive() || p.isSpectator()) { despedir(); return; } empujon(p);
        if (tickCount % 10 == 0) { sinCascabel = CascabelItem.lleva(p) ? 0 : sinCascabel + 1; if (sinCascabel > 6) despedir(); }
    }
    @Override protected void customServerAiStep(ServerLevel n) {
        super.customServerAiStep(n); ServerPlayer p = duenio(); if (p == null) return; double d = Math.sqrt(distanceToSqr(p));
        if (descanso > 0) descanso--; if (ancla.distanceToSqr(p.position()) > 9) { ancla = p.position(); quieto = 0; } else quieto++;
        if (besoTira > 0 && --besoTira == Animo.VOLADOR - Animo.TIRA) corazones(n, p, true); if (tickCount % 20 == 0 && beso == 0 && besoTira == 0 && getTarget() == null && quieto > 100 && d < 6 && random.nextInt(cada) == 0) besar(p);
        boolean suelo = p.onGround(); if (estaba && !suelo && p.getY() - altoAntes > .1 && d < 7 && onGround() && !sentada && !espera && beso == 0 && besoTira == 0 && !p.getAbilities().flying && level().noBlockCollision(this, new AABB(getX() - .25, getY() + .1, getZ() - .25, getX() + .25, getY() + modelo().alto + .9, getZ() + .25))) jumpFromGround(); estaba = suelo; altoAntes = p.getY(); // si salta el jugador, ella tambien
        hablar(n, p, d);
        if (sentada) { sentadaEnCama(p, d); return; }
        if (isInWall() && tickCount % 10 == 0) traer(p);
        if (espera) { getNavigation().stop(); if (d > 40) { espera = false; entityData.set(MODO, Animo.PARADA); traer(p); } else if (!onGround() && !isInWater() && tickCount % 20 == 0 && getDeltaMovement().y < -.5) { espera = false; entityData.set(MODO, Animo.PARADA); } else if (d < 10) mirar(p); return; }
        if (tickCount % 10 == 0) { LivingEntity r = enemigo(n, p); if (r != getTarget()) { if (r != null && getTarget() == null) decir(n, p.getLastHurtByMob() == r && p.tickCount - p.getLastHurtByMobTimestamp() < 60 ? Bufona.ATRAS_MIO : Bufona.CORRETE, 60); /* si ya le pegaron al jugador, lo cubre */ setTarget(r); } }
        LivingEntity r = getTarget(); if (r != null && (!r.isAlive() || r.distanceToSqr(p) > 24 * 24)) { setTarget(null); r = null; }
        if (d > 22) { beso = 0; traer(p); return; } if (r != null) { beso = 0; asiento = null; quieto = 0; return; } if (beso != 0) { besando(n, p); return; }
        if (asiento != null) { irALaCama(p, d); return; }
        seguir(p, d); if (d < 10) mirar(p);
        if (descanso == 0 && quieto > QUIETO && tickCount % BUSCA == 0 && !p.isPassenger()) buscarCama(p);
    }
    // ---- la voz: alienta cuando corren, avisa cuando va a pelear. En la cama, en cuatro patas, esperando o con los besos, no habla
    private void hablar(ServerLevel n, ServerPlayer p, double d) {
        if (callada > 0) callada--; if (hablando > 0) hablando--; boolean c = p.isSprinting() && !p.isPassenger() && d < 16; corriendo = c ? corriendo + 1 : 0;
        boolean pelea = getTarget() != null, mal = p.getHealth() <= p.getMaxHealth() * .4F; seguidos = !c && !pelea && d < 8 && anda.lengthSqr() > .004 ? seguidos + 1 : Math.max(0, seguidos - 1);
        if (d > 11 && !pelea && anda.lengthSqr() > .015 && tickCount % 10 == 0) decir(n, Bufona.ESPERAME, 160); else if (pelea && mal && tickCount % 10 == 0) decir(n, Bufona.AGUANTA, 100); else if (seguidos > 300 && tickCount % 20 == 0 && random.nextInt(8) == 0) { if (decir(n, Bufona.CON_VOS, 600)) seguidos = 0; }
        else if (corriendo == 12) decir(n, Bufona.GO, 100); else if (corriendo > 140 && corriendo % 20 == 0 && random.nextInt(6) == 0) decir(n, Bufona.NO_PARES, 100); else if (getTarget() != null && tickCount % 20 == 0 && distanceToSqr(getTarget()) < 9 && random.nextInt(3) == 0) decir(n, Bufona.NO_PARES, 60);
    }
    /** Dice una frase si no acaba de hablar. minimo: ticks de silencio despues. */
    private boolean decir(ServerLevel n, SoundEvent s, int minimo) {
        if (callada > 0 || sentada || asiento != null || espera || gata() || beso != 0 || besoTira != 0 || isSilent()) return false; hablando = 62; callada = minimo + random.nextInt(80); dijo = s; frases++; sono = Bufona.en(s, modelo().cualVoz());
        n.playSound(null, this, sono, SoundSource.VOICE, 1, modelo().voz * (.98F + random.nextFloat() * .04F)); return true;
    }
    private void mirar(Entity e) { getLookControl().setLookAt(e.getX(), e.getEyeY() - (gata() ? modelo().alto * .42 - 1.7 : (modelo().alto - 1.9) * .73), e.getZ(), 20, 30); /* sus ojos no quedan a la altura de la caja */ }
    private void seguir(ServerPlayer p, double d) {
        Vec3 paso = p.position().subtract(antes); antes = p.position(); if (paso.lengthSqr() > 1) paso = Vec3.ZERO; anda = anda.scale(.7).add(paso.x * .3, 0, paso.z * .3); boolean corre = anda.lengthSqr() > .015;
        if (d < 3 && !corre) { getNavigation().stop(); trabada = 0; marca = null; return; }
        // sin camino (una torre, un pozo): si en dos segundos no se acerco, aparece al lado
        if (d < 5) marca = null; else if (marca == null) { marca = position(); marcada = tickCount; } else if (tickCount - marcada > 40) { boolean quieta = marca.distanceToSqr(position()) < 2.5; marca = position(); marcada = tickCount; if (quieta && traer(p)) return; }
        if (d < 4.2 && !corre && getNavigation().isDone() || tickCount % (corre ? 4 : 8) != 0) return;
        double g = Math.toRadians(p.getYRot()); Vec3 al = p.position().add(-Math.cos(g) * 2.2, 0, -Math.sin(g) * 2.2).add(anda.scale(14)); Vec3 f = piso(level(), BlockPos.containing(al)); // corre al costado, asi se la ve; si ahi no hay piso, directo a el
        double rapido = d > 6 || anda.lengthSqr() > .05 ? 1.35 : corre ? 1.1 : .95; boolean va = f != null && getNavigation().moveTo(f.x, f.y, f.z, rapido) || getNavigation().moveTo(p, rapido); trabada = va && !getNavigation().isStuck() ? 0 : trabada + 1; if (trabada > 4 && d > 6 || trabada > 12) { trabada = 0; traer(p); }
    }
    /** Aparece al lado del jugador, si hay lugar. */
    private boolean traer(ServerPlayer p) { Vec3 v = lugar(p); if (v == null) return false; getNavigation().stop(); setTarget(null); asiento = null; snapTo(v.x, v.y, v.z, hacia(v, p.position()), 0); setDeltaMovement(Vec3.ZERO); fallDistance = 0; return true; }

    /** Un lugar con piso y sin paredes cerca de el, mejor si es atras y a la vista. */
    private Vec3 lugar(ServerPlayer p) {
        Level l = p.level(); BlockPos o = p.blockPosition(); double g = Math.toRadians(p.getYRot()); Vec3 atras = p.position().add(Math.sin(g) * 1.8, 0, -Math.cos(g) * 1.8), ojos = p.getEyePosition(), m = null; double mejor = 1e9;
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, -4, -3), o.offset(3, 1, 3))) {
            Vec3 v = piso(l, b); if (v == null || v.distanceToSqr(p.position().x, v.y, p.position().z) < .8) continue; double k = v.distanceToSqr(atras) + Math.abs(v.y - p.getY()) * 2; if (k + 1 > mejor) continue;
            if (l.clip(new ClipContext(ojos, v.add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) k += 30; if (k < mejor) { mejor = k; m = v; }
        }
        return m;
    }
    /** Si se puede parar en este bloque, los pies. */
    private Vec3 piso(Level l, BlockPos b) {
        BlockPos a = b.below(); BlockState s = l.getBlockState(a); VoxelShape f = s.getCollisionShape(l, a); if (f.isEmpty() || !l.getFluidState(b).isEmpty() || !l.getFluidState(a).isEmpty()) return null; double y = a.getY() + f.max(Direction.Axis.Y); if (y > b.getY() + .01) return null;
        Vec3 v = new Vec3(b.getX() + .5, y, b.getZ() + .5); return l.noCollision(this, new AABB(v.x - .3, y + .01, v.z - .3, v.x + .3, y + 1.94, v.z + .3)) ? v : null;
    }

    // ---- los besos
    /** Va y le da un beso en el cachete. Si esta sentada, lejos, peleando o sin lugar, se lo tira con la mano. Devuelve si va hasta el. */
    public boolean besar(ServerPlayer p) {
        if (beso != 0 || besoTira != 0) return beso != 0; if (sentada || asiento != null || espera || getTarget() != null || p.isPassenger() || p.isSleeping() || distanceToSqr(p) > 100 || techo() < modelo().alto || !lugarBeso(p)) { tirar(); return false; }
        beso = -80; return true;
    }
    private void tirar() { beso = 0; besoTira = Animo.VOLADOR; getNavigation().stop(); level().broadcastEntityEvent(this, TIRA); level().playSound(null, getX(), getY() + modelo().alto * .7, getZ(), Bufona.BESO, getSoundSource(), .7F, 1.05F + random.nextFloat() * .1F); }
    /** Adelante del jugador y un poco al costado. */
    private Vec3 dondeBesa(ServerPlayer p) { double g = Math.toRadians(p.getYRot()), l = modelo().alto < 2 ? .5 : .3 + modelo().alto * .2, k = besoIzq ? -.36 : .36; return p.position().add(-Math.sin(g) * l - Math.cos(g) * k, 0, Math.cos(g) * l - Math.sin(g) * k); }
    private boolean lugarBeso(ServerPlayer p) { for (int i = 0; i < 2; i++) { Vec3 v = dondeBesa(p); if (level().noBlockCollision(this, new AABB(v.x - .3, v.y + .05, v.z - .3, v.x + .3, v.y + modelo().alto, v.z + .3)) && !level().noBlockCollision(this, new AABB(v.x - .2, v.y - .6, v.z - .2, v.x + .2, v.y, v.z + .2))) return true; besoIzq = !besoIzq; } return false; }
    private void besando(ServerLevel n, ServerPlayer p) {
        if (beso < 0) {
            Vec3 q = dondeBesa(p); double dx = q.x - getX(), dz = q.z - getZ(), h = Math.sqrt(dx * dx + dz * dz); if (++beso == 0 || Math.abs(getY() - p.getY()) > 1.2 && h < 1.5 || h < 1.2 && !lugarBeso(p)) { tirar(); return; } mirar(p);
            if (h > 1.1) { if (tickCount % 5 == 0) getNavigation().moveTo(q.x, q.y, q.z, 1.1); return; } getNavigation().stop(); double k = Math.min(1, .16 / Math.max(h, 1e-4)); setPos(getX() + dx * k, getY(), getZ() + dz * k); girar(p);
            if (h < .08 && onGround()) { beso = Animo.BESO; n.broadcastEntityEvent(this, BESA); } return;
        }
        getNavigation().stop(); setDeltaMovement(0, getDeltaMovement().y, 0); girar(p); mirar(p); beso--; if (beso == Animo.BESO - Animo.TOCA && distanceToSqr(p) < 6) corazones(n, p, false); if (distanceToSqr(p) > 9) beso = 0;
    }
    private void girar(ServerPlayer p) { float g = hacia(position(), p.position()); setYRot(g); setYBodyRot(g); }
    private void corazones(ServerLevel n, ServerPlayer p, boolean lejos) {
        Vec3 o = p.getEyePosition().add(0, -.1, 0), m = new Vec3(getX(), getY() + modelo().alto * (sentada || espera ? .5 : .75), getZ()), l = m.subtract(o); double d = Math.max(.1, l.length());
        if (!lejos) { Vec3 c = o.add(l.x / d * .32, .05, l.z / d * .32), e = o.add(l.x / d * .75, .5, l.z / d * .75); /* mas alla de la cara, para no tapar la vista */ n.sendParticles(ParticleTypes.HEART, e.x, e.y, e.z, 4, .3, .12, .3, .02); n.playSound(null, c.x, c.y, c.z, Bufona.BESO, getSoundSource(), .8F, .95F + random.nextFloat() * .1F); return; }
        for (double k = .7; k < d - .3; k += .55) n.sendParticles(ParticleTypes.HEART, m.x - l.x * k / d, m.y - l.y * k / d, m.z - l.z * k / d, 1, .06, .06, .06, 0);
    }

    // ---- pelear
    private LivingEntity enemigo(ServerLevel n, ServerPlayer p) {
        LivingEntity u = p.getLastHurtMob(); if (u != null && p.tickCount - p.getLastHurtMobTimestamp() < 160 && sirve(u, p)) return u; LivingEntity a = p.getLastHurtByMob(); if (a != null && p.tickCount - p.getLastHurtByMobTimestamp() < 200 && sirve(a, p)) return a;
        Mob m = null; double d = 1e9; for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(14, 7, 14), o -> o instanceof Enemy && o.getTarget() == p && sirve(o, p))) { double k = o.distanceToSqr(this); if (k < d) { d = k; m = o; } } return m;
    }
    private boolean sirve(LivingEntity e, ServerPlayer p) { return e.isAlive() && e != p && e != this && !(e instanceof Player) && !(e instanceof Companera) && (e instanceof Enemy || e instanceof Mob m && m.getTarget() == p) && !(e instanceof OwnableEntity o && o.getOwner() == p) && e.distanceToSqr(p) < 20 * 20; }
    @Override public boolean canAttack(LivingEntity e) { return !esDe(e) && super.canAttack(e); }

    // ---- la cama
    private void buscarCama(ServerPlayer p) {
        BlockPos o = p.blockPosition(), mejor = null; double d = 1e9;
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-RADIO, -2, -RADIO), o.offset(RADIO, 2, RADIO))) { if (!level().getBlockState(b).is(BlockTags.BEDS)) continue; double k = b.distSqr(o); if (k < d && asientoEn(b, p) != null) { d = k; mejor = b.immutable(); } }
        if (mejor != null) aLaCama(mejor, false);
    }
    private static boolean pie(BlockState s) { return s.is(BlockTags.BEDS) && s.hasProperty(BlockStateProperties.BED_PART) && s.hasProperty(BlockStateProperties.HORIZONTAL_FACING); }
    private static boolean ocupada(BlockState s) { return s.hasProperty(BlockStateProperties.OCCUPIED) && s.getValue(BlockStateProperties.OCCUPIED); }
    /** El mejor lugar de esa cama: sentada en un borde libre; si todos dan a una pared, con las piernas estiradas. */
    private Asiento asientoEn(BlockPos b, ServerPlayer p) {
        Level l = level(); BlockState s = l.getBlockState(b); if (!pie(s) || ocupada(s)) return null; Direction c = s.getValue(BlockStateProperties.HORIZONTAL_FACING); BlockPos pies = s.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT ? b.immutable() : b.relative(c.getOpposite()), cabe = pies.relative(c);
        if (!pie(l.getBlockState(pies)) || !pie(l.getBlockState(cabe))) return null; for (Companera o : l.getEntitiesOfClass(Companera.class, new AABB(pies).inflate(2), o -> o != this && o.asiento != null && o.asiento.cama.equals(pies))) return null;
        Vec3 de = p == null ? position() : p.position(); Asiento m = null; double mejor = 1e9; Direction[] lados = {c.getClockWise(), c.getCounterClockWise(), c.getOpposite()};
        for (int k = 0; k < 5; k++) {
            BlockPos q = k < 3 ? pies : cabe; Direction z = lados[k % 3]; BlockPos v = q.relative(z); if (!libre(l, v) || !libre(l, v.above()) || !l.getFluidState(v).isEmpty()) continue; Vec3 t = arriba(l, q).add(z.getStepX() * (.5 - BORDE), 0, z.getStepZ() * (.5 - BORDE)); if (!cabe(t)) continue;
            double w = t.distanceToSqr(de) + (k < 3 ? 0 : 1.5) + (piso(l, v) == null ? 25 : 0); if (w < mejor) { mejor = w; m = new Asiento(pies, t, z.toYRot(), Animo.BORDE, v); }
        }
        if (m != null) return m; Vec3 t = arriba(l, cabe).add(c.getStepX() * .12, 0, c.getStepZ() * .12); return cabe(t) ? new Asiento(pies, t, c.getOpposite().toYRot(), Animo.ESTIRADA, pies) : null;
    }
    private static boolean libre(Level l, BlockPos b) { return l.getBlockState(b).getCollisionShape(l, b).isEmpty(); }
    private static Vec3 arriba(Level l, BlockPos b) { VoxelShape f = l.getBlockState(b).getCollisionShape(l, b); return new Vec3(b.getX() + .5, b.getY() + (f.isEmpty() ? .5625 : f.max(Direction.Axis.Y)), b.getZ() + .5); }
    private boolean cabe(Vec3 v) { return level().noBlockCollision(this, new AABB(v.x - .24, v.y + .02, v.z - .24, v.x + .24, v.y + 1.85, v.z + .24)); }
    private void caminarAlAsiento() { BlockPos v = asiento.lado; getNavigation().moveTo(v.getX() + .5, v.getY(), v.getZ() + .5, asiento.modo == Animo.ESTIRADA ? 2 : 0, 1); }
    private void irALaCama(ServerPlayer p, double d) {
        Asiento a = asiento; BlockState s = level().getBlockState(a.cama); if (!pie(s) || ocupada(s) || !manual && p.position().distanceToSqr(a.punto) > 12 * 12) { asiento = null; descanso = 100; return; }
        double dx = getX() - a.punto.x, dz = getZ() - a.punto.z, h = Math.sqrt(dx * dx + dz * dz), y = Math.abs(getY() - a.punto.y); if (h < (a.modo == Animo.ESTIRADA ? 2.3 : 1.15) && y < 1.3) { sentarse(); return; }
        if (getNavigation().isDone() && tickCount % 10 == 0) { trabada++; caminarAlAsiento(); }
        if (--plazo <= 0 || trabada > 6) { if (manual || h < 3.5 && y < 2) sentarse(); else { asiento = null; descanso = 400; } }
    }
    private void sentarse() { sentada = true; getNavigation().stop(); setTarget(null); setNoGravity(true); acomodar(); entityData.set(GIRO, asiento.giro); entityData.set(MODO, asiento.modo); }
    private void acomodar() { Vec3 v = asiento.punto; setDeltaMovement(Vec3.ZERO); fallDistance = 0; if (position().distanceToSqr(v) > 1e-6) setPos(v.x, v.y, v.z); setYRot(asiento.giro); setYBodyRot(asiento.giro); }
    private void sentadaEnCama(ServerPlayer p, double d) {
        getNavigation().stop(); BlockState s = level().getBlockState(asiento.cama); if (!pie(s) || ocupada(s)) { levantarse(true); descanso = 60; return; }
        if (d > (manual ? 28 : 12)) { boolean lejos = d > 22; levantarse(true); descanso = 60; if (lejos) traer(p); return; }
        if (tickCount % 10 == 0) { LivingEntity r = enemigo((ServerLevel) level(), p); if (r != null) { levantarse(true); descanso = 200; setTarget(r); return; } }
        acomodar(); if (d < 9) mirar(p); else getLookControl().setLookAt(getX() - Math.sin(Math.toRadians(asiento.giro)) * 4, getEyeY(), getZ() + Math.cos(Math.toRadians(asiento.giro)) * 4);
    }
    /** Se baja al costado de la cama. */
    private void levantarse(boolean bajar) {
        Asiento a = asiento; boolean estaba = sentada; asiento = null; sentada = false; manual = false; if (!estaba) { if (modo() != Animo.PARADA) entityData.set(MODO, Animo.PARADA); return; } setNoGravity(false); entityData.set(MODO, Animo.PARADA);
        Vec3 v = null; for (BlockPos b : new BlockPos[]{a.lado, a.lado.below(), a.lado.above()}) if (v == null) v = piso(level(), b); if (v == null) { ServerPlayer p = duenio(); if (p != null && distanceToSqr(p) < 400) v = lugar(p); } if (v != null) setPos(v.x, v.y, v.z);
    }

    // ---- su cuerpo: ocupa lo que se ve y se la puede empujar
    private boolean camina;
    /** Lo que ocupa: segun el personaje, y si esta parada, sentada o en cuatro patas. Para moverse usa la caja angosta de siempre, asi pasa por puertas y pasillos de 2. */
    @Override protected AABB makeBoundingBox(Vec3 v) {
        if (camina || entityData == null) return super.makeBoundingBox(v); float a = modelo().alto, h = modo() != Animo.PARADA ? a * .64F : gata() ? a * .58F : a, w = (gata() && modo() == Animo.PARADA ? a * .4F : Math.max(.6F, a * .28F)) / 2; return new AABB(v.x - w, v.y, v.z - w, v.x + w, v.y + h, v.z + w);
    }
    @Override public void move(MoverType t, Vec3 v) { camina = true; try { setBoundingBox(makeBoundingBox(position())); super.move(t, v); } finally { camina = false; setBoundingBox(makeBoundingBox(position())); } }
    /** Caminando contra ella se corre. Sentada en la cama o con un beso, no. */
    @Override public boolean isPushable() { return isAlive() && !entityData.get(PEGADA) && modo() != Animo.BORDE && modo() != Animo.ESTIRADA; }
    /** Del lado del jugador, ella tambien lo frena un poco. */
    @Override protected void pushEntities() { if (level().isClientSide() && isPushable()) super.pushEntities(); }
    private Vec3 pisada = Vec3.ZERO;
    /** El jugador camina contra ella: la lleva por delante a su mismo paso, sin atravesarla. Cuando el frena, ella tambien. */
    private void empujon(ServerPlayer p) {
        Vec3 m = p.position().subtract(pisada); pisada = p.position(); if (!isPushable() || p.isPassenger() || p.isSpectator() || m.horizontalDistanceSqr() > 1 || Math.abs(p.getY() - getY()) > 1.5) return;
        double x = getX() - p.getX(), z = getZ() - p.getZ(), l = Math.sqrt(x * x + z * z), g = getBoundingBox().getXsize() / 2 + .65; if (l > g) return; if (l < .05) { x = m.x; z = m.z; l = Math.sqrt(x * x + z * z); if (l < .02) return; }
        double f = (m.x * x + m.z * z) / l; if (f < .02) return; f = Math.min(.45, f + (g - l) * .4); move(MoverType.SELF, new Vec3(x / l * f, 0, z / l * f));
    }

    // ---- nada la lastima
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float a) { if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) despedir(); else if (esDe(s.getEntity()) && s.getDirectEntity() == s.getEntity()) toque(n); return false; }
    /** Lo que contesta cuando su duenio le pega con la mano: una frase por vez, en orden. */ private static final SoundEvent[] CONTESTA = {Bufona.CORRETE, Bufona.GO, Bufona.ESPERAME, Bufona.CON_VOS, Bufona.ATRAS_MIO, Bufona.AGUANTA};
    /** No le duele: parada, contesta la que sigue, sin pisar la anterior. */
    private void toque(ServerLevel n) { if (hablando > 0) return; int c = callada; callada = 0; if (decir(n, CONTESTA[turno % CONTESTA.length], 60)) turno++; else callada = c; }
    @Override protected void onBelowWorld() { ServerPlayer p = duenio(); if (p == null || !traer(p)) discard(); }
    @Override public boolean canBeSeenAsEnemy() { return false; } @Override public boolean canBeHitByProjectile() { return false; } @Override protected void doPush(Entity e) { if (level().isClientSide()) super.doPush(e); }
    @Override public boolean canBeLeashed() { return false; } @Override public boolean isAffectedByPotions() { return false; } @Override public boolean canUsePortal(boolean b) { return false; } @Override public boolean removeWhenFarAway(double d) { return false; } @Override public void checkDespawn() { } @Override public boolean causeFallDamage(double d, float f, DamageSource s) { return false; }
    @Override public void travel(Vec3 v) { if (!sentada) super.travel(v); }
    @Override public void onRemoval(Entity.RemovalReason r) { super.onRemoval(r); if (duenio != null) TODAS.remove(duenio, this); }

    // ---- lado del jugador
    @Override public void handleEntityEvent(byte b) { if (b == SALUDA) saludo = 0; else if (b == BESA || b == TIRA) { besoT = 0; besoVuela = b == TIRA; saludo = -1; } else super.handleEntityEvent(b); }
    /** Mide mas de 2 bloques: si el techo (o el marco de una puerta) queda mas bajo, se agacha. */
    private float techo() {
        double y = getY(), t = 3.4; Vec3 p = new Vec3(getX() - xo, 0, getZ() - zo); double l = p.length(); if (l > .03) p = p.scale(.9 / l); else p = Vec3.ZERO;
        for (int k = 0; k < 3; k++) for (int s = 0; s <= 3; s++) { BlockPos b = BlockPos.containing(getX() + p.x * (k - .7), y + .3 + s, getZ() + p.z * (k - .7)); VoxelShape f = level().getBlockState(b).getCollisionShape(level(), b); if (f.isEmpty()) continue; double z = b.getY() + f.min(Direction.Axis.Y) - y; if (z > 1.5) t = Math.min(t, z); }
        return (float) t;
    }
    private void verse() {
        Modelo mo = modelo(); gateaO = gatea; gatea = Math.clamp(gatea + (gata() ? .11F : -.11F), 0, 1); float te = techo(); agachaO = agacha; boolean parada = modo() == Animo.PARADA && sienta <= 0 && !gata(); float ob = parada ? Math.clamp((mo.alto + .02F - te) / Math.max(.3F, mo.alto - 2.1F), 0, 1) : 0; agacha += Math.clamp(ob - agacha, -.12F, .25F); salto = Math.clamp((te - mo.alto * .617F) / .42F, 0, 1);
        double fx = getX() - xo, fz = getZ() - zo, fg = Math.toRadians(yBodyRot); sube = (float) (getY() - yo); if (sienta > 0) fisica.quieta(); else fisica.paso(sube, (float) (-Math.sin(fg) * fx + Math.cos(fg) * fz), (float) (-Math.cos(fg) * fx - Math.sin(fg) * fz), Mth.wrapDegrees(yBodyRot - yBodyRotO), onGround() || isInWater());
        int m = modo(); sientaO = sienta; aireO = aire; if (m != Animo.PARADA && m != modoVisto) { modoVisto = m; tiempo = 0; brinco = -1; } if (m == Animo.PARADA && sienta <= 0) { modoVisto = 0; tiempo = 0; brinco = -1; }
        sienta = Math.clamp(sienta + (m != Animo.PARADA ? .125F : -.2F), 0, 1); if (modoVisto != 0) tiempo++; aire = Math.clamp(aire + (!onGround() && !isInWater() && m == Animo.PARADA && !onClimbable() && Math.abs(getY() - yo) > .06 ? .25F : -.25F), 0, 1); if (saludo >= 0 && ++saludo > 40) saludo = -1; if (besoT >= 0 && ++besoT > (besoVuela ? Animo.VOLADOR : Animo.BESO)) besoT = -1;
        if (m != Animo.BORDE && m != Animo.ESTIRADA) return; int i = Animo.brinco(tiempo - Animo.ESPERA); if (i == brinco) return; brinco = i; float f = Math.max(Animo.fuerza(i - 1), 0); if (f > .1F && !isSilent()) level().playLocalSound(getX(), getY(), getZ(), Bufona.BRINCO, getSoundSource(), .22F + .2F * f, .92F + .16F * random.nextFloat(), false);
    }
}
