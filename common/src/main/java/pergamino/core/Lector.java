package pergamino.core;

import com.mojang.serialization.Dynamic;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Lee los archivos de construcciones: .litematic (Litematica), .schem (WorldEdit), .nbt (bloque de estructura) y .schematic (los viejos). */
public final class Lector {
    /** Lo que se le muestra al jugador si el archivo no sirve. */
    public static final class Falla extends IOException { public final String clave; Falla(String c) { super(c); clave = c; } }
    private static final BlockState AIRE = Blocks.AIR.defaultBlockState();
    private final List<BlockState> paleta = new ArrayList<>(); private final Map<BlockState, Integer> indices = new HashMap<>(); private final TreeSet<String> faltan = new TreeSet<>(); private int version;
    private Lector() { indices.put(AIRE, 0); paleta.add(AIRE); }

    public static boolean sirve(String archivo) { String a = archivo.toLowerCase(java.util.Locale.ROOT); return a.endsWith(".litematic") || a.endsWith(".schem") || a.endsWith(".schematic") || a.endsWith(".nbt"); }
    public static Plano leer(InputStream en, String nombre) throws IOException {
        CompoundTag t;
        try (BufferedInputStream b = new BufferedInputStream(en, 1 << 16)) {
            b.mark(4); int x = b.read(), y = b.read(); b.reset();
            t = x == 0x1f && y == 0x8b ? NbtIo.readCompressed(b, NbtAccounter.create(1L << 30)) : NbtIo.read(new DataInputStream(b), NbtAccounter.create(1L << 30));
        } catch (Falla e) { throw e; } catch (IOException | RuntimeException e) { throw new Falla("roto"); }
        try {
            Lector l = new Lector();
            if (t.contains("Regions")) return l.litematic(t, nombre);
            if (t.contains("Schematic")) t = t.getCompoundOrEmpty("Schematic");
            if (t.contains("Palette") || t.contains("BlockData") || t.getCompoundOrEmpty("Blocks").contains("Palette")) return l.schem(t, nombre);
            if (t.contains("size") && t.contains("blocks")) return l.estructura(t, nombre);
            if (t.contains("Blocks") && t.contains("Data")) return l.viejo(t, nombre);
        } catch (Falla e) { throw e; } catch (RuntimeException e) { throw new Falla("roto"); }
        throw new Falla("formato");
    }

