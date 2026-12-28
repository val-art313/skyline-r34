package taladro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import taladro.Pista;
import taladro.Taladradora;
import taladro.Zona;

/** El area marcada: los bloques que se van a romper, uno por uno, y el contorno del corte. Usa la misma Zona que el servidor. */
public final class Marca {
    /** Una cara a la vista: bloque, lado y si es irrompible. */ private record Cara(int x, int y, int z, Direction d, boolean dura) { }
    /** Modo de poner: en verde, los bloques del piso que se van a cambiar; apenas marcados, los que ya son iguales. */ private final boolean pone; public int iguales;
    /** Taladrando: la cuadricula avanza pareja con la maquina en vez de saltar de capa en capa (saltando, titila). */ public boolean plano; private int[][] celdas; private Direction dir, lado, arriba;
    private final List<Cara> caras = new ArrayList<>(), suelo = new ArrayList<>(); public final List<BlockPos> bloques = new ArrayList<>(); public int duros; public final boolean hondo; private final int ancho, alto; private final Vec3 a, b;  private final boolean prendida; public final BlockPos origen;

    Marca(Taladradora t) {
        Level l = t.level(); ancho = t.modo().ancho(); alto = t.modo().alto(); pone = t.modo().pone(); hondo = t.modo().hondo(); if (pone) {
            prendida = t.es(Taladradora.PONE); origen = t.blockPosition(); a = b = Vec3.ZERO; var m = TaladroClient.material(t); if (!Pista.sirve(m)) return;
            for (BlockPos p : Pista.piso(l, t.position(), t.giro, Pista.DESDE, Pista.VISTA, t.modo())) { boolean igual = hondo ? Pista.hecha(l, p, m) : l.getBlockState(p).is(m.getBlock()); if (igual) iguales++; else bloques.add(p); caras.add(new Cara(p.getX() - origen.getX(), p.getY() - origen.getY(), p.getZ() - origen.getZ(), Direction.UP, igual)); } return;
        }
        Zona z = t.zona(); prendida = t.es(Taladradora.PRENDIDA); origen = t.blockPosition(); LongOpenHashSet todos = new LongOpenHashSet(); List<Boolean> dura = new ArrayList<>(); int w = z.modo.ancho(), h = z.modo.alto(), fin = z.proxima(l);
        plano = prendida && t.es(Taladradora.LISTA); int marcar = z.modo.gigante() && prendida ? fin + 1 : fin; // los gigantes rompen la capa por partes: donde ya no esta, se ve la siguiente
        for (int n = z.desde; n <= marcar; n++) for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) { BlockPos p = z.bloque(n, i, j); int k = Zona.tipo(l, p, l.getBlockState(p)); if (k == Zona.ROMPE || k == Zona.DURO) { todos.add(p.asLong()); bloques.add(p); dura.add(k == Zona.DURO); if (k == Zona.DURO) duros++; } }
        for (int i = 0; i < bloques.size(); i++) { BlockPos p = bloques.get(i); if (!plano) for (Direction d : Direction.values()) if (!todos.contains(p.relative(d).asLong())) caras.add(new Cara(p.getX() - origen.getX(), p.getY() - origen.getY(), p.getZ() - origen.getZ(), d, dura.get(i))); }
        if (plano) { dir = z.dir; lado = positiva(z.frente.getClockWise()); arriba = z.horizontal() ? Direction.UP : positiva(z.frente); celdas = new int[w][h]; for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) for (int n = z.hasta + 1; n <= z.hasta + 4; n++) { BlockPos p = z.bloque(n, i, j); int k = Zona.tipo(l, p, l.getBlockState(p)); if (k == Zona.ROMPE || k == Zona.DURO) { celdas[i][j] = k; break; } } }
        if (z.modo.doble()) { var m = TaladroClient.material(t); if (Pista.sirve(m)) for (BlockPos p : z.suelo(z.desde, fin)) { var e = l.getBlockState(p); if (Pista.cambia(l, p, e) && !l.getBlockState(p.above()).isCollisionShapeFullBlock(l, p.above())) suelo.add(new Cara(p.getX() - origen.getX(), p.getY() - origen.getY(), p.getZ() - origen.getZ(), Direction.UP, e.is(m.getBlock()))); } }
        BlockPos p = z.bloque(fin, 0, 0), q = z.bloque(fin, w - 1, h - 1); Vec3 o = Vec3.atLowerCornerOf(origen); a = new Vec3(Math.min(p.getX(), q.getX()), Math.min(p.getY(), q.getY()), Math.min(p.getZ(), q.getZ())).subtract(o); b = new Vec3(Math.max(p.getX(), q.getX()) + 1, Math.max(p.getY(), q.getY()) + 1, Math.max(p.getZ(), q.getZ()) + 1).subtract(o);
    }
    /** Caras y cuadricula, apoyadas sobre los bloques. */
    void bloques(PoseStack.Pose q, VertexConsumer v, float alfa) {
        int rgb = prendida ? 0xFFA21F : 0xFFC94D, fondo = (int) ((prendida ? .26F : .15F) * alfa * 255) << 24, linea = (int) ((prendida ? .92F : .62F) * alfa * 255) << 24;
        if (pone) { verdes(q, v, caras); return; } verdes(q, v, suelo); if (alfa < .02F) return;
        for (Cara c : caras) { int k = c.dura ? 0xE01818 : rgb; cuadro(q, v, c, .012F, 0, 0, 1, 1, k | (c.dura ? (int) (112 * alfa) << 24 : fondo)); float g = .032F; int m = k | linea; cuadro(q, v, c, .016F, 0, 0, 1, g, m); cuadro(q, v, c, .016F, 0, 1 - g, 1, 1, m); cuadro(q, v, c, .016F, 0, g, g, 1 - g, m); cuadro(q, v, c, .016F, 1 - g, g, 1, 1 - g, m); }
    }
    /** Los que se van a poner. */
    private void verdes(PoseStack.Pose q, VertexConsumer v, List<Cara> l) {
        int base = prendida ? 0x5CFF6A : 0xB8F09A; for (Cara c : l) { float g = .035F; int m = base | (c.dura ? 0x38000000 : prendida ? 0xE0000000 : 0xA8000000); if (!c.dura) cuadro(q, v, c, .012F, 0, 0, 1, 1, base | (int) ((prendida ? .26F : .16F) * 255) << 24); cuadro(q, v, c, .016F, 0, 0, 1, g, m); cuadro(q, v, c, .016F, 0, 1 - g, 1, 1, m); cuadro(q, v, c, .016F, 0, g, g, 1 - g, m); cuadro(q, v, c, .016F, 1 - g, g, 1, 1 - g, m); }
    }
    /** El contorno del corte, que se ve tambien a traves de los bloques. */
    void contorno(PoseStack.Pose q, VertexConsumer v, float alfa) {
        if (pone) return; int c = (prendida ? 0xFF7A1C : 0xFFD36B) | (int) ((prendida ? 160 : 120) * alfa) << 24; float g = .025F, x0 = (float) a.x, y0 = (float) a.y, z0 = (float) a.z, x1 = (float) b.x, y1 = (float) b.y, z1 = (float) b.z;
        for (int i = 0; i < 4; i++) { float x = (i & 1) == 0 ? x0 : x1, y = (i & 2) == 0 ? y0 : y1, z = (i & 2) == 0 ? z0 : z1, yy = (i & 1) == 0 ? y0 : y1; caja(q, v, x - g, y - g, z0, x + g, y + g, z1, c); caja(q, v, x - g, y0, z - g, x + g, y1, z + g, c); caja(q, v, x0, yy - g, z - g, x1, yy + g, z + g, c); }
    }
    public boolean vacia() { for (int[] f : celdas) for (int k : f) if (k != 0) return false; return true; }
    private static Direction positiva(Direction d) { return d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? d : d.getOpposite(); }
    /** La cuadricula de adelante, a una distancia fija de la maquina: justo donde la broca toca la pared. */
    void frente(PoseStack.Pose q, VertexConsumer v, float lejos) {
        int w = celdas.length, h = celdas[0].length; float g = .032F, x0 = -w / 2F, y0 = -h / 2F; for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) { int k = celdas[i][j]; if (k == 0) continue; boolean dura = k == Zona.DURO; int c = dura ? 0xE01818 : 0xFFA21F, m = c | 0xEB000000; float a = x0 + i, b = y0 + j; tira(q, v, lejos, a + g, b + g, a + 1 - g, b + 1 - g, c | (dura ? 0x70000000 : 0x42000000)); tira(q, v, lejos, a, b, a + 1, b + g, m); tira(q, v, lejos, a, b + 1 - g, a + 1, b + 1, m); tira(q, v, lejos, a, b + g, a + g, b + 1 - g, m); tira(q, v, lejos, a + 1 - g, b + g, a + 1, b + 1 - g, m); }
        float r = .05F; int c = 0xD0FF7A1C; tira(q, v, lejos - .02F, x0, y0, -x0, y0 + r, c); tira(q, v, lejos - .02F, x0, -y0 - r, -x0, -y0, c); tira(q, v, lejos - .02F, x0, y0 + r, x0 + r, -y0 - r, c); tira(q, v, lejos - .02F, -x0 - r, y0 + r, -x0, -y0 - r, c);
    }
    private void tira(PoseStack.Pose q, VertexConsumer v, float d, float a0, float b0, float a1, float b1, int c) {
        boolean vuelta = (lado.getStepY() * arriba.getStepZ() - lado.getStepZ() * arriba.getStepY()) * dir.getStepX() + (lado.getStepZ() * arriba.getStepX() - lado.getStepX() * arriba.getStepZ()) * dir.getStepY() + (lado.getStepX() * arriba.getStepY() - lado.getStepY() * arriba.getStepX()) * dir.getStepZ() > 0;
        float[][] p = {{a0, b0}, {a1, b0}, {a1, b1}, {a0, b1}}; for (int i = 0; i < 4; i++) { float[] k = p[vuelta ? 3 - i : i]; punto(q, v, dir.getStepX() * d + lado.getStepX() * k[0] + arriba.getStepX() * k[1], dir.getStepY() * d + lado.getStepY() * k[0] + arriba.getStepY() * k[1], dir.getStepZ() * d + lado.getStepZ() * k[0] + arriba.getStepZ() * k[1], c); }
    }
    /** Andando con la broca apagada: un marco del tamano del corte que acompana a la maquina. */
    void suelto(PoseStack.Pose q, VertexConsumer v, float lejos, float eje, float alfa) {
        if (pone) return; int c = 0xFFD36B | (int) (150 * alfa) << 24; float g = .03F, x = ancho / 2F, y0 = -eje + .04F, y1 = y0 + alto; caja(q, v, -x - g, y0, lejos - g, -x + g, y1, lejos + g, c); caja(q, v, x - g, y0, lejos - g, x + g, y1, lejos + g, c); caja(q, v, -x, y0 - g, lejos - g, x, y0 + g, lejos + g, c); caja(q, v, -x, y1 - g, lejos - g, x, y1 + g, lejos + g, c);
    }
    /** Hasta donde rellena para abajo: el contorno de la tierra que va a poner, visto a traves del piso. Va pegado a la maquina para que no titile. */
    void profundo(PoseStack.Pose q, VertexConsumer v, float eje) {
        int c = (prendida ? 0x5CFF6A : 0xB8F09A) | 0x90000000; float g = .03F, x = .5F, y0 = -eje - Pista.HONDO, y1 = -eje, z0 = (float) Pista.DESDE, z1 = (float) Pista.VISTA;
        for (float a : new float[]{-x, x}) { caja(q, v, a - g, y0 - g, z0, a + g, y0 + g, z1, c); for (float z : new float[]{z0, z1}) caja(q, v, a - g, y0, z - g, a + g, y1, z + g, c); } for (float z : new float[]{z0, z1}) caja(q, v, -x, y0 - g, z - g, x, y0 + g, z + g, c);
    }
    private static void cuadro(PoseStack.Pose q, VertexConsumer v, Cara c, float e, float u0, float w0, float u1, float w1, int color) {
        float[][] p = {{u0, w0}, {u1, w0}, {u1, w1}, {u0, w1}}; Direction d = c.d; boolean mas = d.getAxisDirection() == Direction.AxisDirection.POSITIVE, vuelta = d.getAxis() == Direction.Axis.Y ? mas : !mas; float n = mas ? 1 + e : -e;
        for (int i = 0; i < 4; i++) { float[] k = p[vuelta ? 3 - i : i]; float x, y, z; switch (d.getAxis()) { case X -> { x = n; y = k[0]; z = k[1]; } case Y -> { x = k[0]; y = n; z = k[1]; } default -> { x = k[0]; y = k[1]; z = n; } } punto(q, v, c.x + x, c.y + y, c.z + z, color); }
    }
    private static void caja(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float z0, float x1, float y1, float z1, int c) {
        punto(q, v, x0, y0, z1, c); punto(q, v, x1, y0, z1, c); punto(q, v, x1, y1, z1, c); punto(q, v, x0, y1, z1, c); punto(q, v, x1, y0, z0, c); punto(q, v, x0, y0, z0, c); punto(q, v, x0, y1, z0, c); punto(q, v, x1, y1, z0, c);
        punto(q, v, x1, y0, z1, c); punto(q, v, x1, y0, z0, c); punto(q, v, x1, y1, z0, c); punto(q, v, x1, y1, z1, c); punto(q, v, x0, y0, z0, c); punto(q, v, x0, y0, z1, c); punto(q, v, x0, y1, z1, c); punto(q, v, x0, y1, z0, c);
        punto(q, v, x0, y1, z1, c); punto(q, v, x1, y1, z1, c); punto(q, v, x1, y1, z0, c); punto(q, v, x0, y1, z0, c); punto(q, v, x0, y0, z0, c); punto(q, v, x1, y0, z0, c); punto(q, v, x1, y0, z1, c); punto(q, v, x0, y0, z1, c);
    }
    private static void punto(PoseStack.Pose q, VertexConsumer v, float x, float y, float z, int c) { v.addVertex(q.pose(), x, y, z).setColor(c).setUv(.5F, .5F).setLight(LightCoordsUtil.FULL_BRIGHT); }
}
