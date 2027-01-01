package agujero.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Dibujo a mano: cajas, cuadros y una roca. */
final class Cajas {
    private Cajas() { }
    static void punto(PoseStack.Pose p, VertexConsumer o, float x, float y, float z, float u, float v, int color, int luz, int capa, float nx, float ny, float nz) { Vector3f q = p.pose().transformPosition(x, y, z, new Vector3f()), n = p.pose().transformDirection(nx, ny, nz, new Vector3f()).normalize(); o.addVertex(q.x, q.y, q.z, color, u, v, capa, luz, n.x, n.y, n.z); }
    private static final int[][] CARAS = {{0, 1, 5, 4}, {7, 6, 2, 3}, {5, 1, 2, 6}, {0, 4, 7, 3}, {4, 5, 6, 7}, {1, 0, 3, 2}}; private static final float[][] N = {{0, -1, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
    /** caras: que lados dibujar (bits: abajo, arriba, este, oeste, sur, norte). e: cuanto de la imagen ocupa un bloque; 0 estira la imagen entera en cada lado. */
    static void caja(PoseStack.Pose p, VertexConsumer o, float x0, float y0, float z0, float x1, float y1, float z1, int caras, float e, float du, float dv, int color, int luz, int capa) {
        float[][] v = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        for (int c = 0; c < 6; c++) { if ((caras >> c & 1) == 0) continue; float an = e == 0 ? 1 : (c == 2 || c == 3 ? z1 - z0 : x1 - x0) * e, al = e == 0 ? 1 : (c < 2 ? z1 - z0 : y1 - y0) * e; float[] us = {du, du + an, du + an, du}, vs = {dv + al, dv + al, dv, dv}; for (int i = 0; i < 4; i++) { float[] q = v[CARAS[c][i]]; punto(p, o, q[0], q[1], q[2], us[i], vs[i], color, luz, capa, N[c][0], N[c][1], N[c][2]); } }
    }
    static void cuadro(PoseStack.Pose p, VertexConsumer o, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int color) { int l = net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, n = OverlayTexture.NO_OVERLAY; punto(p, o, d.x, d.y, d.z, 0, 0, color, l, n, 0, 1, 0); punto(p, o, c.x, c.y, c.z, 1, 0, color, l, n, 0, 1, 0); punto(p, o, b.x, b.y, b.z, 1, 1, color, l, n, 0, 1, 0); punto(p, o, a.x, a.y, a.z, 0, 1, color, l, n, 0, 1, 0); }
    /** Una cinta que siempre mira al ojo, de desde a hasta. ojo: donde esta la camara visto desde el dibujo. */
    static void cinta(PoseStack.Pose p, VertexConsumer o, Vector3f desde, Vector3f hasta, Vector3f ojo, float ancho0, float ancho1, int color) { Vector3f d = new Vector3f(hasta).sub(desde), s = new Vector3f(ojo).sub(desde).cross(d).normalize(); if (!s.isFinite()) return; cuadro(p, o, new Vector3f(s).mul(-ancho0).add(desde), new Vector3f(s).mul(ancho0).add(desde), new Vector3f(s).mul(ancho1).add(hasta), new Vector3f(s).mul(-ancho1).add(hasta), color); }
    /** Un redondel que mira al ojo. */
    static void brillo(PoseStack.Pose p, VertexConsumer o, Vector3f c, Vector3f ojo, float r, int color) { Vector3f f = new Vector3f(ojo).sub(c).normalize(), s = new Vector3f(f).cross(0, 1, 0).normalize(), u = new Vector3f(s).cross(f); if (!s.isFinite()) return; s.mul(r); u.mul(r); cuadro(p, o, new Vector3f(c).sub(s).sub(u), new Vector3f(c).add(s).sub(u), new Vector3f(c).add(s).add(u), new Vector3f(c).sub(s).add(u), color); }

    private static final int R = 9; private static final Vector3f[][][] ROCA = new Vector3f[6][R + 1][R + 1];
    static { for (int c = 0; c < 6; c++) for (int i = 0; i <= R; i++) for (int j = 0; j <= R; j++) { float a = i * 2F / R - 1, b = j * 2F / R - 1; Vector3f q = (switch (c) { case 0 -> new Vector3f(a, b, 1); case 1 -> new Vector3f(-a, b, -1); case 2 -> new Vector3f(1, b, -a); case 3 -> new Vector3f(-1, b, a); case 4 -> new Vector3f(a, 1, -b); default -> new Vector3f(a, -1, b); }).normalize(); double k = 1 + .17 * Math.sin(q.x * 4.1 + 1) * Math.cos(q.y * 3.7) + .13 * Math.sin(q.z * 6.3 + q.x * 3) + .07 * Math.sin(q.y * 11 + q.z * 9); q.mul((float) k); ROCA[c][i][j] = q; } }
    static void roca(PoseStack.Pose p, VertexConsumer o, int color, int luz) { for (int c = 0; c < 6; c++) for (int i = 0; i < R; i++) for (int j = 0; j < R; j++) { Vector3f a = ROCA[c][i][j], b = ROCA[c][i + 1][j], d = ROCA[c][i + 1][j + 1], e = ROCA[c][i][j + 1], n = new Vector3f(b).sub(a).cross(new Vector3f(e).sub(a)).normalize(); float u = i * 2F / R, v = j * 2F / R, k = 2F / R; punto(p, o, a.x, a.y, a.z, u, v, color, luz, OverlayTexture.NO_OVERLAY, n.x, n.y, n.z); punto(p, o, b.x, b.y, b.z, u + k, v, color, luz, OverlayTexture.NO_OVERLAY, n.x, n.y, n.z); punto(p, o, d.x, d.y, d.z, u + k, v + k, color, luz, OverlayTexture.NO_OVERLAY, n.x, n.y, n.z); punto(p, o, e.x, e.y, e.z, u, v + k, color, luz, OverlayTexture.NO_OVERLAY, n.x, n.y, n.z); } }
}
