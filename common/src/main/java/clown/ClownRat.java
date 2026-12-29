package clown;

import clown.core.Rata;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El stand. Sale de su caja, flota atras del jugador, pelea con la espada de juguete y despues se vuelve a meter. */
public class ClownRat extends Suelta {
    /** El danio de una espada de diamante. */ public static final float DANIO = 7; public static final double VE = 12, LARGO = 32;
    public static final int SALIENDO = 0, LISTO = 1, ENTRANDO = 2;
    private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(ClownRat.class, EntityDataSerializers.INT), GOLPES = SynchedEntityData.defineId(ClownRat.class, EntityDataSerializers.INT);
    private int t, golpe, cuenta; private LivingEntity blanco; private Vec3 vel = Vec3.ZERO, meta, suave, pAntes; private boolean propio;
    /** Cliente. */ public int fase = -1, faseT, tira = -1, cual, visto; public float giro, giroO, va, vaO, lado, ladoO, mira, miraO, arriba, arribaO;
    public ClownRat(EntityType<? extends ClownRat> e, Level l) { super(e, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(FASE, SALIENDO); b.define(GOLPES, 0); }
    @Override public int tarda() { return Rata.ENTRA; }
    public int fase() { return entityData.get(FASE); } public int golpes() { return cuenta; } public LivingEntity blanco() { return blanco; }
    /** Se vuelve a su caja, que se arma en el piso. */
    @Override public void salir() { if (sale()) return; super.salir(); if (level().isClientSide()) return; double y = Piso.bajo(level(), getX(), getY() + .5, getZ(), 8); if (!Double.isNaN(y)) setPos(getX(), y, getZ()); entityData.set(FASE, ENTRANDO); t = 0; vel = Vec3.ZERO; blanco = null; }

    @Override public void tick() {
        super.tick(); if (isRemoved()) return; if (level().isClientSide()) { cliente(); return; } if (!(level() instanceof ServerLevel n)) return; Player p = duenio(); if (p == null) return; t++;
        switch (fase()) {
            case SALIENDO -> { switch (t) { case 1 -> Stand.suena(this, "arma", .8F, 1.25F); case 22 -> Stand.suena(this, "resorte", .9F, 1); case 28 -> Stand.suena(this, "fuerza", .55F, 1.35F); case 37 -> Stand.suena(this, "resorte", .9F, 1.35F); case 40 -> romper(n); default -> { } } if (t >= Rata.SALE) { entityData.set(FASE, LISTO); t = 0; } }
            case ENTRANDO -> { switch (t) { case 2 -> Stand.suena(this, "arma", .8F, 1.35F); case 5 -> Stand.suena(this, "resorte", .6F, 1.5F); case 19 -> Stand.suena(this, "fuerza", .8F, 1); case 42 -> Stand.suena(this, "fuerza", .7F, 1.2F); case 55 -> Stand.suena(this, "resorte", .8F, .8F); case 66 -> romper(n); default -> { } } }
            default -> pelear(n, p);
        }
    }
    private void romper(ServerLevel n) { Stand.suena(this, "rompe", .8F, 1.15F); n.sendParticles(ParticleTypes.POOF, getX(), getY() + .3, getZ(), 4, .5, .1, .5, .01); }

    private void pelear(ServerLevel n, Player p) {
        if (distanceToSqr(p) > LARGO * LARGO) { setPos(p.getX(), p.getY() + .3, p.getZ()); vel = Vec3.ZERO; }
        if (golpe == 0 && t % 4 == 0 || blanco != null && !vale(blanco, p)) blanco = elegir(n, p, this);
        Vec3 q; float g; boolean cerca = false;
        if (blanco != null) {
            Vec3 b = blanco.position(), d = position().subtract(b).multiply(1, 0, 1); if (d.lengthSqr() < .01) d = p.position().subtract(b).multiply(1, 0, 1); d = d.lengthSqr() < .01 ? new Vec3(1, 0, 0) : d.normalize(); double r = blanco.getBbWidth() / 2 + 1.15; q = b.add(d.scale(r)).add(0, Math.max(0, blanco.getBbHeight() * .5 - .9) + .1, 0); g = yaw(b.subtract(position())); cerca = position().distanceTo(q) < 1.0;
        } else {
            double a = Math.toRadians(p.yBodyRot); boolean caja = Stand.adentro(p); double at = caja ? 2.3 : .95, co = caja ? 1.6 : .95; q = p.position().add(Math.sin(a) * at - Math.cos(a) * co, caja ? .1 : .42, -Math.cos(a) * at - Math.sin(a) * co); g = p.getYRot();
            Vec3 m = pAntes == null ? Vec3.ZERO : p.position().subtract(pAntes); if (m.lengthSqr() < 4) q = q.add(m.scale(3.2)); // se adelanta a donde va el jugador
        }
        pAntes = p.position();
        // llega rapido y frena suave
        Vec3 f = q.subtract(position()); double l = f.length(), max = blanco != null ? 1.15 : Math.max(.9, l * .35); Vec3 v = f.scale(blanco != null ? .42 : .26); if (v.length() > max) v = v.normalize().scale(max); vel = vel.lerp(v, .6); Vec3 s = position().add(vel); setPos(s.x, s.y, s.z); setYRot(getYRot() + Math.clamp(Mth.wrapDegrees(g - getYRot()), -38, 38)); setXRot(blanco == null ? p.getXRot() * .5F : 0);
        if (golpe > 0) { if (golpe == Rata.PEGA) pegar(n, p); if (++golpe > Rata.GOLPE) golpe = 0; }
        if (golpe == 0 && cerca) { int c = cuenta % 7 == 6 ? 3 : cuenta % 3; cuenta++; entityData.set(GOLPES, cuenta * 4 + c); golpe = 1; }
    }
    private void pegar(ServerLevel n, Player p) {
        Stand.suena(this, "globo", .75F, .9F + random.nextFloat() * .3F); if (blanco == null) return; boolean trompo = (entityData.get(GOLPES) & 3) == 3;
        if (trompo) { for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.9, .6, 1.9), e -> e == blanco || enemigo(e, p))) lastimar(n, p, e); n.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + .9, getZ(), 3, .9, .1, .9, 0); }
        else if (blanco.isAlive() && getBoundingBox().inflate(1.3).intersects(blanco.getBoundingBox())) { lastimar(n, p, blanco); Vec3 c = position().lerp(blanco.position(), .6); n.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y + .9, c.z, 1, 0, 0, 0, 0); }
    }
    private void lastimar(ServerLevel n, Player p, LivingEntity e) { if (e.hurtServer(n, damageSources().playerAttack(p), DANIO)) n.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * .6, e.getZ(), 7, .25, .25, .25, .25); }

    // ------------------------------------------------------------------------------------------------ a quien ayuda
    private static final Set<String> JEFES = Set.of("minecraft:wither", "minecraft:ender_dragon", "minecraft:warden");
    static boolean jefe(Entity e) { return JEFES.contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString()); }
    /** Un mob que ataca: los que son neutrales cuentan solo si estan enojados con el jugador. */
    static boolean enemigo(LivingEntity e, Player p) { if (!(e instanceof Mob m) || !m.isAlive() || m instanceof TamableAnimal a && a.isTame()) return false; if (m.getTarget() == p) return true; return m instanceof Enemy && !(m instanceof NeutralMob); }
    private static boolean vale(LivingEntity e, Player p) { return e.isAlive() && !e.isRemoved() && e.level() == p.level() && e.distanceToSqr(p) < 24 * 24 && !Trampa.atrapado(e); }
    /** Primero lo que el jugador golpea, despues lo que lo golpea, despues lo mas cercano que se ve. */
    static LivingEntity elegir(ServerLevel n, Player p, Entity yo) {
        LivingEntity u = p.getLastHurtMob(); if (u instanceof Mob && !(u instanceof TamableAnimal t && t.isTame()) && p.tickCount - p.getLastHurtMobTimestamp() < 160 && vale(u, p)) return u; LivingEntity a = p.getLastHurtByMob(); if (a instanceof Mob && p.tickCount - p.getLastHurtByMobTimestamp() < 160 && vale(a, p)) return a;
        LivingEntity m = null; double d = 1e9; for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(VE, VE * .6, VE), o -> enemigo(o, p) && vale(o, p))) { if (o.getTarget() != p && !p.hasLineOfSight(o) && !o.hasLineOfSight(p)) continue; double k = o.distanceToSqr(yo) - (o.getTarget() == p ? 40 : 0); if (k < d) { d = k; m = o; } } return m;
    }
    private static float yaw(Vec3 d) { return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }

    // ------------------------------------------------------------------------------------------------ cliente
    private void cliente() {
        int f = fase(); if (f != fase) { faseT = 0; fase = f; tira = -1; } else faseT++; if (suave == null) { suave = position(); if (meta == null) meta = suave; giro = giroO = getYRot(); visto = entityData.get(GOLPES); }
        Vec3 a = suave; suave = suave.distanceToSqr(meta) > 400 ? meta : suave.lerp(meta, .55); propio = true; setPos(suave.x, suave.y, suave.z); setOldPosAndRot(a, yRotO, xRotO); propio = false;
        giroO = giro; giro += Mth.wrapDegrees(getYRot() - giro) * .5F; double g = Math.toRadians(giro), dx = suave.x - a.x, dz = suave.z - a.z; vaO = va; ladoO = lado; float ad = (float) (-Math.sin(g) * dx + Math.cos(g) * dz), co = (float) (Math.cos(g) * dx + Math.sin(g) * dz); va += (Math.clamp(ad * 2.4F, -.5F, 1) - va) * .3F; lado += (Math.clamp(co * 2.4F, -1, 1) - lado) * .3F; arribaO = arriba; arriba += (getXRot() - arriba) * .4F;
        int q = entityData.get(GOLPES); if (q != visto) { visto = q; cual = q & 3; tira = 0; } else if (tira >= 0 && ++tira > Rata.GOLPE) tira = -1;
    }
    /** Lo que manda el servidor queda como meta y el dibujo llega de a poco: asi no salta. */
    @Override public void setPos(double x, double y, double z) { if (level() != null && level().isClientSide() && suave != null && !propio) meta = new Vec3(x, y, z); else super.setPos(x, y, z); }
}
