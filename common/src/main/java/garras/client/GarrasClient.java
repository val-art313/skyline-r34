package garras.client;

import com.mojang.blaze3d.platform.InputConstants;
import garras.BrazosEntity;
import garras.Estado;
import garras.Garras;
import garras.Servidor;
import garras.core.Arnes;
import garras.core.Figura;
import garras.core.Marco;
import garras.core.Terreno;
import garras.core.Trepador;
import garras.core.Vec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lado del jugador: teclas, escalada, brazos de cada jugador, sonidos y particulas. */
public final class GarrasClient {
    /** Lo que se guarda de cada jugador que tiene las garras puestas. */
    public static final class Datos { public final Player p; public final Arnes arnes; final Figura figura = new Figura(); BrazosEntity e; boolean listo; float agachado, agachadoO; Datos(Player p) { this.p = p; arnes = new Arnes(p.getUUID().getLeastSignificantBits()); } }
    private static final Map<Integer, Datos> TODOS = new HashMap<>(); private static final Terreno TERRENO = new Terreno();
    public static final Trepador trepador = new Trepador(); private static final Trepador.Teclas TECLAS = new Trepador.Teclas();
    public static KeyMapping guardar; public static boolean guardadas; private static boolean salto, llevaba, volaba; private static LocalPlayer sinVolar; private static ClientLevel nivel; private static LocalPlayer yo; private static Estado mandado; private static int desde;

    private GarrasClient() { }
    public static KeyMapping crearTecla(KeyMapping.Category c) { return guardar = new KeyMapping("key.garras_mecanicas.guardar", InputConstants.KEY_R, c); }
    public static Datos datos(Player p) { return TODOS.get(p.getId()); }

