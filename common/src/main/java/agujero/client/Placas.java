package agujero.client;

import agujero.Agujero;
import agujero.Poder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** La armadura en 3D, pegada a cada parte del cuerpo. Con las habilidades prendidas, las luces laten y las llamas del casco se mueven. */
public final class Placas {
    /** [pieza][parte][0 placa, 1 llama] : 23 numeros por cara, normal y cuatro puntos con su imagen. */ private static float[][][][] caras; public static int dibujos;
    private static final RenderType METAL = RenderTypes.entityCutout(Agujero.id("textures/entity/armadura.png")), LUZ = RenderTypes.entityTranslucentEmissive(Agujero.id("textures/entity/armadura_luz.png")), BRILLO = RenderTypes.eyes(Agujero.id("textures/entity/brillo.png"));
    private Placas() { }
    private static void leer() {
        float[][][][] r = new float[4][6][2][]; try (DataInputStream d = new DataInputStream(new BufferedInputStream(Placas.class.getResourceAsStream("/assets/" + Agujero.ID + "/modelos/armadura.bin")))) {
            for (int s = 0; s < 4; s++) { int n = d.readInt(); float[][] q = new float[n][23]; int[][] c = new int[6][2], k = new int[6][2]; int[] de = new int[n]; for (int i = 0; i < n; i++) { int p = d.readByte(), l = d.readByte(); de[i] = p * 2 + l; c[p][l]++; for (int j = 0; j < 23; j++) q[i][j] = d.readFloat(); } for (int p = 0; p < 6; p++) for (int l = 0; l < 2; l++) r[s][p][l] = new float[c[p][l] * 23]; for (int i = 0; i < n; i++) { int p = de[i] / 2, l = de[i] % 2; System.arraycopy(q[i], 0, r[s][p][l], 23 * k[p][l]++, 23); } }
        } catch (IOException e) { throw new IllegalStateException("No se pudo leer la armadura", e); } caras = r;
    }
    private static void caras(PoseStack.Pose q, com.mojang.blaze3d.vertex.VertexConsumer o, float[] f, int color, int luz, float t, float fuerza) {
        for (int i = 0; i < f.length; i += 23) for (int j = 0; j < 4; j++) { int a = i + 3 + j * 5; float x = f[a], y = f[a + 1], z = f[a + 2]; if (fuerza > 0) { float h = Math.max(0, -.42F - y) * fuerza; x += (float) Math.sin(t * .17 + y * 9 + z * 4) * h * .17F; z += (float) (Math.sin(t * .13 + y * 7 + x * 5) * .15 + .05) * h; y -= (float) (Math.sin(t * .23 + f[a] * 11) + 1) * h * .07F; } Cajas.punto(q, o, x, y, z, f[a + 3], f[a + 4], color, luz, OverlayTexture.NO_OVERLAY, f[i], f[i + 1], f[i + 2]); }
    }
    public static void poner(PoseStack p, SubmitNodeCollector out, ItemStack i, EquipmentSlot r, int luz, HumanoidRenderState s, HumanoidModel<?> m) {
        int k = switch (r) { case HEAD -> 0; case CHEST -> 1; case LEGS -> 2; case FEET -> 3; default -> -1; }; if (k < 0 || s.isBaby || !i.is(Agujero.item(Poder.PIEZA[k]))) return; if (caras == null) leer(); dibujos++; boolean si = !(s instanceof AvatarRenderState a) || Cliente.prendida(a.id); float l = si ? .8F + .2F * (float) Math.sin(s.ageInTicks * .11 + k) : 0; int c = (int) (255 * l) << 24 | 0xFFFFFF; float t = s.ageInTicks;
        ModelPart[] partes = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
        for (int q = 0; q < 6; q++) { float[][] f = caras[k][q]; if (f[0].length + f[1].length == 0) continue; p.pushPose(); partes[q].translateAndRotate(p); for (int w = 0; w < 2; w++) { float[] z = f[w]; if (z.length == 0) continue; float u = w == 0 ? 0 : si ? 1 : .3F; out.submitCustomGeometry(p, METAL, (e, o) -> caras(e, o, z, -1, luz, t, u)); if (si) out.submitCustomGeometry(p, LUZ, (e, o) -> caras(e, o, z, c, LightCoordsUtil.FULL_BRIGHT, t, u)); }
            if (si && k == 0) { float g = .19F + .03F * l, y = -6.3F / 16; int b = 0xFF000000 | (int) (120 * l) << 16 | (int) (52 * l) << 8 | (int) (14 * l); out.submitCustomGeometry(p, BRILLO, (e, o) -> Cajas.cuadro(e, o, new org.joml.Vector3f(-g, y - g, -.305F), new org.joml.Vector3f(g, y - g, -.305F), new org.joml.Vector3f(g, y + g, -.305F), new org.joml.Vector3f(-g, y + g, -.305F), b)); } p.popPose(); }
    }
}
