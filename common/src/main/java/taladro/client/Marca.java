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
import taladro.Taladradora;
import taladro.Zona;

/** El area marcada: los bloques que se van a romper, uno por uno, y el contorno del corte. Usa la misma Zona que el servidor. */
public final class Marca {
    /** Una cara a la vista: bloque, lado y si es irrompible. */ private record Cara(int x, int y, int z, Direction d, boolean dura) { }
    private final List<Cara> caras = new ArrayList<>(); public final List<BlockPos> bloques = new ArrayList<>(); public int duros; private final Vec3 a, b; private final float avance; private final boolean prendida; public final BlockPos origen;

    Marca(Taladradora t) {
        Zona z = t.zona(); Level l = t.level(); prendida = t.es(Taladradora.PRENDIDA); avance = t.avance(); origen = t.blockPosition(); LongOpenHashSet todos = new LongOpenHashSet(); List<Boolean> dura = new ArrayList<>(); int w = z.modo.ancho(), h = z.modo.alto(), fin = z.proxima(l);
        for (int n = z.desde; n <= fin; n++) for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) { BlockPos p = z.bloque(n, i, j); int k = Zona.tipo(l, p, l.getBlockState(p)); if (k == Zona.ROMPE || k == Zona.DURO) { todos.add(p.asLong()); bloques.add(p); dura.add(k == Zona.DURO); if (k == Zona.DURO) duros++; } }
        for (int i = 0; i < bloques.size(); i++) { BlockPos p = bloques.get(i); for (Direction d : Direction.values()) if (!todos.contains(p.relative(d).asLong())) caras.add(new Cara(p.getX() - origen.getX(), p.getY() - origen.getY(), p.getZ() - origen.getZ(), d, dura.get(i))); }
        BlockPos p = z.bloque(fin, 0, 0), q = z.bloque(fin, w - 1, h - 1); Vec3 o = Vec3.atLowerCornerOf(origen); a = new Vec3(Math.min(p.getX(), q.getX()), Math.min(p.getY(), q.getY()), Math.min(p.getZ(), q.getZ())).subtract(o); b = new Vec3(Math.max(p.getX(), q.getX()) + 1, Math.max(p.getY(), q.getY()) + 1, Math.max(p.getZ(), q.getZ()) + 1).subtract(o);
    }
    /** Caras y cuadricula, apoyadas sobre los bloques. */
    void bloques(PoseStack.Pose q, VertexConsumer v, float pulso) {
        int rgb = prendida ? mezcla(0xFFA21F, 0xFF4A1C, avance) : 0xFFC94D, fondo = (int) ((prendida ? .20F + .30F * avance : .13F) * 255 + pulso * 14) << 24, linea = (int) ((prendida ? .92F : .62F) * 255) << 24;
        for (Cara c : caras) { int k = c.dura ? 0xE01818 : rgb; cuadro(q, v, c, .012F, 0, 0, 1, 1, k | (c.dura ? 0x70000000 : fondo)); float g = .032F; int m = k | linea; cuadro(q, v, c, .016F, 0, 0, 1, g, m); cuadro(q, v, c, .016F, 0, 1 - g, 1, 1, m); cuadro(q, v, c, .016F, 0, g, g, 1 - g, m); cuadro(q, v, c, .016F, 1 - g, g, 1, 1 - g, m); }
    }
    /** El contorno del corte, que se ve tambien a traves de los bloques. */
    void contorno(PoseStack.Pose q, VertexConsumer v) {
        int c = (prendida ? 0xFF7A1C : 0xFFD36B) | (prendida ? 0xA0000000 : 0x78000000); float g = .025F, x0 = (float) a.x, y0 = (float) a.y, z0 = (float) a.z, x1 = (float) b.x, y1 = (float) b.y, z1 = (float) b.z;
        for (int i = 0; i < 4; i++) { float x = (i & 1) == 0 ? x0 : x1, y = (i & 2) == 0 ? y0 : y1, z = (i & 2) == 0 ? z0 : z1, yy = (i & 1) == 0 ? y0 : y1; caja(q, v, x - g, y - g, z0, x + g, y + g, z1, c); caja(q, v, x - g, y0, z - g, x + g, y1, z + g, c); caja(q, v, x0, yy - g, z - g, x1, yy + g, z + g, c); }
    }
    private static int mezcla(int a, int b, float t) { int o = 0; for (int s = 0; s < 24; s += 8) o |= (int) ((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s; return o; }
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
