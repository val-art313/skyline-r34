package pergamino.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pergamino.Pergamino;
import pergamino.PergaminoItem;
import pergamino.Poner;
import pergamino.client.ui.GuardarScreen;
import pergamino.client.ui.PanelScreen;
import pergamino.core.Lector;
import pergamino.core.Plano;
import pergamino.core.Reglas;

/** Todo lo que el jugador tiene elegido, las teclas, y la colocacion al instante. */
public final class Cliente {
    public static final Logger LOG = LoggerFactory.getLogger("Pergamino Constructor"); /** Hasta donde se dibuja, en bloques. */ static final int ALCANCE = 112; public static final int[] PASOS = {1, 5, 10, 50}, ALFAS = {45, 70, 90};
    /** La esquina de lo que se esta por guardar. */ public static final class Marca { public BlockPos a, b; }
    /** El bloque del plano que se esta mirando. */ public record Blanco(BlockPos lugar, int x, int y, int z, BlockState bloque, Item item, boolean tiene) { }

    public static KeyMapping panel, rayo; public static Path carpeta, ajustes;
    public static Obra obra; public static Marca marca; public static Blanco blanco; public static boolean instante, fijada, errores = true; public static int pincel, alfa = 70, paso = 1; private static net.minecraft.resources.ResourceKey<Level> dimension; private static String mundo = ""; private static int tick, puso = -99; private static final Map<Long, Integer> mandados = new HashMap<>();
    private static List<Obra.Material> lista = List.of(); private static Obra listaDe; private static int listaTick = -99; /** Lo que falta pegar en creativo. */ private static int pega = -1;
    private Cliente() { }
    public static Component texto(String k, Object... a) { return Component.translatable(Pergamino.ID + "." + k, a); }
    public static void aviso(Component c) { Minecraft m = Minecraft.getInstance(); if (m.gui != null) m.gui.hud.setOverlayMessage(c, false); }

