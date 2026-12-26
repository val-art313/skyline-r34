package portales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Un portal, en cualquier direccion (ver Marco). El centro esta CENTER bloques arriba de la posicion de la entidad.
 * Lo que entra por el frente de uno sale por el frente del otro.
 */
public class PortalEntity extends Entity {
    public static final double RADIUS = 1.6, CENTER = 1.6, WALL_GAP = .5, FLOOR_GAP = .35;
    /** Ticks que tarda en abrirse del centro hacia afuera, y en cerrarse. */ public static final int OPEN = 26, CLOSE = 12;
    private static final EntityDataAccessor<Boolean> LINKED = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.BOOLEAN), CLOSING = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.BOOLEAN), SETTLED = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.FLOAT), PITCH = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.FLOAT);
    private static final Set<PortalEntity> ALL = new HashSet<>();

    /** Lo que hace el portal del lado del cliente. */ public interface Client { void tick(PortalEntity p); }
    public static Client client;

    private UUID owner; private PortalEntity other; private Vec3 look = Vec3.ZERO; private boolean blind; private int linkedAge, closing = -1; private Map<Integer, Vec3> last = new HashMap<>(); private final Map<Integer, Integer> inside = new HashMap<>(); private Marco frame; private float fy, fp;
    private Foto foto; private byte[] image; private int version, wait; private final Map<UUID, Integer> sent = new HashMap<>(); private final Map<Integer, Integer> dataSent = new HashMap<>();
    // solo cliente: avance de las animaciones
    public int age, open, shut; public float ringO, ring, holeO, hole; /** Solo cliente: el paisaje que se sigue viendo hasta que carga la zona. */ public Object trail;

    public PortalEntity(EntityType<? extends PortalEntity> type, Level level) { super(type, level); noPhysics = true; }

    public void setup(ServerPlayer p, Vec3 c, float yaw, float pitch, boolean blind) { look = new Marco(0, 0, 0, yaw, pitch).n; this.blind = blind; owner = p.getUUID(); snapTo(c.x, c.y - CENTER, c.z, 0, 0); entityData.set(YAW, yaw); entityData.set(PITCH, pitch); ALL.add(this); }
    /** Pegado a una pared, al piso o al techo: solo se usa del lado del jugador. */ public boolean blind() { return blind; }
    /**
     * Cada portal mira para donde miraba el jugador. Del lado en que uno esta parado frente a uno de los dos se ve lo que el
     * jugador miraba al poner el otro; si alguno quedo contra una pared, se usa su unico lado libre.
     */
    public static void link(PortalEntity a, PortalEntity b) {
        a.face(b.blind && !a.blind && Math.abs(a.look.y) > .6); b.face(!b.blind); a.other = b; b.other = a; a.entityData.set(LINKED, true); b.entityData.set(LINKED, true); }
    private void face(boolean ahead) { float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z)), pitch = (float) -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, look.y)))); if (Math.abs(look.y) > .999) yaw = entityData.get(YAW); entityData.set(YAW, ahead ? yaw : yaw + 180); entityData.set(PITCH, ahead ? pitch : -pitch); }
    public boolean linked() { return entityData.get(LINKED); }
    public boolean closing() { return entityData.get(CLOSING); }
    public PortalEntity other() { return other; }
    public Vec3 center() { return position().add(0, CENTER, 0); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(LINKED, false); b.define(CLOSING, false); b.define(SETTLED, false); b.define(YAW, 0F); b.define(PITCH, 0F); }
    @Override protected void readAdditionalSaveData(ValueInput in) { }
    @Override protected void addAdditionalSaveData(ValueOutput out) { }
    @Override public boolean hurtServer(ServerLevel l, DamageSource s, float a) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }

    // ------------------------------------------------------------------ geometria
    public Marco frame() { float a = entityData.get(YAW), b = entityData.get(PITCH); if (frame == null || a != fy || b != fp || frame.cx != getX() || frame.cy != getY() + CENTER || frame.cz != getZ()) { fy = a; fp = b; frame = new Marco(getX(), getY() + CENTER, getZ(), a, b); } return frame; }
    public Vec3 local(Vec3 p) { return frame().local(p); }

    // ------------------------------------------------------------------ tick
    @Override public void tick() {
        xo = getX(); yo = getY(); zo = getZ(); 
        if (level().isClientSide()) { animate(); if (client != null) client.tick(this); return; }
        ServerLevel level = (ServerLevel) level(); age++; ALL.add(this);
        if (closing >= 0) { if (closing-- == 0) discard(); return; }
        if (age % 40 == 1) level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(blockPosition()), 4);
        ServerPlayer p = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner); if (p == null || other != null && other.isRemoved()) { close(); return; }
        scan(level);
        if (other != null) { if (++linkedAge == OPEN + 4) entityData.set(SETTLED, true); if (linkedAge > OPEN / 2) cross(level); }
        if (other != null) { send(level); if (age % 2 == 0) sendBeings(level); }
    }
    public boolean settled() { return entityData.get(SETTLED); }
    /** Al llegar a un lugar donde el portal ya estaba abierto, no se repite la animacion. */
    public void settle() { open = 9999; ring = ringO = 1; if (linked()) hole = holeO = 1; age = Math.max(age, 100); }
    private void animate() {
        if (age == 0 && settled() && !closing()) settle(); age++; ringO = ring; holeO = hole; if (closing()) shut++; else { if (open < 9999) open++; }
        float k = closing() ? 1 - ease(shut / (float) CLOSE) : 1; ring = ease(open / (float) OPEN) * k; if (linked() && !closing()) hole = Math.min(1, hole + 1F / OPEN); else if (closing()) hole *= k;
    }
    /** Arranca rapido desde el centro y frena al llegar al borde, con un leve rebote. */
    public static float ease(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = 1 - t, c = 1.1F; return 1 - (c + 1) * u * u * u + c * u * u; }

    // ------------------------------------------------------------------ cruzar
    /** En los portales parados se cruza cuando pasan los ojos; en los acostados, apenas el cuerpo los toca (con los pies, saltando o cayendo). */
    private void cross(ServerLevel level) {
        if (other == null || other.closing >= 0) return; Map<Integer, Vec3> now = new HashMap<>(); boolean flat = byTouch(); Set<Integer> near = new HashSet<>();
        for (Entity e : level.getEntities(this, getBoundingBox().inflate(3), e -> !(e instanceof PortalEntity) && !e.isSpectator() && !e.isPassenger() && e.isAlive())) {
            int id = e.getId(); near.add(id); Vec3 mid = new Vec3(0, e.getBbHeight() * .5, 0), eye = e instanceof ServerPlayer ? new Vec3(0, e.getEyeHeight(), 0) : mid, b = local(e.position().add(mid)), a = last.get(id); boolean seen = a != null; if (!seen) a = local(new Vec3(e.xo, e.yo, e.zo).add(mid)); now.put(id, b);
            boolean touch = Math.abs(b.z) < reach(e, frame()) + .02 && b.x * b.x + b.y * b.y < (RADIUS - .1) * (RADIUS - .1); Integer wait = inside.get(id);
            if (flat) { if (!seen && touch && a.distanceToSqr(b) < 1 || linkedAge == OPEN / 2 + 1 && touch) wait = 6; if (wait != null) { if (touch) inside.put(id, 6); else if (wait <= 1) inside.remove(id); else inside.put(id, wait - 1); continue; } }
            if (a.distanceToSqr(b) > 900) continue; Vec3 shift = frame().localDir(eye.subtract(mid)); boolean eyes = hits(a.add(shift), b.add(shift)); if (!flat && wait != null) { if (touch) inside.put(id, 6); else if (wait <= 1) inside.remove(id); else inside.put(id, wait - 1); }
            // si los ojos pasan por afuera del circulo alcanza con el cuerpo; recien salido no, que volveria para atras
            Vec3 o = b.add(shift); boolean mids = hits(a, b) && wait == null && (shift.lengthSqr() < 1e-6 || o.x * o.x + o.y * o.y > RADIUS * RADIUS); if (!(flat && touch || eyes || mids)) continue;
            double from = flat ? (a.z != 0 ? a.z : 1) : eyes ? a.z + shift.z : a.z; now.remove(id); send(e, b.add(shift), eye, from >= 0 ? 1 : -1);
        }
        last = now; inside.keySet().retainAll(near);
    }
    /** Acostado, o inclinado contra una pared que no deja llegar con los ojos. */ private boolean byTouch() { return frame().flat() || blind && Math.abs(frame().n.y) > .15; }
    /** Pasa por adentro del circulo entre un tick y el otro. */
    private static boolean hits(Vec3 a, Vec3 b) { if (a.z == 0 || a.z > 0 == b.z > 0) return false; double t = a.z / (a.z - b.z), x = a.x + (b.x - a.x) * t, y = a.y + (b.y - a.y) * t; return x * x + y * y < RADIUS * RADIUS; }
    /** Cuanto ocupa el cuerpo, desde su centro, en la direccion del frente del portal. */
    private static double reach(Entity e, Marco m) { return (Math.abs(m.n.x) + Math.abs(m.n.z)) * e.getBbWidth() * .5 + Math.abs(m.n.y) * e.getBbHeight() * .5; }
    /** Pasa a la entidad al otro portal conservando velocidad y direccion. from: 1 si entro por el frente. */
    private void send(Entity e, Vec3 at, Vec3 eye, int from) {
        ServerLevel to = (ServerLevel) other.level(); Marco a = frame(), b = other.frame(); if (other.blind && from < 0) { a = a.back(); at = Marco.flip(at); from = 1; } Vec3 v = b.worldDir(Marco.flip(a.localDir(e instanceof ServerPlayer p ? p.getKnownMovement() : e.getDeltaMovement())));
        Vec3 look = Vec3.directionFromRotation(e.getXRot(), e.getYRot()), top = Vec3.directionFromRotation(e.getXRot() - 90, e.getYRot()), l2 = b.worldDir(Marco.flip(a.localDir(look))), t2 = b.worldDir(Marco.flip(a.localDir(top)));
        Vec3 way = Math.abs(l2.y) < .999 ? l2 : l2.y < 0 ? t2 : t2.scale(-1); float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z)), pitch = (float) -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, l2.y)))); double h = e.getBbHeight(), w = e.getBbWidth() * .5, need = reach(e, b) + .1; Vec3 mid = new Vec3(0, h * .5, 0), out = null;
        boolean loose = byTouch() || b.flat(); Vec3 q = Marco.flip(at);
        search: for (int side = from; ; side = -side) { Vec3 feet = loose ? b.world(new Vec3(q.x * .5, q.y * .5, side * need)).subtract(mid) : b.world(new Vec3(q.x, q.y, side * Math.max(.04, Math.abs(q.z)))).subtract(eye); double dy = b.n.y * side < -.3 ? -.1 : .1;
            for (double push = 0; push < 1.6; push += .2) for (int k = 0; k <= 20; k++) { Vec3 f = feet.add(b.n.scale(side * push)).add(0, k * dy, 0); if (to.noCollision(e, new AABB(f.x - w, f.y + .02, f.z - w, f.x + w, f.y + h, f.z + w))) { out = f; break search; } }
            if (side != from) break; }
        if (out == null) out = b.world(new Vec3(0, 0, from * need)).subtract(mid);
        // el que cruza sigue viendo el paisaje de la foto hasta que le llega la zona de verdad: asi no hay corte
        if (e instanceof ServerPlayer p && to == level()) Portales.toClient.accept(p, new Mensajes.Cruce(getId()));
        Entity r = e.teleport(new TeleportTransition(to, out, v, yaw, pitch, TeleportTransition.DO_NOTHING)); if (r == null) return;
        r.resetFallDistance(); r.needsSync = true; other.last.put(r.getId(), other.local(out.add(mid))); other.inside.put(r.getId(), 6);
    }

    // ------------------------------------------------------------------ cerrar
    public static boolean closeAll(ServerPlayer p) { boolean any = false; for (PortalEntity e : ALL.toArray(new PortalEntity[0])) if (p.getUUID().equals(e.owner) && e.closing < 0) { e.close(); any = true; } return any; }
    public void close() {
        if (closing >= 0 || isRemoved()) return; closing = CLOSE; entityData.set(CLOSING, true);
        if (level() instanceof ServerLevel l) {
            l.playSound(null, getX(), getY() + CENTER, getZ(), Portales.sound("cerrar"), SoundSource.PLAYERS, 1.4F, 1);
            // el borde corta: lo que quedo a mitad de camino recibe el golpe
            if (other != null) for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox())) { Vec3 q = local(e.position().add(0, e.getBbHeight() * .5, 0)); if (Math.abs(q.z) < .32 + e.getBbWidth() * .25 && Math.abs(q.x) < RADIUS && !e.getUUID().equals(owner) && !(e instanceof Cuerpo)) e.hurtServer(l, l.damageSources().magic(), 14); }
        }
        if (other != null && other.closing < 0) other.close();
    }
    @Override public void remove(Entity.RemovalReason r) { super.remove(r); ALL.remove(this); if (!level().isClientSide() && other != null && other.closing < 0 && !other.isRemoved()) other.close(); }
    static void serverTick(MinecraftServer s) { ALL.removeIf(Entity::isRemoved); }
    static void clear() { ALL.clear(); }

    // ------------------------------------------------------------------ lo que se ve del otro lado
    private void scan(ServerLevel level) {
        if (foto == null) { if (wait-- > 0) return; foto = new Foto(level, center(), look); }
        byte[] r = foto.work(image == null ? 3 : 1); if (r != null) { if (!java.util.Arrays.equals(r, image)) { image = r; version++; } foto = null; wait = 50; } else if (foto.failed()) { foto = null; wait = 40; }
    }
    /** Manda a los jugadores que estan cerca de este portal la foto del otro. */
    private void send(ServerLevel level) {
        if (other.image == null || age % 4 != 0) return;
        for (ServerPlayer p : level.players()) { if (p.distanceToSqr(this) > 128 * 128) { sent.remove(p.getUUID()); continue; } Integer v = sent.get(p.getUUID()); if (v != null && v == other.version) continue;
            sent.put(p.getUUID(), other.version); Portales.toClient.accept(p, new Mensajes.Vista(getId(), other.getX(), other.getY() + CENTER, other.getZ(), other.entityData.get(YAW), other.entityData.get(PITCH), other.blind, other.image)); }
    }
    private void sendBeings(ServerLevel level) {
        List<ServerPlayer> who = new ArrayList<>(); for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 48 * 48) who.add(p); if (who.isEmpty()) return;
        List<Mensajes.Ser> list = new ArrayList<>(); Set<Integer> seen = new HashSet<>();
        for (Entity e : other.level().getEntities(other, new AABB(other.center(), other.center()).inflate(28, 16, 28), e -> !(e instanceof PortalEntity) && !e.isSpectator() && !e.isInvisible())) {
            if (list.size() >= 40) break; seen.add(e.getId()); Integer t = dataSent.get(e.getId()); boolean full = t == null || age - t > 30; List<SynchedEntityData.DataValue<?>> d = null; if (full) { d = e.getEntityData().getNonDefaultValues(); if (d == null) d = List.of(); dataSent.put(e.getId(), age); }
            list.add(new Mensajes.Ser(e.getId(), BuiltInRegistries.ENTITY_TYPE.getId(e.getType()), e.getX(), e.getY(), e.getZ(), e.getYRot(), e.getYHeadRot(), e.getXRot(), d));
        }
        dataSent.keySet().retainAll(seen); for (ServerPlayer p : who) Portales.toClient.accept(p, new Mensajes.Seres(getId(), list));
    }
}
