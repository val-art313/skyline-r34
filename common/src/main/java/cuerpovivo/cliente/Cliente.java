package cuerpovivo.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import cuerpovivo.CuerpoVivo;
import cuerpovivo.Hace;
import cuerpovivo.HaceOtro;
import cuerpovivo.nucleo.Acciones;
import cuerpovivo.nucleo.Animador;
import cuerpovivo.nucleo.Datos;
import cuerpovivo.nucleo.Paquete;
import cuerpovivo.nucleo.Giro;
import cuerpovivo.nucleo.Manos;
import cuerpovivo.nucleo.Pose;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.phys.HitResult;
import org.joml.Quaternionf;

/** Une el juego con las animaciones: mira que hace cada jugador y se lo cuenta al animador. */
public final class Cliente {
    /** Lo que se recuerda de cada jugador entre un cuadro y otro. */
    public static final class Ficha {
        public final Animador animo = new Animador(); public final Datos d = new Datos(); public final Pose pose = new Pose();
        float antes = -1, cuerpoAntes, vuelta, girado, haciaPared, raro, brazoD = 1, brazoI = 1, ojos;
        int combo, ultimoGolpe = -99, avisado = -99, cubreHasta = -1, borde, bordeHasta = -1, quietoEnAire, dolor; double alto;
    }
    /** Para que se esta moviendo la mano en este momento. */
    public static final int NADA = 0, PEGA = 1, ROMPE = 2, USA = 3;
    private static final Map<Entity, Ficha> FICHAS = new WeakHashMap<>();
    public static KeyMapping cubrirse, verCuerpo;
    /** Mensajes que llegaron del servidor (lo mira la prueba). */
    public static int avisos;
    /** El cuerpo propio ya se preparo para dibujar en este cuadro. */
    public static boolean propio;
    private static boolean listo, cubre; private static int avisoCubre, avisoTrabajo, contexto; private static ItemStack usadoD = ItemStack.EMPTY, usadoI = ItemStack.EMPTY;
    private static final Manos MANOS = new Manos(); private static boolean manosListas;
    private Cliente() { }

    public static Ficha de(Entity e) { return FICHAS.computeIfAbsent(e, k -> new Ficha()); }
    public static KeyMapping[] teclas(KeyMapping.Category c) {
        cubrirse = new KeyMapping("key.cuerpo_vivo.cubrirse", InputConstants.KEY_V, c); verCuerpo = new KeyMapping("key.cuerpo_vivo.cuerpo_propio", InputConstants.KEY_Y, c); return new KeyMapping[]{cubrirse, verCuerpo};
    }
    public static boolean cubierto() { return cubre; }
    /** Cubierto o colgado no se pega ni se usan cosas. */
    public static boolean ocupado() { return cubre || Trepar.agarrado(); }

