package movi.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import movi.Aviso;
import movi.Movi;
import movi.Orden;
import movi.core.Animo;
import movi.core.Mat;
import movi.core.Pose;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.phys.HitResult;
import org.joml.Quaternionf;

/** Une el juego con las animaciones: que hace cada jugador, las teclas y las manos en primera persona. */
public final class Cliente {
    /** Lo que se sabe de cada jugador. */
    public static final class Ficha {
        public final Animo animo = new Animo(); public final Animo.Datos d = new Animo.Datos(); final Pose pose = new Pose();
        int cuerpo, cuerpoHasta, cubreHasta = -1, avisado = -99, golpes, ultimoGolpe = -99, quietoAire; float giro, giroSuave, wGiro, cuerpoAntes, tiempoAntes = -1, brazoD = 1, brazoI = 1, nada, vuelta; double borde;
    }
    private static final Map<Entity, Ficha> FICHAS = new WeakHashMap<>();
    public static KeyMapping cubrirse; private static boolean cubre, leida; private static int avisoCubre, avisoRomper; private static int contexto; private static boolean bloqueD, bloqueI;
    /** Para saber en que se esta usando la mano al momento del golpe. */
    public static final int PEGA = 1, ROMPE = 2, USA = 3;
    /** Mensajes que llegaron del servidor. */
    public static int avisos;
    private Cliente() { }
    public static Ficha de(Entity e) { return FICHAS.computeIfAbsent(e, k -> new Ficha()); }
    public static KeyMapping[] teclas(KeyMapping.Category c) { cubrirse = new KeyMapping("key.cuerpo_vivo.cubrirse", InputConstants.KEY_V, c); return new KeyMapping[]{cubrirse}; }
    public static boolean cubierto() { return cubre; }
    /** Cubierto, colgado o trepando no se pega ni se usan cosas. */
    public static boolean ocupado() { return cubre || Acrobacia.fijo(); }

    public static void tick(Minecraft m) {
        if (!leida) { leida = true; Config.leer(m.gameDirectory); } LocalPlayer p = m.player; if (p == null || m.level == null) { cubre = false; Acrobacia.nada(); return; } if (m.isPaused()) return;
        Acrobacia.tick(m); boolean c = cubrirse != null && cubrirse.isDown() && !Acrobacia.fijo() && !p.isUsingItem() && !p.isSpectator() && !p.isPassenger() && !p.isFallFlying() && !p.isSwimming() && !p.isSleeping() && p.isAlive() && !p.getAbilities().flying;
        if (c) p.setSprinting(false); if (c != cubre || c && ++avisoCubre >= 12) { avisoCubre = 0; Movi.alServidor.accept(new Orden(Orden.CUBRE, c ? 1 : 0, 0, 0)); } cubre = c;
    }
    public static void recibir(Aviso a) {
        Minecraft m = Minecraft.getInstance(); if (m.level == null) return; Entity e = m.level.getEntity(a.quien()); if (!(e instanceof Avatar)) return; avisos++; Ficha f = de(e); Orden o = a.orden(); int t = e.tickCount;
        switch (o.que()) { case Orden.AGUANTO -> f.animo.retroceso(.55F); case Orden.CUBRE -> f.cubreHasta = o.valor() == 1 ? t + 30 : -1; case Orden.CUERPO -> { f.cuerpo = o.valor(); f.cuerpoHasta = t + 14; f.giro = o.giro(); f.borde = o.alto(); } case Orden.GOLPE -> { f.avisado = t; f.animo.accion(o.valor() & 63, (o.valor() & 64) != 0); } default -> { } }
    }