    // ---- arranque
    public static void init(Path juego) {
        carpeta = juego.resolve("schematics"); ajustes = juego.resolve("config").resolve(Pergamino.ID); PergaminoItem.abrir = () -> { if (marca == null && !recien() && !(instante && obra != null)) abrir(); }; PergaminoItem.traer = p -> { if (obra != null) { llevar(p); aviso(texto("traida")); } else abrir(); };
        try { Files.createDirectories(carpeta); } catch (IOException e) { LOG.warn("No se pudo crear la carpeta schematics", e); }
        Properties q = cargar(ajustes.resolve("ajustes.properties")); fijada = si(q, "fijada", false); instante = si(q, "instante", false); errores = si(q, "errores", true); pincel = Math.clamp(num(q, "pincel", 0), 0, 2); alfa = Math.clamp(num(q, "alfa", 70), 20, 100); paso = Math.max(1, num(q, "paso", 1));
    }
    public static KeyMapping[] teclas(KeyMapping.Category c) { panel = new KeyMapping("key." + Pergamino.ID + ".panel", InputConstants.KEY_Z, c); rayo = new KeyMapping("key." + Pergamino.ID + ".instante", InputConstants.KEY_B, c); return new KeyMapping[]{panel, rayo}; }
    private static Properties cargar(Path p) { Properties q = new Properties(); if (Files.isRegularFile(p)) try (Reader r = Files.newBufferedReader(p)) { q.load(r); } catch (IOException | IllegalArgumentException e) { LOG.warn("No se pudo leer {}", p, e); } return q; }
    private static void escribir(Path p, Properties q) { try { Files.createDirectories(p.getParent()); try (Writer w = Files.newBufferedWriter(p)) { q.store(w, "Pergamino Constructor"); } } catch (IOException e) { LOG.warn("No se pudo guardar {}", p, e); } }
    private static int num(Properties q, String k, int d) { try { return Integer.parseInt(q.getProperty(k, "" + d)); } catch (NumberFormatException e) { return d; } }
    private static boolean si(Properties q, String k, boolean d) { return Boolean.parseBoolean(q.getProperty(k, "" + d)); }
    public static void guardarAjustes() { Properties q = new Properties(); q.setProperty("fijada", "" + fijada); q.setProperty("instante", "" + instante); q.setProperty("errores", "" + errores); q.setProperty("pincel", "" + pincel); q.setProperty("alfa", "" + alfa); q.setProperty("paso", "" + paso); escribir(ajustes.resolve("ajustes.properties"), q); }
    /** Recuerda por mundo que construccion hay y donde quedo. */
    public static void guardarObra() {
        if (mundo.isEmpty()) return; Path p = ajustes.resolve("mundos").resolve(mundo + ".properties"); if (obra == null) { try { Files.deleteIfExists(p); } catch (IOException e) { LOG.warn("No se pudo borrar {}", p, e); } return; }
        Properties q = new Properties(); BlockPos l = obra.lugar(); q.setProperty("archivo", obra.archivo); q.setProperty("x", "" + l.getX()); q.setProperty("y", "" + l.getY()); q.setProperty("z", "" + l.getZ()); q.setProperty("giro", "" + obra.giro()); q.setProperty("espejo", "" + obra.espejo()); q.setProperty("capaModo", "" + obra.capaModo()); q.setProperty("capa", "" + obra.capa()); q.setProperty("dimension", dimension == null ? "" : dimension.identifier().toString()); escribir(p, q);
    }
    private static String nombreMundo(Minecraft m) {
        String s = "mundo"; if (m.getSingleplayerServer() != null) { Path p = m.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName(); if (p != null) s = "solo-" + p; } else if (m.getCurrentServer() != null) s = "server-" + m.getCurrentServer().ip; return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    // ---- la construccion elegida
    public static boolean aca(ClientLevel n) { return dimension != null && dimension.equals(n.dimension()); }
    /** Abre un archivo: una ruta adentro de schematics, o "ejemplo:nombre" para los que trae el mod. */
    public static Plano leer(String archivo) throws IOException {
        if (archivo.startsWith("ejemplo:")) { String n = archivo.substring(8); try (InputStream e = Cliente.class.getResourceAsStream("/assets/" + Pergamino.ID + "/ejemplos/" + n + ".litematic")) { if (e == null) throw new IOException("no esta el ejemplo " + n); return Lector.leer(e, n); } }
        Path p = carpeta.resolve(archivo).normalize(); if (!p.startsWith(carpeta.normalize())) throw new IOException("fuera de la carpeta"); String n = p.getFileName().toString(); int k = n.lastIndexOf('.'); try (InputStream e = Files.newInputStream(p)) { return Lector.leer(e, k > 0 ? n.substring(0, k) : n); }
    }
    /** Pone la construccion adelante del jugador, apoyada en el piso. */
    public static void elegir(Plano p, String archivo) {
        Minecraft m = Minecraft.getInstance(); if (m.player == null || m.level == null) return; obra = new Obra(p, archivo, BlockPos.ZERO); dimension = m.level.dimension(); mandados.clear(); pega = -1; adelante(m.player); guardarObra(); aviso(texto("elegida", p.nombre));
    }
    private static void adelante(LocalPlayer j) {
        Direction d = j.getDirection(); BlockPos p = j.blockPosition(); int x = p.getX() - obra.ax / 2, z = p.getZ() - obra.az / 2, s = 3;
        switch (d) { case NORTH -> z = p.getZ() - obra.az - s + 1; case SOUTH -> z = p.getZ() + s; case WEST -> x = p.getX() - obra.ax - s + 1; default -> x = p.getX() + s; } obra.llevar(new BlockPos(x, p.getY(), z));
    }
    public static void traer() { Minecraft m = Minecraft.getInstance(); if (obra == null || m.player == null || m.level == null) return; dimension = m.level.dimension(); adelante(m.player); cambio(); }
    private static void llevar(BlockPos p) { dimension = Minecraft.getInstance().level.dimension(); obra.llevar(p); cambio(); }
    /** Despues de mover o girar. */ public static void cambio() { mandados.clear(); pega = -1; guardarObra(); }
    public static void quitar() { obra = null; blanco = null; pega = -1; guardarObra(); }
    private static void entrar(Minecraft m, String nombre) {
        mundo = nombre; obra = null; blanco = null; marca = null; pega = -1; mandados.clear(); if (nombre.isEmpty()) return; Properties q = cargar(ajustes.resolve("mundos").resolve(nombre + ".properties")); String a = q.getProperty("archivo", ""), d = q.getProperty("dimension", ""); if (a.isEmpty()) return;
        CompletableFuture.supplyAsync(() -> { try { return leer(a); } catch (IOException | RuntimeException e) { LOG.warn("No se pudo volver a abrir {}", a, e); return null; } }).thenAcceptAsync(p -> {
            if (p == null || obra != null || !mundo.equals(nombre)) return; Obra o = new Obra(p, a, new BlockPos(num(q, "x", 0), num(q, "y", 0), num(q, "z", 0))); o.restaurar(num(q, "giro", 0), si(q, "espejo", false), num(q, "capaModo", 0), num(q, "capa", 0)); net.minecraft.resources.Identifier i = net.minecraft.resources.Identifier.tryParse(d); dimension = i == null ? Level.OVERWORLD : net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, i); obra = o;
        }, m);
    }

