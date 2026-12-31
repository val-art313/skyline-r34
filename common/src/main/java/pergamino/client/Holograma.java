package pergamino.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3fc;
import pergamino.Pergamino;

/** Dibuja la construccion en el mundo, morada y medio transparente, y marca lo que esta mal puesto. */
public final class Holograma {
    private static final Direction[] LADOS = Direction.values(); private static final RenderType BLOQUES = RenderTypes.text(TextureAtlas.LOCATION_BLOCKS), LISO = RenderTypes.text(Pergamino.id("textures/gui/blanco.png")), DETRAS = RenderTypes.textSeeThrough(Pergamino.id("textures/gui/blanco.png"));
    /** Tope de caras por cuadro, para que una construccion gigante no frene el juego. */ private static final int TOPE = 70000, VELO = 24000; private static final float CHICO = .0015F;
    /** El morado con el que se tine todo. */ private static final float R = .80F, G = .56F, B = 1F;
    /** Para la prueba. */ public static int caras, pedazos;

    /** Las caras de un pedazo de 16x16x16. */
    private static final class Pedazo {
        float[] v = new float[64 * 20]; int[] color = new int[64]; boolean[] liso = new boolean[64]; int n; int[] orden; long[] clave; double ox = 1e9, oy, oz; final List<int[]> marcas = new ArrayList<>(); int x0, y0, z0;
        void cara(float[] p, float[] uv, int c, boolean l) { if (n == color.length) { v = Arrays.copyOf(v, n * 40); color = Arrays.copyOf(color, n * 2); liso = Arrays.copyOf(liso, n * 2); } liso[n] = l; int o = n * 20; for (int i = 0; i < 4; i++) { v[o + i * 5] = p[i * 3]; v[o + i * 5 + 1] = p[i * 3 + 1]; v[o + i * 5 + 2] = p[i * 3 + 2]; v[o + i * 5 + 3] = uv[i * 2]; v[o + i * 5 + 4] = uv[i * 2 + 1]; } color[n++] = c; }
        /** De adelante para atras: asi se ve la cara de afuera y no un revoltijo. */
        void ordenar(double x, double y, double z) {
            ox = x; oy = y; oz = z; if (orden == null || orden.length < n) { orden = new int[n]; clave = new long[n]; }
            for (int i = 0; i < n; i++) { int o = i * 20; double a = (v[o] + v[o + 10]) * .5 - x, b = (v[o + 1] + v[o + 11]) * .5 - y, c = (v[o + 2] + v[o + 12]) * .5 - z; clave[i] = (long) Math.min(2e9, (a * a + b * b + c * c) * 256) << 32 | i; } Arrays.sort(clave, 0, n); for (int i = 0; i < n; i++) orden[i] = (int) clave[i];
        }
    }
    private Obra obra; private int version; private Pedazo[] pedazo; private final float[] p = new float[12], uv = new float[8]; private final List<BlockStateModelPart> partes = new ArrayList<>(); private final RandomSource azar = RandomSource.create(0);