    // ------------------------------------------------------------ golpes
    public static void contexto(int que) {
        if (que == PEGA) { Minecraft m = Minecraft.getInstance(); if (m.hitResult != null && m.hitResult.getType() == HitResult.Type.BLOCK) que = ROMPE; } contexto = que; LocalPlayer p = Minecraft.getInstance().player; if (que == USA && p != null) { bloqueD = p.getMainHandItem().getItem() instanceof BlockItem; bloqueI = p.getOffhandItem().getItem() instanceof BlockItem; }
    }
    /** El juego empezo a mover un brazo: se elige el gesto segun lo que tiene en la mano y lo que esta haciendo. */
    public static void golpe(Avatar a, InteractionHand h, SwingAnimationType tipo) {
        if (tipo != SwingAnimationType.WHACK) return; Ficha f = de(a); boolean propio = a == Minecraft.getInstance().player; int t = a.tickCount; if (!propio && t - f.avisado < 12 && t >= f.avisado) return; boolean otra = h == InteractionHand.OFF_HAND; ItemStack s = a.getItemInHand(h); int c = propio ? contexto : 0, q;
        if (c == USA) q = (otra ? bloqueI : bloqueD) ? Animo.PONER : Animo.USAR; else if (c == ROMPE) q = romper(s); else if (!propio && s.getItem() instanceof BlockItem) q = Animo.PONER; else {
            f.golpes = t - f.ultimoGolpe < 24 && t >= f.ultimoGolpe ? f.golpes + 1 : 0; f.ultimoGolpe = t; int k = f.golpes % 3; boolean hacha = s.is(ItemTags.AXES); String n = s.getItem().toString();
            if (s.isEmpty()) q = k == 0 ? Animo.PUNIO : k == 1 ? a.getOffhandItem().isEmpty() ? Animo.CRUZADO : Animo.PUNIO : Animo.GANCHO; else if (hacha || n.contains("mace")) q = k == 1 ? Animo.TAJO : Animo.HACHAZO; else q = k == 0 ? Animo.TAJO : k == 1 ? Animo.REVES : s.is(ItemTags.SWORDS) ? Animo.HACHAZO : Animo.TAJO; }
        f.animo.accion(q, otra); if (propio && (q < Animo.PICO || t - avisoRomper >= 4 || t < avisoRomper)) { if (q >= Animo.PICO) avisoRomper = t; Movi.alServidor.accept(new Orden(Orden.GOLPE, q | (otra ? 64 : 0), 0, 0)); }
    }
    private static int romper(ItemStack s) { return s.is(ItemTags.PICKAXES) ? Animo.PICO : s.is(ItemTags.AXES) ? Animo.HACHA : s.is(ItemTags.SHOVELS) || s.is(ItemTags.HOES) ? Animo.PALA : s.is(ItemTags.SWORDS) ? Animo.CORTAR : Animo.MANO; }

