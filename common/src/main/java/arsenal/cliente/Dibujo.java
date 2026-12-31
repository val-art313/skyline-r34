package arsenal.cliente;

import arsenal.Arsenal;
import arsenal.nucleo.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Dibuja las armas, las manos del jugador, el fogonazo, la traza y las vainas. */
public final class Dibujo {
    private static final Identifier FUEGO = Arsenal.id("textures/arma/fuego.png"), BLANCO = Arsenal.id("textures/arma/blanco.png"); private static final Identifier[] PIEL = new Identifier[Arma.values().length];
    static { for (Arma a : Arma.values()) PIEL[a.ordinal()] = Arsenal.id("textures/arma/" + a.id + ".png"); }
    /** Para la prueba: veces que se dibujo en la pantalla y en un cuerpo, y donde. */
    public static int enPantalla, enCuerpo; public static Tr ultima;
    private Dibujo() { }

    // ---- mallas
    private static void malla(PoseStack.Pose p, VertexConsumer out, float[] v, Tr t, boolean espejo, int luz) {
        Matrix4f m = p.pose(); float[] a = new float[3], b = new float[3], c = new float[3]; float ex = espejo ? -1 : 1, k = 1 / (float) Math.sqrt(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02());
        for (int i = 0; i < v.length; i += Modelo.POR_CARA) {
            t.g.girar(v[i] * ex, v[i + 1], v[i + 2], b); float nx = (m.m00() * b[0] + m.m10() * b[1] + m.m20() * b[2]) * k, ny = (m.m01() * b[0] + m.m11() * b[1] + m.m21() * b[2]) * k, nz = (m.m02() * b[0] + m.m12() * b[1] + m.m22() * b[2]) * k;
            for (int q = 0; q < 4; q++) { int j = i + 3 + (espejo ? 3 - q : q) * 5; t.g.girar(v[j] * ex * t.s, v[j + 1] * t.s, v[j + 2] * t.s, a); float x = a[0] + t.x, y = a[1] + t.y, z = a[2] + t.z;
                out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), -1, v[j + 3], v[j + 4], OverlayTexture.NO_OVERLAY, luz, nx, ny, nz); }
        }
    }
    private static void arma(PoseStack p, SubmitNodeCollector out, Arma a, Tr[] piezas, boolean[] ve, boolean espejo, int luz) {
        Modelo m = a.modelo(); out.submitCustomGeometry(p, RenderTypes.entityCutout(PIEL[a.ordinal()]), (q, v) -> { for (int i = 0; i < piezas.length; i++) if (ve[i]) malla(q, v, m.caras[i], piezas[i], espejo, luz); });
    }
    private static void punto(PoseStack.Pose p, VertexConsumer out, float[] a, float u, float v, int color, int luz) {
        Matrix4f m = p.pose(); float x = a[0], y = a[1], z = a[2]; out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), color, u, v, OverlayTexture.NO_OVERLAY, luz, 0, 1, 0);
    }
    /** Un cuadrado que se ve de los dos lados. */
    private static void cuadro(PoseStack.Pose p, VertexConsumer out, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, int color, int luz) {
        punto(p, out, a, u0, v1, color, luz); punto(p, out, b, u1, v1, color, luz); punto(p, out, c, u1, v0, color, luz); punto(p, out, d, u0, v0, color, luz);
        punto(p, out, d, u0, v0, color, luz); punto(p, out, c, u1, v0, color, luz); punto(p, out, b, u1, v1, color, luz); punto(p, out, a, u0, v1, color, luz);
    }

    // ---- fogonazo y traza. "arma" lleva del arma a donde se dibuja
    private static void fuego(PoseStack p, SubmitNodeCollector out, Arma a, Tr arma, boolean espejo, float edad, int semilla, float tam) {
        float dura = a == Arma.AK12 ? 1.9F : 2.8F; if (edad >= dura) return; float w = (float) Math.sqrt(1 - edad / dura), r = (a == Arma.AK12 ? .52F : 1.15F) * (.75F + .5F * edad / dura) * tam, l = r * 2.3F, g = semilla * 2.4F, px = espejo ? -a.punta[0] : a.punta[0], py = a.punta[1], pz = a.punta[2]; int c = (int) (255 * w), color = c << 24 | c << 16 | c << 8 | c, luz = LightCoordsUtil.FULL_BRIGHT;
        out.order(2).submitCustomGeometry(p, RenderTypes.eyes(FUEGO), (q, v) -> {
            float s = Giro.sin(g) * r, k = Giro.cos(g) * r, z = pz - .10F; cuadro(q, v, arma.punto(px - k - s, py + k - s, z), arma.punto(px + k - s, py + k + s, z), arma.punto(px + k + s, py - k + s, z), arma.punto(px - k + s, py - k - s, z), 0, 0, .5F, 1, color, luz);
            for (int i = 0; i < 2; i++) { float x = i == 0 ? r * .55F : 0, y = i == 0 ? 0 : r * .55F; cuadro(q, v, arma.punto(px - x, py - y, pz + .05F), arma.punto(px + x, py + y, pz + .05F), arma.punto(px + x, py + y, pz - l), arma.punto(px - x, py - y, pz - l), .5F, 0, 1, 1, color, luz); }
        });
    }
    /** La bala que pasa: una raya corta que viaja del cano al blanco. */
    private static void traza(PoseStack p, SubmitNodeCollector out, float[] de, float[] a, float edad, float bloque, float grosor) {
        float dx = a[0] - de[0], dy = a[1] - de[1], dz = a[2] - de[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), va = (1 + edad * 34) * bloque; if (l < bloque * 3 || va - 9 * bloque > l) return; float h = Math.min(l, va) / l, c = Math.max(0, va - 9 * bloque) / l;
        float nx = -dz, nz = dx, n = (float) Math.sqrt(nx * nx + nz * nz); if (n < 1e-4F) { nx = 1; nz = 0; n = 1; } nx *= grosor / n; nz *= grosor / n; float ax = nx, az = nz; int color = 0xB0B07838, luz = LightCoordsUtil.FULL_BRIGHT;
        float[] i = {de[0] + dx * c, de[1] + dy * c, de[2] + dz * c}, f = {de[0] + dx * h, de[1] + dy * h, de[2] + dz * h};
        out.order(2).submitCustomGeometry(p, RenderTypes.eyes(BLANCO), (q, v) -> { cuadro(q, v, new float[]{i[0] - ax, i[1], i[2] - az}, new float[]{i[0] + ax, i[1], i[2] + az}, new float[]{f[0] + ax, f[1], f[2] + az}, new float[]{f[0] - ax, f[1], f[2] - az}, 0, 0, 1, 1, color, luz);
            cuadro(q, v, new float[]{i[0], i[1] - grosor, i[2]}, new float[]{i[0], i[1] + grosor, i[2]}, new float[]{f[0], f[1] + grosor, f[2]}, new float[]{f[0], f[1] - grosor, f[2]}, 0, 0, 1, 1, color, luz); });
    }

    // ---- primera persona
    public static void primera(PoseStack p, SubmitNodeCollector out, AvatarRenderState s, Vista v, float baja, float lejos) {
        if (v.arma == null || v.piezas.length == 0) return; enPantalla++; boolean z = s.mainArm == net.minecraft.world.entity.HumanoidArm.LEFT; Modelo m = v.arma.modelo(); int n = v.piezas.length, luz = v.fogonazo < 1.2F ? LightCoordsUtil.FULL_BRIGHT : s.lightCoords;
        Tr corre = new Tr(0, -.9F * baja, .12F * baja, new Giro().grados(-34 * baja, 0, 0), 1); Tr[] t = new Tr[n]; boolean[] ve = new boolean[n]; for (int i = 0; i < n; i++) { t[i] = lado(corre.por(v.piezas[i]), z); ve[i] = v.seVe(m.piezas[i]); }
        arma(p, out, v.arma, t, ve, z, luz); Tr c = lado(corre.por(v.cuerpo), z); ultima = c;
        if (!s.isInvisible) { brazo(p, out, s, lado(corre.por(v.manoD), z), !z, v.arma.largoD, luz); brazo(p, out, s, lado(corre.por(v.manoI), z), z, v.arma.largoI, luz); }
        if (baja > .3F) return; fuego(p, out, v.arma, c, z, v.fogonazo, v.tiros, 1 - .35F * v.apuntando()); float x = z ? -v.arma.punta[0] : v.arma.punta[0]; traza(p, out, c.punto(x, v.arma.punta[1], v.arma.punta[2] - .3F), new float[]{0, 0, -lejos}, v.traza, 1, .012F);
        if (!v.vainas.isEmpty()) { Vista.Vaina[] q = v.vainas.toArray(new Vista.Vaina[0]); Tr[] w = new Tr[q.length]; for (int i = 0; i < q.length; i++) w[i] = lado(new Tr(q[i].x, q[i].y, q[i].z, new Giro().grados(q[i].gx, q[i].gy, 0), 1), z); int l = s.lightCoords; out.submitCustomGeometry(p, RenderTypes.entityCutout(BLANCO), (o, b) -> { for (Tr k : w) vaina(o, b, k, l); }); }
    }
    private static Tr lado(Tr t, boolean espejo) { return espejo ? t.espejo() : t; }
    private static final int[][] CAJA = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
    private static void vaina(PoseStack.Pose p, VertexConsumer out, Tr t, int luz) {
        float[][] c = new float[8][]; for (int i = 0; i < 8; i++) c[i] = t.punto((i & 4) == 0 ? -.006F : .006F, (i & 2) == 0 ? -.006F : .006F, (i & 1) == 0 ? -.022F : .022F);
        for (int f = 0; f < 6; f++) { int[] q = CAJA[f]; int color = f < 2 ? 0xFFC9983F : f < 4 ? 0xFFE8BE62 : 0xFF9A6E28; for (int k = 0; k < 4; k++) punto(p, out, c[q[k]], .5F, .5F, color, luz); }
    }
    /** El brazo del jugador, con su piel y su manga: la mano queda en el origen de "mano" y el hombro hacia su +z. Siempre recto. */
    private static void brazo(PoseStack p, SubmitNodeCollector out, AvatarRenderState s, Tr mano, boolean derecho, float largo, int luz) {
        AvatarRenderer<?> r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(s); PlayerModel m = r.getModel(); ModelPart b = derecho ? m.rightArm : m.leftArm; PartPose i = b.getInitialPose(); float e = derecho ? 1 : -1, fino = s.skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM ? .5F : 1;
        p.pushPose(); p.translate(mano.x, mano.y, mano.z); p.rotate(new Quaternionf(mano.g.x, mano.g.y, mano.g.z, mano.g.w)); p.scale(mano.s, mano.s, mano.s); p.rotate(new Quaternionf().rotationX((float) -Math.PI / 2));
        float g = 1.2F; p.scale(g, largo / .75F, g); p.translate(e * fino / 16, -10F / 16, 0);
        p.rotate(new Quaternionf().rotationZ(-.1F * e)); p.translate(-i.x() / 16, -i.y() / 16, -i.z() / 16); // el juego lo pone en el hombro y lo inclina: esto lo deshace
        Identifier piel = s.skin.body().texturePath(); if (derecho) r.submitRightHand(p, out, luz, piel, s.showRightSleeve); else r.submitLeftHand(p, out, luz, piel, s.showLeftSleeve); p.popPose();
    }

    // ---- en el cuerpo
    /** Acomoda el torso y los brazos alrededor del arma, a partir de como los haya dejado el juego (o Cuerpo Vivo). */
    public static void posar(HumanoidModel<?> m, Porte q, AvatarRenderState s) {
        q.visible = m.rightArm.xScale > .01F && m.leftArm.xScale > .01F; if (!q.visible) return; ModelPart d = m.rightArm, i = m.leftArm, t = m.body; q.perfil = 0;
        if (q.espalda) { q.donde = Postura.espalda(q.arma, new Tr(t.x, t.y, t.z, new Giro().euler(t.xRot, t.yRot, t.zRot), 1)); return; }
        if (q.colgada) { ModelPart b = q.izquierda ? i : d; q.donde = Postura.colgada(q.arma, new Tr(b.x, b.y, b.z, new Giro().euler(b.xRot, b.yRot, b.zRot), 1), q.izquierda); return; }
        Postura o = new Postura(); o.torso.euler(t.xRot, t.yRot, t.zRot); poner(o.cuello, t); poner(o.hombroD, d); poner(o.hombroI, i); q.d.arma = q.arma; q.d.ojos = m.head.xScale < .01F; if (!q.d.ojos) { q.d.baja = m.head.xRot; q.d.gira = m.head.yRot; }
        else { q.d.baja = s.xRot * Giro.RAD; q.d.gira = s.yRot * Giro.RAD; } Giro antes = new Giro().poner(o.torso); o.calcular(q.d); float[] a = new float[3];
        o.torso.angulos(a); t.xRot = a[0]; t.yRot = a[1]; t.zRot = a[2]; Giro dif = new Giro().por(new Giro().inverso(antes), o.torso); q.perfil = 2 * (float) Math.atan2(dif.y, dif.w);
        sacar(d, o.hombroD, o.brazoD, o.estiraD, a); sacar(i, o.hombroI, o.brazoI, o.estiraI, a); q.donde = o.arma;
    }
    private static void poner(float[] o, ModelPart p) { o[0] = p.x; o[1] = p.y; o[2] = p.z; }
    private static void sacar(ModelPart p, float[] h, Giro g, float estira, float[] a) { p.x = h[0]; p.y = h[1]; p.z = h[2]; g.angulos(a); p.xRot = a[0]; p.yRot = a[1]; p.zRot = a[2]; p.yScale *= estira; }

    public static void enCuerpo(PoseStack p, SubmitNodeCollector out, Porte q, AvatarRenderState s, int luz) {
        if (q.donde == null || !q.visible) return; enCuerpo++; boolean z = q.colgada ? q.izquierda : q.d.zurdo; Modelo m = q.arma.modelo(); int n = m.piezas.length; Tr a = Tr.tam(1 / 16F).por(q.donde); Tr[] t = new Tr[n]; boolean[] ve = new boolean[n];
        for (int i = 0; i < n; i++) { ve[i] = !m.piezas[i].equals("cartucho2"); t[i] = m.piezas[i].equals("bomba") ? a.por(Tr.en(0, 0, q.d.bomba * .62F)) : m.piezas[i].equals("cerrojo") && q.fogonazo < 1.7F ? a.por(Tr.en(0, 0, .36F * (1 - q.fogonazo / 1.7F))) : a; }
        arma(p, out, q.arma, t, ve, z, q.fogonazo < 1.2F ? LightCoordsUtil.FULL_BRIGHT : luz); if (q.colgada || q.espalda) return; fuego(p, out, q.arma, a, z, q.fogonazo, (int) (s.ageInTicks * .5F), 1.25F);
        float x = z ? -q.arma.punta[0] : q.arma.punta[0], l = q.lejos / a.s * 1.0667F; traza(p, out, a.punto(x, q.arma.punta[1], q.arma.punta[2]), a.punto(x, q.arma.punta[1], q.arma.punta[2] - l), q.traza, 1.0667F, .02F);
    }
}
