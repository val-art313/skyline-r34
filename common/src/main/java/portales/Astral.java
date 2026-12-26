package portales;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un jugador fuera de su cuerpo: vuela en modo espectador, pone los dos portales y vuelve. */
public final class Astral {
    private static final Map<UUID, Astral> ACTIVE = new HashMap<>();
    private static final String TAG = "portales_astral;";
    private static final double REACH = 160;

    private final ServerPlayer player; private final Cuerpo body; private final GameType mode; private final float yaw, pitch;
    private PortalEntity first, second; private int age, back = -1, hitFlash; private boolean over; private float lastHealth;

    private Astral(ServerPlayer p, Cuerpo b, GameType m) { player = p; body = b; mode = m; yaw = p.getYRot(); pitch = p.getXRot(); }

    public static Astral of(ServerPlayer p) { return ACTIVE.get(p.getUUID()); }
    public boolean active() { return !over; }
    public Cuerpo body() { return body; }
    /** Hay algun cuerpo cerca: los monstruos no desaparecen aunque el jugador este volando lejos. */
    public static boolean near(Entity e) { for (Astral a : ACTIVE.values()) if (a.body.level() == e.level() && a.body.distanceToSqr(e) < 48 * 48) return true; return false; }

    public static boolean start(ServerPlayer p) {
        if (p.isSpectator() || !p.isAlive() || ACTIVE.containsKey(p.getUUID())) return false;
        if (p.isPassenger()) p.stopRiding();
        GameType mode = p.gameMode(); ServerLevel level = p.level(); Vec3 at = p.position();
        Cuerpo b = new Cuerpo(Portales.body.get(), level); b.setOwner(p.getUUID()); b.snapTo(at.x, at.y, at.z, p.getYRot(), 0); b.setYHeadRot(p.getYRot()); b.setYBodyRot(p.getYRot());
        for (EquipmentSlot s : EquipmentSlot.values()) if (s != EquipmentSlot.MAINHAND && s != EquipmentSlot.OFFHAND && b.canUseSlot(s)) { ItemStack i = p.getItemBySlot(s); if (!i.isEmpty()) b.setItemSlot(s, i.copy()); }
        b.getAttribute(Attributes.MAX_HEALTH).setBaseValue(p.getMaxHealth()); b.setHealth(p.getHealth()); b.safe = mode == GameType.CREATIVE;
        b.setCustomName(p.getName());
        Astral a = new Astral(p, b, mode); b.session = a; a.lastHealth = p.getHealth();
        // por si el juego se cierra en el medio: con esta marca se lo devuelve al cuerpo al entrar de nuevo
        String tag = TAG + mode.getName() + ";" + level.dimension().identifier() + ";" + at.x + ";" + at.y + ";" + at.z;
        p.addTag(tag); if (!p.setGameMode(GameType.SPECTATOR)) { p.removeTag(tag); return false; }
        level.addFreshEntity(b); ACTIVE.put(p.getUUID(), a);
        Vec3 eye = p.getEyePosition(), dir = Vec3.directionFromRotation(0, p.getYRot()), ghost = eye.subtract(dir.scale(2.6)).add(0, .9, 0);
        if (level.clip(new ClipContext(eye, ghost, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) p.teleportTo(level, ghost.x, ghost.y - p.getEyeHeight(), ghost.z, Set.of(), p.getYRot(), 12, true);
        level.playSound(null, at.x, at.y + 1, at.z, Portales.sound("astral"), SoundSource.PLAYERS, 1, 1); a.send(); return true;
    }

    /** Lo que manda el cliente: 0 poner un portal, 1 volver al cuerpo. */
    public static void action(ServerPlayer p, int what) {
        Astral a = of(p); if (a == null || a.age < 6) return;
        if (what == 1) a.end(); else if (what == 0 && a.back < 0) a.place();
    }

    private void place() {
        ServerLevel level = player.level(); Vec3 from = player.getEyePosition(), dir = player.getViewVector(1); double gone = 0;
        // si el espectador esta metido adentro de una pared, se empieza a mirar desde donde termina
        while (gone < REACH && blocked(level, from)) { from = from.add(dir.scale(.5)); gone += .5; }
        BlockHitResult hit = level.clip(new ClipContext(from, from.add(dir.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 look = new Vec3(-dir.x, 0, -dir.z); if (look.lengthSqr() < 1e-4) look = Vec3.directionFromRotation(0, player.getYRot() + 180); look = look.normalize();
        Vec3 c; Vec3 n = look;
        if (hit.getType() == HitResult.Type.MISS) c = from.add(dir.scale(6));
        else { Direction f = hit.getDirection(); Vec3 h = hit.getLocation();
            if (f == Direction.UP) c = h.add(0, PortalEntity.CENTER, 0);
            else if (f == Direction.DOWN) c = h.subtract(0, PortalEntity.RADIUS + .15, 0);
            else { n = new Vec3(f.getStepX(), 0, f.getStepZ()); c = h.add(n.scale(PortalEntity.WALL_GAP)); } }
        BlockHitResult floor = level.clip(new ClipContext(c, c.subtract(0, PortalEntity.CENTER + 2.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double bottom = floor.getType() == HitResult.Type.MISS || floor.isInside() ? c.y - PortalEntity.CENTER : floor.getLocation().y;
        if (!level.getWorldBorder().isWithinBounds(BlockPos.containing(c)) || bottom < level.getMinY() - 8) { player.sendOverlayMessage(Component.translatable("portales_arcanos.no_ahi")); return; }
        if (first != null && first.level() == level && first.position().distanceToSqr(c.x, bottom, c.z) < 9) { player.sendOverlayMessage(Component.translatable("portales_arcanos.muy_cerca")); return; }
        if (first == null) PortalEntity.closeAll(player); PortalEntity e = new PortalEntity(Portales.portal.get(), level); float a = (float) Math.toDegrees(Math.atan2(-n.x, n.z)); e.setup(player, c.x, bottom, c.z, a);
        if (first == null) { first = e; level.addFreshEntity(e); }
        else { second = e; level.addFreshEntity(e); PortalEntity.link(first, second); body.setGesture(1); back = 34; }
        level.playSound(null, c.x, c.y, c.z, Portales.sound("abrir"), SoundSource.PLAYERS, 2, first == e ? 1 : .88F); send();
    }
    private static boolean blocked(ServerLevel l, Vec3 p) { BlockPos b = BlockPos.containing(p); return !l.getBlockState(b).getCollisionShape(l, b).isEmpty(); }

    void onBodyHurt() { hitFlash = 1; player.setHealth(Math.max(.5F, body.getHealth())); lastHealth = player.getHealth(); send(); }
    void onBodyDeath(DamageSource s) { end(); if (player.isAlive()) player.hurtServer(player.level(), s, 100000F); }

    private void tick() {
        age++;
        if (player.hasDisconnected() || player.level().getServer().getPlayerList().getPlayer(player.getUUID()) != player) { over = true; body.discard(); if (second == null && first != null) first.close(); return; }
        if (!player.isAlive()) { finish(false); return; }
        if (player.gameMode() != GameType.SPECTATOR) { finish(true); return; }
        if (body.isRemoved()) { end(); return; }
        if (player.getHealth() != lastHealth && body.isAlive()) { body.setHealth(player.getHealth()); lastHealth = player.getHealth(); }
        if (age % 40 == 1) ((ServerLevel) body.level()).getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(body.blockPosition()), 3);
        if (age % 10 == 0) send();
        if (back > 0 && --back == 0) end();
    }
    /** Vuelve al cuerpo, con el modo de juego que tenia. */
    public void end() { if (over) return; finish(true); if (player.gameMode() == GameType.SPECTATOR) player.setGameMode(mode); }
    private void finish(boolean home) {
        if (over) return; over = true; ACTIVE.remove(player.getUUID()); clearTag(player);
        if (home) { player.teleportTo((ServerLevel) body.level(), body.getX(), body.getY(), body.getZ(), Set.of(), yaw, pitch, true); player.resetFallDistance(); }
        body.session = null; body.discard(); if (first != null && second == null) first.close();
        player.getCooldowns().addCooldown(new ItemStack(Portales.ring.get()), Portales.COOLDOWN);
        Portales.toClient.accept(player, new Mensajes.Estado(false, 0, 0, 0, 0, false));
    }
    private void send() {
        double d = body.level() == player.level() ? Math.sqrt(body.distanceToSqr(player)) : -1;
        Portales.toClient.accept(player, new Mensajes.Estado(true, first == null ? 0 : second == null ? 1 : 2, player.getHealth(), player.getMaxHealth(), (float) d, hitFlash != 0)); hitFlash = 0;
    }

    private static void clearTag(ServerPlayer p) { for (String t : p.entityTags().toArray(new String[0])) if (t.startsWith(TAG)) p.removeTag(t); }
    /** Una vez por tick del servidor. */
    public static void serverTick(MinecraftServer server) {
        if (!ACTIVE.isEmpty()) { for (Astral a : ACTIVE.values().toArray(new Astral[0])) a.tick(); ACTIVE.values().removeIf(a -> a.over); }
        if (server.getTickCount() % 10 == 0) for (ServerPlayer p : server.getPlayerList().getPlayers().toArray(new ServerPlayer[0])) if (!ACTIVE.containsKey(p.getUUID())) rescue(server, p);
        PortalEntity.serverTick(server);
    }
    /** El juego se cerro mientras volaba: lo devuelve a donde estaba el cuerpo. */
    private static void rescue(MinecraftServer server, ServerPlayer p) {
        for (String t : p.entityTags().toArray(new String[0])) if (t.startsWith(TAG)) {
            p.removeTag(t); String[] s = t.split(";"); if (s.length != 6) continue;
            try { ServerLevel l = server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(s[2]))); if (l != null) p.teleportTo(l, Double.parseDouble(s[3]), Double.parseDouble(s[4]), Double.parseDouble(s[5]), Set.of(), p.getYRot(), p.getXRot(), true); } catch (RuntimeException ignored) { }
            if (p.isSpectator()) p.setGameMode(GameType.byName(s[1], GameType.SURVIVAL)); p.resetFallDistance();
        }
    }
    /** Al cerrar el mundo. */ public static void clear() { ACTIVE.clear(); PortalEntity.clear(); }
}
