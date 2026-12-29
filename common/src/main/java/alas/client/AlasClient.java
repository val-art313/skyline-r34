package alas.client;

import alas.core.Aleteo;
import alas.core.Malla;
import alas.core.Postura;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import org.joml.Matrix4f;

/** Dibuja las alas de angel en lugar de la elytra. */
public final class AlasClient {
    public static final String ID = "alas_de_angel"; private static final Identifier PLUMAS = Identifier.fromNamespaceAndPath(ID, "textures/alas/alas.png");
    /** Mas lejos que esto (en bloques, al cuadrado) va la version liviana: 12 bloques. */ private static final double LEJOS = 144;
    /** Para la prueba. */ public static int caras; public static Postura ultima; public static Aleteo ultimo;
    private static final Map<Avatar, Aleteo> JUGADORES = new WeakHashMap<>(); private static float[] listo = new float[0];
    private AlasClient() { }

    /** Solo la elytra del juego: las de otros mods quedan como estan. */
    public static boolean es(ItemStack i) { if (i == null || i.isEmpty()) return false; Equippable e = i.get(DataComponents.EQUIPPABLE); return e != null && e.assetId().isPresent() && e.assetId().get().equals(EquipmentAssets.ELYTRA); }
    /** La elytra del juego ya sabe abrirse y cerrarse de a poco: de ahi sale cuan abiertas van las alas. */
    private static float abre(HumanoidRenderState s) { return Math.max(0, Math.min(1, (-s.elytraRotZ - .2618F) / 1.309F)); }

    /** Cada vez que se prepara un jugador para dibujarlo. */
    public static void extraer(Avatar a, AvatarRenderState s, float pt) {
        EstadoAlas e = (EstadoAlas) s; e.alas$postura(null); if (!es(s.chestEquipment)) { JUGADORES.remove(a); return; }
        Aleteo l = JUGADORES.computeIfAbsent(a, k -> new Aleteo()); Aleteo.Datos d = new Aleteo.Datos(); double x = a.getX() - a.xo, y = a.getY() - a.yo, z = a.getZ() - a.zo, h = Math.sqrt(x * x + z * z);
        if (x * x + y * y + z * z < 100) { d.sube = (float) y; d.vel = (float) Math.sqrt(h * h + y * y); } d.vuela = a.isFallFlying(); d.piso = a.onGround() || a.isPassenger(); d.agua = a.isInWater(); d.camina = d.piso && !a.isPassenger() ? (float) (h / .28) : 0;
        Postura q = l.cuadro(s.ageInTicks, abre(s), d); e.alas$postura(q); ultima = q; ultimo = l;
    }

    /** Devuelve false si no hay que cambiar nada. */
    public static boolean dibujar(PoseStack p, SubmitNodeCollector out, int luz, HumanoidRenderState s, EntityModel<?> modelo) {
        if (!es(s.chestEquipment)) return false; Postura q = s instanceof EstadoAlas e ? e.alas$postura() : null; if (q == null) q = Postura.de(abre(s), s.ageInTicks);
        Malla m = Malla.de(s.distanceToCameraSq > LEJOS ? 1 : 0); float[] o = m.mover(q, 1); p.pushPose();
        if (s.isBaby) { p.translate(0, .7505F, 0); p.scale(.5F, .5F, .5F); } else { modelo.root().translateAndRotate(p); if (modelo instanceof HumanoidModel<?> h) h.body.translateAndRotate(p); }
        p.translate(0, .1875F, .15F); // entre los omoplatos
        out.submitCustomGeometry(p, s.chestEquipment.hasFoil() ? RenderTypes.armorCutoutNoCullGlint(PLUMAS) : RenderTypes.armorCutoutNoCull(PLUMAS), (pose, v) -> { ala(m, o, pose, v, luz, 1); ala(m, o, pose, v, luz, -1); }); p.popPose(); caras = m.caras.length / 2; return true;
    }
    private static void ala(Malla m, float[] o, PoseStack.Pose pose, VertexConsumer out, int luz, float lado) {
        if (listo.length < o.length) listo = new float[o.length]; float[] w = listo; Matrix4f t = new Matrix4f(pose.pose()); float e = 1 / (float) Math.sqrt(t.m00() * t.m00() + t.m01() * t.m01() + t.m02() * t.m02()), corre = Malla.SEPARA * lado; boolean menu = e < .2F; /* en el inventario todo se dibuja muy agrandado y con la vertical al reves */ float arriba = menu ? -1 : 1;
        for (int b = 0; b < o.length; b += 6) {
            float x = o[b] * lado + corre, y = o[b + 1], z = o[b + 2], nx = o[b + 3] * lado * e, ny = o[b + 4] * e, nz = o[b + 5] * e;
            w[b] = t.m00() * x + t.m10() * y + t.m20() * z + t.m30(); w[b + 1] = t.m01() * x + t.m11() * y + t.m21() * z + t.m31(); w[b + 2] = t.m02() * x + t.m12() * y + t.m22() * z + t.m32();
            // plumas blancas: la luz les llega siempre algo de arriba, si no el juego las pinta grises
            float ux = t.m00() * nx + t.m10() * ny + t.m20() * nz, uy = t.m01() * nx + t.m11() * ny + t.m21() * nz + 1.25F * arriba, uz = t.m02() * nx + t.m12() * ny + t.m22() * nz, r = 1 / (float) Math.sqrt(ux * ux + uy * uy + uz * uz + 1e-6F); w[b + 3] = ux * r; w[b + 4] = uy * r; w[b + 5] = uz * r;
        }
        char[] c = m.caras; float[] v = m.v;
        for (int q = 0; q < c.length; q += 4) {
            // cada cara se manda mirando a la camara (que esta en el origen): el juego oscurece las que ve de atras
            int i0 = c[q] * 6, i1 = c[q + 1] * 6, i2 = c[q + 2] * 6; float ax = w[i1] - w[i0], ay = w[i1 + 1] - w[i0 + 1], az = w[i1 + 2] - w[i0 + 2], bx = w[i2] - w[i0], by = w[i2 + 1] - w[i0 + 1], bz = w[i2 + 2] - w[i0 + 2], gz = ax * by - ay * bx;
            boolean frente = menu ? gz > 0 : (ay * bz - az * by) * w[i0] + (az * bx - ax * bz) * w[i0 + 1] + gz * w[i0 + 2] < 0;
            for (int k = 0; k < 4; k++) { int i = c[q + (frente ? k : 3 - k)], a = i * Malla.V, b = i * 6, g = Math.min(255, (int) (v[a + 9] * 255)); out.addVertex(w[b], w[b + 1], w[b + 2], 0xFF000000 | g << 16 | g << 8 | g, v[a + 3], v[a + 4], OverlayTexture.NO_OVERLAY, luz, w[b + 3], w[b + 4], w[b + 5]); }
        }
    }
}
