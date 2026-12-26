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
 * Un portal. La posicion de la entidad es el punto mas bajo del portal; el centro esta CENTER bloques mas arriba.
 * Ejes: n (yaw) es el frente, r la derecha. Lo que entra por el frente de uno sale por el frente del otro.
 */
public class PortalEntity extends Entity {
    public static final double RADIUS = 1.6, CENTER = 1.42, WALL_GAP = .5;
    /** Ticks que tarda en abrirse del centro hacia afuera, y en cerrarse. */ public static final int OPEN = 26, CLOSE = 12;
    private static final EntityDataAccessor<Boolean> LINKED = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.BOOLEAN), CLOSING = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.BOOLEAN);
    private static final Set<PortalEntity> ALL = new HashSet<>();

    /** Lo que hace el portal del lado del cliente. */ public interface Client { void tick(PortalEntity p); }
    public static Client client;

    private UUID owner; private PortalEntity other; private int linkedAge, closing = -1; private final Map<Integer, Vec3> last = new HashMap<>();
    private Foto foto; private byte[] image; private int version, wait; private final Map<UUID, Integer> sent = new HashMap<>(); private final Map<Integer, Integer> dataSent = new HashMap<>();
    // solo cliente: avance de las animaciones
    public int age, open, shut; public float ringO, ring, holeO, hole;

    public PortalEntity(EntityType<? extends PortalEntity> type, Level level) { super(type, level); noPhysics = true; }

    public void setup(ServerPlayer p, double x, double y, double z, float yaw) { owner = p.getUUID(); snapTo(x, y, z, yaw, 0); ALL.add(this); }
    public static void link(PortalEntity a, PortalEntity b) { a.other = b; b.other = a; a.entityData.set(LINKED, true); b.entityData.set(LINKED, true); }
    public boolean linked() { return entityData.get(LINKED); }
    public boolean closing() { return entityData.get(CLOSING); }
    public PortalEntity other() { return other; }
    public Vec3 center() { return position().add(0, CENTER, 0); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(LINKED, false); b.define(CLOSING, false); }
    @Override protected void readAdditionalSaveData(ValueInput in) { }
    @Override protected void addAdditionalSaveData(ValueOutput out) { }
    @Override public boolean hurtServer(ServerLevel l, DamageSource s, float a) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }

    // ------------------------------------------------------------------ geometria
    /** Punto del mundo a ejes del portal: x derecha, y arriba, z hacia el frente. */
    public static Vec3 toLocal(Vec3 p, double cx, double cy, double cz, float yaw) { double a = Math.toRadians(yaw), s = Math.sin(a), c = Math.cos(a), x = p.x - cx, z = p.z - cz; return new Vec3(x * c + z * s, p.y - cy, -x * s + z * c); }
    public static Vec3 dirToWorld(Vec3 v, float yaw) { double a = Math.toRadians(yaw), s = Math.sin(a), c = Math.cos(a); return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c); }
    public Vec3 local(Vec3 p) { return toLocal(p, getX(), getY() + CENTER, getZ(), getYRot()); }

    // ------------------------------------------------------------------ tick
    @Override public void tick() {
        xo = getX(); yo = getY(); zo = getZ(); yRotO = getYRot();
        if (level().isClientSide()) { animate(); if (client != null) client.tick(this); return; }
        ServerLevel level = (ServerLevel) level(); age++; ALL.add(this);
        if (closing >= 0) { if (closing-- == 0) discard(); return; }
        if (age % 40 == 1) level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(blockPosition()), 4);
        ServerPlayer p = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner); if (p == null || other != null && other.isRemoved()) { close(); return; }
        scan(level);
        if (other != null && ++linkedAge > OPEN / 2) cross(level);
        if (other != null) { send(level); if (age % 2 == 0) sendBeings(level); }
    }
    private void animate() {
        age++; ringO = ring; holeO = hole; if (closing()) shut++; else { if (open < 9999) open++; }
        float k = closing() ? 1 - ease(shut / (float) CLOSE) : 1; ring = ease(open / (float) OPEN) * k; if (linked() && !closing()) hole = Math.min(1, hole + 1F / OPEN); else if (closing()) hole *= k;
    }
    /** Arranca rapido desde el centro y frena al llegar al borde, con un leve rebote. */
    public static float ease(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = 1 - t, c = 1.1F; return 1 - (c + 1) * u * u * u + c * u * u; }

    // ------------------------------------------------------------------ cruzar
    private void cross(ServerLevel level) {
        if (other == null || other.closing >= 0) return; Map<Integer, Vec3> now = new HashMap<>();
        for (Entity e : level.getEntities(this, getBoundingBox().inflate(3), e -> !(e instanceof PortalEntity) && !e.isSpectator() && !e.isPassenger() && e.isAlive())) {
            Vec3 half = new Vec3(0, e.getBbHeight() * .5, 0), b = local(e.position().add(half)), a = last.get(e.getId()); if (a == null) a = local(new Vec3(e.xo, e.yo, e.zo).add(half));
            now.put(e.getId(), b); if (a.z == 0 || a.z > 0 == b.z > 0 || a.distanceToSqr(b) > 900) continue;
            double t = a.z / (a.z - b.z), x = a.x + (b.x - a.x) * t, y = a.y + (b.y - a.y) * t; if (Math.abs(x) > RADIUS - .1 || Math.abs(y) > RADIUS) continue;
            now.remove(e.getId()); send(e, b);
        }
        last.clear(); last.putAll(now);
    }
    /** Pasa a la entidad al otro portal conservando velocidad y direccion. */
    private void send(Entity e, Vec3 at) {
        ServerLevel to = (ServerLevel) other.level(); float turn = other.getYRot() - getYRot() + 180; Vec3 v = e instanceof ServerPlayer p ? p.getKnownMovement() : e.getDeltaMovement();
        double feet = other.getY() + (e.getY() - getY()), h = e.getBbHeight(); Vec3 out = null; boolean flip = false;
        search: for (int side = 0; side < 2; side++) for (double push = Math.max(.06, Math.abs(at.z)); push < 1.3; push += .3) for (double up = 0; up <= 1.6; up += .2) {
            double z = (at.z > 0 ? -push : push) * (side == 0 ? 1 : -1); Vec3 w = dirToWorld(new Vec3(-at.x, 0, z), other.getYRot()).add(other.getX(), feet + up, other.getZ()); double r = e.getBbWidth() * .5;
            if (to.noCollision(e, new AABB(w.x - r, w.y + .001, w.z - r, w.x + r, w.y + h, w.z + r))) { out = w; flip = side == 1; break search; }
        }
        if (out == null) out = dirToWorld(new Vec3(0, 0, .7), other.getYRot()).add(other.getX(), other.getY() + .05, other.getZ()); if (flip) turn += 180;
        Vec3 nv = v.yRot((float) -Math.toRadians(turn)); float yaw = e.getYRot() + turn, pitch = e.getXRot(); Vec3 mark = other.local(out.add(0, h * .5, 0));
        to.playSound(null, other.getX(), other.getY() + CENTER, other.getZ(), Portales.sound("cruzar"), SoundSource.PLAYERS, .8F, .95F + random.nextFloat() * .1F); level().playSound(null, getX(), getY() + CENTER, getZ(), Portales.sound("cruzar"), SoundSource.PLAYERS, .8F, .95F + random.nextFloat() * .1F);
        Entity r = e.teleport(new TeleportTransition(to, out, nv, yaw, pitch, TeleportTransition.DO_NOTHING)); if (r == null) return;
        r.resetFallDistance(); r.needsSync = true; other.last.put(r.getId(), mark); if (r instanceof ServerPlayer p) Portales.toClient.accept(p, new Mensajes.Cruce());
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
        if (foto == null) { if (wait-- > 0) return; foto = new Foto(level, center(), getYRot()); }
        byte[] r = foto.work(image == null ? 3 : 1); if (r != null) { if (!java.util.Arrays.equals(r, image)) { image = r; version++; } foto = null; wait = 50; } else if (foto.failed()) { foto = null; wait = 40; }
    }
    /** Manda a los jugadores que estan cerca de este portal la foto del otro. */
    private void send(ServerLevel level) {
        if (other.image == null || age % 4 != 0) return;
        for (ServerPlayer p : level.players()) { if (p.distanceToSqr(this) > 128 * 128) { sent.remove(p.getUUID()); continue; } Integer v = sent.get(p.getUUID()); if (v != null && v == other.version) continue;
            sent.put(p.getUUID(), other.version); Portales.toClient.accept(p, new Mensajes.Vista(getId(), other.getX(), other.getY() + CENTER, other.getZ(), other.getYRot(), other.image)); }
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