    // ---- cada tick
    public static void abrir() { Minecraft m = Minecraft.getInstance(); m.gui.setScreen(new PanelScreen()); }
    public static void tick(Minecraft m) {
        tick++; boolean z = false, b = false; while (panel.consumeClick()) z = true; while (rayo.consumeClick()) b = true;
        if (m.level == null || m.player == null) { if (!mundo.isEmpty()) entrar(m, ""); return; } if (mundo.isEmpty()) entrar(m, nombreMundo(m));
        if (m.gui.screen() == null) {
            if (z && marca != null) { if (marca.a != null && marca.b != null) m.gui.setScreen(new GuardarScreen()); else { marca = null; aviso(texto("marcar.nada")); } }
            else if (z) { if (Pergamino.enMano(m.player)) abrir(); else aviso(texto("no.mano")); }
            if (b) { if (Pergamino.lleva(m.player)) { instante = !instante; guardarAjustes(); aviso(texto(instante ? "instante.si" : "instante.no")); } else aviso(texto("no.pergamino")); }
        }
        if (obra != null && aca(m.level)) { obra.tick(m.level, m.player.blockPosition()); if (tick % 20 == 0) mandados.values().removeIf(t -> tick - t > 12); blanco = instante && marca == null && m.gui.screen() == null && !m.player.isSpectator() && Pergamino.lleva(m.player) ? buscar(m) : null; if (pega >= 0) pegarMas(m); } else blanco = null;
        if (m.gui.screen() == null && marca != null) aviso(texto(marca.a == null && marca.b == null ? "marcar.1" : marca.a == null || marca.b == null ? "marcar.2" : "marcar.3", m.options.keyAttack.getTranslatedKeyMessage(), m.options.keyUse.getTranslatedKeyMessage(), panel.getTranslatedKeyMessage()));
    }
    /** La lista de materiales, que se rehace dos veces por segundo. */
    public static List<Obra.Material> materiales() { if (obra == null) return List.of(); if (listaDe != obra || tick - listaTick >= 10 || tick < listaTick) { listaDe = obra; listaTick = tick; lista = obra.materiales(); } return lista; }
    public static int tengo(Item i) { LocalPlayer j = Minecraft.getInstance().player; return j == null ? 0 : Poner.contar(j.getInventory(), i); }