    // ---- cada cuadro
    void dibujar(SubmitNodeCollector out, CameraRenderState cam) {
        Minecraft mc = Minecraft.getInstance(); PoseStack q = new PoseStack(); Vec3 c = cam.pos; caras = pedazos = 0; if (mc.level == null) return; Cliente.Marca s = Cliente.marca; if (s != null) seleccion(s, out, q, c);
        Obra o = Cliente.obra; if (o == null || !Cliente.aca(mc.level)) { obra = null; pedazo = null; return; } if (o != obra || version != o.version) { obra = o; version = o.version; pedazo = new Pedazo[o.sucio.length]; }
        BlockPos l = o.lugar(); double cx = c.x - l.getX(), cy = c.y - l.getY(), cz = c.z - l.getZ(); int alcance = Cliente.ALCANCE; List<long[]> cerca = new ArrayList<>();
        for (int b = 0, i = 0; b < o.sy; b++) for (int d = 0; d < o.sz; d++) for (int a = 0; a < o.sx; a++, i++) { double x = a * 16 + 8 - cx, y = b * 16 + 8 - cy, z = d * 16 + 8 - cz, h = Math.sqrt(x * x + y * y + z * z); if (h < alcance + 14) cerca.add(new long[]{(long) (h * 1000), i}); } cerca.sort((x, y) -> Long.compare(x[0], y[0]));
        // rehace lo que cambio, de lo mas cerca a lo mas lejos, sin pasarse de tiempo
        long hasta = System.nanoTime() + 5_000_000L; int hechos = 0; for (long[] k : cerca) { int i = (int) k[1]; if (pedazo[i] != null && !o.sucio[i]) continue; if (hechos++ > 0 && System.nanoTime() > hasta) break; o.sucio[i] = false; pedazo[i] = armar(mc, o, i % o.sx, i / o.sx / o.sz, i / o.sx % o.sz); }
        List<Pedazo> van = new ArrayList<>(); int n = 0; hasta = System.nanoTime() + 2_000_000L;
        for (long[] k : cerca) {
            Pedazo t = pedazo[(int) k[1]]; if (t == null || t.n == 0 && t.marcas.isEmpty() || n > TOPE) continue; AABB caja = new AABB(l.getX() + t.x0, l.getY() + t.y0, l.getZ() + t.z0, l.getX() + t.x0 + 16, l.getY() + t.y0 + 16, l.getZ() + t.z0 + 16); if (cam.cullFrustum != null && !cam.cullFrustum.isVisible(caja)) continue;
            double e = Math.abs(cx - t.ox) + Math.abs(cy - t.oy) + Math.abs(cz - t.oz); if (t.orden == null || e > .5 + k[0] / 9000.0 && System.nanoTime() < hasta) t.ordenar(cx, cy, cz); van.add(t); n += t.n;
        }
        caras = n; pedazos = van.size(); int alfa = Cliente.alfa * 255 / 100 << 24; float fx = (float) -cx, fy = (float) -cy, fz = (float) -cz;
        if (n > 0) out.order(1).submitCustomGeometry(q, BLOQUES, (m, v) -> { for (Pedazo t : van) { float[] w = t.v; for (int i = 0; i < t.n; i++) { int f = t.orden[i], g = f * 20, col = t.color[f] | alfa; for (int j = 0; j < 4; j++, g += 5) v.addVertex(w[g] + fx, w[g + 1] + fy, w[g + 2] + fz, col, w[g + 3], w[g + 4], OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0, 1, 0); } } });
        // un velo morado encima de cada cara, para que se note que es un plano y no un bloque de verdad
        if (n > 0) out.order(2).submitCustomGeometry(q, LISO, (m, v) -> { int k = 0; for (Pedazo t : van) { if (k > VELO) break; k += t.n; float[] w = t.v; for (int i = 0; i < t.n; i++) { int f = t.orden[i], g = f * 20; if (!t.liso[f]) continue; for (int j = 0; j < 4; j++, g += 5) punto(v, w[g] + fx, w[g + 1] + fy, w[g + 2] + fz, 0x58A03CFF); } } });
        out.order(3).submitCustomGeometry(q, LISO, (m, v) -> {
            if (Cliente.errores) for (Pedazo t : van) for (int[] k : t.marcas) { int col = k[3] == Obra.OTRO ? 0xFF3A4A : 0xFFB02E; caja(v, k[0] + fx, k[1] + fy, k[2] + fz, 1, 1, 1, .006F, col | 0x48000000); borde(v, k[0] + fx, k[1] + fy, k[2] + fz, 1, 1, 1, .018F, col | 0xE0000000); }
            float lejos = (float) Math.max(0, Math.max(Math.max(-cx, cx - o.ax), Math.max(Math.max(-cz, cz - o.az), Math.max(-cy, cy - o.ay)))), g = .02F + lejos * .0022F; boolean lista = o.mirado() && o.hechos() == o.total() && o.capaModo() == Obra.TODAS; if (!lista) borde(v, fx, fy, fz, o.ax, o.ay, o.az, g, 0xFFB46BFF);
            if (o.capaModo() != Obra.TODAS) borde(v, fx - .06F, fy + o.capa(), fz - .06F, o.ax + .12F, 1, o.az + .12F, g, 0xFFF0C8FF);
        });
        Cliente.Blanco b = Cliente.blanco; if (b != null) { float x = b.x() + fx, y = b.y() + fy, z = b.z() + fz; int col = b.tiene() ? 0xC98BFF : 0xFF5A6A; float t = .75F + .25F * (float) Math.sin(System.currentTimeMillis() / 140.0); out.order(4).submitCustomGeometry(q, DETRAS, (m, v) -> { borde(v, x, y, z, 1, 1, 1, .025F, col | (int) (255 * t) << 24); caja(v, x, y, z, 1, 1, 1, .004F, col | (int) (60 * t) << 24); }); }
    }
    private static void seleccion(Cliente.Marca s, SubmitNodeCollector out, PoseStack q, Vec3 c) {
        if (s.a == null && s.b == null) return; BlockPos a = s.a == null ? s.b : s.a, b = s.b == null ? s.a : s.b; float x = (float) (Math.min(a.getX(), b.getX()) - c.x), y = (float) (Math.min(a.getY(), b.getY()) - c.y), z = (float) (Math.min(a.getZ(), b.getZ()) - c.z); int w = Math.abs(a.getX() - b.getX()) + 1, h = Math.abs(a.getY() - b.getY()) + 1, d = Math.abs(a.getZ() - b.getZ()) + 1;
        out.order(4).submitCustomGeometry(q, DETRAS, (m, v) -> { borde(v, x, y, z, w, h, d, .03F, 0xFFE6B0FF); caja(v, x, y, z, w, h, d, .01F, 0x26B46BFF); if (s.a != null) borde(v, (float) (s.a.getX() - c.x), (float) (s.a.getY() - c.y), (float) (s.a.getZ() - c.z), 1, 1, 1, .04F, 0xFF7DF0FF); if (s.b != null) borde(v, (float) (s.b.getX() - c.x), (float) (s.b.getY() - c.y), (float) (s.b.getZ() - c.z), 1, 1, 1, .045F, 0xFFFFE070); });
    }

