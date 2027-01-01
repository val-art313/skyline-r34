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

/** La armadura en 3D, pegada a cada parte del cuerpo. Con las habilidades prendidas, las luces laten. */
public final class Placas {
    /** [pieza][parte][0 metal, 1 luz] : 23 numeros por cara, normal y cuatro puntos con su imagen. */ private static float[][][][] caras; public static int dibujos;
    private static final RenderType METAL = RenderTypes.entityCutout(Agujero.id("textures/entity/armadura.png")), LUZ = RenderTypes.entityTranslucentEmissive(Agujero.id("textures/entity/armadura.png")), BRILLO = RenderTypes.eyes(Agujero.id("textures/entity/brillo.png"));
    private Placas() { }
    private static void leer() {
        float[][][][] r = new float[4][6][2][]; try (DataInputStream d = new DataInputStream(new BufferedInputStream(Placas.class.getResourceAsStream("/assets/" + Agujero.ID + "/modelos/armadura.bin")))) {
            for (int s = 0; s < 4; s++) { int n = d.readInt(); float[][] q = new float[n][23]; int[][] c = new int[6][2], k = new int[6][2]; int[] de = new int[n]; for (int i = 0; i < n; i++) { int p = d.readByte(), l = d.readByte(); de[i] = p * 2 + l; c[p][l]++; for (int j = 0; j < 23; j++) q[i][j] = d.readFloat(); } for (int p = 0; p < 6; p++) for (int l = 0; l < 2; l++) r[s][p][l] = new float[c[p][l] * 23]; for (int i = 0; i < n; i++) { int p = de[i] / 2, l = de[i] % 2; System.arraycopy(q[i], 0, r[s][p][l], 23 * k[p][l]++, 23); } }
        } catch (IOException e) { throw new IllegalStateException("No se pudo leer la armadura", e); } caras = r;
    }
    private static void caras(PoseStack.Pose q, com.mojang.blaze3d.vertex.VertexConsumer o, float[] f, int color, int luz) { for (int i = 0; i < f.length; i += 23) for (int j = 0; j < 4; j++) { int a = i + 3 + j * 5; Cajas.punto(q, o, f[a], f[a + 1], f[a + 2], f[a + 3], f[a + 4], color, luz, OverlayTexture.NO_OVERLAY, f[i], f[i + 1], f[i + 2]); } }
    public static void poner(PoseStack p, SubmitNodeCollector out, ItemStack i, EquipmentSlot r, int luz, HumanoidRenderState s, HumanoidModel<?> m) {
        int k = switch (r) { case HEAD -> 0; case CHEST -> 1; case LEGS -> 2; case FEET -> 3; default -> -1; }; if (k < 0 || s.isBaby || !i.is(Agujero.item(Poder.PIEZA[k]))) return; if (caras == null) leer(); dibujos++; boolean si = !(s instanceof AvatarRenderState a) || Cliente.prendida(a.id); float l = si ? .8F + .2F * (float) Math.sin(s.ageInTicks * .11 + k) : 0; int c = si ? 0xFF000000 | (int) (255 * l) << 16 | (int) (255 * l) << 8 | (int) (255 * l) : 0xFF4A3A38;
        ModelPart[] partes = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
        for (int q = 0; q < 6; q++) { float[][] f = caras[k][q]; if (f[0].length + f[1].length == 0) continue; p.pushPose(); partes[q].translateAndRotate(p); if (f[0].length > 0) out.submitCustomGeometry(p, METAL, (e, o) -> caras(e, o, f[0], -1, luz)); if (f[1].length > 0) out.submitCustomGeometry(p, si ? LUZ : METAL, (e, o) -> caras(e, o, f[1], c, si ? LightCoordsUtil.FULL_BRIGHT : luz));
            if (si && k == 1 && q == 1) { float t = .17F + .03F * l; int b = 0xFF000000 | (int) (150 * l) << 16 | (int) (70 * l) << 8 | (int) (22 * l); out.submitCustomGeometry(p, BRILLO, (e, o) -> Cajas.cuadro(e, o, new org.joml.Vector3f(-t, 3.7F / 16 - t, -.335F), new org.joml.Vector3f(t, 3.7F / 16 - t, -.335F), new org.joml.Vector3f(t, 3.7F / 16 + t, -.335F), new org.joml.Vector3f(-t, 3.7F / 16 + t, -.335F), b)); } p.popPose(); }
    }
}
