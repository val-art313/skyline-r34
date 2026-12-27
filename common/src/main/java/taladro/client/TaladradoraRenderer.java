package taladro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import taladro.Taladradora;
import taladro.Taladros;

/** Dibuja la maquina con la broca y las ruedas girando, y el area marcada para quien la maneja. */
public class TaladradoraRenderer extends EntityRenderer<Taladradora, TaladradoraState> {
    private static final Identifier CHAPA = Taladros.id("textures/maquina/taladradora.png"), BLANCO = Taladros.id("textures/maquina/blanco.png"); private static final Matrix4f QUIETA = new Matrix4f(); /** Para la prueba. */ public static int marcas;
    public TaladradoraRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public TaladradoraState createRenderState() { return new TaladradoraState(); }
    /** El area marcada sale de la caja de la maquina: sin esto desapareceria al mirar solo la pared. */
    @Override protected AABB getBoundingBoxForCulling(Taladradora e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(e.getFirstPassenger() == Minecraft.getInstance().player ? 16 : .6); }

    @Override public void extractRenderState(Taladradora e, TaladradoraState s, float pt) {
        super.extractRenderState(e, s, pt); s.giro = e.giroO + Mth.wrapDegrees(e.giro - e.giroO) * pt; s.cabeceo = e.cabeceoO + (e.cabeceo - e.cabeceoO) * pt; s.escala = e.escalaO + (e.escala - e.escalaO) * pt; s.eje = e.ejeO + (e.eje - e.ejeO) * pt; s.broca = e.brocaO + (e.broca - e.brocaO) * pt;
        s.tiembla = e.es(Taladradora.GIRA) ? e.avance() > 0 ? .012F : .004F : 0; s.luces = e.isVehicle(); s.marca = TaladroClient.marca(e); Minecraft m = Minecraft.getInstance(); s.metido = m.options.getCameraType().isFirstPerson() && m.getCameraEntity() == m.player && e.getFirstPassenger() == m.player && e.metido();
    }
    @Override public void submit(TaladradoraState s, PoseStack p, SubmitNodeCollector out, CameraRenderState camara) {
        super.submit(s, p, out, camara); int luz = s.lightCoords, capa = OverlayTexture.NO_OVERLAY; p.pushPose();
        float k = s.escala, t = s.tiembla * k, g = (float) Math.toRadians(s.broca), a = s.broca; p.translate((float) Math.sin(a * .31) * t, s.eje + (float) Math.cos(a * .43) * t, 0); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro)).rotateX((float) Math.toRadians(s.cabeceo)).scale(k));
        Malla[] m = Malla.todas(); Matrix4f broca = new Matrix4f().rotationZ(g), ra = new Matrix4f().translation(0, -.015F, 2.945F).rotateX(g * .5F).translate(0, .015F, -2.945F), rb = new Matrix4f().translation(0, .345F, 2.915F).rotateX(g * .6F).translate(0, -.345F, -2.915F);
        if (s.metido) { Matrix4f baja = new Matrix4f().translation(0, -1.15F, 0).mul(broca); out.submitCustomGeometry(p, RenderTypes.entityCutout(CHAPA), (q, v) -> m[Malla.BROCA].dibujar(q, baja, v, luz, capa)); } // en los tuneles de un bloque de alto la maquina taparia todo: se ve solo la broca, abajo
        else out.submitCustomGeometry(p, RenderTypes.entityCutout(CHAPA), (q, v) -> { m[Malla.CUERPO].dibujar(q, QUIETA, v, luz, capa); m[Malla.BROCA].dibujar(q, broca, v, luz, capa); m[Malla.RUEDA_A].dibujar(q, ra, v, luz, capa); m[Malla.RUEDA_B].dibujar(q, rb, v, luz, capa); m[Malla.LUCES].dibujar(q, QUIETA, v, s.luces ? LightCoordsUtil.FULL_BRIGHT : luz, capa); }); p.popPose();
        if (s.marca != null) { marcas++; Marca x = s.marca; float pulso = (float) (.5 + .5 * Math.sin(s.ageInTicks * .25)); p.pushPose(); p.translate((float) (x.origen.getX() - s.x), (float) (x.origen.getY() - s.y), (float) (x.origen.getZ() - s.z)); out.order(1).submitCustomGeometry(p, RenderTypes.textSeeThrough(BLANCO), (q, v) -> x.contorno(q, v)); out.order(2).submitCustomGeometry(p, RenderTypes.text(BLANCO), (q, v) -> x.bloques(q, v, pulso)); p.popPose(); }
    }
}
