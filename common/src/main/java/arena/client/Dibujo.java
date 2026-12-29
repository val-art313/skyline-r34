package arena.client;

import arena.Arena;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Lo que comparten todos los poderes: texturas, la punta de la calabaza y los chorros de arena que salen de ahi. */
public final class Dibujo {
    static final Identifier ARENA = Arena.id("textures/arena/arena.png"), FINA = Arena.id("textures/arena/fina.png"), CHORRO = Arena.id("textures/arena/chorro.png"), CALABAZA = Arena.id("textures/arena/calabaza.png"), OJO = Arena.id("textures/arena/ojo.png"), PIRAMIDE = Arena.id("textures/arena/piramide.png");
    private Dibujo() { }
    static RenderType arena() { return RenderTypes.entityCutoutCull(ARENA); }
    static float suave(float t) { t = Math.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    static float tramo(float t, float a, float b) { return suave((t - a) / (b - a)); }
    static Matrix4f giro(float x, float y, float z) { return new Matrix4f().rotateY((float) Math.toRadians(y)).rotateX((float) Math.toRadians(x)).rotateZ((float) Math.toRadians(z)); }
    /** De los pies del jugador al centro de la calabaza en su espalda. */
    static Matrix4f espalda(Player p, float pt) {
        float y = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot); Matrix4f m = new Matrix4f().rotateY((float) Math.toRadians(-y)); if (p.isFallFlying() || p.isVisuallySwimming()) return m.translate(0, .3F, 0).rotateX((float) Math.toRadians(90 + p.getXRot(pt))).translate(0, .75F, -.42F).scale(.9F); boolean ag = p.getPose() == Pose.CROUCHING; if (ag && ArenaClient.medita(p, pt) < .5F) m.translate(0, -.12F, -.02F).rotateX(.42F); float me = ArenaClient.medita(p, pt); if (me > 0) m.translate(0, -me * ArenaClient.baja(p, pt) * .0586F, 0); return m.translate(0, ag && me < .5F ? 1.0F : 1.08F, -.47F).rotateZ((float) Math.toRadians(-7)).rotateX((float) Math.toRadians(-6)).scale(.95F);
    }
    /** La punta de la calabaza, en el mundo. */
    public static Vec3 punta(Player p, float pt) { Vector3f v = espalda(p, pt).transformPosition(new Vector3f(.216F, .485F, 0)); return p.getPosition(pt).add(v.x, v.y, v.z); }
    static boolean propia(Player p) { Minecraft m = Minecraft.getInstance(); return p == m.getCameraEntity() && m.options.getCameraType().isFirstPerson(); }

    /** Chorro de arena de a hasta b. desde/hasta: que tramo se ve (0 a 1), asi sale de la punta y vuelve a ella. */
    static void chorro(PoseStack pose, SubmitNodeCollector out, Vec3 cero, Vec3 a, Vec3 b, float alto, float ra, float rb, float desde, float hasta, float edad, int luz, float vuelta) {
        if (hasta - desde < .02F) return; Vec3 m = a.add(b).scale(.5).add(0, alto, 0), d = b.subtract(a); Vec3 la = new Vec3(-d.z, 0, d.x); la = la.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : la.normalize(); final Vec3 lado = la; int n = 22, c = 10; double[][][] v = new double[n + 1][c][3], q = new double[n + 1][c][3]; float[] tt = new float[n + 1];
        for (int i = 0; i <= n; i++) {
            float t = desde + (hasta - desde) * i / n, h = i / (float) n; tt[i] = t; Vec3 o = punto(a, m, b, t, lado, vuelta, edad), g = punto(a, m, b, t + .02F, lado, vuelta, edad).subtract(punto(a, m, b, t - .02F, lado, vuelta, edad)); g = g.lengthSqr() < 1e-9 ? new Vec3(0, 1, 0) : g.normalize(); Vec3 e = g.cross(Math.abs(g.y) > .9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), f = g.cross(e);
            double r = (ra + (rb - ra) * t) * (1 + .22 * Math.sin(t * 23 - edad * .55) + .12 * Math.sin(t * 51 - edad * .9)) * Math.min(1, Math.min(h < .04 && desde > 0 ? h * 25 : 1, (1 - h) * 8 + .04));
            for (int k = 0; k < c; k++) { double w = k * Math.PI * 2 / c, cs = Math.cos(w), sn = Math.sin(w); q[i][k] = new double[]{e.x * cs + f.x * sn, e.y * cs + f.y * sn, e.z * cs + f.z * sn}; double s = r * (1 + .12 * Math.sin(w * 3 + t * 17 - edad * .4)); v[i][k] = new double[]{o.x - cero.x + q[i][k][0] * s, o.y - cero.y + q[i][k][1] * s, o.z - cero.z + q[i][k][2] * s}; }
        }
        float largo = (float) d.length() + 1; Malla.caras += n * c;
        out.submitCustomGeometry(pose, RenderTypes.entityCutout(CHORRO), (p, vc) -> { Matrix4f o = new Matrix4f(p.pose()); Vector3f s = new Vector3f(); for (int i = 0; i < n; i++) for (int k = 0; k < c; k++) { int l = (k + 1) % c; int[][] e = {{i, k, k}, {i, l, k + 1}, {i + 1, l, k + 1}, {i + 1, k, k}}; for (int[] z : e) { double[] w = v[z[0]][z[1]], r = q[z[0]][z[1]]; o.transformPosition((float) w[0], (float) w[1], (float) w[2], s); float x = s.x, y = s.y, zz = s.z; o.transformDirection((float) r[0], (float) r[1], (float) r[2], s).normalize(); vc.addVertex(x, y, zz, -1, z[2] / (float) c * .6F, tt[z[0]] * largo * .5F - edad * .045F, OverlayTexture.NO_OVERLAY, luz, s.x, s.y, s.z); } } });
    }
    private static Vec3 punto(Vec3 a, Vec3 m, Vec3 b, float t, Vec3 lado, float vuelta, float edad) { double u = 1 - t, o = Math.sin(Math.PI * Math.clamp(t, 0, 1)); Vec3 p = a.scale(u * u).add(m.scale(2 * u * t)).add(b.scale(t * t)); return p.add(lado.scale((vuelta + Math.sin(t * 7 - edad * .18) * .13) * o)).add(0, Math.cos(t * 6 - edad * .15) * .1 * o, 0); }
}