    // ---------------------------------------------------------------- escalada
    /** Antes del tick del juego: decide la velocidad con la que se va a mover el jugador. */
    public static void antes(Minecraft mc) {
        if (sinVolar != null) { sinVolar.getAbilities().mayfly = true; sinVolar = null; }
        if (mc.level != nivel) { nivel = mc.level; TODOS.clear(); trepador.soltar(0); mandado = null; } LocalPlayer p = mc.player; if (p != yo) { yo = p; trepador.soltar(0); mandado = null; llevaba = false; }
        if (p == null || mc.level == null || mc.isPaused()) return; boolean puestas = Garras.puestas(p); if (puestas && !llevaba) { guardadas = false; p.sendOverlayMessage(Component.translatable("garras_mecanicas.puestas", Component.keybind("key.jump"), guardar.getTranslatedKeyMessage())); } llevaba = puestas;
        // en creativo, dos toques de espacio son "volar": mientras trepa o recien salto con las garras, no
        if (p.getAbilities().flying && !volaba && (trepador.activo || trepador.saltando()) && !p.isSpectator() && puestas) { p.getAbilities().flying = false; p.onUpdateAbilities(); } volaba = p.getAbilities().flying;
        boolean tecla = false; while (guardar.consumeClick()) tecla = true;
        if (tecla && puestas && !p.isPassenger() && !p.isSpectator()) { guardadas = !guardadas; p.sendOverlayMessage(Component.translatable(guardadas ? "garras_mecanicas.guardadas" : "garras_mecanicas.desplegadas")); sonar(p.level(), p.position(), guardadas ? "guardar" : "desplegar", .5F, 1); }
        boolean toque = false; while (mc.options.keyJump.consumeClick()) toque = true; boolean ahora = mc.options.keyJump.isDown(), puede = puestas && !guardadas && p.isAlive() && !p.isSpectator() && !p.getAbilities().flying && !p.isPassenger() && !p.isSleeping() && !p.isFallFlying() && !p.isSwimming() && !p.isInWater() && !p.isInLava() && p.getPose() != Pose.SWIMMING;
        if (!puede) trepador.soltar(0);
        else {
            TECLAS.adelante = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0); TECLAS.costado = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0); TECLAS.salto = !salto && (ahora || toque); /* un toque muy corto no se ve con isDown */ TECLAS.soltar = mc.options.keyShift.isDown(); TECLAS.rapido = mc.options.keySprint.isDown() || p.isSprinting();
            boolean busca = trepador.activo || TECLAS.adelante > 0 && p.horizontalCollision || !p.onGround() && (TECLAS.salto || trepador.pidiendo()); if (!busca) trepador.descansar(TECLAS.salto, p.onGround());
            if (busca) { terreno(p); Vec3 v = p.getDeltaMovement(); Vec r = trepador.tick(TERRENO, vec(p.position()), vec(v), p.getYRot(), p.getXRot(), TECLAS, p.onGround(), p.horizontalCollision, !p.getAbilities().mayfly || trepador.saltando()); if (r != null && r.sano()) { p.setDeltaMovement(r.x(), r.y(), r.z()); p.resetFallDistance(); } }
        }
        // al soltarse vuelve a caer enseguida, sin esperar al servidor
        if (!trepador.activo) { AttributeInstance g = p.getAttribute(Attributes.GRAVITY); if (g != null) g.removeModifier(Servidor.SIN_PESO); }
        if (p.getAbilities().mayfly && !p.getAbilities().flying && (trepador.activo || trepador.saltando()) && puestas) { sinVolar = p; p.getAbilities().mayfly = false; } // solo durante este tick
        salto = ahora; Estado e = new Estado(trepador.activo, guardadas); if (puestas || mandado != null) if (!e.equals(mandado) || ++desde > 40 && puestas) { mandado = e; desde = 0; Garras.alServidor.accept(e); }
    }

    // ---------------------------------------------------------------- brazos
    /** Despues del tick: mueve los brazos de todos los que las llevan puestas. */
    public static void despues(Minecraft mc) {
        if (sinVolar != null) { sinVolar.getAbilities().mayfly = true; sinVolar = null; }
        ClientLevel l = mc.level; if (l == null || mc.player == null || mc.isPaused()) return;
        for (Player p : l.players()) { boolean si = Garras.puestas(p) && !p.isSpectator() && p.isAlive() && p.distanceToSqr(mc.player) < 128 * 128; Datos d = TODOS.get(p.getId()); if (d != null && (d.p != p || !si)) { quitar(d); TODOS.remove(p.getId()); d = null; } if (si) { if (d == null) TODOS.put(p.getId(), d = new Datos(p)); mover(d, l, p == mc.player); } }
        TODOS.values().removeIf(d -> { boolean fuera = l.getEntity(d.p.getId()) != d.p; if (fuera) quitar(d); return fuera; });
    }
    private static void quitar(Datos d) { if (d.e != null) { d.e.datos = null; d.e.discard(); d.e = null; } }
    private static void mover(Datos d, ClientLevel l, boolean propio) {
        Player p = d.p; if (d.e == null || d.e.isRemoved() || d.e.level() != l) { d.e = new BrazosEntity(Garras.brazos.get(), l); d.e.setId(-880000 - p.getId()); d.e.snapTo(p.getX(), p.getY(), p.getZ()); d.e.datos = d; l.addEntity(d.e); }
        d.e.setOldPosAndRot(); d.e.setPos(p.getX(), p.getY(), p.getZ()); d.agachadoO = d.agachado; d.agachado += ((p.getPose() == Pose.CROUCHING ? 1 : 0) - d.agachado) * .5F;
        boolean trepa = propio ? trepador.activo : Servidor.trepando(p), dentro = (propio ? guardadas : Servidor.guardadas(p)) || p.isPassenger() || p.isSleeping() || acostado(p); if (trepa) terreno(p); else TERRENO.vaciar();
        d.arnes.tick(TERRENO, marco(p, d, 1), vec(p.position()), p.getYRot(), p.getXRot(), trepa, dentro); d.listo = true;
        for (Arnes.Golpe g : d.arnes.golpes) { Vec3 at = new Vec3(g.p().x(), g.p().y(), g.p().z()); BlockState s = l.getBlockState(BlockPos.containing(at.x - g.n().x() * .1, at.y - g.n().y() * .1, at.z - g.n().z() * .1));
            if (!s.isAir()) for (int i = 0; i < 5; i++) l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), at.x + g.n().x() * .05 + (l.getRandom().nextDouble() - .5) * .3, at.y + g.n().y() * .05 + (l.getRandom().nextDouble() - .5) * .3, at.z + g.n().z() * .05 + (l.getRandom().nextDouble() - .5) * .3, g.n().x() * .12, g.n().y() * .12, g.n().z() * .12); }
    }
    private static boolean acostado(Player p) { return p.isFallFlying() || p.isVisuallySwimming(); }
    static Marco marco(Player p, Datos d, float pt) {
        Vec at = vec(p.getPosition(pt)); float yaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot); if (acostado(p)) return Marco.acostado(at, yaw, p.isInWater() || p.isFallFlying() ? p.getXRot(pt) : 0); return Marco.parado(at, yaw, Mth.lerp(pt, d.agachadoO, d.agachado));
    }

    // ---------------------------------------------------------------- ayudas
    /** Junta las cajas solidas que hay al alcance de los brazos. */
    private static void terreno(Player p) {
        TERRENO.vaciar(); var l = p.level(); BlockPos c = p.blockPosition(); BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(); CollisionContext ctx = CollisionContext.of(p); int r = 5;
        for (int y = -r; y <= r + 2; y++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) { b.set(c.getX() + x, c.getY() + y, c.getZ() + z); BlockState s = l.getBlockState(b); if (s.isAir()) continue; VoxelShape v = s.getCollisionShape(l, b, ctx); if (v.isEmpty()) continue; int i = b.getX(), j = b.getY(), k = b.getZ();
            if (s.isCollisionShapeFullBlock(l, b)) TERRENO.caja(i, j, k, i + 1, j + 1, k + 1); else for (AABB a : v.toAabbs()) TERRENO.caja(a.minX + i, a.minY + j, a.minZ + k, a.maxX + i, a.maxY + j, a.maxZ + k); }
    }
    private static void sonar(net.minecraft.world.level.Level l, Vec3 at, String n, float vol, float tono) { l.playLocalSound(at.x, at.y, at.z, Garras.SONIDO.get(n).get(), SoundSource.PLAYERS, vol, tono, false); }
    private static Vec vec(Vec3 v) { return new Vec(v.x, v.y, v.z); }
}
