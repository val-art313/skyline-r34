package agujero;

import agujero.nucleo.Fases;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Lleva el evento de punta a punta: cuando toca, que pasa mientras dura, y el despertar. */
public final class Sueno {
    /** Dias entre un evento y el siguiente, mas unos pocos al azar. */ public static final int CADA = 67, MAS = 5; private static final net.minecraft.resources.Identifier LIVIANO = Agujero.id("liviano"), BLANDO = Agujero.id("blando");
    private static MinecraftServer abierto; private static final Set<Entity> livianos = new HashSet<>();
    private Sueno() { }

    public static void cerrar() { abierto = null; livianos.clear(); Diario.cerrar(); Premios.cerrar(); }
    private static long reloj(ServerLevel n) { return n.getOverworldClockTime(); }
    private static void reloj(ServerLevel n, long t) { n.clockManager().setTotalTicks(n.registryAccess().getOrThrow(WorldClocks.OVERWORLD), t); }
    private static void orden(MinecraftServer s, String c) { s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), c); }
    private static void avisar(ServerLevel n, int que, int v) { for (ServerPlayer p : n.players()) Agujero.alCliente.accept(p, new Aviso(que, v)); }
    public static long elegir(long dia, RandomSource r) { return dia + CADA + 1 + r.nextInt(MAS); }

    public static void tick(MinecraftServer s) {
        ServerLevel n = s.overworld(); if (n == null) return; Estado e = Estado.de(s); if (abierto != s) { cerrar(); abierto = s; if (e.sueno()) Diario.abrir(e); }
        long t = reloj(n), dia = Math.floorDiv(t, 24000L), h = Math.floorMod(t, 24000L);
        if (e.proximo < 0) { e.proximo = dia + 2 + n.getRandom().nextInt(5); e.setDirty(); } else if (e.proximo - dia > CADA + MAS + 2) { e.proximo = elegir(dia, n.getRandom()); e.setDirty(); } // el mundo volvio atras en el tiempo
        if (e.sueno()) soniar(s, n, e); else if (e.levanta >= 0) levantar(n, e); else {
            if (e.premios >= 0) { if (--e.premios < 0) Premios.repartir(n, e); e.setDirty(); }
            if (!e.duermen.isEmpty()) for (ServerPlayer p : List.copyOf(s.getPlayerList().getPlayers())) if (e.duermen.containsKey(p.getUUID())) { despertar(n, e, p); e.levanta = 50; } // se habia ido en la mitad
            if (e.premios < 0 && e.levanta < 0 && dia >= e.proximo && h >= 1500 && h <= 3500 && n.players().stream().anyMatch(p -> p.isAlive() && !p.isSpectator())) empezar(s);
        }
        Premios.tick(n, e); Poder.tick(s);
    }

    public static boolean empezar(MinecraftServer s) {
        ServerLevel n = s.overworld(); Estado e = Estado.de(s); if (e.sueno() || e.levanta >= 0) return false; e.hora = 0; e.dia = Math.floorDiv(reloj(n), 24000L); e.pulso = Fases.ABRE + 420; e.veces++; e.bloques.clear(); e.seres.clear(); e.duermen.clear(); e.setDirty(); orden(s, "weather clear 20000"); for (ServerPlayer p : n.players()) entra(e, p); Diario.abrir(e); return true;
    }
    /** Para probarlo: salta a otra parte del evento. */
    public static void saltar(MinecraftServer s, int hora) { Estado e = Estado.de(s); if (!e.sueno()) empezar(s); e.hora = Math.clamp(hora, 0, Fases.FIN - 1); e.pulso = Math.max(Fases.ABRE, e.hora) + 420; e.setDirty(); avisar(s.overworld(), Aviso.HORA, e.hora); }
    private static void entra(Estado e, ServerPlayer p) { if (p.isAlive() && !e.duermen.containsKey(p.getUUID())) { e.duermen.put(p.getUUID(), Foto.sacar(p)); e.setDirty(); } }

    private static void soniar(MinecraftServer s, ServerLevel n, Estado e) {
        if (n.players().isEmpty()) return; e.hora++; e.setDirty(); int t = e.hora; float f = Fases.fuerza(t); RandomSource r = n.getRandom();
        for (ServerPlayer p : n.players()) entra(e, p); if (t % 20 == 1) avisar(n, Aviso.HORA, t);
        if (f > 0) { if (t % 10 == 0) aliviar(n, f); empujar(n, e, t); if (t > Fases.ABRE + 80 && t % 110 == 0 && t < Fases.TRAGA - 100) traer(n, r, f > .85F && r.nextBoolean() ? 2 : 1); }
        if (t >= Fases.FIN) despertarTodos(n, e);
    }
    /** Cada vez se pesa menos. */
    private static void aliviar(ServerLevel n, float f) {
        List<LivingEntity> q = new ArrayList<>(n.players()); for (ServerPlayer p : n.players()) for (LivingEntity v : n.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48))) if (!(v instanceof Player) && !(v instanceof DelSueno)) q.add(v);
        for (LivingEntity v : q) { var g = v.getAttribute(Attributes.GRAVITY); var c = v.getAttribute(Attributes.SAFE_FALL_DISTANCE); if (g != null) g.addOrUpdateTransientModifier(new AttributeModifier(LIVIANO, -.5 * f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); if (c != null) c.addOrUpdateTransientModifier(new AttributeModifier(BLANDO, 14, AttributeModifier.Operation.ADD_VALUE)); livianos.add(v); }
    }
    private static void pesar(ServerLevel n) { livianos.addAll(n.getServer().getPlayerList().getPlayers()); for (Entity x : livianos) if (x instanceof LivingEntity v) { var g = v.getAttribute(Attributes.GRAVITY); var c = v.getAttribute(Attributes.SAFE_FALL_DISTANCE); if (g != null) g.removeModifier(LIVIANO); if (c != null) c.removeModifier(BLANDO); } livianos.clear(); }

    /** Hacia donde esta el agujero. */
    public static Vec3 rumbo(ServerLevel n) { double a = Math.toRadians(n.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE)); return new Vec3(-Math.sin(a), Math.max(.2, Math.cos(a)), 0).normalize(); }
    /** Se salva el que esta bajo techo o agachado. */
    public static boolean expuesto(Entity e) { return !Poder.anclado(e) && e.level().canSeeSky(BlockPos.containing(e.getX(), e.getBoundingBox().maxY, e.getZ())) && !(e instanceof Player p && (p.isShiftKeyDown() || p.isSpectator() || p.isCreative() && p.getAbilities().flying)); }
    private static void empujar(ServerLevel n, Estado e, int t) {
        if (e.pulso < 0 || t >= Fases.TRAGA) return; if (t == e.pulso - 60) avisar(n, Aviso.OJO, 60); if (t < e.pulso) return; e.pulso = t + 440 + n.getRandom().nextInt(260); avisar(n, Aviso.PULSO, 0); Vec3 d = rumbo(n); Set<Entity> q = new HashSet<>(); for (ServerPlayer p : n.players()) { q.add(p); q.addAll(n.getEntities(p, p.getBoundingBox().inflate(40, 30, 40), v -> v instanceof LivingEntity || v instanceof ItemEntity)); }
        for (Entity v : q) { if (v instanceof DelSueno || v.isPassenger() || !expuesto(v)) continue; v.setDeltaMovement(v.getDeltaMovement().multiply(.4, 0, .4).add(d.x * .42, .82, d.z * .42)); v.setOnGround(false); v.resetFallDistance(); v.syncVelocity = true; if (v instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p)); }
    }
    /** Cuantos puede haber cerca de cada jugador. */ public static final int MAXIMO = 9;
    private static net.minecraft.world.entity.Mob elegir(ServerLevel n, RandomSource r, int vuelan) { int q = r.nextInt(100); String m = q < 25 ? null : q < 52 ? "cuchillas" : q < 78 || vuelan >= 3 ? "tejedora" : "aullador"; return m == null ? new Devorado(Agujero.devorado.get(), n) : Agujero.nuevo(m, n); }
    private static void traer(ServerLevel n, RandomSource r, int cuantos) {
        if (n.getDifficulty() == Difficulty.PEACEFUL) return; for (ServerPlayer p : n.players()) { if (p.isSpectator()) continue; for (int c = 0; c < cuantos; c++) { var cerca = n.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(48), m -> m instanceof DelSueno); if (cerca.size() >= MAXIMO) break; var d = elegir(n, r, (int) cerca.stream().filter(m -> m instanceof Aullador).count()); if (d == null) continue;
            for (int i = 0; i < 14; i++) { double a = r.nextDouble() * Math.PI * 2, k = 13 + r.nextInt(13); int x = (int) Math.floor(p.getX() + Math.cos(a) * k), z = (int) Math.floor(p.getZ() + Math.sin(a) * k); if (!n.hasChunkAt(x, z)) continue; BlockPos b = new BlockPos(x, n.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z); if (Math.abs(b.getY() - p.getY()) > 14 || !(d instanceof Aullador) && !n.getFluidState(b.below()).isEmpty()) continue; d.snapTo(x + .5, b.getY() + (d instanceof Aullador ? 12 : 0), z + .5, r.nextFloat() * 360, 0); if (!n.noCollision(d)) continue; n.addFreshEntity(d); n.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, d.getX(), d.getY() + 1, d.getZ(), 40, .4, .9, .4, .1); break; } } }
    }

    /** Morirse adentro del suenio no es morirse. Devuelve true si no hay que morir. */
    public static boolean muere(ServerPlayer p) {
        ServerLevel n = p.level().getServer().overworld(); Estado e = Estado.de(p.level().getServer()); if (!e.sueno() || !e.duermen.containsKey(p.getUUID())) return false; p.setHealth(p.getMaxHealth()); p.removeAllEffects(); p.clearFire(); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
        boolean solo = n.players().stream().noneMatch(o -> o != p && !o.isSpectator()); if (solo) e.hora = Fases.FIN - 1; else { CompoundTag t = e.duermen.get(p.getUUID()); p.teleportTo(n, t.getDoubleOr("x", 0), t.getDoubleOr("y", 80), t.getDoubleOr("z", 0), Set.of(), p.getYRot(), 0, true); } e.setDirty(); return true;
    }

    // ---- despertar
    private static void despertarTodos(ServerLevel n, Estado e) {
        e.hora = -1; e.levanta = 50; e.proximo = elegir(e.dia, n.getRandom()); pesar(n); Diario.volver(n, e); Diario.cerrar(); reloj(n, e.dia > 0 ? e.dia * 24000 - 1000 : 23000); e.centro = null;
        for (ServerPlayer p : List.copyOf(n.getServer().getPlayerList().getPlayers())) { if (!e.duermen.containsKey(p.getUUID())) continue; despertar(n, e, p); if (e.centro == null) e.centro = p.blockPosition(); } if (e.centro == null) e.centro = n.getRespawnData().pos(); e.setDirty();
    }
    private static void despertar(ServerLevel n, Estado e, ServerPlayer p) {
        CompoundTag t = e.duermen.remove(p.getUUID()); e.setDirty(); if (t == null) return; if (p.isPassenger()) p.stopRiding(); p.setDeltaMovement(Vec3.ZERO); Foto.poner(p, t); Agujero.alCliente.accept(p, new Aviso(Aviso.HORA, -1)); Agujero.alCliente.accept(p, new Aviso(Aviso.DESPIERTA, 0)); BlockPos c = Foto.cama(p);
        if (c == null) { p.teleportTo(n, t.getDoubleOr("x", 0), t.getDoubleOr("y", 80), t.getDoubleOr("z", 0), Set.of(), t.getFloatOr("g", 0), 0, true); return; }
        p.teleportTo(n, c.getX() + .5, c.getY() + .6, c.getZ() + .5, Set.of(), p.getYRot(), 0, true); p.startSleeping(c);
    }
    private static void levantar(ServerLevel n, Estado e) {
        e.setDirty(); if (--e.levanta >= 0) return; for (ServerPlayer p : n.players()) if (p.isSleeping()) p.stopSleepInBed(true, false); long d = Math.floorDiv(reloj(n), 24000L); if (Math.floorMod(reloj(n), 24000L) > 12500) reloj(n, (d + 1) * 24000); n.updateSleepingPlayerList(); if (e.centro != null && e.premios < 0 && e.hora < 0 && !e.centro.equals(BlockPos.ZERO)) e.premios = 130;
    }
    public static Set<UUID> durmiendo(MinecraftServer s) { return Estado.de(s).duermen.keySet(); }
    /** El que esta soniando no puede irse por un portal. */
    public static boolean atrapado(Entity e) { return e.level() instanceof ServerLevel n && n.dimension() == Level.OVERWORLD && Diario.anota(n); }
}
