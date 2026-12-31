package pergamino.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import pergamino.core.Plano;
import pergamino.core.Reglas;

/** El plano apoyado en el mundo: donde esta, para donde mira, que capas se ven y que falta poner. */
public final class Obra {
    public static final byte NADA = 0, FALTA = 1, BIEN = 2, OTRO = 3, GIRADO = 4;
    public static final int TODAS = 0, UNA = 1, HASTA = 2;
    private static final Rotation[] GIROS = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};
    /** Lo que se le pide al jugador de un material: en total, y lo que todavia falta. */
    public record Material(Item item, int total, int falta) { }

    public final Plano plano; public final String archivo;
    private BlockPos lugar; private int giro, capaModo, capa; private boolean espejo;
    /** Medidas ya giradas. */ public int ax, ay, az;
    private BlockState[] paleta; private Reglas.Costo[] costos; private byte[] estado; private int[] faltan; private int hechos, total, mal, girados; private int cursor; private boolean entero;
    /** Pedazos de 16 de lado que hay que volver a dibujar. */ boolean[] sucio; int sx, sy, sz; /** Cambia cuando el dibujo viejo ya no sirve. */ int version;

    public Obra(Plano p, String archivo, BlockPos lugar) { plano = p; this.archivo = archivo; this.lugar = lugar; capa = 0; armar(); }

    // ---- mover y girar
    public BlockPos lugar() { return lugar; } public int giro() { return giro; } public boolean espejo() { return espejo; } public int capaModo() { return capaModo; } public int capa() { return capa; }
    public void mover(int x, int y, int z) { lugar = lugar.offset(x, y, z); reiniciar(); }
    public void llevar(BlockPos p) { lugar = p; reiniciar(); }
    /** Gira sobre su centro. */
    public void girar(int g) { int cx = lugar.getX() * 2 + ax, cz = lugar.getZ() * 2 + az; giro = giro + g & 3; armar(); lugar = new BlockPos(Math.floorDiv(cx - ax, 2), lugar.getY(), Math.floorDiv(cz - az, 2)); }
    public void espejar() { espejo = !espejo; armar(); }
    public void restaurar(int giro, boolean espejo, int modo, int capa) { this.giro = giro & 3; this.espejo = espejo; capaModo = Math.clamp(modo, 0, 2); armar(); this.capa = Math.clamp(capa, 0, ay - 1); }
    public void capas(int modo) { capaModo = modo; todoSucio(); }
    public void capa(int c) { capa = Math.clamp(c, 0, ay - 1); if (capaModo == TODAS) capaModo = HASTA; todoSucio(); }
    public boolean seVe(int y) { return capaModo == TODAS || (capaModo == UNA ? y == capa : y <= capa); }

    private void armar() {
        boolean cruzado = (giro & 1) == 1; ax = cruzado ? plano.az : plano.ax; ay = plano.ay; az = cruzado ? plano.ax : plano.az; paleta = new BlockState[plano.paleta.length]; costos = new Reglas.Costo[paleta.length];
        for (int i = 0; i < paleta.length; i++) { BlockState s = plano.paleta[i]; if (espejo) s = s.mirror(Mirror.FRONT_BACK); paleta[i] = s.rotate(GIROS[giro]); costos[i] = Reglas.costo(paleta[i]); }
        sx = ax + 15 >> 4; sy = ay + 15 >> 4; sz = az + 15 >> 4; sucio = new boolean[sx * sy * sz]; estado = new byte[ax * ay * az]; version++; reiniciar();
    }
    private void reiniciar() {
        java.util.Arrays.fill(estado, NADA); faltan = plano.cuantos.clone(); hechos = mal = girados = 0; total = 0; for (int i = 1; i < paleta.length; i++) if (costos[i] != null) total += plano.cuantos[i]; cursor = 0; entero = false; todoSucio();
    }
    void todoSucio() { java.util.Arrays.fill(sucio, true); }

    // ---- preguntas, en coordenadas de la obra
    public boolean adentro(int x, int y, int z) { return x >= 0 && y >= 0 && z >= 0 && x < ax && y < ay && z < az; }
    private int indice(int x, int y, int z) { return (y * az + z) * ax + x; }
    private int tipo(int x, int y, int z) {
        int a, b; switch (giro) { case 0 -> { a = x; b = z; } case 1 -> { a = z; b = plano.az - 1 - x; } case 2 -> { a = plano.ax - 1 - x; b = plano.az - 1 - z; } default -> { a = plano.ax - 1 - z; b = x; } }
        if (espejo) a = plano.ax - 1 - a; return plano.datos[plano.indice(a, y, b)];
    }
    public BlockState bloque(int x, int y, int z) { return paleta[tipo(x, y, z)]; }
    /** Como esta ese lugar; si todavia no se miro, cuenta como que falta. */
    public byte estado(int x, int y, int z) { byte e = estado[indice(x, y, z)]; return e != NADA ? e : tipo(x, y, z) == 0 ? NADA : FALTA; }
    public BlockPos mundo(int x, int y, int z) { return lugar.offset(x, y, z); }
    public Vec3 centro() { return new Vec3(lugar.getX() + ax / 2.0, lugar.getY() + ay / 2.0, lugar.getZ() + az / 2.0); }
    public int total() { return total; } public int hechos() { return hechos; } public int mal() { return mal; } public int girados() { return girados; }
    /** Ya se miro todo el plano por lo menos una vez. */ public boolean mirado() { return entero; }

    // ---- comparar con el mundo
    private void mirar(ClientLevel n, int x, int y, int z, BlockPos.MutableBlockPos p) {
        int t = tipo(x, y, z); if (t == 0) return; p.set(lugar.getX() + x, lugar.getY() + y, lugar.getZ() + z); int i = indice(x, y, z); byte antes = estado[i], ahora; if (!n.isLoaded(p)) return;
        BlockState q = paleta[t], h = n.getBlockState(p); ahora = Reglas.iguales(q, h) ? BIEN : h.getBlock() == q.getBlock() && !h.liquid() ? GIRADO : h.canBeReplaced() ? FALTA : OTRO; if (ahora == antes) return;
        if (costos[t] != null) { if (antes == BIEN) { hechos--; faltan[t]++; } else if (antes == OTRO) mal--; else if (antes == GIRADO) girados--; if (ahora == BIEN) { hechos++; faltan[t]--; } else if (ahora == OTRO) mal++; else if (ahora == GIRADO) girados++; }
        estado[i] = ahora; if (antes == NADA && ahora == FALTA) return; ensuciar(x, y, z);
    }
    private void ensuciar(int x, int y, int z) {
        int a = x >> 4, b = y >> 4, c = z >> 4; sucio[(b * sz + c) * sx + a] = true; int u = x & 15, v = y & 15, w = z & 15;
        if (u == 0 && a > 0) sucio[(b * sz + c) * sx + a - 1] = true; if (u == 15 && a < sx - 1) sucio[(b * sz + c) * sx + a + 1] = true; if (w == 0 && c > 0) sucio[(b * sz + c - 1) * sx + a] = true; if (w == 15 && c < sz - 1) sucio[(b * sz + c + 1) * sx + a] = true; if (v == 0 && b > 0) sucio[((b - 1) * sz + c) * sx + a] = true; if (v == 15 && b < sy - 1) sucio[((b + 1) * sz + c) * sx + a] = true;
    }
    /** Para la prueba. */ public void tick2(ClientLevel n, BlockPos j) { tick(n, j); }
    /** Cada tick mira lo que el jugador tiene cerca, y un poco mas de lo que queda lejos. */
    void tick(ClientLevel n, BlockPos j) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(); int r = 7, jx = j.getX() - lugar.getX(), jy = j.getY() - lugar.getY(), jz = j.getZ() - lugar.getZ();
        for (int y = Math.max(0, jy - r); y <= Math.min(ay - 1, jy + r); y++) for (int z = Math.max(0, jz - r); z <= Math.min(az - 1, jz + r); z++) for (int x = Math.max(0, jx - r); x <= Math.min(ax - 1, jx + r); x++) mirar(n, x, y, z, p);
        long hasta = System.nanoTime() + (entero ? 1_000_000L : 5_000_000L); int fin = estado.length, dados = 0;
        while (dados < fin) { for (int k = 0; k < 512 && dados < fin; k++, dados++) { int i = cursor; mirar(n, i % ax, i / ax / az, i / ax % az, p); if (++cursor >= fin) { cursor = 0; entero = true; } } if (System.nanoTime() > hasta) break; }
    }

    // ---- materiales
    /** De lo que mas falta a lo que menos. */
    public List<Material> materiales() {
        Map<Item, int[]> m = new LinkedHashMap<>();
        for (int i = 1; i < paleta.length; i++) { Reglas.Costo c = costos[i]; if (c == null || plano.cuantos[i] == 0) continue; sumar(m, c.item(), plano.cuantos[i] * c.n(), faltan[i] * c.n()); if (c.extra() != null) sumar(m, c.extra(), plano.cuantos[i], faltan[i]); }
        List<Material> r = new ArrayList<>(); m.forEach((i, v) -> r.add(Reglas.noSeGasta(i) ? new Material(i, 1, Math.min(1, v[1])) : new Material(i, v[0], v[1])));
        r.sort((a, b) -> a.falta != b.falta ? Integer.compare(b.falta, a.falta) : Integer.compare(b.total, a.total)); return r;
    }
    private static void sumar(Map<Item, int[]> m, Item i, int t, int f) { int[] v = m.computeIfAbsent(i, k -> new int[2]); v[0] += t; v[1] += f; }
}