    // ---- armar un pedazo
    private Pedazo armar(Minecraft mc, Obra o, int a, int b, int c) {
        Pedazo t = new Pedazo(); t.x0 = a * 16; t.y0 = b * 16; t.z0 = c * 16; BlockStateModelSet modelos = mc.getModelManager().getBlockStateModelSet(); ClientLevel n = mc.level; BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(); BlockPos l = o.lugar();
        for (int y = t.y0; y < Math.min(o.ay, t.y0 + 16); y++) { if (!o.seVe(y)) continue; for (int z = t.z0; z < Math.min(o.az, t.z0 + 16); z++) for (int x = t.x0; x < Math.min(o.ax, t.x0 + 16); x++) {
            byte e = o.estado(x, y, z); if (e == Obra.NADA || e == Obra.BIEN) continue; if (e != Obra.FALTA) { t.marcas.add(new int[]{x, y, z, e}); if (e == Obra.OTRO) continue; } BlockState s = o.bloque(x, y, z); if (e == Obra.GIRADO) continue; m.set(l.getX() + x, l.getY() + y, l.getZ() + z);
            int abre = 0; for (Direction d : LADOS) { int i = x + d.getStepX(), j = y + d.getStepY(), k = z + d.getStepZ(); boolean tapa = false; if (o.adentro(i, j, k) && o.seVe(j) && o.estado(i, j, k) == Obra.FALTA) { BlockState v = o.bloque(i, j, k); tapa = v.isSolidRender() || s.skipRendering(v, d); } if (!tapa) { BlockState v = n.getBlockState(m.set(l.getX() + i, l.getY() + j, l.getZ() + k)); tapa = v.isSolidRender(); } if (!tapa) abre |= 1 << d.ordinal(); }
            m.set(l.getX() + x, l.getY() + y, l.getZ() + z); try { bloque(mc, modelos, n, t, s, m.immutable(), x, y, z, abre); } catch (RuntimeException ex) { /* un bloque de otro mod que no se deja dibujar suelto */ }
        } }
        return t;
    }
    private void bloque(Minecraft mc, BlockStateModelSet modelos, ClientLevel n, Pedazo t, BlockState s, BlockPos w, int x, int y, int z, int abre) {
        int antes = t.n; Vec3 off = s.getOffset(w); int[] tinte = {-2, -2, -2, -2};
        if (s.getRenderShape() == RenderShape.MODEL) {
            partes.clear(); azar.setSeed(s.getSeed(w)); modelos.get(s).collectParts(azar, partes);
            for (BlockStateModelPart k : partes) for (int i = 0; i <= 6; i++) { Direction d = i < 6 ? LADOS[i] : null; if (d != null && (abre >> i & 1) == 0) continue; for (BakedQuad q : k.getQuads(d)) {
                for (int j = 0; j < 4; j++) { Vector3fc v = q.position(j); long u = q.packedUV(j); p[j * 3] = x + (float) off.x + chico(v.x(), q.direction(), Direction.Axis.X); p[j * 3 + 1] = y + (float) off.y + chico(v.y(), q.direction(), Direction.Axis.Y); p[j * 3 + 2] = z + (float) off.z + chico(v.z(), q.direction(), Direction.Axis.Z); uv[j * 2] = UVPair.unpackU(u); uv[j * 2 + 1] = UVPair.unpackV(u); }
                int c = -1, i2 = q.materialInfo().tintIndex(); if (i2 >= 0) { if (i2 < 4 && tinte[i2] != -2) c = tinte[i2]; else { BlockTintSource f = mc.getBlockColors().getTintSource(s, i2); if (f != null) c = f.colorInWorld(s, n, w); if (i2 < 4) tinte[i2] = c; } }
                t.cara(p, uv, tono(c, luz(q.direction())), q.materialInfo().layer() == ChunkSectionLayer.SOLID);
            } }
        }
        if (!s.getFluidState().isEmpty()) { FluidModel f = mc.getModelManager().getFluidStateModelSet().get(s.getFluidState()); int c = f.tintSource() == null ? -1 : f.tintSource().colorInWorld(s, n, w); cubo(t, f.stillMaterial().sprite(), c, x, y, z, 0, 0, 0, 1, .89F, 1, abre); }
        else if (t.n == antes) { // cofres, carteles, camas: el juego los dibuja aparte, aca van con su forma
            VoxelShape v = s.getShape(n, w); TextureAtlasSprite f = modelos.get(s).particleMaterial().sprite(); if (v.isEmpty()) cubo(t, f, -1, x, y, z, .25F, .25F, .25F, .75F, .75F, .75F, 63); else for (AABB q : v.toAabbs()) cubo(t, f, -1, x, y, z, (float) q.minX, (float) q.minY, (float) q.minZ, (float) q.maxX, (float) q.maxY, (float) q.maxZ, 63);
        }
    }
    private void cubo(Pedazo t, TextureAtlasSprite f, int c, int x, int y, int z, float a, float b, float d, float e, float g, float h, int abre) {
        for (Direction k : LADOS) {
            if ((abre >> k.ordinal() & 1) == 0) continue; float[] q = switch (k) { case UP -> new float[]{a, g, d, a, g, h, e, g, h, e, g, d}; case DOWN -> new float[]{a, b, h, a, b, d, e, b, d, e, b, h}; case NORTH -> new float[]{e, g, d, e, b, d, a, b, d, a, g, d}; case SOUTH -> new float[]{a, g, h, a, b, h, e, b, h, e, g, h}; case WEST -> new float[]{a, g, d, a, b, d, a, b, h, a, g, h}; case EAST -> new float[]{e, g, h, e, b, h, e, b, d, e, g, d}; };
            for (int i = 0; i < 4; i++) { float u = k.getAxis() == Direction.Axis.X ? q[i * 3 + 2] : q[i * 3], w = k.getAxis() == Direction.Axis.Y ? q[i * 3 + 2] : 1 - q[i * 3 + 1]; uv[i * 2] = f.getU(Math.clamp(u, 0, 1)); uv[i * 2 + 1] = f.getV(Math.clamp(w, 0, 1)); p[i * 3] = x + chico(q[i * 3], k, Direction.Axis.X); p[i * 3 + 1] = y + chico(q[i * 3 + 1], k, Direction.Axis.Y); p[i * 3 + 2] = z + chico(q[i * 3 + 2], k, Direction.Axis.Z); } t.cara(p, uv, tono(c, luz(k)), true);
        }
    }
    /** Cada cara un pelo mas adentro, para que no titile contra los bloques que ya estan puestos. */ private static float chico(float v, Direction d, Direction.Axis e) { return d.getAxis() != e ? v : .5F + (v - .5F) * (1 - 2 * CHICO); }
    private static float luz(Direction d) { return switch (d) { case UP -> 1; case DOWN -> .55F; case NORTH, SOUTH -> .84F; default -> .7F; }; }
    private static int tono(int c, float k) { return (int) ((c >> 16 & 255) * k * R) << 16 | (int) ((c >> 8 & 255) * k * G) << 8 | (int) ((c & 255) * k * B); }

