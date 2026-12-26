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
    /** A cuantos bloques del jugador aparece el portal. */ private static final double NEAR = 2;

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

    /** El portal aparece a 2 bloques de los ojos, de frente a la mirada: mirando al piso queda acostado, en diagonal queda en diagonal. */
    private void place() {
        ServerLevel level = player.level(); Vec3 eye = player.getEyePosition(), dir = player.getViewVector(1), c; double d = NEAR;
        if (blocked(level, eye)) { while (d < 24 && blocked(level, eye.add(dir.scale(d)))) d += .25; c = eye.add(dir.scale(d)); } // adentro de una pared: del otro lado
        else { BlockHitResult h = clip(level, eye, eye.add(dir.scale(NEAR + .5))); if (h.getType() != HitResult.Type.MISS) d = Math.min(NEAR, Math.max(.3, h.getLocation().distanceTo(eye) - .05)); c = eye.add(dir.scale(d)); }
        // se despega de paredes, techo y piso lo justo para que no quede enterrado y se pueda pasar
        for (Direction f : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN}) {
            Vec3 a = new Vec3(f.getStepX(), f.getStepY(), f.getStepZ()); double k = Math.abs(dir.dot(a)), room = f.getAxis() == Direction.Axis.Y ? PortalEntity.RADIUS * Math.sqrt(Math.max(0, 1 - k * k)) + PortalEntity.FLOOR_GAP * k : PortalEntity.WALL_GAP * k; if (room < .05) continue;
            BlockHitResult h = clip(level, c, c.add(a.scale(room))); if (h.getType() != HitResult.Type.MISS && !h.isInside()) c = c.subtract(a.scale(room - h.getLocation().distanceTo(c)));
        }
        if (!level.getWorldBorder().isWithinBounds(BlockPos.containing(c)) || c.y < level.getMinY() - 8) { player.sendOverlayMessage(Component.translatable("portales_arcanos.no_ahi")); return; }
        if (first != null && first.level() == level && first.center().distanceToSqr(c) < 1) { player.sendOverlayMessage(Component.translatable("portales_arcanos.muy_cerca")); return; }
        if (first == null) PortalEntity.closeAll(player); PortalEntity e = new PortalEntity(Portales.portal.get(), level); boolean blind = clip(level, c, c.add(dir.scale(1.3))).getType() != HitResult.Type.MISS; e.setup(player, c, player.getYRot(), player.getXRot(), blind);
        if (first == null) { first = e; level.addFreshEntity(e); } else { second = e; level.addFreshEntity(e); PortalEntity.link(first, second); body.setGesture(1); back = 34; }
        send();
    }
    private BlockHitResult clip(ServerLevel l, Vec3 a, Vec3 b) { return l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)); }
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