    // ---- poner al instante
    private static boolean recien() { return tick - puso <= 6; }
    private static boolean esperando(BlockPos p) { Integer t = mandados.get(p.asLong()); return t != null && tick - t <= 10; }
    private static boolean pendiente(int x, int y, int z) {
        if (!obra.adentro(x, y, z) || !obra.seVe(y)) return false; byte e = obra.estado(x, y, z); if (e != Obra.FALTA && e != Obra.GIRADO) return false; BlockState s = obra.bloque(x, y, z); if (Reglas.secundaria(s)) { Direction d = Reglas.pareja(s); int a = x + d.getStepX(), b = y + d.getStepY(), c = z + d.getStepZ(); if (!obra.adentro(a, b, c) || Reglas.costo(obra.bloque(a, b, c)) == null) return false; return !esperando(obra.mundo(a, b, c)); }
        return Reglas.costo(s) != null && !esperando(obra.mundo(x, y, z));
    }
    private static Blanco hacer(int x, int y, int z) {
        BlockState s = obra.bloque(x, y, z); if (Reglas.secundaria(s)) { Direction d = Reglas.pareja(s); x += d.getStepX(); y += d.getStepY(); z += d.getStepZ(); s = obra.bloque(x, y, z); } Reglas.Costo c = Reglas.costo(s); LocalPlayer j = Minecraft.getInstance().player; boolean gratis = j.hasInfiniteMaterials() || obra.estado(x, y, z) == Obra.GIRADO; Item f = c.item(); boolean t = gratis || tengo(f) >= c.n(); if (t && !gratis && c.extra() != null && tengo(c.extra()) < 1) { t = false; f = c.extra(); } return new Blanco(obra.mundo(x, y, z), x, y, z, s, f, t);
    }
    /** El primer bloque del plano que cruza la mirada antes de chocar con algo de verdad. */
    private static Blanco buscar(Minecraft m) {
        LocalPlayer j = m.player; Vec3 o = j.getEyePosition(), d = j.getViewVector(1); double alcance = j.blockInteractionRange(); Vec3 fin = o.add(d.scale(alcance)); BlockHitResult h = m.level.clip(new ClipContext(o, fin, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, j)); double tope = h.getType() == HitResult.Type.MISS ? alcance : h.getLocation().distanceTo(o); BlockPos l = obra.lugar(); double mejor = 1e9; int[] forma = null, entero = null, detras = null; boolean atraviesa = h.getType() != HitResult.Type.MISS && puesto(m, h.getBlockPos());
        // recorre las casillas que atraviesa la linea
        int x = (int) Math.floor(o.x), y = (int) Math.floor(o.y), z = (int) Math.floor(o.z), ex = d.x > 0 ? 1 : -1, ey = d.y > 0 ? 1 : -1, ez = d.z > 0 ? 1 : -1; double ix = d.x == 0 ? 1e9 : Math.abs(1 / d.x), iy = d.y == 0 ? 1e9 : Math.abs(1 / d.y), iz = d.z == 0 ? 1e9 : Math.abs(1 / d.z), tx = (ex > 0 ? x + 1 - o.x : o.x - x) * ix, ty = (ey > 0 ? y + 1 - o.y : o.y - y) * iy, tz = (ez > 0 ? z + 1 - o.z : o.z - z) * iz, t = 0;
        while (t <= (atraviesa ? alcance : tope + 1e-3)) {
            int a = x - l.getX(), b = y - l.getY(), c = z - l.getZ();
            if (t > tope + 1e-3) { if (forma != null || entero != null) break; if (pendiente(a, b, c)) { detras = new int[]{a, b, c}; break; } }
            else if (pendiente(a, b, c)) { if (entero == null) entero = new int[]{a, b, c}; BlockPos p = new BlockPos(x, y, z); VoxelShape v; try { v = obra.bloque(a, b, c).getShape(m.level, p); } catch (RuntimeException e) { v = net.minecraft.world.phys.shapes.Shapes.block(); } if (v.isEmpty()) v = net.minecraft.world.phys.shapes.Shapes.block(); BlockHitResult r = v.clip(o, fin, p); double k = r == null ? 1e9 : r.getLocation().distanceTo(o); if (k < mejor && k <= tope + .02) { mejor = k; forma = new int[]{a, b, c}; } }
            if (forma != null && t > mejor) break; if (tx < ty && tx < tz) { x += ex; t = tx; tx += ix; } else if (ty < tz) { y += ey; t = ty; ty += iy; } else { z += ez; t = tz; tz += iz; }
        }
        if (forma != null) return hacer(forma[0], forma[1], forma[2]);
        // si no, donde iria un bloque puesto a mano
        if (h.getType() != HitResult.Type.MISS) { BlockPos p = h.getBlockPos(); if (!m.level.getBlockState(p).canBeReplaced()) p = p.relative(h.getDirection()); int a = p.getX() - l.getX(), b = p.getY() - l.getY(), c = p.getZ() - l.getZ(); if (pendiente(a, b, c)) return hacer(a, b, c); }
        if (entero == null) entero = detras; return entero == null ? null : hacer(entero[0], entero[1], entero[2]);
    }
    /** Un bloque del plano ya bien puesto, que no se abre ni guarda nada: se puede mirar a traves para llenar lo que quedo tapado. */
    private static boolean puesto(Minecraft m, BlockPos p) { BlockPos l = obra.lugar(); int a = p.getX() - l.getX(), b = p.getY() - l.getY(), c = p.getZ() - l.getZ(); return obra.adentro(a, b, c) && obra.estado(a, b, c) == Obra.BIEN && !(m.level.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.EntityBlock) && !m.level.getBlockState(p).hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN); }
    /** El clic de usar. Verdadero si fue para el pergamino y el juego no tiene que hacer nada mas. */
    public static boolean usar(Minecraft m) {
        if (m.player == null || m.level == null) return false; if (marca != null) { BlockPos p = apuntado(m); if (p != null) marca.b = p; return true; }
        if (obra == null || !instante || !aca(m.level) || m.player.isSpectator() || !Pergamino.lleva(m.player)) return false; Blanco b = buscar(m); blanco = b; if (b == null) return recien(); // al terminar, que el mismo clic no abra un cofre
        if (!b.tiene) { puso = tick; aviso(texto("no.falta", new net.minecraft.world.item.ItemStack(b.item).getHoverName())); return true; }
        List<Blanco> van = new ArrayList<>(); van.add(b); if (pincel > 0) alrededor(m, b, van); van.sort((p, q) -> { int k = Integer.compare(p.y, q.y); return k != 0 ? k : Boolean.compare(!p.bloque.isSolidRender(), !q.bloque.isSolidRender()); }); long[] d = new long[van.size()]; int[] q = new int[d.length];
        for (int i = 0; i < d.length; i++) { d[i] = van.get(i).lugar.asLong(); q[i] = Block.getId(van.get(i).bloque); mandados.put(d[i], tick); } Pergamino.alServidor.accept(new Poner(d, q, false)); puso = tick; if (tick % 4 == 0 || !m.player.isSwinging()) m.player.swing(InteractionHand.MAIN_HAND, m.player.getMainHandItem().getInteractAnimation(), false); return true;
    }
    /** Los de al lado, mientras alcancen los materiales. */
    private static void alrededor(Minecraft m, Blanco b, List<Blanco> van) {
        Map<Item, Integer> uso = new HashMap<>(); Reglas.Costo k = Reglas.costo(b.bloque); uso.merge(k.item(), k.n(), Integer::sum); boolean gratis = m.player.hasInfiniteMaterials(); List<int[]> cerca = new ArrayList<>(); for (int y = -pincel; y <= pincel; y++) for (int z = -pincel; z <= pincel; z++) for (int x = -pincel; x <= pincel; x++) if (x != 0 || y != 0 || z != 0) cerca.add(new int[]{x, y, z}); cerca.sort((p, q) -> Integer.compare(p[0] * p[0] + p[1] * p[1] + p[2] * p[2], q[0] * q[0] + q[1] * q[1] + q[2] * q[2]));
        for (int[] c : cerca) { int x = b.x + c[0], y = b.y + c[1], z = b.z + c[2]; if (van.size() >= Poner.MANO || !pendiente(x, y, z) || Reglas.secundaria(obra.bloque(x, y, z))) continue; Blanco n = hacer(x, y, z); if (!n.tiene || !m.player.isWithinBlockInteractionRange(n.lugar, Poner.MARGEN - .1)) continue; Reglas.Costo t = Reglas.costo(n.bloque); if (!gratis && !Reglas.noSeGasta(t.item()) && uso.getOrDefault(t.item(), 0) + t.n() > tengo(t.item())) continue; uso.merge(t.item(), t.n(), Integer::sum); van.add(n); }
    }

    // ---- marcar un pedazo del mundo para guardarlo
    private static BlockPos apuntado(Minecraft m) { return m.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK ? h.getBlockPos() : m.player.blockPosition(); }
    public static boolean golpear(Minecraft m) { if (marca == null || m.player == null) return false; marca.a = apuntado(m); return true; }

    // ---- pegar todo, en creativo
    public static void pegar() { pega = 0; }
    private static void pegarMas(Minecraft m) {
        int n = obra.ax * obra.ay * obra.az; List<Long> d = new ArrayList<>(); List<Integer> q = new ArrayList<>(); while (pega < n && d.size() < Poner.PEGA) { int i = pega++, x = i % obra.ax, z = i / obra.ax % obra.az, y = i / obra.ax / obra.az; BlockState s = obra.bloque(x, y, z); if (s.isAir() || !obra.seVe(y) || obra.estado(x, y, z) == Obra.BIEN) continue; d.add(obra.mundo(x, y, z).asLong()); q.add(Block.getId(s)); }
        if (!d.isEmpty()) Pergamino.alServidor.accept(new Poner(d.stream().mapToLong(k -> k).toArray(), q.stream().mapToInt(k -> k).toArray(), true)); if (pega >= n) { pega = -1; aviso(texto("pegada")); }
    }
    public static AABB caja() { BlockPos l = obra.lugar(); return new AABB(l.getX(), l.getY(), l.getZ(), l.getX() + obra.ax, l.getY() + obra.ay, l.getZ() + obra.az); }
}
