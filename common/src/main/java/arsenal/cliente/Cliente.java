package arsenal.cliente;

import arsenal.Arsenal;
import arsenal.Eco;
import arsenal.Pide;
import arsenal.nucleo.Arma;
import arsenal.nucleo.Giro;
import arsenal.nucleo.Vista;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lado del jugador: gatillo, mira, retroceso, y que hace cada uno con su arma. */
public final class Cliente {
    /** Lo que se recuerda de cada jugador. Tiempos en ticks de ese jugador. */
    public static final class Ficha { float antes = -1, tiro = -999, recarga = -999, alza, corre, lejos = 40; int apunta = -999; boolean apuntando; }
    private static final Map<Entity, Ficha> FICHAS = new WeakHashMap<>();
    public static KeyMapping recargar, mirar;
    public static final Vista vista = new Vista(); private static final Vista.Entrada entrada = new Vista.Entrada();
    private static float cuadroAntes = -1, paso, espera, patadaX, patadaY, vuelve, lejos = 40; private static int ranura = -1, desdeTiro = 99, avisaApunta; private static boolean clic, usa, apunta, avisado; private static LocalPlayer quien;
    /** Para la prueba. */
    public static int tiros, golpes; public static boolean apuntando() { return apunta; }
    private Cliente() { }

    static { vista.suena = n -> { LocalPlayer p = Minecraft.getInstance().player; if (p == null || vista.arma == null) return; if (n.equals("sacar")) n = vista.arma.id + "_sacar"; p.level().playLocalSound(p.getX(), p.getEyeY() - .2, p.getZ(), Arsenal.sonido(n), SoundSource.PLAYERS, .55F, .97F + p.getRandom().nextFloat() * .06F, false); }; }
    public static KeyMapping[] teclas(KeyMapping.Category c) { recargar = new KeyMapping("key.arsenal_vivo.recargar", InputConstants.KEY_R, c); mirar = new KeyMapping("key.arsenal_vivo.mirar", InputConstants.KEY_O, c); return new KeyMapping[]{recargar, mirar}; }
    public static Ficha de(Entity e) { return FICHAS.computeIfAbsent(e, k -> new Ficha()); }

    /** El arma que tiene lista para usar, o null. */
    private static Arma enMano(Minecraft m) {
        LocalPlayer p = m.player; if (p == null || m.level == null || !p.isAlive() || p.isSpectator() || m.getCameraEntity() != p) return null; return Arsenal.de(p.getMainHandItem());
    }
    private static boolean trabado(LocalPlayer p) { return p.isHandsBusy() || p.isUsingItem() || p.isSleeping() || Convive.ocupado(); }