    // ---- una vez por tick
    private static int espera; private static boolean avisar;
    public static void tick(Minecraft m) {
        if (!listo) { listo = true; Config.leer(m.gameDirectory.toPath()); }
        if (Config.paquete && --espera <= 0) { espera = 40; if (Paquete.buscar(m.gameDirectory.toPath().resolve("resourcepacks"))) { avisar = true; System.out.println("[Cuerpo Vivo] paquete de animaciones: " + (Paquete.hay() ? Paquete.nombre() : "ninguno " + Paquete.aviso())); } }
        contexto = NADA; LocalPlayer p = m.player; if (p == null || m.level == null) { cubre = false; Trepar.olvidar(); return; }
        if (m.isPaused()) return;
        while (verCuerpo != null && verCuerpo.consumeClick()) { Config.cuerpo = !Config.cuerpo; Config.guardar(); p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(Config.cuerpo ? "cuerpo_vivo.cuerpo_si" : "cuerpo_vivo.cuerpo_no", verCuerpo.getTranslatedKeyMessage())); }
        if (avisar && p.tickCount > 40) { avisar = false; p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(Paquete.hay() ? "cuerpo_vivo.paquete" : "cuerpo_vivo.sin_paquete", Paquete.nombre())); }
        Trepar.tick(m);
        boolean c = cubrirse != null && cubrirse.isDown() && !Trepar.agarrado() && p.isAlive() && !p.isUsingItem() && !p.isSpectator() && !p.isPassenger() && !p.isFallFlying() && !p.isSwimming() && !p.isSleeping() && !p.getAbilities().flying;
        if (c) p.setSprinting(false);
        if (c != cubre || c && ++avisoCubre >= 12) { avisoCubre = 0; CuerpoVivo.alServidor.accept(new Hace(Hace.CUBRE, c ? 1 : 0, 0, 0, 0)); }
        cubre = c;
        if (m.gameMode != null && m.gameMode.isDestroying() && !ocupado()) trabaja(p, InteractionHand.MAIN_HAND);
    }

    public static void recibir(HaceOtro m) {
        Minecraft mc = Minecraft.getInstance(); if (mc.level == null) return; Entity e = mc.level.getEntity(m.quien()); if (!(e instanceof Avatar)) return;
        avisos++; Ficha f = de(e); Hace h = m.hace(); int t = e.tickCount;
        switch (h.que()) {
            case Hace.GESTO -> { if (h.valor() > 0 && h.valor() < Acciones.CUANTAS) { f.avisado = t; f.animo.gesto(h.valor(), h.lado()); } }
            case Hace.TRABAJO -> { if (h.valor() > 0 && h.valor() <= Acciones.FILO) { f.avisado = t; f.animo.trabaja(h.valor(), h.lado()); } }
            case Hace.CUBRE -> f.cubreHasta = h.valor() == 1 ? t + 30 : -1;
            case Hace.BORDE -> { f.borde = h.valor(); f.bordeHasta = t + 14; f.haciaPared = h.giro(); f.alto = h.alto(); }
            case Hace.AGUANTA -> f.animo.aguanta(.55F);
            default -> { }
        }
    }

    // ---- la mano empezo a moverse
    public static void contexto(int que) {
        Minecraft m = Minecraft.getInstance(); contexto = que == PEGA && m.hitResult != null && m.hitResult.getType() == HitResult.Type.BLOCK ? ROMPE : que;
        if (que == USA && m.player != null) { usadoD = m.player.getMainHandItem().copy(); usadoI = m.player.getOffhandItem().copy(); } // al poner el ultimo bloque la mano ya queda vacia
    }
    private static int lado(LivingEntity a, InteractionHand h) { return (a.getMainArm() == HumanoidArm.RIGHT) == (h == InteractionHand.MAIN_HAND) ? 0 : 1; }
    private static void trabaja(Avatar a, InteractionHand h) {
        int q = herramienta(a.getItemInHand(h)), l = lado(a, h); de(a).animo.trabaja(q, l);
        if (a == Minecraft.getInstance().player && Math.abs(a.tickCount - avisoTrabajo) >= 4) { avisoTrabajo = a.tickCount; CuerpoVivo.alServidor.accept(new Hace(Hace.TRABAJO, q, l, 0, 0)); }
    }
    private static int herramienta(ItemStack s) {
        return s.is(ItemTags.PICKAXES) ? Acciones.PICO : s.is(ItemTags.AXES) ? Acciones.HACHA : s.is(ItemTags.SHOVELS) ? Acciones.PALA : s.is(ItemTags.HOES) ? Acciones.AZADA : s.is(ItemTags.SWORDS) ? Acciones.FILO : Acciones.MANO;
    }
    private static net.minecraft.world.item.Item golpeo; private static int golpeTick, golpeLugar;
    /** El juego hunde la mano mientras se recarga el golpe y eso tapaba el movimiento. Cambiar de objeto si la baja, como siempre. */
    public static float sinHundir(ItemStack s, float b) {
        net.minecraft.client.player.LocalPlayer p = Minecraft.getInstance().player; if (golpeo == null || p == null) return b; int t = p.tickCount - golpeTick;
        if (s.getItem() != golpeo || p.getInventory().getSelectedSlot() != golpeLugar || t < 0 || t > 3 && b < .02F) { golpeo = null; return b; }
        return 0;
    }
    public static void golpe(Avatar a, InteractionHand h, SwingAnimationType tipo) {
        if (tipo != SwingAnimationType.WHACK) return; // las lanzas tienen su propio movimiento
        Ficha f = de(a); boolean propio = a == Minecraft.getInstance().player; int t = a.tickCount;
        if (!propio && t >= f.avisado && t - f.avisado < 12) return; // ya aviso el servidor que era
        ItemStack s = a.getItemInHand(h); int l = lado(a, h), c = propio ? contexto : PEGA, q;
        if (propio && h == InteractionHand.MAIN_HAND && (c == PEGA || c == ROMPE)) { golpeo = s.getItem(); golpeTick = t; golpeLugar = Minecraft.getInstance().player.getInventory().getSelectedSlot(); }
        if (!propio) { if (s.getItem() instanceof BlockItem) c = USA; else if (t >= f.ultimoGolpe && t - f.ultimoGolpe < 6) c = ROMPE; }
        if (c == ROMPE) { f.ultimoGolpe = t; trabaja(a, h); return; }
        if (c == USA) { ItemStack u = !propio ? s : h == InteractionHand.MAIN_HAND ? usadoD : usadoI; q = u.getItem() instanceof BlockItem ? Acciones.PONER : tira(u) ? Acciones.LANZAR : Acciones.USAR; }
        else if (c == NADA) q = Acciones.SOLTAR;
        else {
            f.combo = t >= f.ultimoGolpe && t - f.ultimoGolpe < 26 ? f.combo + 1 : 0; f.ultimoGolpe = t; int k = f.combo % 3; String n = s.getItem().toString();
            if (s.is(ItemTags.AXES) || n.contains("mace")) q = k == 1 ? Acciones.BARRIDO : Acciones.HACHAZO;
            else if (s.is(ItemTags.SWORDS)) q = k == 0 ? Acciones.TAJO : k == 1 ? Acciones.REVES : Acciones.HACHAZO;
            else if (n.contains("trident")) q = Acciones.ESTOCADA;
            else if (s.isEmpty()) q = k == 0 ? Acciones.DIRECTO : k == 1 ? Acciones.CRUZADO : Acciones.GANCHO;
            else q = k == 1 ? Acciones.REVES : Acciones.TAJO;
        }
        f.animo.gesto(q, l); if (propio) CuerpoVivo.alServidor.accept(new Hace(Hace.GESTO, q, l, 0, 0));
    }
    private static boolean tira(ItemStack s) { String n = s.getItem().toString(); return n.contains("snowball") || n.endsWith("egg") && !n.contains("spawn") || n.contains("ender_pearl") || n.contains("splash_potion") || n.contains("lingering_potion") || n.contains("experience_bottle") || n.contains("ender_eye") || n.contains("wind_charge"); }

    // ---- en cada cuadro: el estado con que se dibuja
    private static boolean libre(ArmPose p) { return p == ArmPose.EMPTY || p == ArmPose.ITEM || p == ArmPose.BLOCK; }

    public static void extraer(Avatar a, AvatarRenderState s, float pt) {
        Llevado lleva = (Llevado) s; Minecraft m = Minecraft.getInstance(); boolean propio = a == m.player; if (propio) Cliente.propio = true; lleva.vivo$activo(Config.animar || propio && Primera.dibujando()); if (!Config.animar && !propio) return;
        Ficha f = de(a); Datos d = f.d; int t = a.tickCount; float dt = f.antes < 0 || s.ageInTicks < f.antes - 5 ? 0 : Giro.limitar(s.ageInTicks - f.antes, 0, 10); if (dt > 0 || f.antes < 0 || s.ageInTicks < f.antes - 5) f.antes = s.ageInTicks;
        // agarrado de un borde el cuerpo mira a la pared
        if (propio) { d.borde = Trepar.estado; if (Trepar.agarrado()) f.haciaPared = Trepar.pared.toYRot(); f.alto = Trepar.borde; } else d.borde = t <= f.bordeHasta && f.bordeHasta - t < 20 ? f.borde : 0;
        f.girado = Giro.seguir(f.girado, d.borde != 0 ? 1 : 0, .5F, dt); float vista = s.bodyRot + s.yRot;
        if (f.girado > .005F) { s.bodyRot += Mth.wrapDegrees(f.haciaPared - s.bodyRot) * f.girado; s.yRot = Giro.limitar(Mth.wrapDegrees(vista - s.bodyRot), -80, 80); }
        if (propio && Primera.dibujando()) { s.bodyRot = vista - Giro.limitar(Mth.wrapDegrees(vista - s.bodyRot), -Primera.gira(), Primera.gira()); s.yRot = Mth.wrapDegrees(vista - s.bodyRot); }
        double vx = a.getX() - a.xo, vz = a.getZ() - a.zo, r = Math.toRadians(s.bodyRot); if (vx * vx + vz * vz > 9) vx = vz = 0;
        if (dt > 1e-3F) { f.vuelta = Giro.limitar(Mth.wrapDegrees(s.bodyRot - f.cuerpoAntes) / dt, -40, 40); f.cuerpoAntes = s.bodyRot; }
        d.tiempo = s.ageInTicks; d.ojos = propio && Primera.dibujando() ? Primera.mirandose() : 0; d.miraX = s.xRot; d.miraY = s.yRot; d.vy = (float) (a.getY() - a.yo); d.alto = a.yo + (a.getY() - a.yo) * pt; d.gira = f.vuelta; d.quieto = s.isPassenger;
        d.adelante = (float) (-Math.sin(r) * vx + Math.cos(r) * vz); d.derecha = (float) (-Math.cos(r) * vx - Math.sin(r) * vz);
        d.piso = a.onGround(); d.agachado = s.isCrouching; d.corre = a.isSprinting(); d.escalera = a.onClimbable() && !d.piso && d.borde == 0; d.agua = s.isInWater; d.nada = s.swimAmount; if (Paquete.hay()) entorno(a, s, d);
        f.quietoEnAire = d.piso || Math.abs(d.vy) > .02F ? 0 : dt > 0 ? f.quietoEnAire + 1 : f.quietoEnAire; d.vuela = !d.piso && d.borde == 0 && (Convive.sinPeso(a) || propio ? ((LocalPlayer) a).getAbilities().flying : f.quietoEnAire > 60) && !s.isFallFlying;
        d.asiento = !s.isPassenger ? Datos.PARADO : a.getVehicle() instanceof LivingEntity ? Datos.MONTADO : Datos.SENTADO;
        d.bordeAlto = f.alto; d.costado = propio ? Trepar.costado : d.borde == Datos.CUELGA ? Giro.limitar(d.derecha * 16, -1, 1) : 0;
        boolean zurdo = s.mainArm == HumanoidArm.LEFT, manoLlena = !a.getMainHandItem().isEmpty(), otraLlena = !a.getOffhandItem().isEmpty(); d.zurdo = zurdo; d.llenaD = zurdo ? otraLlena : manoLlena; d.llenaI = zurdo ? manoLlena : otraLlena;
        d.cubre = propio ? cubre : t <= f.cubreHasta && f.cubreHasta - t < 40; d.escudo = s.rightArmPose == ArmPose.BLOCK ? 1 : s.leftArmPose == ArmPose.BLOCK ? 2 : 0; d.come = 0;
        if (s.isUsingItem) { ItemUseAnimation u = a.getUseItem().getUseAnimation(); if (u == ItemUseAnimation.EAT || u == ItemUseAnimation.DRINK) d.come = 1 + lado(a, s.useItemHand); }
        if (a.hurtTime > f.dolor && a.hurtTime > 5) f.animo.duele(); f.dolor = a.hurtTime;

        f.animo.calcular(d, dt, f.pose);
        boolean raro = s.isAutoSpinAttack || s.isFallFlying || s.isBaby || s.deathTime > 0 || s.hasPose(net.minecraft.world.entity.Pose.SLEEPING); f.raro = raro ? 1 : Giro.seguir(f.raro, 0, .35F, dt); f.pose.peso = Config.animar ? 1 - f.raro : 0;
        // con arco, ballesta, tridente, catalejo, cuerno, cepillo y lanzas los brazos los mueve el juego
        boolean lanza = s.currentSwing != null && s.currentSwing.animation().type() != SwingAnimationType.WHACK, dosD = s.rightArmPose.isTwoHanded(), dosI = s.leftArmPose.isTwoHanded(), nadie = d.borde != 0 || d.cubre;
        f.brazoD = Giro.seguir(f.brazoD, nadie || libre(s.rightArmPose) && !dosI && !(lanza && !zurdo) ? 1 : 0, .45F, dt); f.brazoI = Giro.seguir(f.brazoI, nadie || libre(s.leftArmPose) && !dosD && !(lanza && zurdo) ? 1 : 0, .45F, dt); f.pose.brazo[0] = f.brazoD; f.pose.brazo[1] = f.brazoI;
        java.util.Arrays.fill(f.pose.oculta, false); if (propio) { if (!Primera.dibujando() || dt > 0) Primera.mirar(a, s.xRot, dt); MANOS.calcular(f.animo, d, vista, zurdo ? 1 : 0, !manoLlena, s.isUsingItem, dt); manosListas = true; }
        lleva.vivo$pose().copiar(f.pose);
    }

    /** Lo que ademas quieren saber los paquetes de animaciones. */
    private static void entorno(Avatar a, AvatarRenderState s, Datos d) {
        d.cuerpo = s.bodyRot; d.lava = a.isInLava(); d.hondo = 0; d.pared = 0; net.minecraft.core.BlockPos.MutableBlockPos b = a.blockPosition().mutable();
        if (d.agua) for (int k = 0; k < 4 && !a.level().getFluidState(b).isEmpty(); k++) { d.hondo++; b.move(0, 1, 0); }
        if (d.escalera) { var e = a.level().getBlockState(a.blockPosition()); var h = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING; if (e.hasProperty(h)) d.pared = switch (e.getValue(h)) { case NORTH -> 1; case SOUTH -> 2; case EAST -> 3; default -> 4; }; }
    }

    // ---- la mano en primera persona
    public static float golpeSimple(int lado) { return Paquete.pega() ? de(Minecraft.getInstance().player).animo.golpe(lado) : 0; }
    public static boolean manos() { return manosListas && Config.manos; }
    public static float guardada() { return de(Minecraft.getInstance().player).animo.bordeDe(); }
    /** Mueve la mano: primero desde el hombro, despues lo que lleva, y al final la corre. */
    public static void mano(PoseStack s, boolean derecha) {
        float[] q = derecha ? MANOS.derecha : MANOS.izquierda; float l = derecha ? 1 : -1, g = Giro.RAD; s.translate(l * q[0], q[1], q[2]);
        s.translate(l * .5F, -.8F, .2F); s.rotate(new Quaternionf().rotationYXZ(l * q[4] * g, q[3] * g, l * q[5] * g)); s.translate(-l * .5F, .8F, -.2F);
        s.translate(l * .56F, -.52F, -.72F); s.rotate(new Quaternionf().rotationYXZ(l * q[7] * g, q[6] * g, l * q[8] * g)); s.translate(-l * .56F, .52F, .72F);
    }
}