    // ------------------------------------------------------------ el estado de dibujo
    private static boolean libre(ArmPose p) { return p == ArmPose.EMPTY || p == ArmPose.ITEM || p == ArmPose.BLOCK; }
    public static void extraer(Avatar a, AvatarRenderState s, float pt) {
        Postura po = (Postura) s; boolean propio = a == Minecraft.getInstance().player; po.movi$activa(Config.cuerpo || propio && Config.manos); if (!po.movi$activa()) return; Ficha f = de(a); Animo.Datos d = f.d; int t = a.tickCount; float dt = f.tiempoAntes < 0 ? 0 : Mat.entre(s.ageInTicks - f.tiempoAntes, 0, 5); if (s.ageInTicks > f.tiempoAntes || f.tiempoAntes - s.ageInTicks > 5) f.tiempoAntes = s.ageInTicks;
        d.cuerpo = propio ? Acrobacia.cuerpo : t <= f.cuerpoHasta && f.cuerpoHasta - t < 20 ? f.cuerpo : 0; if (propio) { if (d.cuerpo != 0) f.giro = Acrobacia.giro(); f.borde = Acrobacia.borde; }
        f.wGiro = Mat.sigue(f.wGiro, d.cuerpo != 0 ? 1 : 0, .7F, dt); if (f.wGiro > .01F) { float cabeza = s.bodyRot + s.yRot; s.bodyRot += Mth.wrapDegrees(f.giro - s.bodyRot) * f.wGiro; s.yRot = Mat.entre(Mth.wrapDegrees(cabeza - s.bodyRot), -78, 78); }
        double vx = a.getX() - a.xo, vz = a.getZ() - a.zo, r = Math.toRadians(s.bodyRot); if (vx * vx + vz * vz > 9) vx = vz = 0; float gira = Mth.wrapDegrees(s.bodyRot - f.cuerpoAntes); f.cuerpoAntes = s.bodyRot; if (dt > .001F) f.vuelta = Mat.sigue(f.vuelta, Mat.entre(gira / dt, -40, 40), .3F, dt);
        d.tiempo = s.ageInTicks; d.paso = s.walkAnimationPos; d.vel = s.walkAnimationSpeed; d.miraX = s.xRot; d.miraY = s.yRot; d.vy = (float) (a.getY() - a.yo); d.adelante = (float) (-Math.sin(r) * vx + Math.cos(r) * vz); d.costado = (float) (-Math.cos(r) * vx - Math.sin(r) * vz); d.giro = f.vuelta; if (d.cuerpo == Animo.CUELGA) d.costado = propio ? Acrobacia.costado : Mat.entre(d.costado * 16, -1, 1);
        d.piso = a.onGround(); d.agachado = s.isCrouching && !s.isPassenger; d.compensa = s.isCrouching ? 2 / .9375F : 0; d.corre = a.isSprinting(); d.escalera = a.onClimbable() && !d.piso; d.agua = s.isInWater; d.sentado = s.isPassenger; d.nada = s.swimAmount; d.alto = a.yo + (a.getY() - a.yo) * pt; boolean manoI = s.mainArm == HumanoidArm.LEFT; d.zurdo = manoI;
        f.quietoAire = !d.piso && Math.abs(d.vy) < .02 ? f.quietoAire + 1 : 0; d.planea = !d.piso && (propio ? ((LocalPlayer) a).getAbilities().flying : f.quietoAire > 40 && d.cuerpo == 0);
        ItemStack mano = a.getMainHandItem(), otra = a.getOffhandItem(); d.manoLlena = !mano.isEmpty(); d.otraLlena = !otra.isEmpty(); d.cubre = propio ? cubre : t <= f.cubreHasta && f.cubreHasta - t < 40; d.usoTicks = s.ticksUsingItem; d.conEscudo = s.rightArmPose == ArmPose.BLOCK || s.leftArmPose == ArmPose.BLOCK; if (d.conEscudo) d.escudoIzq = s.leftArmPose == ArmPose.BLOCK;
        d.come = false; if (s.isUsingItem) { ItemUseAnimation u = a.getUseItem().getUseAnimation(); if (u == ItemUseAnimation.EAT || u == ItemUseAnimation.DRINK) { d.come = true; if (s.useItemHand == InteractionHand.OFF_HAND) d.zurdo = !manoI; } }
        double alto = f.borde - d.alto; d.bordeY = 24 - (float) alto * 16 / .9375F; d.bordeZ = -5.1F; if (d.cuerpo == Animo.TREPA) { double q = Mat.entre((float) (1 - alto / Acrobacia.CUELGA), 0, 1); d.bordeZ = -5.1F + (alto < 0 ? 8 : 0); }
        f.animo.calcular(d, f.pose); boolean raro = s.isAutoSpinAttack || s.hasPose(net.minecraft.world.entity.Pose.SLEEPING) || s.isFallFlying || s.isBaby; f.nada = raro ? 1 : Mat.sigue(f.nada, 0, .35F, dt); f.pose.peso = 1 - Math.max(f.nada, Mat.entre(s.swimAmount, 0, 1)); if (!Config.cuerpo) f.pose.peso = 0;
        boolean lanza = s.currentSwing != null && s.swingAnimation > 0 && s.currentSwing.animation().type() == SwingAnimationType.STAB, dos = s.rightArmPose.isTwoHanded() || s.leftArmPose.isTwoHanded(); boolean dl = libre(s.rightArmPose) && !dos && !lanza || d.cuerpo != 0 || d.cubre, il = libre(s.leftArmPose) && !dos && !lanza || d.cuerpo != 0 || d.cubre;
        f.brazoD = Mat.sigue(f.brazoD, dl ? 1 : 0, .6F, dt); f.brazoI = Mat.sigue(f.brazoI, il ? 1 : 0, .6F, dt); f.pose.brazoD = f.brazoD; f.pose.brazoI = f.brazoI; if (!Config.cuerpo) { f.pose.munD = f.pose.munI = 0; } po.movi$pose().copiar(f.pose);
    }

    // ------------------------------------------------------------ primera persona
    public static movi.core.Manos manos() { LocalPlayer p = Minecraft.getInstance().player; return p == null || !Config.manos ? null : de(p).animo.manos; }
    /** Mueve una mano: giro desde el hombro, giro desde la muneca y corrimiento. */
    public static void mano(PoseStack s, boolean der) {
        movi.core.Manos m = manos(); if (m == null) return; float[] q = der ? m.der : m.izq; float l = der ? 1 : -1, g = Mat.G; s.translate(l * q[6], q[7], q[8]); s.translate(l * .45F, -.7F, .1F); s.rotate(new Quaternionf().rotationYXZ(l * q[1] * g, q[0] * g, l * q[2] * g)); s.translate(-l * .45F, .7F, -.1F); s.translate(l * .56F, -.52F, -.72F); s.rotate(new Quaternionf().rotationYXZ(l * q[4] * g, q[3] * g, l * q[5] * g)); s.translate(-l * .56F, .52F, .72F);
    }
}