    // ---- los clics. Devuelven true si el juego no tiene que hacer nada mas
    public static boolean gatillo(Minecraft m) { if (enMano(m) == null) return false; clic = true; return true; }
    public static boolean tapaRomper(Minecraft m) { return enMano(m) != null; }
    public static boolean usar(Minecraft m) {
        if (enMano(m) == null || usa) return false; if (apunta) return true;
        if (sirve(m)) { usa = true; return false; } apunta = !trabado(m.player); return true;
    }
    /** Lo que mira se abre, se toca o se le habla: ahi el clic derecho hace lo de siempre. */
    private static boolean sirve(Minecraft m) {
        if (m.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) { BlockState s = m.level.getBlockState(b.getBlockPos()); return s.hasBlockEntity() || s.getMenuProvider(m.level, b.getBlockPos()) != null || s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.FENCE_GATES) || s.is(BlockTags.BUTTONS) || s.is(BlockTags.BEDS) || s.getBlock() instanceof LeverBlock; }
        if (m.hitResult instanceof EntityHitResult e) { Entity x = e.getEntity(); return x instanceof AbstractVillager || x instanceof VehicleEntity || x instanceof AbstractHorse h && !h.isPassenger() || !EntityType.getKey(x.getType()).getNamespace().equals("minecraft"); }
        return false;
    }

    // ---- una vez por tick
    public static void tick(Minecraft m) {
        boolean kr = false, km = false; while (recargar != null && recargar.consumeClick()) kr = true; while (mirar != null && mirar.consumeClick()) km = true;
        LocalPlayer p = m.player; if (m.isPaused()) return; Arma a = enMano(m); if (p != quien) { quien = p; ranura = -1; cuadroAntes = -1; vista.guardar(); }
        if (!m.options.keyUse.isDown() || m.gui.screen() != null) { usa = false; apunta = false; }
        if (a == null) { vista.guardar(); ranura = -1; clic = apunta = false; avisar(false); espera = 0; return; }
        int r = p.getInventory().getSelectedSlot(); if (vista.arma != a || r != ranura) { vista.sacar(a); ranura = r; espera = 0; }
        espera = Math.max(espera - 1, -.99F); desdeTiro++; boolean trabado = trabado(p); if (trabado) apunta = false;
        if (kr && !trabado) { vista.recargar(); if (vista.cargando()) { de(p).recarga = p.tickCount; Arsenal.alServidor.accept(new Pide(Pide.RECARGA, 0, 0, 0)); } } if (km && !trabado) vista.mirar();
        boolean quiere = (clic || m.options.keyAttack.isDown()) && m.gui.screen() == null && !trabado; if (!vista.lista()) quiere = false; else clic = false;
        if (apunta || quiere) p.setSprinting(false); // con la mira, o tirando, no se corre
        if (quiere && espera <= 0) disparar(m, p, a);
        avisar(apunta && !vista.ocupada());
    }
    private static void avisar(boolean si) { if (si == avisado && (!si || ++avisaApunta < 20)) return; avisado = si; avisaApunta = 0; Arsenal.alServidor.accept(new Pide(Pide.APUNTA, si ? 1 : 0, 0, 0)); }

    private static void disparar(Minecraft m, LocalPlayer p, Arma a) {
        espera += a.cadencia; tiros++; desdeTiro = 0; boolean mira = vista.apuntando() > .7F; Arsenal.alServidor.accept(new Pide(Pide.TIRO, mira ? 1 : 0, p.getYRot(), Giro.limitar(p.getXRot(), -90, 90)));
        HitResult h = p.pick(a.alcance, 1, false); lejos = h.getType() == HitResult.Type.MISS ? a.alcance : (float) h.getLocation().distanceTo(p.getEyePosition()); Ficha f = de(p); f.tiro = p.tickCount; f.lejos = lejos; f.recarga = -999; vista.tiro();
        RandomSource z = p.getRandom(); float k = mira ? .62F : 1; if (p.isCrouching()) k *= .8F; patadaX += a.patada * k; patadaY += (z.nextFloat() - .5F) * 2 * a.patadaLado * k; sonarTiro(p.level(), p, a, 1); humo(p, a);
    }
    private static void sonarTiro(Level l, Entity p, Arma a, float v) { l.playLocalSound(p.getX(), p.getEyeY(), p.getZ(), Arsenal.sonido(a.id + "_tiro"), SoundSource.PLAYERS, (a == Arma.AK12 ? 1.0F : 1.3F) * v, .95F + l.getRandom().nextFloat() * .1F, false); }
    private static void humo(LivingEntity p, Arma a) {
        Level l = p.level(); RandomSource z = l.getRandom(); if (a == Arma.AK12 && z.nextInt(3) != 0) return; Vec3 f = p.getLookAngle(), o = p.getEyePosition().add(f.scale(a == Arma.AK12 ? 1.6 : 1.7)).add(new Vec3(-f.z, -.18, f.x).scale(.22)); for (int i = 0; i < (a == Arma.AK12 ? 1 : 5); i++) l.addParticle(ParticleTypes.SMOKE, o.x, o.y - .12, o.z, f.x * .05 + z.nextGaussian() * .012, .012 + z.nextFloat() * .015, f.z * .05 + z.nextGaussian() * .012);
    }

    // ---- lo que cuenta el servidor
    public static void recibir(Eco e) {
        Minecraft m = Minecraft.getInstance(); if (m.level == null || !(m.level.getEntity(e.quien()) instanceof LivingEntity x)) return; boolean yo = x == m.player; Ficha f = de(x);
        switch (e.que()) {
            case Pide.APUNTA -> { f.apuntando = e.valor() == 1; f.apunta = x.tickCount; }
            case Pide.RECARGA -> { if (!yo) f.recarga = x.tickCount; }
            case Pide.TIRO -> {
                if (e.valor() < 0 || e.valor() >= Arma.values().length) return; Arma a = Arma.values()[e.valor()]; Vec3 o = x.getEyePosition(); int n = e.toco().length; if (n > 0) f.lejos = (float) Math.sqrt(e.donde()[0] * e.donde()[0] + e.donde()[1] * e.donde()[1] + e.donde()[2] * e.donde()[2]);
                if (!yo) { f.tiro = x.tickCount; f.recarga = -999; sonarTiro(m.level, x, a, 1); humo(x, a); } boolean duele = false, cabeza = false, sono = false;
                for (int i = 0; i < n; i++) { Vec3 q = o.add(e.donde()[i * 3], e.donde()[i * 3 + 1], e.donde()[i * 3 + 2]); int k = Eco.que(e.toco()[i]); if (k == Eco.BLOQUE) { impacto(m.level, q, Direction.from3DDataValue(Eco.cara(e.toco()[i])), a, !sono); sono = true; } else if (k >= Eco.CUERPO) { duele = true; if (k == Eco.CABEZA) { cabeza = true; for (int j = 0; j < 4; j++) m.level.addParticle(ParticleTypes.CRIT, q.x, q.y, q.z, m.level.getRandom().nextGaussian() * .2, m.level.getRandom().nextGaussian() * .2, m.level.getRandom().nextGaussian() * .2); } } }
                if (yo && duele) { golpes++; m.level.playLocalSound(x.getX(), x.getEyeY(), x.getZ(), Arsenal.sonido("impacto"), SoundSource.PLAYERS, .35F, cabeza ? 1.5F : 1, false); }
            }
            default -> { }
        }
    }
    private static void impacto(Level l, Vec3 q, Direction c, Arma a, boolean suena) {
        BlockPos b = BlockPos.containing(q.x - c.getStepX() * .01, q.y - c.getStepY() * .01, q.z - c.getStepZ() * .01); BlockState s = l.getBlockState(b); if (s.isAir()) return; RandomSource z = l.getRandom(); double x = q.x + c.getStepX() * .04, y = q.y + c.getStepY() * .04, w = q.z + c.getStepZ() * .04;
        for (int i = 0; i < (a == Arma.AK12 ? 7 : 4); i++) l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), x, y, w, c.getStepX() * .12 + z.nextGaussian() * .05, c.getStepY() * .12 + .06 + z.nextGaussian() * .05, c.getStepZ() * .12 + z.nextGaussian() * .05);
        l.addParticle(ParticleTypes.SMOKE, x, y, w, c.getStepX() * .02, .01, c.getStepZ() * .02); if (suena) s.getSounds(l).hitSound().ifPresent(h -> l.playLocalSound(q.x, q.y, q.z, h.value(), SoundSource.BLOCKS, .9F, 1.25F, false));
    }

    // ---- en cada cuadro
    /** Mueve el arma de la pantalla y el retroceso de la vista. */
    private static void cuadro(LocalPlayer p, float ahora, float pt) {
        float dt = cuadroAntes < 0 || ahora < cuadroAntes ? 0 : Math.min(10, ahora - cuadroAntes); cuadroAntes = ahora; if (dt <= 0) return;
        float k = 1 - (float) Math.pow(.42, dt), x = patadaX * k, y = patadaY * k; patadaX -= x; patadaY -= y; vuelve += x * .5F; if (desdeTiro > 3) { float b = vuelve * (1 - (float) Math.pow(.80, dt)); vuelve -= b; x -= b; }
        if (Math.abs(x) > 1e-4F || Math.abs(y) > 1e-4F) { float q = Giro.limitar(p.getXRot() - x, -90, 90) - p.getXRot(); p.setXRot(p.getXRot() + q); p.xRotO += q; p.setYRot(p.getYRot() + y); p.yRotO += y; }
        if (vista.arma == null) return; double vx = p.getX() - p.xo, vz = p.getZ() - p.zo; float v = (float) Math.min(.5, Math.sqrt(vx * vx + vz * vz)); if (p.isPassenger()) v = 0; paso += v * .6F * dt;
        entrada.apunta = apunta; entrada.corre = p.isSprinting() && v > .05F; entrada.piso = p.onGround() || p.isPassenger() || p.getAbilities().flying; entrada.miraX = p.getYRot(); entrada.miraY = p.getXRot(); entrada.vy = (float) (p.getY() - p.yo); entrada.vel = v; entrada.paso = paso; vista.avanzar(entrada, dt);
    }

    public static void extraer(Avatar a, AvatarRenderState s, float pt) {
        Lleva l = (Lleva) s; l.arsenal$porte(null); Minecraft m = Minecraft.getInstance(); float ahora = a.tickCount + pt; if (Prueba.fijar != null && a == m.player) { s.yRot = net.minecraft.util.Mth.wrapDegrees(Prueba.fijar[0] - s.bodyRot); s.xRot = Prueba.fijar[1]; } if (a == m.player) cuadro(m.player, ahora, pt);
        Arma g = Arsenal.de(a.getMainHandItem()), o = Arsenal.de(a.getOffhandItem()); if (g == null && o == null || a.isSpectator()) return; Porte q = new Porte(); l.arsenal$porte(q); boolean zurdo = s.mainArm == HumanoidArm.LEFT;
        if (g == null) { q.arma = o; q.colgada = true; q.izquierda = !zurdo; return; }
        Ficha f = de(a); boolean yo = a == m.player; float dt = f.antes < 0 || ahora < f.antes ? 0 : Math.min(10, ahora - f.antes); if (ahora < f.antes) f.tiro = f.recarga = -999; f.antes = ahora; q.arma = g; float t = ahora - f.tiro; q.fogonazo = t; q.traza = t; q.lejos = f.lejos;
        q.colgada = s.isFallFlying || s.isVisuallySwimming || s.swimAmount > .1F || s.isAutoSpinAttack || s.deathTime > 0 || s.hasPose(net.minecraft.world.entity.Pose.SLEEPING) || a.onClimbable() && !a.onGround() || Convive.brazosTomados(a, s); q.izquierda = zurdo;
        boolean ap = yo ? apunta : f.apuntando && Math.abs(a.tickCount - f.apunta) < 60; f.alza = Giro.seguir(f.alza, ap || t < 34 ? 1 : 0, t < 34 ? .6F : .3F, dt); f.corre = Giro.seguir(f.corre, a.isSprinting() ? 1 : 0, .3F, dt);
        q.d.zurdo = zurdo; q.d.alza = f.alza; q.d.corre = f.corre; q.d.recula = t < 5 ? (1 - t / 5) * (g == Arma.AK12 ? .7F : 1.4F) : 0; float b = t - 7; q.d.bomba = g == Arma.ESCOPETA && b > 0 && b < 10 ? Giro.suave(b < 5 ? b / 4 : (10 - b) / 4) : 0; float c = (ahora - f.recarga) / (g == Arma.AK12 ? 58 : 80); q.d.recarga = c >= 0 && c < 1 ? c : 0;
        if (!q.colgada) { s.leftHandItemState.clear(); s.rightHandItemState.clear(); } // las dos manos estan en el arma
    }

    // ---- la pantalla
    /** Dibuja el arma y las manos. true: el juego no dibuja nada mas. */
    public static boolean manos(PoseStack p, SubmitNodeCollector out, AvatarRenderState s) {
        Minecraft m = Minecraft.getInstance(); if (s == null || vista.arma == null || enMano(m) != vista.arma || m.player.isScoping() || Convive.hayCuerpo() && Convive.ocupado()) return false;
        if (Convive.brazosEnCuerpo()) return true; Dibujo.primera(p, out, s, vista, Convive.guardada(), lejos); return true;
    }
    public static float acercar(float f) { return vista.arma == null ? f : f * (1 - (vista.arma == Arma.AK12 ? .24F : .14F) * vista.apuntando()); }
    public static boolean sinMirilla() { Minecraft m = Minecraft.getInstance(); return vista.arma != null && enMano(m) != null && m.options.getCameraType().isFirstPerson() && vista.apuntando() > .3F; }
    /** Con la mira puesta el arma va delante de los ojos aunque se mire para abajo. */
    public static boolean conMira() { return vista.arma != null && apunta; }
}
