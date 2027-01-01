package agujero;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Todo lo que el evento guarda con el mundo: si se cierra el juego en la mitad, sigue donde estaba. */
public final class Estado extends SavedData {
    public static final SavedDataType<Estado> TIPO = new SavedDataType<>(Agujero.id("evento"), Estado::new, CompoundTag.CODEC.xmap(Estado::leer, Estado::guardar), DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /** Un lugar donde caen meteoritos: los que faltan caer, como desvio desde el centro. */
    public static final class Lugar { public int x, z, faltan, total; public final List<BlockPos> puestos = new ArrayList<>(); }
    /** Un cofre que todavia no toco el piso. */
    public static final class Cofre { public BlockPos pos; public int x, z; public UUID duenio; }

    /** Dia del proximo evento, o -1 si todavia no se eligio. */ public long proximo = -1;
    /** Por donde va, o -1. */ public int hora = -1; public long dia; public int pulso = -1;
    /** Cuenta atras para levantarse y para que caigan los cofres. */ public int levanta = -1, premios = -1;
    public int veces; public BlockPos centro = BlockPos.ZERO;
    /** Como estaba cada jugador antes de dormirse. */ public final Map<UUID, CompoundTag> duermen = new LinkedHashMap<>();
    /** Los que apagaron la armadura. */ public final java.util.Set<UUID> apagadas = new java.util.HashSet<>(); public final Map<Long, CompoundTag> bloques = new LinkedHashMap<>(); public final Map<UUID, CompoundTag> seres = new LinkedHashMap<>();
    public final List<Lugar> lugares = new ArrayList<>(); public final List<Cofre> cofres = new ArrayList<>();

    public static Estado de(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(TIPO); }
    public boolean sueno() { return hora >= 0; }

    private static UUID uuid(CompoundTag t) { return new UUID(t.getLongOr("a", 0), t.getLongOr("b", 0)); }
    private static CompoundTag uuid(UUID u) { CompoundTag t = new CompoundTag(); t.putLong("a", u.getMostSignificantBits()); t.putLong("b", u.getLeastSignificantBits()); return t; }
    private static Estado leer(CompoundTag t) {
        Estado e = new Estado(); e.proximo = t.getLongOr("proximo", -1); e.hora = t.getIntOr("hora", -1); e.dia = t.getLongOr("dia", 0); e.pulso = t.getIntOr("pulso", -1); e.levanta = t.getIntOr("levanta", -1); e.premios = t.getIntOr("premios", -1); e.veces = t.getIntOr("veces", 0); e.centro = BlockPos.of(t.getLongOr("centro", 0));
        t.getListOrEmpty("duermen").compoundStream().forEach(c -> e.duermen.put(uuid(c), c.getCompoundOrEmpty("t"))); t.getListOrEmpty("seres").compoundStream().forEach(c -> e.seres.put(uuid(c), c.getCompoundOrEmpty("t"))); t.getListOrEmpty("bloques").compoundStream().forEach(c -> e.bloques.put(c.getLongOr("p", 0), c.getCompoundOrEmpty("t")));
        t.getListOrEmpty("apagadas").compoundStream().forEach(c -> e.apagadas.add(uuid(c)));
        t.getListOrEmpty("lugares").compoundStream().forEach(c -> { Lugar l = new Lugar(); l.x = c.getIntOr("x", 0); l.z = c.getIntOr("z", 0); l.faltan = c.getIntOr("faltan", 0); l.total = c.getIntOr("total", 0); for (long p : c.getLongArray("puestos").orElse(new long[0])) l.puestos.add(BlockPos.of(p)); e.lugares.add(l); });
        t.getListOrEmpty("cofres").compoundStream().forEach(c -> { Cofre k = new Cofre(); k.pos = BlockPos.of(c.getLongOr("p", 0)); k.x = c.getIntOr("x", 0); k.z = c.getIntOr("z", 0); k.duenio = uuid(c); e.cofres.add(k); }); return e;
    }
    private static CompoundTag guardar(Estado e) {
        CompoundTag t = new CompoundTag(); t.putLong("proximo", e.proximo); t.putInt("hora", e.hora); t.putLong("dia", e.dia); t.putInt("pulso", e.pulso); t.putInt("levanta", e.levanta); t.putInt("premios", e.premios); t.putInt("veces", e.veces); t.putLong("centro", e.centro.asLong());
        ListTag d = new ListTag(), s = new ListTag(), b = new ListTag(), l = new ListTag(), k = new ListTag(), ap = new ListTag(); e.apagadas.forEach(u -> ap.add(uuid(u))); t.put("apagadas", ap);
        e.duermen.forEach((u, c) -> { CompoundTag q = uuid(u); q.put("t", c); d.add(q); }); e.seres.forEach((u, c) -> { CompoundTag q = uuid(u); q.put("t", c); s.add(q); }); e.bloques.forEach((p, c) -> { CompoundTag q = new CompoundTag(); q.putLong("p", p); q.put("t", c); b.add(q); });
        for (Lugar x : e.lugares) { CompoundTag q = new CompoundTag(); q.putInt("x", x.x); q.putInt("z", x.z); q.putInt("faltan", x.faltan); q.putInt("total", x.total); q.putLongArray("puestos", x.puestos.stream().mapToLong(BlockPos::asLong).toArray()); l.add(q); } for (Cofre x : e.cofres) { CompoundTag q = uuid(x.duenio); q.putLong("p", x.pos.asLong()); q.putInt("x", x.x); q.putInt("z", x.z); k.add(q); }
        t.put("duermen", d); t.put("seres", s); t.put("bloques", b); t.put("lugares", l); t.put("cofres", k); return t;
    }
}
