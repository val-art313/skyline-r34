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
import net.minecraft.world.phys.Vec3;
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
        super.extractRenderState(e, s, pt); double saltoX = s.x, saltoY = s.y, saltoZ = s.z; Vec3 donde = e.visible(pt); s.x = donde.x; s.y = donde.y; s.z = donde.z; if (medir) anotar(e, pt, new Vec3(saltoX, saltoY, saltoZ), donde); if (e.isVehicle()) s.lightCoords = LightCoordsUtil.pack(Math.max(13, LightCoordsUtil.block(s.lightCoords)), LightCoordsUtil.sky(s.lightCoords)); /* sus propias luces: que no cambie de brillo al avanzar */ s.giro = e.giroO + Mth.wrapDegrees(e.giro - e.giroO) * pt; s.cabeceo = e.cabeceoO + (e.cabeceo - e.cabeceoO) * pt; s.escala = e.escalaO + (e.escala - e.escalaO) * pt; s.eje = e.ejeO + (e.eje - e.ejeO) * pt; s.broca = e.brocaO + (e.broca - e.brocaO) * pt;
        s.tiembla = e.es(Taladradora.GIRA) ? .004F : 0; s.luces = e.isVehicle(); s.marca = TaladroClient.marca(e); s.quieta = TaladroClient.quieta(pt); Minecraft m = Minecraft.getInstance(); s.adentro = m.options.getCameraType().isFirstPerson() && m.getCameraEntity() == m.player && e.getFirstPassenger() == m.player; s.metido = s.adentro && e.metido();
    }
    /** Para la prueba: cuanto se mueve la maquina en la pantalla respecto de quien la maneja, antes y despues del arreglo. */ public static boolean medir; public static int cuadros; public static double temblorAntes, temblor; private static Vec3 baseAntes, base;
    public static void medir(boolean si) { medir = si; cuadros = 0; temblorAntes = temblor = 0; baseAntes = base = null; }
    private static void anotar(Taladradora e, float pt, Vec3 antes, Vec3 ahora) { var j = Minecraft.getInstance().player; if (j == null || e.getFirstPassenger() != j) return; Vec3 o = j.getPosition(pt), a = antes.subtract(o), b = ahora.subtract(o); if (base == null) { base = b; baseAntes = b; } cuadros++; temblorAntes = Math.max(temblorAntes, a.distanceTo(baseAntes)); temblor = Math.max(temblor, b.distanceTo(base)); }
    @Override public void submit(TaladradoraState s, PoseStack p, SubmitNodeCollector out, CameraRenderState camara) {
        super.submit(s, p, out, camara);
        // primero la cuadricula, que se ve aunque el juego todavia no haya redibujado la pared recien rota, y despues la maquina, que la tapa
        if (s.marca != null && s.marca.plano) { Marca x = s.marca; p.pushPose(); p.translate(0, s.eje, 0); out.order(s.adentro ? 0 : 2).submitCustomGeometry(p, s.adentro ? RenderTypes.textSeeThrough(BLANCO) : RenderTypes.text(BLANCO) /* desde afuera la tapa la maquina */, (q, v) -> x.frente(q, v, 4.5F * s.escala - .05F)); p.popPose(); }
        int luz = s.lightCoords, capa = OverlayTexture.NO_OVERLAY; p.pushPose();
        float k = s.escala, t = s.tiembla * k, g = (float) Math.toRadians(s.broca), a = s.broca; p.translate((float) Math.sin(s.ageInTicks * 1.7F) * t, s.eje + (float) Math.cos(s.ageInTicks * 2.3F) * t, 0); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro)).rotateX((float) Math.toRadians(s.cabeceo)).scale(k));
        Malla[] m = Malla.todas(); Matrix4f broca = new Matrix4f().rotationZ(g), ra = new Matrix4f().translation(0, -.015F, 2.945F).rotateX(g * .5F).translate(0, .015F, -2.945F), rb = new Matrix4f().translation(0, .345F, 2.915F).rotateX(g * .6F).translate(0, -.345F, -2.915F);
        if (s.metido) { Matrix4f baja = new Matrix4f().translation(0, -1.15F, 0).mul(broca); out.order(1).submitCustomGeometry(p, RenderTypes.entityCutout(CHAPA), (q, v) -> m[Malla.BROCA].dibujar(q, baja, v, luz, capa)); } // en los tuneles de un bloque de alto la maquina taparia todo: se ve solo la broca, abajo
        else out.order(1).submitCustomGeometry(p, RenderTypes.entityCutout(CHAPA), (q, v) -> { m[Malla.CUERPO].dibujar(q, QUIETA, v, luz, capa); m[Malla.BROCA].dibujar(q, broca, v, luz, capa); m[Malla.RUEDA_A].dibujar(q, ra, v, luz, capa); m[Malla.RUEDA_B].dibujar(q, rb, v, luz, capa); m[Malla.LUCES].dibujar(q, QUIETA, v, s.luces ? LightCoordsUtil.FULL_BRIGHT : luz, capa); }); p.popPose();
        if (s.marca == null) return; marcas++; Marca x = s.marca;
        if (x.hondo) { p.pushPose(); p.translate(0, s.eje, 0); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro))); out.order(1).submitCustomGeometry(p, RenderTypes.textSeeThrough(BLANCO), (q, v) -> x.profundo(q, v, s.eje)); p.popPose(); }
        if (!x.plano && s.quieta < .98F) { p.pushPose(); p.translate(0, s.eje, 0); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro))); out.order(2).submitCustomGeometry(p, RenderTypes.text(BLANCO), (q, v) -> x.suelto(q, v, 4.6F * s.escala, s.eje, 1 - s.quieta)); p.popPose(); }
        p.pushPose(); p.translate((float) (x.origen.getX() - s.x), (float) (x.origen.getY() - s.y), (float) (x.origen.getZ() - s.z)); if (!x.plano && s.quieta > .02F) out.order(2).submitCustomGeometry(p, RenderTypes.textSeeThrough(BLANCO), (q, v) -> x.contorno(q, v, s.quieta)); out.order(2).submitCustomGeometry(p, RenderTypes.text(BLANCO), (q, v) -> x.bloques(q, v, s.quieta)); p.popPose();
    }
}
