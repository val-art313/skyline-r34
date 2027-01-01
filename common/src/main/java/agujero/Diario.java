package agujero;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Anota como estaba cada cosa la primera vez que cambia adentro del suenio, para dejarla igual al despertar. */
public final class Diario {
    /** Lo que nacio adentro del suenio desaparece al despertar. */ public static final String MARCA = "agujero_negro.sueno";
    private static Estado estado; private static boolean volviendo;
    private Diario() { }
    static void abrir(Estado e) { estado = e; } static void cerrar() { estado = null; volviendo = false; }
    public static boolean anota(Level l) { return estado != null && !volviendo && l instanceof ServerLevel && l.dimension() == Level.OVERWORLD; }
    /** Se estan acomodando las cosas: nada de lo que pasa ahora cuenta. */ public static boolean volviendo() { return volviendo; }

    // ---- bloques
    private static boolean piston(BlockState s) { return s.is(Blocks.MOVING_PISTON) || s.is(Blocks.PISTON_HEAD); }
    /** Antes de cualquier cambio de bloque. Si sigue siendo el mismo bloque (una puerta que se abre, un cultivo que crece) no hace falta. */
    public static void cambia(Level l, BlockPos p, BlockState nuevo) { if (!anota(l) || !l.isInWorldBounds(p)) return; BlockState s = l.getBlockState(p); if (s.is(nuevo.getBlock()) || piston(s) || piston(nuevo)) return; anotar((ServerLevel) l, p, s); }
    /** Un jugador usa un bloque: se guarda con lo que tenga adentro. Los cofres dobles, las dos mitades. */
    public static void toca(Level l, BlockPos p) {
        if (!anota(l)) return; BlockState s = l.getBlockState(p); anotar((ServerLevel) l, p, s); if (l.getBlockEntity(p) != null) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = p.relative(d); if (l.getBlockState(q).is(s.getBlock())) anotar((ServerLevel) l, q, l.getBlockState(q)); }
    }
    private static void anotar(ServerLevel l, BlockPos p, BlockState s) {
        long k = p.asLong(); if (estado.bloques.containsKey(k)) return; CompoundTag t = new CompoundTag(); t.put("s", NbtUtils.writeBlockState(s)); BlockEntity b = l.getBlockEntity(p); if (b != null) t.put("e", b.saveWithFullMetadata(l.registryAccess())); estado.bloques.put(k, t); estado.setDirty();
    }

    // ---- seres
    private static boolean importa(Entity e) { return anota(e.level()) && !(e instanceof Player) && !(e instanceof Projectile) && !(e instanceof ExperienceOrb) && !e.entityTags().contains(MARCA) && e.getType() != Agujero.caida.get() && !(e instanceof Enemy && !e.hasCustomName()); }
    /** Le pegan, lo usan o se muere: se guarda como estaba. */
    public static void ser(Entity e) { if (!importa(e) || estado.seres.containsKey(e.getUUID())) return; TagValueOutput o = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, e.registryAccess()); if (!e.saveAsPassenger(o)) return; CompoundTag t = o.buildResult(); t.remove("Passengers"); if (e instanceof LivingEntity v && v.getHealth() <= 0) { t.putFloat("Health", v.getMaxHealth()); t.remove("DeathTime"); t.remove("HurtTime"); } estado.seres.put(e.getUUID(), t); estado.setDirty(); }
    public static void murio(Entity e) { if (!importa(e)) return; ser(e); CompoundTag t = estado.seres.get(e.getUUID()); if (t != null) { t.putBoolean("agujero_murio", true); estado.setDirty(); } }
    public static void nace(Entity e) { if (anota(e.level()) && !(e instanceof Player)) e.addTag(MARCA); }
    /** Quedo algo del suenio en un pedazo de mundo que estaba lejos. */
    public static boolean sobra(Entity e) { return (estado == null || volviendo) && !(e instanceof Player) && e.entityTags().contains(MARCA); }

    /** Deja todo como estaba. */
    static void volver(ServerLevel n, Estado e) {
        volviendo = true;
        try {
            List<Entity> fuera = new ArrayList<>(); for (Entity x : n.getAllEntities()) if (!(x instanceof Player) && (x instanceof Devorado || x.entityTags().contains(MARCA))) fuera.add(x); fuera.forEach(Entity::discard);
            int banderas = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS | Block.UPDATE_SKIP_ON_PLACE; var lista = n.registryAccess().lookupOrThrow(Registries.BLOCK);
            for (Map.Entry<Long, CompoundTag> x : e.bloques.entrySet()) {
                BlockPos p = BlockPos.of(x.getKey()); BlockState s = NbtUtils.readBlockState(lista, x.getValue().getCompoundOrEmpty("s")); if (n.getBlockState(p) != s) { n.removeBlockEntity(p); n.setBlock(p, s, banderas, 512); }
                if (x.getValue().contains("e")) { BlockEntity b = n.getBlockEntity(p); if (b != null) { b.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, n.registryAccess(), x.getValue().getCompoundOrEmpty("e"))); b.setChanged(); n.sendBlockUpdated(p, s, s, Block.UPDATE_CLIENTS); } }
            }
            for (Map.Entry<UUID, CompoundTag> x : e.seres.entrySet()) {
                CompoundTag t = x.getValue(); Entity vivo = n.getEntity(x.getKey()); if (vivo == null && !t.getBooleanOr("agujero_murio", false)) continue; if (vivo != null) vivo.discard(); t.remove("agujero_murio");
                Entity q = EntityType.loadEntityRecursive(TagValueInput.create(ProblemReporter.DISCARDING, n.registryAccess(), t), n, EntitySpawnReason.LOAD, z -> z); if (q != null) { if (q.getY() < n.getMinY()) q.snapTo(q.getX(), n.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, q.getBlockX(), q.getBlockZ()), q.getZ()); q.resetFallDistance(); n.addFreshEntity(q); }
            }
        } finally { e.bloques.clear(); e.seres.clear(); volviendo = false; e.setDirty(); }
    }
}
