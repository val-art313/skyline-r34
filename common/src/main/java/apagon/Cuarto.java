package apagon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El cuarto escondido: tres fusibles, una puerta y alguien sentado en el rincon. */
public final class Cuarto {
    public static final int ANCHO = 13, HONDO = 6, ALTO = 3, Y = 64, FUSIBLES = 3; private static final String VUELTA = "apagon.vuelta|";
    /** Muebles: donde hay una barrera a la altura del piso (x de 0 a 12, z de 0 a 5). */
    private static final String[] MUEBLES = {"......", "......", "......", "......", "......", "#.....", "###..#", "###..#", "###..#", "###..#", "###..#", ".....#", "......"};
    /** Lugares donde puede haber un fusible. */
    private static final double[][] LUGARES = {{7.4, 1.05, .9}, {10.1, 1.05, 1.6}, {7.1, 1.05, 5.4}, {10.4, 1.05, 5.4}, {5.5, 1.05, .5}, {12.4, .1, 1.4}, {1.3, .1, 5.3}, {3.6, .1, .7}, {6.8, .1, 4.5}};
    private static final class Sala { int puestos, t, veces; CuartoEntity dibujo; /** Lo que se dejo en el piso esta vez: cualquier otra cosa que aparezca es de una visita anterior. */ final java.util.Set<UUID> cosas = new java.util.HashSet<>(); }
    private static final Map<UUID, Sala> SALAS = new HashMap<>();
    private Cuarto() { }
    static void limpiar() { SALAS.clear(); }
    /** Cada jugador tiene el suyo, lejos de los demas. */ static BlockPos origen(ServerPlayer j) { return new BlockPos(Math.floorMod(j.getUUID().hashCode(), 40000) * 64, Y, 0); }
    public static int puestos(ServerPlayer j) { Sala s = SALAS.get(j.getUUID()); return s == null ? -1 : s.puestos; }
    public static boolean adentro(ServerPlayer j) { return j.level().dimension().equals(Apagon.CUARTO); }