    // ---- los formatos
    private Plano litematic(CompoundTag t, String nombre) throws Falla {
        version = t.getIntOr("MinecraftDataVersion", 0); CompoundTag regs = t.getCompoundOrEmpty("Regions"), meta = t.getCompoundOrEmpty("Metadata");
        int[] a = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE}, b = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE}; List<int[]> cajas = new ArrayList<>(); List<CompoundTag> rs = new ArrayList<>();
        for (String k : regs.keySet()) {
            CompoundTag r = regs.getCompoundOrEmpty(k); int[] p = punto(r.getCompoundOrEmpty("Position")), s = punto(r.getCompoundOrEmpty("Size")), c = new int[6]; if (s[0] == 0 || s[1] == 0 || s[2] == 0) continue;
            for (int i = 0; i < 3; i++) { c[i] = s[i] < 0 ? p[i] + s[i] + 1 : p[i]; c[i + 3] = Math.abs(s[i]); a[i] = Math.min(a[i], c[i]); b[i] = Math.max(b[i], c[i] + c[i + 3]); } cajas.add(c); rs.add(r);
        }
        if (rs.isEmpty()) throw new Falla("vacio"); int ax = b[0] - a[0], ay = b[1] - a[1], az = b[2] - a[2]; int[] d = nuevo(ax, ay, az);
        for (int k = 0; k < rs.size(); k++) {
            CompoundTag r = rs.get(k); int[] c = cajas.get(k); ListTag pal = r.getListOrEmpty("BlockStatePalette"); int[] m = new int[pal.size()]; for (int i = 0; i < m.length; i++) m[i] = agregar(estado(pal.getCompoundOrEmpty(i)));
            long[] w = r.getLongArray("BlockStates").orElse(new long[0]); int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(m.length - 1)); long n = (long) c[3] * c[4] * c[5]; if (m.length == 0 || w.length * 64L < n * bits) throw new Falla("roto"); long mascara = (1L << bits) - 1, i = 0;
            for (int y = 0; y < c[4]; y++) for (int z = 0; z < c[5]; z++) for (int x = 0; x < c[3]; x++, i++) {
                long o = i * bits; int q = (int) (o >> 6), f = (int) (o & 63); long v = w[q] >>> f; if (f + bits > 64) v |= w[q + 1] << 64 - f; int e = (int) (v & mascara);
                if (e < m.length && m[e] != 0) d[((y + c[1] - a[1]) * az + z + c[2] - a[2]) * ax + x + c[0] - a[0]] = m[e];
            }
        }
        String n = meta.getStringOr("Name", ""); return armar(ax, ay, az, d, n.isBlank() || n.equals("?") ? nombre : n, meta.getStringOr("Author", ""));
    }
    private Plano schem(CompoundTag t, String nombre) throws Falla {
        version = t.getIntOr("DataVersion", 0); int ax = t.getShortOr("Width", (short) 0) & 0xFFFF, ay = t.getShortOr("Height", (short) 0) & 0xFFFF, az = t.getShortOr("Length", (short) 0) & 0xFFFF; CompoundTag b = t.getCompound("Blocks").orElse(t), pal = b.getCompoundOrEmpty("Palette");
        byte[] w = b.getByteArray(t.contains("Blocks") ? "Data" : "BlockData").orElse(new byte[0]); int[] d = nuevo(ax, ay, az); int mayor = 0; for (String k : pal.keySet()) mayor = Math.max(mayor, pal.getIntOr(k, 0)); if (mayor > 1 << 22) throw new Falla("roto"); int[] m = new int[mayor + 1];
        for (String k : pal.keySet()) m[pal.getIntOr(k, 0)] = agregar(estado(deTexto(k)));
        int i = 0, p = 0; while (p < w.length && i < d.length) { int v = 0, s = 0; byte q; do { q = w[p++]; v |= (q & 127) << s; s += 7; } while ((q & 128) != 0 && p < w.length && s < 32); d[i++] = v >= 0 && v < m.length ? m[v] : 0; }
        if (i < d.length) throw new Falla("roto"); CompoundTag meta = t.getCompoundOrEmpty("Metadata"); String n = meta.getStringOr("Name", ""); return armar(ax, ay, az, d, n.isBlank() ? nombre : n, meta.getStringOr("Author", ""));
    }
    private Plano estructura(CompoundTag t, String nombre) throws Falla {
        version = t.getIntOr("DataVersion", 0); ListTag s = t.getListOrEmpty("size"), bl = t.getListOrEmpty("blocks"), pal = t.contains("palette") ? t.getListOrEmpty("palette") : t.getListOrEmpty("palettes").getListOrEmpty(0); int ax = s.getIntOr(0, 0), ay = s.getIntOr(1, 0), az = s.getIntOr(2, 0); int[] d = nuevo(ax, ay, az), m = new int[pal.size()];
        for (int i = 0; i < m.length; i++) m[i] = agregar(estado(pal.getCompoundOrEmpty(i)));
        for (int i = 0; i < bl.size(); i++) { CompoundTag b = bl.getCompoundOrEmpty(i); ListTag p = b.getListOrEmpty("pos"); int x = p.getIntOr(0, -1), y = p.getIntOr(1, -1), z = p.getIntOr(2, -1), e = b.getIntOr("state", 0); if (x >= 0 && y >= 0 && z >= 0 && x < ax && y < ay && z < az && e >= 0 && e < m.length) d[(y * az + z) * ax + x] = m[e]; }
        return armar(ax, ay, az, d, nombre, t.getStringOr("author", ""));
    }
    /** El formato de antes de la 1.13, con numeros en lugar de nombres. */
    private Plano viejo(CompoundTag t, String nombre) throws Falla {
        int ax = t.getShortOr("Width", (short) 0) & 0xFFFF, ay = t.getShortOr("Height", (short) 0) & 0xFFFF, az = t.getShortOr("Length", (short) 0) & 0xFFFF; byte[] b = t.getByteArray("Blocks").orElse(new byte[0]), g = t.getByteArray("Data").orElse(new byte[0]), mas = t.getByteArray("AddBlocks").orElse(null); int[] d = nuevo(ax, ay, az); if (b.length < d.length || g.length < d.length) throw new Falla("roto"); version = 1451; Map<Integer, Integer> m = new HashMap<>();
        for (int i = 0; i < d.length; i++) { int id = b[i] & 255; if (mas != null && i >> 1 < mas.length) id |= ((i & 1) == 0 ? mas[i >> 1] & 15 : mas[i >> 1] >> 4 & 15) << 8; int k = id << 4 | g[i] & 15; if (id == 0) continue; Integer e = m.get(k); if (e == null) { Object v = BlockStateData.getTag(k).convert(NbtOps.INSTANCE).getValue(); m.put(k, e = v instanceof CompoundTag c ? agregar(estado(c)) : 0); } d[i] = e; }
        return armar(ax, ay, az, d, nombre, "");
    }

    // ---- las piezas
    private static int[] punto(CompoundTag t) { return new int[]{t.getIntOr("x", 0), t.getIntOr("y", 0), t.getIntOr("z", 0)}; }
    private static int[] nuevo(int x, int y, int z) throws Falla { if (x <= 0 || y <= 0 || z <= 0) throw new Falla("vacio"); if ((long) x * y * z > Plano.MAXIMO || x > 4096 || z > 4096 || y > 4096) throw new Falla("grande"); return new int[x * y * z]; }
    private int agregar(BlockState s) { Integer i = indices.get(s); if (i == null) { i = paleta.size(); indices.put(s, i); paleta.add(s); } return i; }
    private Plano armar(int ax, int ay, int az, int[] d, String nombre, String autor) throws Falla { Plano p = new Plano(ax, ay, az, paleta.toArray(new BlockState[0]), d, nombre, autor, List.copyOf(faltan)); if (p.bloques == 0) throw new Falla(faltan.isEmpty() ? "vacio" : "otros_mods"); return p; }
    /** De minecraft:oak_log[axis=x] a la forma que usa el juego. */
    private static CompoundTag deTexto(String s) {
        CompoundTag t = new CompoundTag(); int k = s.indexOf('['); t.putString("Name", k < 0 ? s : s.substring(0, k)); if (k < 0) return t; CompoundTag p = new CompoundTag();
        for (String q : s.substring(k + 1, s.endsWith("]") ? s.length() - 1 : s.length()).split(",")) { int i = q.indexOf('='); if (i > 0) p.putString(q.substring(0, i).trim(), q.substring(i + 1).trim()); } t.put("Properties", p); return t;
    }
    /** Pasa los nombres de versiones viejas a los de ahora y busca el bloque. Desde la 26.4 las claves van en minuscula ("id" en lugar de "Name"). */
    private BlockState estado(CompoundTag t) {
        int hoy = SharedConstants.getCurrentVersion().dataVersion().version();
        if (version > 0 && version < hoy) try { Tag n = DataFixers.getDataFixer().update(References.BLOCK_STATE, new Dynamic<Tag>(NbtOps.INSTANCE, t), version, hoy).getValue(); if (n instanceof CompoundTag c) t = c; } catch (RuntimeException e) { /* se usa como vino */ }
        String nombre = t.getStringOr("id", t.getStringOr("Name", "minecraft:air")); Identifier id = Identifier.tryParse(nombre); Block b = id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null); if (b == null) { faltan.add(nombre); return AIRE; }
        CompoundTag v0 = t; BlockState s = b.defaultBlockState(); CompoundTag p = t.getCompound("properties").orElseGet(() -> v0.getCompoundOrEmpty("Properties")); for (String k : p.keySet()) { Property<?> q = b.getStateDefinition().getProperty(k); if (q != null) s = poner(s, q, p.getStringOr(k, "")); }
        return Reglas.normal(s);
    }
    private static <T extends Comparable<T>> BlockState poner(BlockState s, Property<T> p, String v) { return p.getValue(v).map(x -> s.setValue(p, x)).orElse(s); }
}
