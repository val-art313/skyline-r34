package portales.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import portales.Foto;
import portales.Mensajes;

/** Todo lo que el cliente sabe del otro lado de un portal. */
public final class Lado {
    Mensajes.Vista view; Foto.Abierta photo; Malla mesh; int unused; private CompletableFuture<Listo> job; private Mensajes.Vista next;
    final Map<Integer, Doble> beings = new HashMap<>(); final Set<Integer> known = new HashSet<>(); private static final Set<EntityType<?>> BROKEN = new HashSet<>();
    // memoria para dibujar, se reutiliza en cada cuadro
    final Lote back = new Lote(), solid = new Lote(), clear = new Lote(), haze = new Lote(), skin = new Lote(), spark = new Lote(); final Map<RenderType, Lote> models = new HashMap<>(); long[] order = new long[1024];

    java.util.List<net.minecraft.world.level.block.entity.BlockEntity> boxes = new java.util.ArrayList<>();
    private record Listo(Mensajes.Vista v, Foto.Abierta f, Malla m) { }
    /** Un doble de un ser que esta lejos: solo existe para dibujarlo. */
    static final class Doble { Entity e; boolean real; double tx, ty, tz; float yaw, head, pitch; int silent; }

    void accept(Mensajes.Vista v) { next = v; }
    void tick(ClientLevel level) {
        if (job != null && job.isDone()) { try { Listo l = job.join(); view = l.v; photo = l.f; mesh = l.m; boxes = l.m.boxes(level); } catch (RuntimeException e) { org.slf4j.LoggerFactory.getLogger("Portales Arcanos").error("No se pudo armar la vista del portal", e); } job = null; }
        if (job == null && next != null) { Mensajes.Vista v = next; next = null; job = CompletableFuture.supplyAsync(() -> { Foto.Abierta f = new Foto.Abierta(v.data()); return new Listo(v, f, Malla.build(f, v, level)); }, Util.backgroundExecutor()); }
        for (Doble d : beings.values()) { if (d.real || d.e == null) continue; Entity e = d.e; e.tickCount++; e.setOldPosAndRot(); double dx = (d.tx - e.getX()) * .5, dy = (d.ty - e.getY()) * .5, dz = (d.tz - e.getZ()) * .5; e.setPos(e.getX() + dx, e.getY() + dy, e.getZ() + dz); e.setYRot(e.getYRot() + Mth.wrapDegrees(d.yaw - e.getYRot()) * .5F); e.setXRot(e.getXRot() + (d.pitch - e.getXRot()) * .5F);
            if (e instanceof LivingEntity l) { l.yBodyRotO = l.yBodyRot; l.yHeadRotO = l.yHeadRot; l.yHeadRot += Mth.wrapDegrees(d.head - l.yHeadRot) * .5F; l.yBodyRot += Mth.wrapDegrees(d.yaw - l.yBodyRot) * .5F; l.walkAnimation.update((float) Math.min(1, Math.sqrt(dx * dx + dz * dz) * 4), .4F, 1); } }
    }
    void accept(Mensajes.Seres m, ClientLevel level) {
        Set<Integer> now = new HashSet<>();
        for (Mensajes.Ser s : m.list()) { now.add(s.id()); Entity here = level.getEntity(s.id()); EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.byId(s.kind()); Doble d = beings.computeIfAbsent(s.id(), k -> new Doble());
            if (here != null && here.getType() == type && here.distanceToSqr(s.x(), s.y(), s.z()) < 64) { d.e = here; d.real = true; continue; }
            if (BROKEN.contains(type)) continue;
            if (d.e == null || d.real || d.e.getType() != type) { d.real = false; d.e = null; if (s.data() == null || type == net.minecraft.world.entity.EntityTypes.PLAYER) continue; try { d.e = type.create(level, EntitySpawnReason.LOAD); } catch (RuntimeException ex) { BROKEN.add(type); } if (d.e == null) continue; d.e.setId(-1000000 - s.id()); d.e.snapTo(s.x(), s.y(), s.z(), s.yaw(), s.pitch()); d.e.setOldPosAndRot(); if (d.e instanceof LivingEntity l) { l.yBodyRot = l.yBodyRotO = s.yaw(); l.yHeadRot = l.yHeadRotO = s.head(); } }
            if (s.data() != null) try { d.e.getEntityData().assignValues(s.data()); } catch (RuntimeException ex) { BROKEN.add(type); d.e = null; continue; }
            d.tx = s.x(); d.ty = s.y(); d.tz = s.z(); d.yaw = s.yaw(); d.head = s.head(); d.pitch = s.pitch(); }
        beings.keySet().retainAll(now);
    }
    static void broken(Entity e, Throwable t) { if (BROKEN.add(e.getType())) org.slf4j.LoggerFactory.getLogger("Portales Arcanos").warn("Este ser no se puede dibujar a traves del portal: {} ({})", e.getType(), t.toString()); }
    static boolean ok(Entity e) { return !BROKEN.contains(e.getType()); }
}