    /** Se despierta ahi. Guarda de donde vino para poder volver, aunque se cierre el juego. */
    public static void llevar(ServerPlayer j) {
        ServerLevel c = j.level().getServer().getLevel(Apagon.CUARTO); if (c == null || adentro(j)) return; olvidar(j); Vec3 p = j.position(); j.addTag(VUELTA + j.level().dimension().identifier() + "|" + p.x + "|" + p.y + "|" + p.z); if (j.isPassenger()) j.stopRiding();
        BlockPos o = origen(j); SALAS.put(j.getUUID(), new Sala()); construir(c, o); entrar(c, j, o); repartir(c, j, o, FUSIBLES);
        if (Linterna.enMano(j) == null && !tiene(j, "linterna")) { ItemEntity l = new ItemEntity(c, o.getX() + 11.6, Y + 1.05, .6, new ItemStack(Apagon.item("linterna"))); l.setPos(o.getX() + 11.4, Y + .1, 2.5); l.setDeltaMovement(Vec3.ZERO); SALAS.get(j.getUUID()).cosas.add(l.getUUID()); c.addFreshEntity(l); }
        j.sendSystemMessage(Component.translatable("apagon.cuarto.despertas").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    private static boolean tiene(ServerPlayer j, String n) { for (int i = 0; i < j.getInventory().getContainerSize(); i++) if (j.getInventory().getItem(i).is(Apagon.item(n))) return true; return false; }
    private static void entrar(ServerLevel c, ServerPlayer j, BlockPos o) { j.teleportTo(c, o.getX() + 12.3, Y, o.getZ() + 3.5, Set.of(), 90, 0, true); j.setDeltaMovement(Vec3.ZERO); j.fallDistance = 0; j.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false)); }
    static void construir(ServerLevel c, BlockPos o) {
        BlockState b = Blocks.BARRIER.defaultBlockState(), a = Blocks.AIR.defaultBlockState(); BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= ANCHO; x++) for (int z = -1; z <= HONDO; z++) for (int y = -1; y <= ALTO; y++) { boolean pared = x < 0 || z < 0 || y < 0 || x == ANCHO || z == HONDO || y == ALTO, mueble = !pared && y == 0 && MUEBLES[x].charAt(z) == '#'; q.set(o.getX() + x, Y + y, o.getZ() + z); BlockState s = pared || mueble ? b : a; if (c.getBlockState(q) != s) c.setBlock(q, s, Block.UPDATE_CLIENTS); }
        c.setBlock(o.offset(0, 1, 3), Apagon.bloque("fusiblera").defaultBlockState().setValue(Aparato.MIRA, Direction.EAST), Block.UPDATE_ALL); // una luz de noche, para no quedar ciego del todo
        c.setBlock(o.offset(5, 1, 0), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 6), Block.UPDATE_ALL); for (ItemEntity i : c.getEntitiesOfClass(ItemEntity.class, caja(o))) i.discard(); for (Inquilino i : c.getEntitiesOfClass(Inquilino.class, caja(o))) i.discard();
    }
    static AABB caja(BlockPos o) { return new AABB(o.getX() - 1, Y - 2, o.getZ() - 1, o.getX() + ANCHO + 1, Y + ALTO + 1, o.getZ() + HONDO + 1); }
    private static void repartir(ServerLevel c, ServerPlayer j, BlockPos o, int n) { List<double[]> l = new ArrayList<>(List.of(LUGARES)); Collections.shuffle(l, new java.util.Random(j.getRandom().nextLong())); for (int k = 0; k < n; k++) { double[] p = l.get(k); ItemEntity i = new ItemEntity(c, o.getX() + p[0], Y + p[1], o.getZ() + p[2], new ItemStack(Apagon.item("fusible"))); i.setDeltaMovement(Vec3.ZERO); i.setUnlimitedLifetime(); Sala s = SALAS.get(j.getUUID()); if (s != null) s.cosas.add(i.getUUID()); c.addFreshEntity(i); } }

    /** Pone un fusible en la caja de al lado de la puerta. */
    static void fusible(ServerPlayer j, BlockPos p, ItemStack i) {
        Sala s = SALAS.get(j.getUUID()); if (s == null || !adentro(j) || s.puestos >= FUSIBLES) return; i.consume(1, j); s.puestos++; Efectos.sonar(j.level(), p, "fusible", 1, .9F + .1F * s.puestos); Efectos.chispas(j.level(), p, 10); if (s.dibujo != null) s.dibujo.puestos(s.puestos); j.sendOverlayMessage(Component.translatable("apagon.cuarto.fusibles", s.puestos, FUSIBLES)); if (s.puestos >= FUSIBLES) abrir(j, s);
    }
    private static void abrir(ServerPlayer j, Sala s) { s.puestos = FUSIBLES; if (s.dibujo != null) s.dibujo.puestos(FUSIBLES); BlockPos o = origen(j); Efectos.sonar(j.level(), o.offset(0, 1, 2), "puerta_hotel", 1.4F, 1); j.level().setBlock(o.offset(0, 2, 2), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 12), Block.UPDATE_ALL); j.sendSystemMessage(Component.translatable("apagon.cuarto.abierta").withStyle(net.minecraft.ChatFormatting.YELLOW)); }
    /** Lo agarro adentro: vuelve a empezar, con un fusible ya puesto. */
    static void atrapado(ServerPlayer j) {
        Sala s = SALAS.get(j.getUUID()); if (s == null || !adentro(j)) return; ServerLevel c = j.level(); BlockPos o = origen(j); s.veces++; s.t = 0; s.cosas.clear(); sacarFusibles(j); construir(c, o); s.puestos = Math.min(FUSIBLES - 1, s.veces); if (s.dibujo != null) s.dibujo.puestos(s.puestos); entrar(c, j, o); repartir(c, j, o, FUSIBLES - s.puestos); j.sendSystemMessage(Component.translatable("apagon.cuarto.otra_vez").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    private static void sacarFusibles(ServerPlayer j) { var v = j.getInventory(); for (int i = 0; i < v.getContainerSize(); i++) if (v.getItem(i).is(Apagon.item("fusible"))) v.setItem(i, ItemStack.EMPTY); }
    private static void olvidar(ServerPlayer j) { for (String t : List.copyOf(j.entityTags())) if (t.startsWith(VUELTA)) j.removeTag(t); }

    static void tick(MinecraftServer m) {
        ServerLevel c = m.getLevel(Apagon.CUARTO); if (c == null) return;
        for (ServerPlayer j : List.copyOf(c.players())) {
            if (!j.isAlive()) continue; BlockPos o = origen(j); Sala s = SALAS.get(j.getUUID()); if (s == null) { if (j.isCreative() || j.isSpectator()) continue; s = new Sala(); SALAS.put(j.getUUID(), s); sacarFusibles(j); construir(c, o); entrar(c, j, o); repartir(c, j, o, FUSIBLES); }
            if (s.dibujo == null || s.dibujo.isRemoved()) { s.dibujo = new CuartoEntity(Apagon.cuarto.get(), c); s.dibujo.snapTo(o.getX(), Y, o.getZ(), 0, 0); s.dibujo.puestos(s.puestos); c.addFreshEntity(s.dibujo); }
            int t = ++s.t; if (!caja(o).contains(j.position().add(0, .5, 0)) && !j.isCreative()) entrar(c, j, o); if (j.getFoodData().getFoodLevel() < 7) j.getFoodData().setFoodLevel(7);
            if (t < 80) for (ItemEntity i : c.getEntitiesOfClass(ItemEntity.class, caja(o))) if (!s.cosas.contains(i.getUUID()) && (i.getItem().is(Apagon.item("fusible")) || i.getItem().is(Apagon.item("linterna")))) i.discard(); if (t == 100) Inquilino.traer(j, new Vec3(o.getX() + 1.1, Y, o.getZ() + .9), -60, 2 + Math.min(2, s.veces), null); if (t == 160) j.sendOverlayMessage(Component.translatable("apagon.cuarto.pista")); if (t % 1200 == 300) c.playSound(null, j.getX(), j.getY(), j.getZ(), Apagon.sonido("ambiente"), SoundSource.AMBIENT, .8F, .8F);
            if (t == 20 * 420 && s.puestos < FUSIBLES) abrir(j, s); // nadie se queda encerrado para siempre
            if (s.puestos >= FUSIBLES && j.getX() < o.getX() + 1.35 && Math.abs(j.getZ() - o.getZ() - 2.25) < .9) volver(j);
        }
        SALAS.entrySet().removeIf(e -> { ServerPlayer j = m.getPlayerList().getPlayer(e.getKey()); if (j != null && adentro(j)) return false; if (e.getValue().dibujo != null) e.getValue().dibujo.discard(); return true; });
    }
    /** De vuelta al mismo lugar de donde se lo llevo. */
    public static void volver(ServerPlayer j) {
        MinecraftServer m = j.level().getServer(); String v = null; for (String t : j.entityTags()) if (t.startsWith(VUELTA)) v = t; sacarFusibles(j); if (adentro(j)) for (ItemEntity e : j.level().getEntitiesOfClass(ItemEntity.class, caja(origen(j)))) e.discard(); Inquilino i = Inquilino.de(j); if (i != null) i.discard(); olvidar(j); ServerLevel d = m.overworld(); Vec3 p = null;
        if (v != null) try { String[] a = v.split("\\|"); ServerLevel x = m.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(a[1]))); if (x != null) { d = x; p = new Vec3(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4])); } } catch (RuntimeException e) { p = null; }
        if (p == null) { j.teleport(net.minecraft.world.level.portal.TeleportTransition.createDefault(j, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING)); } else j.teleportTo(d, p.x, p.y, p.z, Set.of(), j.getYRot(), 0, true);
        j.fallDistance = 0; j.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 3, false, false)); j.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false)); Director.paso(j); Efectos.dar(j, new ItemStack(Apagon.item("pila"), 2)); j.sendSystemMessage(Component.translatable("apagon.cuarto.saliste").withStyle(net.minecraft.ChatFormatting.YELLOW));
    }
}
