package pergamino.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import pergamino.Pergamino;
import pergamino.core.Plano;

/** La maqueta que gira en el panel. Se dibuja aparte, tirando un rayo por cada punto, para no frenar el juego. */
public final class Vista {
    public static final int LADO = 176;
    private static final ExecutorService HILO = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "Pergamino maqueta"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); return t; });
    private static final Identifier ID = Pergamino.id("maqueta"); private static NativeImage imagen; private static TextureResources textura; private static CompletableFuture<int[]> trabajo; private static Plano hecho, pedido, conCajas; private static float[] cajas; private static int[] colores;
    private Vista() { }

    /** Se llama desde la pantalla en cada cuadro; devuelve la textura si ya esta lista. */
    public static Identifier pedir(Plano p, float angulo, int desde, int hasta) {
        if (p == null) return null;
        if (trabajo != null && trabajo.isDone()) {
            int[] r = trabajo.isCompletedExceptionally() ? null : trabajo.join(); trabajo = null;
            if (r != null) { if (imagen == null) imagen = new NativeImage(LADO, LADO, true); for (int i = 0; i < r.length; i++) imagen.setPixel(i % LADO, i / LADO, r[i]); if (textura == null) { textura = TextureResources.from2dImage(() -> "Pergamino maqueta", imagen, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)); Minecraft.getInstance().getTextureManager().registerProvider(ID, new ExternalTextureProvider(textura)); } else imagen.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), textura.texture()); hecho = pedido; }
        }
        if (trabajo == null) { pedido = p; preparar(p); float[] c = cajas; int[] k = colores; trabajo = CompletableFuture.supplyAsync(() -> pintar(p, c, k, angulo, desde, hasta), HILO); }
        return hecho == p ? ID : null;
    }
    private static void preparar(Plano p) {
        if (conCajas == p) return; conCajas = p; float[] b = new float[p.paleta.length * 6]; int[] c = new int[p.paleta.length];
        for (int i = 1; i < p.paleta.length; i++) {
            BlockState s = p.paleta[i]; AABB q = new AABB(0, 0, 0, 1, 1, 1); try { VoxelShape v = s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); if (!v.isEmpty()) q = v.bounds(); } catch (RuntimeException e) { /* se dibuja entero */ }
            b[i * 6] = (float) q.minX; b[i * 6 + 1] = (float) q.minY; b[i * 6 + 2] = (float) q.minZ; b[i * 6 + 3] = (float) q.maxX; b[i * 6 + 4] = (float) q.maxY; b[i * 6 + 5] = (float) q.maxZ;
            int k = 0; try { k = s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col; } catch (RuntimeException e) { /* sin color */ } c[i] = k == 0 ? 0xCDE8F6 : k;
        }
        cajas = b; colores = c;
    }
    /** Los puntos de la imagen, en 0xAARRGGBB. */
    static int[] pintar(Plano p, float[] cajas, int[] colores, float angulo, int desde, int hasta) {
        int[] r = new int[LADO * LADO]; double s = Math.sin(angulo), c = Math.cos(angulo), in = .52, si = Math.sin(in), ci = Math.cos(in); // para donde mira la camara
        double dx = -s * ci, dy = -si, dz = -c * ci, rx = c, rz = -s, ux = -s * si, uy = ci, uz = -c * si; double mx = p.ax / 2.0, my = p.ay / 2.0, mz = p.az / 2.0, radio = Math.sqrt(mx * mx + my * my + mz * mz), hor = Math.sqrt(mx * mx + mz * mz), ver = hor * si + my * ci, k = Math.max(hor, ver) * 2.06 / LADO;
        for (int j = 0; j < LADO; j++) for (int i = 0; i < LADO; i++) {
            double a = (i + .5 - LADO / 2.0) * k, b = (LADO / 2.0 - j - .5) * k, ox = mx + rx * a + ux * b - dx * radio * 1.1, oy = my + uy * b - dy * radio * 1.1, oz = mz + rz * a + uz * b - dz * radio * 1.1;
            double t0 = 0, t1 = 1e9; double[] O = {ox, oy, oz}, D = {dx, dy, dz}, M = {p.ax, Math.min(p.ay, hasta), p.az}, N = {0, desde, 0}; int eje = 1; boolean no = false;
            for (int q = 0; q < 3; q++) { if (Math.abs(D[q]) < 1e-9) { if (O[q] < N[q] || O[q] > M[q]) no = true; continue; } double u = (N[q] - O[q]) / D[q], v = (M[q] - O[q]) / D[q]; if (u > v) { double w = u; u = v; v = w; } if (u > t0) { t0 = u; eje = q; } t1 = Math.min(t1, v); } if (no || t0 >= t1) continue;
            double px = ox + dx * (t0 + 1e-6), py = oy + dy * (t0 + 1e-6), pz = oz + dz * (t0 + 1e-6); int x = Math.clamp((int) Math.floor(px), 0, p.ax - 1), y = Math.clamp((int) Math.floor(py), desde, (int) M[1] - 1), z = Math.clamp((int) Math.floor(pz), 0, p.az - 1), ex = dx > 0 ? 1 : -1, ey = dy > 0 ? 1 : -1, ez = dz > 0 ? 1 : -1;
            double ix = Math.abs(1 / (Math.abs(dx) < 1e-9 ? 1e-9 : dx)), iy = Math.abs(1 / dy), iz = Math.abs(1 / (Math.abs(dz) < 1e-9 ? 1e-9 : dz)), tx = t0 + (ex > 0 ? x + 1 - px : px - x) * ix, ty = t0 + (ey > 0 ? y + 1 - py : py - y) * iy, tz = t0 + (ez > 0 ? z + 1 - pz : pz - z) * iz;
            while (true) {
                int e = p.datos[(y * p.az + z) * p.ax + x];
                if (e != 0) { // el rayo contra la forma del bloque
                    int o = e * 6; double n0 = -1e9, n1 = 1e9; int cara = 1; double[] C = {ox - x, oy - y, oz - z}; for (int q = 0; q < 3; q++) { double f = Math.abs(D[q]) < 1e-9 ? 1e-9 : D[q], u = (cajas[o + q] - C[q]) / f, v = (cajas[o + q + 3] - C[q]) / f; if (u > v) { double w = u; u = v; v = w; } if (u > n0) { n0 = u; cara = q; } n1 = Math.min(n1, v); }
                    if (n0 <= n1) { double l = cara == 1 ? 1 : cara == 0 ? .8 : .64, g = ((x * 73856093 ^ y * 19349663 ^ z * 83492791) >>> 8 & 15) / 15.0 * .1 + .95; double hx = C[0] + dx * n0, hy = C[1] + dy * n0, hz = C[2] + dz * n0, u = cara == 0 ? hz : hx, v = cara == 1 ? hz : hy; if (p.ax + p.az < 90 && (u < .06 || v < .06 || u > .94 || v > .94)) g *= .84; int q = colores[e]; l *= g; r[j * LADO + i] = 0xFF000000 | c((q >> 16 & 255) * l) << 16 | c((q >> 8 & 255) * l) << 8 | c((q & 255) * l); break; }
                }
                if (tx < ty && tx < tz) { x += ex; tx += ix; if (x < 0 || x >= p.ax) break; } else if (ty < tz) { y += ey; ty += iy; if (y < desde || y >= M[1]) break; } else { z += ez; tz += iz; if (z < 0 || z >= p.az) break; }
            }
        }
        return r;
    }
    private static int c(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int) v; }
}
