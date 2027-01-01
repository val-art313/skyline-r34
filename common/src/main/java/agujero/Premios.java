package agujero;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Lo que queda del suenio: el cofre con el mapa y la lluvia de meteoritos. Nada de esto rompe bloques: solo ocupa aire, pasto y flores. */
public final class Premios {
    public static final int METEORITOS = 5; private static final Map<Object, Caida> enCamino = new HashMap<>(); private static final Map<Estado.Lugar, Integer> espera = new HashMap<>();
    private Premios() { }
    static void cerrar() { enCamino.clear(); espera.clear(); }

    /** Elige el lugar y manda un cofre a cada uno. */
    public static void repartir(ServerLevel n, Estado e) {
        Estado.Lugar l = lugar(n, e.centro.equals(BlockPos.ZERO) ? n.getRespawnData().pos() : e.centro); e.lugares.add(l); for (ServerPlayer p : n.players()) { BlockPos b = aire(n, p.blockPosition()); if (b == null) b = p.blockPosition(); Estado.Cofre c = new Estado.Cofre(); c.pos = b; c.x = l.x; c.z = l.z; c.duenio = p.getUUID(); e.cofres.add(c); p.sendSystemMessage(Component.translatable("agujero_negro.cofre").withStyle(ChatFormatting.GOLD)); } e.centro = BlockPos.ZERO; e.setDirty();
    }
    /** Entre 250 y 700 bloques, sobre tierra firme. Mira la forma del terreno sin crear esa parte del mundo. */
    private static Estado.Lugar lugar(ServerLevel n, BlockPos c) {
        RandomSource r = n.getRandom(); Estado.Lugar l = new Estado.Lugar(); l.faltan = l.total = METEORITOS; var g = n.getChunkSource().getGenerator(); var s = n.getChunkSource().randomState();
        for (int i = 0; i < 80; i++) { double a = r.nextDouble() * Math.PI * 2, d = 250 + r.nextInt(450); l.x = (int) (c.getX() + Math.cos(a) * d); l.z = (int) (c.getZ() + Math.sin(a) * d); boolean seco = n.getWorldBorder().isWithinBounds(new BlockPos(l.x, 64, l.z)); for (int k = 0; k < 5 && seco; k++) seco = g.getFirstFreeHeight(l.x + (k == 1 ? 14 : k == 2 ? -14 : 0), l.z + (k == 3 ? 14 : k == 4 ? -14 : 0), Heightmap.Types.OCEAN_FLOOR_WG, n, s) > g.getSeaLevel(); if (seco) break; } return l;
    }
    private static boolean natural(BlockState s) { return s.is(BlockTags.DIRT) || s.is(BlockTags.GRASS_BLOCKS) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA) || s.is(BlockTags.SNOW) || s.is(BlockTags.ICE) || s.is(BlockTags.MUD) || s.is(BlockTags.MOSS_BLOCKS) || s.is(net.minecraft.world.level.block.Blocks.GRAVEL); }
    private static boolean libre(ServerLevel n, BlockPos b) { BlockState s = n.getBlockState(b); return n.isInWorldBounds(b) && (s.isAir() || s.canBeReplaced()) && s.getFluidState().isEmpty() && n.getBlockEntity(b) == null; }
    private static BlockPos techo(ServerLevel n, int x, int z) { return new BlockPos(x, n.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z); }
    /** El pedazo de piso a cielo abierto mas cercano, sin subirse al techo de la casa si se puede evitar. */
    public static BlockPos aire(ServerLevel n, BlockPos p) {
        BlockPos otro = null; double mejor = 1e9, mejorOtro = 1e9; for (int x = -32; x <= 32; x++) for (int z = -32; z <= 32; z++) {
            double d = x * x + z * z; if (d < 5 || d > 32 * 32 || !n.hasChunkAt(p.getX() + x, p.getZ() + z)) continue; BlockPos b = techo(n, p.getX() + x, p.getZ() + z); BlockState s = n.getBlockState(b.below()); if (!libre(n, b) || !libre(n, b.above()) || !n.canSeeSky(b) || !s.isFaceSturdy(n, b.below(), Direction.UP)) continue; d += Math.pow(b.getY() - p.getY(), 2) * 3;
            if (natural(s) && d < mejor) { mejor = d; otro = b; } else if (mejor > 1e8 && d < mejorOtro) { mejorOtro = d; otro = b; } } return otro;
    }

    public static void tick(ServerLevel n, Estado e) {
        for (Iterator<Estado.Cofre> i = e.cofres.iterator(); i.hasNext(); ) { Estado.Cofre c = i.next(); if (!n.isPositionEntityTicking(c.pos)) continue; Caida v = enCamino.get(c); if (v != null && !v.isRemoved() && !v.llego()) continue; if (v == null || !v.llego()) { Caida q = Caida.tirar(n, c.pos, Caida.COFRE, n.getRandom()); if (q != null) enCamino.put(c, q); continue; } apoyar(n, c); enCamino.remove(c); i.remove(); e.setDirty(); }
        for (Iterator<Estado.Lugar> i = e.lugares.iterator(); i.hasNext(); ) { Estado.Lugar l = i.next(); if (llover(n, e, l)) { espera.remove(l); i.remove(); e.setDirty(); } }
    }
    private static void apoyar(ServerLevel n, Estado.Cofre c) {
        BlockPos b = c.pos; if (!libre(n, b)) { b = aire(n, b); if (b == null) b = c.pos.above(2); } n.setBlock(b, Agujero.bloque("cofre_estelar").defaultBlockState(), Block.UPDATE_ALL); if (n.getBlockEntity(b) instanceof CofreBE q) q.setItem(13, mapa(n, c.x, c.z));
        n.playSound(null, b, Agujero.sonido("cofre_llega"), SoundSource.BLOCKS, 1.6F, 1); n.sendParticles(ParticleTypes.END_ROD, b.getX() + .5, b.getY() + .5, b.getZ() + .5, 40, .4, .3, .4, .12); n.sendParticles(ParticleTypes.CLOUD, b.getX() + .5, b.getY() + .1, b.getZ() + .5, 24, .7, .05, .7, .05);
    }
    public static ItemStack mapa(ServerLevel n, int x, int z) {
        ItemStack m = MapItem.create(n, x, z, (byte) 2, true, true); MapItem.renderBiomePreviewMap(n, m); MapItemSavedData.addTargetDecoration(m, new BlockPos(x, 64, z), "+", MapDecorationTypes.RED_X); m.set(DataComponents.ITEM_NAME, Component.translatable("agujero_negro.mapa").withStyle(ChatFormatting.GOLD));
        m.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("agujero_negro.mapa.lugar", String.valueOf(x), String.valueOf(z)).withStyle(s -> s.withItalic(false).withColor(ChatFormatting.YELLOW)), Component.translatable("agujero_negro.mapa.ayuda").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY))))); return m;
    }

    // ---- meteoritos
    /** Empiezan a caer recien cuando hay alguien cerca para verlos. Devuelve true cuando ya cayeron todos. */
    private static boolean llover(ServerLevel n, Estado e, Estado.Lugar l) {
        Caida v = enCamino.get(l); if (v != null && !v.isRemoved() && !v.llego()) return false; if (v != null && v.llego()) { enCamino.remove(l); caer(n, l, v.destino()); l.faltan--; e.setDirty(); espera.put(l, 4 + n.getRandom().nextInt(22)); } if (l.faltan <= 0) return true;
        Integer k = espera.get(l); if (k != null && k > 0) { espera.put(l, k - 1); return false; } if (n.players().stream().noneMatch(p -> Math.hypot(p.getX() - l.x, p.getZ() - l.z) < 84)) return false; if (!n.isPositionEntityTicking(new BlockPos(l.x, 64, l.z)) || !n.hasChunksAt(l.x - 24, l.z - 24, l.x + 24, l.z + 24)) return false;
        if (k == null) { espera.put(l, 60); for (ServerPlayer p : n.players()) if (Math.hypot(p.getX() - l.x, p.getZ() - l.z) < 110) Agujero.alCliente.accept(p, new Aviso(Aviso.LLUVIA, 0)); return false; }
        Caida q = Caida.tirar(n, suelo(n, l), Caida.METEORITO, n.getRandom()); if (q != null) enCamino.put(l, q); return false;
    }
    private static BlockPos suelo(ServerLevel n, Estado.Lugar l) {
        RandomSource r = n.getRandom(); BlockPos ult = techo(n, l.x, l.z); for (int i = 0; i < 90; i++) { double a = r.nextDouble() * Math.PI * 2, d = Math.sqrt(r.nextDouble()) * (i < 50 ? 15 : 23); BlockPos b = techo(n, (int) (l.x + Math.cos(a) * d), (int) (l.z + Math.sin(a) * d)); if (!natural(n.getBlockState(b.below())) || !libre(n, b)) continue; ult = b; if (l.puestos.stream().anyMatch(o -> o.distSqr(b) < 49)) continue; if (n.players().stream().anyMatch(p -> p.blockPosition().distSqr(b) < 20)) continue; return b; } return ult;
    }
    private static void caer(ServerLevel n, Estado.Lugar l, BlockPos b) {
        RandomSource r = n.getRandom(); l.puestos.add(b); poner(n, b.above(libre(n, b) ? 1 : 2), "nucleo_meteorito"); double x = b.getX() + .5, y = b.getY() + 1, z = b.getZ() + .5; List<BlockPos> q = new ArrayList<>();
        for (int i = -2; i <= 2; i++) for (int j = -1; j <= 2; j++) for (int k = -2; k <= 2; k++) { double d = i * i * .9 + (j - .2) * (j - .2) * 1.25 + k * k * .9; if (d < 2.5 + r.nextDouble() * 1.5) q.add(b.offset(i, j, k)); } int menas = 0; java.util.Collections.shuffle(q, new java.util.Random(r.nextLong()));
        for (BlockPos p : q) { if (!libre(n, p)) continue; boolean m = menas < 5 && p.getY() >= b.getY(); if (m) menas++; poner(n, p, m ? "mena_singularita" : "piedra_meteorito"); }
        n.playSound(null, x, y, z, Agujero.sonido("impacto"), SoundSource.BLOCKS, 5, .9F + r.nextFloat() * .2F); n.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0); n.sendParticles(ParticleTypes.LAVA, x, y + .5, z, 40, 1.2, .5, 1.2, 0); n.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + .5, z, 26, 1.4, .4, 1.4, .02); n.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Agujero.bloque("piedra_meteorito").defaultBlockState()), x, y, z, 90, 1.6, .6, 1.6, .3);
        for (ServerPlayer p : n.players()) { double d = p.distanceToSqr(x, y, z); if (d < 90 * 90) Agujero.alCliente.accept(p, new Aviso(Aviso.TIEMBLA, (int) (100 * (1 - Math.sqrt(d) / 90)))); }
    }
    /** Nunca pisa un bloque de verdad. */
    private static void poner(ServerLevel n, BlockPos p, String que) { if (libre(n, p)) n.setBlock(p, Agujero.bloque(que).defaultBlockState(), Block.UPDATE_ALL); }
}