    // ---- cajas de un solo color
    private static void punto(VertexConsumer v, float x, float y, float z, int c) { v.addVertex(x, y, z, c, .5F, .5F, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0, 1, 0); }
    static void caja(VertexConsumer v, float x, float y, float z, float w, float h, float d, float g, int c) {
        float a = x - g, b = y - g, e = z - g, A = x + w + g, B = y + h + g, E = z + d + g; punto(v, a, B, e, c); punto(v, a, B, E, c); punto(v, A, B, E, c); punto(v, A, B, e, c); punto(v, a, b, E, c); punto(v, a, b, e, c); punto(v, A, b, e, c); punto(v, A, b, E, c); punto(v, A, B, e, c); punto(v, A, b, e, c); punto(v, a, b, e, c); punto(v, a, B, e, c);
        punto(v, a, B, E, c); punto(v, a, b, E, c); punto(v, A, b, E, c); punto(v, A, B, E, c); punto(v, a, B, e, c); punto(v, a, b, e, c); punto(v, a, b, E, c); punto(v, a, B, E, c); punto(v, A, B, E, c); punto(v, A, b, E, c); punto(v, A, b, e, c); punto(v, A, B, e, c);
    }
    static void borde(VertexConsumer v, float x, float y, float z, float w, float h, float d, float g, int c) {
        for (int i = 0; i < 4; i++) { float s = (i & 1), t = i >> 1; caja(v, x, y + s * h, z + t * d, w, 0, 0, g, c); caja(v, x + s * w, y, z + t * d, 0, h, 0, g, c); caja(v, x + s * w, y + t * h, z, 0, 0, d, g, c); }
    }
}
