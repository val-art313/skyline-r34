package taladro;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * La taladradora. Con la broca apagada flota sobre el piso y se maneja como un auto; con la broca prendida se alinea a los bloques y abre un tunel del tamano elegido.
 * Todo lo decide el servidor: el jugador solo manda que teclas aprieta. La posicion de la entidad es el piso del tunel; el eje de la broca queda modo.eje() mas arriba.
 */
public class Taladradora extends Entity {
    public static final int PRENDIDA = 1, GIRA = 2, TRABADA = 4, LLENO = 8, LISTA = 16, MARCHA = 32, HECHO = 64, PONE = 128;
    private static final double RAPIDO = .45 /* bloques por tick */, ASIENTO = 2.45;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), MODO = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), DIR = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), FRENTE = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), ROTOS = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), MATERIAL = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT), PUESTOS = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> GIRO = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.FLOAT), CABECEO = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.FLOAT), AVANCE = SynchedEntityData.defineId(Taladradora.class, EntityDataSerializers.FLOAT);
    /** Lo completa el cliente: sonidos y area marcada. */ public static java.util.function.Consumer<Taladradora> enCliente = t -> { };

    private final boolean armada; private float golpes; private int sinGolpe;
    // servidor
    private double vel, caida; private boolean izq, der, sube, baja; private int capa = Integer.MIN_VALUE, van, avisado, quieta; private double tarda = 1; private final List<BlockPos> luces = new ArrayList<>();
    private final LongOpenHashSet tapones = new LongOpenHashSet(), vedados = new LongOpenHashSet(); private final List<ItemStack> sobra = new ArrayList<>(); private int rotos, puestos; private boolean enderezar;
    // dibujo (en el servidor coinciden con lo real)
    public float giro, giroO, cabeceo, cabeceoO, escala = 1, escalaO = 1, eje = 2.5F, ejeO = 2.5F, ojos = 2, broca, brocaO, ritmo; private Vec3 puesto, meta, suave, suaveO;
    /** Donde dibujarla. No usa la posicion de la entidad porque el juego la cambia apenas llega cada mensaje del servidor, a mitad de cuadro, y se veria saltar. */
    public Vec3 visible(float pt) { return suave == null || suaveO == null ? getPosition(pt) : suaveO.lerp(suave, pt); }

    public Taladradora(EntityType<? extends Taladradora> tipo, Level nivel) { super(tipo, nivel); noPhysics = true; armada = true; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(ESTADO, LISTA); b.define(MODO, 0); b.define(DIR, Direction.SOUTH.ordinal()); b.define(FRENTE, Direction.SOUTH.ordinal()); b.define(ROTOS, 0); b.define(MATERIAL, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState())); b.define(PUESTOS, 0); b.define(GIRO, 0F); b.define(CABECEO, 0F); b.define(AVANCE, 0F); }

    // ------------------------------------------------------------------------------------------------ estado
    public boolean es(int f) { return (entityData.get(ESTADO) & f) != 0; }
    private void es(int f, boolean v) { int a = entityData.get(ESTADO), b = v ? a | f : a & ~f; if (a != b) entityData.set(ESTADO, b); }
    public int numeroModo() { return entityData.get(MODO); } public Modo modo() { return Modo.de(numeroModo()); }
    private static Direction direccion(int i) { return Direction.values()[Math.floorMod(i, 6)]; }
    public Direction frente() { Direction d = direccion(entityData.get(FRENTE)); return d.getAxis() == Direction.Axis.Y ? Direction.SOUTH : d; }
    /** Hacia donde taladra, o taladraria si se prendiera ahora. */ public Direction dir() { return es(PRENDIDA) ? direccion(entityData.get(DIR)) : Direction.fromYRot(entityData.get(GIRO)); }
    public float avance() { return entityData.get(AVANCE); } public int rotos() { return entityData.get(ROTOS); }
    /** El bloque que esta cargado para poner en el piso. */ public BlockState material() { return Block.stateById(entityData.get(MATERIAL)); } public int puestos() { return entityData.get(PUESTOS); }
    /** El corte actual, o el que haria si se prendiera ahora. */
    public Zona zona() { boolean on = es(PRENDIDA); return new Zona(position().add(0, modo().eje(true), 0), dir(), on ? frente() : dir(), modo()); }
    private Vec3 eje() { return position().add(0, modo().eje(es(PRENDIDA)), 0); }
    private void enEje(Vec3 o) { setPos(o.x, o.y - modo().eje(es(PRENDIDA)), o.z); }
    /** Quien maneja, solo en el servidor. */ public ServerPlayer conductor() { return getFirstPassenger() instanceof ServerPlayer p ? p : null; }

    public void poner(double x, double y, double z, float yaw, int m) { entityData.set(MODO, m); entityData.set(GIRO, Mth.wrapDegrees(yaw)); setPos(x, y, z); igualar(); setOldPosAndRot(); }
    /** Deja lo dibujado igual a lo real, sin transicion. */
    private void igualar() { giro = giroO = entityData.get(GIRO); cabeceo = cabeceoO = entityData.get(CABECEO); escala = escalaO = (float) modo().escala(); eje = ejeO = (float) modo().eje(es(PRENDIDA)); ojos = (float) modo().ojos(es(PRENDIDA)); setYRot(giro); setBoundingBox(makeBoundingBox(position())); }

    @Override protected void addAdditionalSaveData(ValueOutput o) {
        o.putInt("modo", numeroModo()); o.putBoolean("prendida", es(PRENDIDA)); o.putInt("dir", entityData.get(DIR)); o.putInt("frente", entityData.get(FRENTE)); o.putFloat("giro", entityData.get(GIRO)); o.putFloat("cabeceo", entityData.get(CABECEO)); o.putInt("rotos", rotos); o.putInt("puestos", puestos); o.store("material", BlockState.CODEC, material());
        if (!luces.isEmpty() || !viejas.isEmpty()) { List<BlockPos> l = new ArrayList<>(luces); l.addAll(viejas); o.store("luces", BlockPos.CODEC.listOf(), l); } if (!sobra.isEmpty()) o.store("sobra", ItemStack.CODEC.listOf(), List.copyOf(sobra));
    }
    @Override protected void readAdditionalSaveData(ValueInput i) {
        entityData.set(MODO, Math.clamp(i.getIntOr("modo", 0), 0, Modo.TODOS.length - 1)); entityData.set(DIR, i.getIntOr("dir", Direction.SOUTH.ordinal())); entityData.set(FRENTE, i.getIntOr("frente", Direction.SOUTH.ordinal())); entityData.set(GIRO, i.getFloatOr("giro", 0)); entityData.set(CABECEO, i.getFloatOr("cabeceo", 0)); entityData.set(ESTADO, i.getBooleanOr("prendida", false) ? PRENDIDA : LISTA); entityData.set(ROTOS, rotos = i.getIntOr("rotos", 0));
        luces.clear(); viejas.clear(); pedidas = List.of(); i.read("luz", BlockPos.CODEC).ifPresent(luces::add); /* asi se guardaba antes de la 1.2.0 */ i.read("luces", BlockPos.CODEC.listOf()).ifPresent(luces::addAll); entityData.set(PUESTOS, puestos = i.getIntOr("puestos", 0)); i.read("material", BlockState.CODEC).filter(Pista::sirve).ifPresent(m -> entityData.set(MATERIAL, Block.getId(m))); sobra.clear(); i.read("sobra", ItemStack.CODEC.listOf()).ifPresent(sobra::addAll); igualar();
    }

    // ------------------------------------------------------------------------------------------------ tick
    @Override public void tick() {
        super.tick(); giroO = giro; cabeceoO = cabeceo; escalaO = escala; ejeO = eje; brocaO = broca;
        if (level() instanceof ServerLevel n) { servidor(n); if (isRemoved()) return; giro = entityData.get(GIRO); cabeceo = entityData.get(CABECEO); if (hayLugar()) { escala = (float) modo().escala(); eje = (float) modo().eje(es(PRENDIDA)); ojos = (float) modo().ojos(es(PRENDIDA)); } setYRot(giro); } else cliente();
        setBoundingBox(makeBoundingBox(position()));
    }
    /** No crece (ni sube al que maneja) hasta que el lugar nuevo este hecho: si no, le quedaria la cabeza adentro del techo. */ private boolean hayLugar() { return !es(PRENDIDA) || es(LISTA) || es(HECHO); }
    private void cliente() {
        // el servidor manda la posicion una vez por tick: aca se suaviza para que no vaya a saltitos
        Vec3 p = position(); if (suave == null) { suave = meta = p; igualar(); } if (!p.equals(puesto)) meta = p; Vec3 antes = suaveO = suave; suave = suave.distanceToSqr(meta) > 64 ? meta : suave.lerp(meta, .5); puesto = suave;
        giro += Mth.wrapDegrees(entityData.get(GIRO) - giro) * .5F; cabeceo += (entityData.get(CABECEO) - cabeceo) * .5F; if (hayLugar()) { escala += ((float) modo().escala() - escala) * .35F; eje += ((float) modo().eje(es(PRENDIDA)) - eje) * .5F; ojos += ((float) modo().ojos(es(PRENDIDA)) - ojos) * .5F; }
        setPos(suave.x, suave.y, suave.z); setYRot(giro); setXRot(0); setOldPosAndRot(antes, giroO, 0); puesto = position();
        ritmo += ((es(GIRA) ? 1 : 0) - ritmo) * .12F; broca += ritmo * 38; if (broca > 36000) { broca -= 36000; brocaO -= 36000; } enCliente.accept(this);
    }

    private void servidor(ServerLevel n) {
        if (++sinGolpe > 60) golpes = 0; if (getY() < n.getMinY() - 64) { discard(); return; } ServerPlayer p = conductor(); if ((tickCount & 127) == 0) vedados.clear();
        if (p == null) {
            es(GIRA, false); es(PONE, false); es(TRABADA, false); es(MARCHA, false); avance(0); van = 0; vel = 0; izq = der = sube = baja = true; if (!sobra.isEmpty()) soltar(n); iluminar(n, List.of()); if (es(PRENDIDA)) return;
            if (quieta < 40 || (tickCount + getId()) % 10 == 0) { Vec3 a = position(); libre(n, Input.EMPTY); quieta = position().distanceToSqr(a) < 1e-8 ? quieta + 1 : 0; } return;
        }
        quieta = 0; p.resetFallDistance(); es(GIRA, es(PRENDIDA)); Input in = p.getLastClientInput(); if (es(PRENDIDA)) tunel(n, p, in); else { libre(n, in); if (es(PONE)) poner(n, p); }
        if ((tickCount & 1) == 0) { Zona z = zona(); int k = z.hasta; while (k > z.desde && !z.libre(n, k)) k--; int w = z.modo.ancho(), h = z.modo.alto(); int q = Math.max(z.desde, k - (int) (4 * z.modo.escala())); iluminar(n, z.modo.gigante() ? List.of(z.bloque(k, w / 2, h / 2), z.bloque(q, 1, h / 2), z.bloque(q, w - 2, h / 2), z.bloque(k, w / 4, h / 4), z.bloque(k, w - 1 - w / 4, h / 4), z.bloque(k, w / 4, h - 1 - h / 4), z.bloque(k, w - 1 - w / 4, h - 1 - h / 4)) : List.of(z.bloque(k, w / 2, Math.min(h - 1, h / 2 + 1)))); }
        if (es(PONE)) { juntar(n, p); if (tickCount % 20 == 0) reintentar(p); }
        if (es(PRENDIDA)) { if (tickCount % 20 == 0) { p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false, false)); p.setAirSupply(p.getMaxAirSupply()); reintentar(p); } juntar(n, p); if (tickCount % 5 == 0) lastimar(n, p); }
    }
    private void avance(float v) { if (Math.abs(entityData.get(AVANCE) - v) > .001F) entityData.set(AVANCE, v); }
    private void aviso(ServerPlayer p, String que) { if (tickCount - avisado < 20 && avisado != 0) return; avisado = tickCount; p.sendOverlayMessage(Component.translatable("taladradora." + que)); n().playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("traba"), SoundSource.NEUTRAL, .8F, 1); }
    private ServerLevel n() { return (ServerLevel) level(); }

    // ------------------------------------------------------------------------------------------------ manejo con la broca apagada
    private static Vec3 girar(double x, double z, float yaw) { double r = Math.toRadians(yaw), s = Math.sin(r), c = Math.cos(r); return new Vec3(-s * z + c * x, 0, c * z + s * x); }
    /** Entra la maquina ahi sin tocar bloques. Unas pocas cajas a lo largo del cuerpo. */
    private boolean cabe(double x, double y, double z, float yaw) {
        double s = modo().escala(); double[][] cajas = {{-1.3, 1.25, .5, 4.1}, {1, 1.3, .5, 4.3}, {3, 1.75, .8, 3.9}, {4.75, .7, 1.8, 3.2}};
        for (double[] c : cajas) { Vec3 v = girar(0, c[0] * s, yaw); double w = c[1] * s; if (!level().noCollision(this, new AABB(x + v.x - w, y + c[2] * s, z + v.z - w, x + v.x + w, y + c[3] * s, z + v.z + w))) return false; }
        double ojos = y + modo().eje(false) + modo().ojos(false); Vec3 v = girar(0, ASIENTO * s, yaw); return level().noCollision(this, new AABB(x + v.x - .25, y + 2.5 * s, z + v.z - .25, x + v.x + .25, ojos + .15, z + v.z + .25));
    }
    public boolean entra() { return cabe(getX(), getY(), getZ(), entityData.get(GIRO)); }
    /** Altura del piso (o del agua) debajo de la maquina; NaN si no hay nada cerca. */
    private double piso(double x, double y, double z, float yaw) {
        double s = modo().escala(), alto = Double.NaN; BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
        for (double l : new double[]{-2.2, 0, 2.2, 4.6}) for (double a = -1.2; a < 1.3; a += 1.2) { Vec3 v = girar(a * s, l * s, yaw); int bx = Mth.floor(x + v.x), bz = Mth.floor(z + v.z);
            for (int k = Mth.floor(y + .6 * s + .4); k >= Mth.floor(y) - 3; k--) { b.set(bx, k, bz); BlockState e = level().getBlockState(b); if (e.isAir()) continue; VoxelShape f = e.getCollisionShape(level(), b); double t = Double.NaN; if (!f.isEmpty()) t = k + f.max(Direction.Axis.Y); if (!e.getFluidState().isEmpty() && !(t > k + .9)) t = k + .9; if (Double.isNaN(t) || t > y + .6 * s + .4) continue; if (!(alto >= t)) alto = t; break; } }
        return alto;
    }
    private void libre(ServerLevel n, Input in) {
        if (!n.isLoaded(blockPosition())) return; float g = entityData.get(GIRO); double x = getX(), y = getY(), z = getZ(); boolean trepa = false; es(TRABADA, false);
        if (!cabe(x, y, z, g)) for (double k = .3; k <= 2.1; k += .3) if (cabe(x, y + k, z, g)) { y += Math.min(k, .3); trepa = true; caida = 0; break; } // le pusieron un bloque abajo: se levanta en vez de quedar trabada
        int lado = (in.right() ? 1 : 0) - (in.left() ? 1 : 0); if (lado != 0) { float g2 = Mth.wrapDegrees(g + lado * 4F); if (cabe(x, y, z, g2)) g = g2; else for (double k : new double[]{.25, -.25}) { Vec3 v = girar(0, k, g); if (cabe(x + v.x, y, z + v.z, g2)) { x += v.x; z += v.z; g = g2; break; } } }
        if (lado != 0) enderezar = false; else if (es(PONE)) { // la franja sale derecha: se acomoda sola al norte, sur, este u oeste si esta cerca, y al borde de los bloques
            float q = Math.round(g / 90) * 90F, falta = Mth.wrapDegrees(q - g); if (Math.abs(falta) > (enderezar ? 46 : 8)) falta = 0; else if (falta != 0) { float g2 = Math.abs(falta) <= 3 ? Mth.wrapDegrees(q) : Mth.wrapDegrees(g + Math.signum(falta) * 3); if (cabe(x, y, z, g2)) g = g2; }
            if (falta == 0 && Mth.wrapDegrees(q - g) == 0) { enderezar = false; if (Direction.fromYRot(g).getAxis() == Direction.Axis.Z) { double a = acercar(x, medio(x), .1); if (a != x && cabe(a, y, z, g)) x = a; } else { double a = acercar(z, medio(z), .1); if (a != z && cabe(x, y, a, g)) z = a; } }
        }
        double quiere = in.forward() ? RAPIDO : in.backward() ? -.28 : 0; vel += (quiere - vel) * .16; if (Math.abs(vel) < .004) vel = 0;
        if (vel != 0) { Vec3 v = girar(0, vel, g); if (cabe(x + v.x, y, z + v.z, g)) { x += v.x; z += v.z; } else if (cabe(x + v.x, y + 1.06, z + v.z, g) && cabe(x, y + .36, z, g)) { y += .36; trepa = true; caida = 0; } else if (cabe(x + v.x, y, z, g)) x += v.x; else if (cabe(x, y, z + v.z, g)) z += v.z; else vel = 0; }
        if (!trepa) { double p = piso(x, y, z, g); if (y < p) { double a = Math.min(p, y + .25); if (cabe(x, a, z, g)) y = a; caida = 0; } else { caida = Math.max(caida - .035, -.7); double a = Double.isNaN(p) ? y + caida : Math.max(p, y + caida); if (a == p) caida = 0; if (a < y && cabe(x, a, z, g)) y = a; else if (a < y) caida = 0; } }
        es(MARCHA, Math.abs(vel) > .02); setPos(x, y, z); if (g != entityData.get(GIRO)) entityData.set(GIRO, g);
    }

    // ------------------------------------------------------------------------------------------------ tunel
    /** Prende o apaga la broca. */
    public void alternar(ServerPlayer p) {
        ServerLevel n = n(); if (modo().pone() && !es(PRENDIDA)) { alternarPoner(n, p); return; } if (!es(PRENDIDA)) { if (!p.mayBuild()) { aviso(p, "no_podes"); return; } Direction d = Direction.fromYRot(entityData.get(GIRO)); if (modo().doble() && !cargar(p)) return; if (!pedir(d, d, numeroModo(), p, true)) return; n.playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("arranque"), SoundSource.NEUTRAL, 1, 1); return; }
        Vec3 o = eje(); if (direccion(entityData.get(DIR)).getAxis() == Direction.Axis.Y || Math.abs(entityData.get(CABECEO)) > 1) { aviso(p, "nivelar"); return; } double piso = getY(); float yaw = entityData.get(GIRO);
        es(PRENDIDA, false); double[] ys = {piso, piso + .05, o.y - modo().eje(false)}; boolean bien = false; // recien taladrado la punta queda clavada en la pared: se corre un poco para atras
        salir: for (double d = 0; d <= 1.6 * modo().escala() + .5; d += .2) { Vec3 v = girar(0, -d, yaw); for (double y : ys) if (cabe(o.x + v.x, y, o.z + v.z, yaw)) { setPos(o.x + v.x, y, o.z + v.z); bien = true; break salir; } } if (!bien) { es(PRENDIDA, true); aviso(p, "apagar"); return; }
        es(LISTA, true); es(GIRA, false); vel = caida = 0; avance(0); van = 0; soltar(n); n.playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("apagado"), SoundSource.NEUTRAL, 1, 1);
    }
    public void cambiarModo(int m, ServerPlayer p) {
        if (m < 0 || m >= Modo.TODOS.length || m == numeroModo()) return; if (es(PRENDIDA) && Modo.de(m).pone()) { alternar(p); if (es(PRENDIDA)) return; } if (es(PONE)) parar(n()); if (es(PRENDIDA)) { pedir(direccion(entityData.get(DIR)), frente(), m, p, false); return; }
        int antes = numeroModo(); entityData.set(MODO, m); if (m == Modo.HONDO) entityData.set(MATERIAL, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState())); /* este modo arranca siempre con cesped */ if (entra()) return; double y = getY(); for (double d : new double[]{.5, 1}) { setPos(getX(), y + d, getZ()); if (entra()) return; } setPos(getX(), y, getZ()); entityData.set(MODO, antes); aviso(p, Modo.de(m).pone() ? "sin_lugar_modo" : "agrandar");
    }
    // ------------------------------------------------------------------------------------------------ poner bloques
    /** Empieza o termina de poner. El bloque sale de la mano; con la mano vacia sigue con el que ya estaba cargado (cesped, si es nueva). */
    private void alternarPoner(ServerLevel n, ServerPlayer p) {
        if (es(PONE)) { parar(n); return; } if (!p.mayBuild()) { aviso(p, "no_podes"); return; } if (!cargar(p)) return;
        es(PONE, true); enderezar = true; vedados.clear(); n.playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("arranque"), SoundSource.NEUTRAL, .8F, 1.2F);
    }
    /** Toma el bloque de la mano. Falso si ese bloque no sirve. */
    private boolean cargar(ServerPlayer p) {
        ItemStack mano = p.getMainHandItem(); BlockState e = Pista.deMano(mano); if (e != null) { if (!Pista.sirve(e)) { aviso(p, "no_sirve"); return false; } if (e != material()) { entityData.set(MATERIAL, Block.getId(e)); if (!p.hasInfiniteMaterials() && !e.is(Pista.VALIOSOS)) mano.shrink(1); } } return true;
    }
    private void parar(ServerLevel n) { es(PONE, false); enderezar = false; soltar(n); n.playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("apagado"), SoundSource.NEUTRAL, .8F, 1.2F); }
    /** Cambia los bloques del piso que quedaron adelante. Los comunes salen todos de un solo bloque; los valiosos se gastan del inventario. */
    private void poner(ServerLevel n, ServerPlayer p) {
        if (!p.mayBuild()) { parar(n); return; } List<BlockPos> f = Pista.piso(n, position(), entityData.get(GIRO), Pista.DESDE, Pista.HASTA, modo()); if (!modo().hondo()) { colocar(n, p, f); return; }
        java.util.Set<BlockPos> tapas = new java.util.HashSet<>(f); List<BlockPos> l = new ArrayList<>(); for (BlockPos b : f) l.addAll(Pista.columna(b)); BlockState m = material(); colocar(n, p, l, b -> Pista.en(m, tapas.contains(b))); }
    private void colocar(ServerLevel n, ServerPlayer p, List<BlockPos> donde) { BlockState m = material(); colocar(n, p, donde, b -> m); }
    private void colocar(ServerLevel n, ServerPlayer p, List<BlockPos> donde, java.util.function.Function<BlockPos, BlockState> cual) {
        BlockState m = material(); boolean gratis = p.hasInfiniteMaterials(), gasta = !gratis && m.is(Pista.VALIOSOS), caen = !gratis && n.getGameRules().get(GameRules.BLOCK_DROPS); ItemStack pico = new ItemStack(Items.DIAMOND_PICKAXE); List<ItemStack> botin = new ArrayList<>(); int k = 0;
        for (BlockPos b : donde) {
            BlockState e = n.getBlockState(b), va = cual.apply(b); if (!Pista.cambia(n, b, e) || e.is(va.getBlock()) || vedados.contains(b.asLong())) continue; if (va.getBlock() instanceof FallingBlock && FallingBlock.isFree(n.getBlockState(b.below()))) continue; // la arena se caeria a la cueva
            if (!puede(n, p, b, e)) { aviso(p, "protegido"); continue; } if (gasta && !sacarUno(p, m)) { aviso(p, "sin_bloques"); if (es(PONE)) parar(n); else alternar(p); break; }
            List<ItemStack> da = caen && !e.isAir() ? Block.getDrops(e, n, b, null, p, pico) : List.of(); if (!n.setBlock(b, va, 3)) { if (gasta) dar(n, p, new ItemStack(m.getBlock())); continue; } k++; for (ItemStack s : da) sumar(botin, s);
        }
        if (k == 0) return; entityData.set(PUESTOS, puestos += k); for (ItemStack s : botin) dar(n, p, s); if (tickCount - sonido >= 4) { sonido = tickCount; Vec3 o = adelante(Pista.DESDE); m.getSounds(n).placeSound().ifPresent(s -> n.playSound(null, o.x, getY(), o.z, s, SoundSource.BLOCKS, .8F, .8F + random.nextFloat() * .15F)); }
    }
    private int sonido;
    private static boolean sacarUno(ServerPlayer p, BlockState m) { var i = p.getInventory(); for (int k = 0; k < i.getContainerSize(); k++) { ItemStack s = i.getItem(k); if (s.is(m.getBlock().asItem())) { s.shrink(1); return true; } } return false; }

    /** Cambia de direccion o de tamano, salvo que haya algo irrompible en el medio. */
    private boolean pedir(Direction d, Direction f, int m, ServerPlayer p, boolean prende) {
        ServerLevel n = n(); Modo nuevo = Modo.de(m); boolean parada = !prende && direccion(entityData.get(DIR)).getAxis() == Direction.Axis.Y; Vec3 o = parada || !prende && m == numeroModo() ? eje() : position().add(0, nuevo.eje(true), 0); if (prende) o = new Vec3(o.x, Math.round(getY()) + nuevo.eje(true), o.z);
        Zona z = new Zona(o, d, f, nuevo); for (int k = z.desde; k <= z.hasta; k++) if (!z.cargada(n, k) || z.dura(n, k)) { aviso(p, "irrompible"); return false; }
        entityData.set(DIR, d.ordinal()); entityData.set(FRENTE, f.ordinal()); entityData.set(MODO, m); es(PRENDIDA, true); es(HECHO, false); es(LISTA, false); es(TRABADA, false); enEje(o); vel = 0; van = 0; capa = Integer.MIN_VALUE; avance(0);
        for (int k = z.desde; k <= z.hasta; k++) paredes(n, p, z, k); tapar(n, p, z, z.desde - 1); tapar(n, p, z, z.hasta + 1); return true;
    }
    private static float yaw(Direction f) { return f.toYRot(); }
    private static float cabeceo(Direction d) { return d == Direction.UP ? -90 : d == Direction.DOWN ? 90 : 0; }
    /** El lugar mas cercano que deja la franja justa sobre los bloques: el borde si es par, el medio si es impar. */ private double medio(double a) { return modo().ancho() % 2 == 0 ? Math.round(a) : Math.floor(a) + .5; }
    private static double acercar(double a, double b, double k) { return Math.abs(b - a) <= k ? b : a + Math.signum(b - a) * k; }

    private void tunel(ServerLevel n, ServerPlayer p, Input in) {
        boolean ti = in.left() && !izq, td = in.right() && !der, ts = in.jump() && !sube, tb = in.sprint() && !baja; izq = in.left(); der = in.right(); sube = in.jump(); baja = in.sprint(); if (!p.mayBuild()) return;
        Direction d = direccion(entityData.get(DIR)), f = frente(); Zona z = new Zona(eje(), d, f, modo()); if (!es(LISTA)) { acomodar(n, p, z); return; }
        if (ti != td) { Direction g = ti ? f.getCounterClockWise() : f.getClockWise(); pedir(z.horizontal() ? g : d, g, numeroModo(), p, false); return; }
        if (ts != tb) { Direction g = ts ? d == Direction.DOWN ? f : d == Direction.UP ? d : Direction.UP : d == Direction.UP ? f : d == Direction.DOWN ? d : Direction.DOWN; if (g != d) { pedir(g, f, numeroModo(), p, false); return; } }
        limpiar(n, p, z); if (z.modo.doble()) { colocar(n, p, z.suelo(z.desde, z.hasta)); if (!es(PRENDIDA)) return; } double t = z.t; boolean trabada = false; float av = 0;
        if (in.forward()) {
            int c = z.proxima(n); double tope = Double.MAX_VALUE, quiere = RAPIDO; if (!z.cargada(n, c + 1)) { tope = t; quiere = 0; } else if (!z.libre(n, c)) { tope = z.tope(c); if (z.dura(n, c) || vedada(z, c)) { trabada = true; quiere = tope - t > .05 ? .2 : 0; } else if (tope - t <= 1.2) { boolean lista = cavar(n, p, z, c, 1); quiere = Math.min(RAPIDO, 1 / tarda); av = (float) (van / tarda); if (lista) { tope = Double.MAX_VALUE; av = 0; } } }
            if (d == Direction.UP && z.centro.y > n.getMaxY() + 2) quiere = 0; vel += (quiere - vel) * .25; if (vel < .002) vel = 0; t = Math.max(t, Math.min(t + vel, tope)); if (trabada && !es(TRABADA)) aviso(p, vedada(z, c) ? "protegido" : "irrompible");
        } else if (in.backward()) { vel += (-.32 - vel) * .25; double a = t + vel; int atras = (int) Math.floor(a - 2.5 * modo().escala() + .05); if (z.cargada(n, atras - 1) && (atras >= z.desde || z.pasa(n, atras))) t = a; else vel = 0; } else { vel *= .6; if (Math.abs(vel) < .01) vel = 0; double a = t + vel; if (vel > 0) { int c = z.proxima(n); a = Math.max(t, Math.min(a, z.libre(n, c) ? a : z.tope(c))); if (!z.cargada(n, c + 1)) a = t; } else if (vel < 0) { int atras = (int) Math.floor(a - 2.5 * modo().escala() + .05); if (atras < z.desde && !z.pasa(n, atras)) a = t; } t = a; }
        if (av == 0 && !in.forward()) van = 0; es(TRABADA, trabada); es(MARCHA, Math.abs(t - z.t) > .01); avance(av); enEje(z.en(t));
    }
    /** Hace el lugar que necesita la maquina y recien despues gira, se centra o crece. */
    private void acomodar(ServerLevel n, ServerPlayer p, Zona z) {
        int medio = Mth.floor(z.t); for (int k = 0; k <= z.hasta - z.desde + 1; k++) for (int s : new int[]{1, -1}) { int c = medio + k * s; if (c < z.desde || c > z.hasta || z.libre(n, c) || vedada(z, c)) continue; avance(0); if (cavar(n, p, z, c, .5)) van = 0; else avance((float) (van / tarda)); return; }
        avance(0); if (!es(HECHO)) { es(HECHO, true); return; } Vec3 o = eje(), q = z.centro; o = new Vec3(acercar(o.x, q.x, .15), acercar(o.y, q.y, .15), acercar(o.z, q.z, .15)); float g = entityData.get(GIRO), g2 = yaw(z.frente), c = entityData.get(CABECEO), c2 = cabeceo(z.dir), falta = Mth.wrapDegrees(g2 - g); g = Math.abs(falta) <= 9 ? g2 : Mth.wrapDegrees(g + Math.signum(falta) * 9); c = (float) acercar(c, c2, 9);
        entityData.set(GIRO, g); entityData.set(CABECEO, c); enEje(o); if (o.distanceToSqr(q) < 1e-9 && g == g2 && c == c2) { es(LISTA, true); capa = Integer.MIN_VALUE; van = 0; }
    }
    private boolean vedada(Zona z, int c) { if (vedados.isEmpty()) return false; for (int i = 0; i < z.modo.ancho(); i++) for (int j = 0; j < z.modo.alto(); j++) if (vedados.contains(z.bloque(c, i, j).asLong())) return true; return false; }
    /** Golpea una capa; verdadero cuando ya la rompio. */
    private boolean cavar(ServerLevel n, ServerPlayer p, Zona z, int c, double k) {
        if (capa != c) { capa = c; van = 0; double dureza = 0; for (int i = 0; i < z.modo.ancho(); i++) for (int j = 0; j < z.modo.alto(); j++) { BlockPos b = z.bloque(c, i, j); BlockState e = n.getBlockState(b); if (Zona.tipo(n, b, e) == Zona.ROMPE) dureza += e.getDestroySpeed(n, b); } int area = z.modo.ancho() * z.modo.alto(); tarda = Math.max(2, Math.min(24, (1.6 + dureza / 18 * Math.min(1, 25.0 / area)) * k)); if (z.modo.gigante()) tarda = Math.max(tarda, Math.ceil(area / 28.0 * k)); }
        if (z.modo.gigante()) return deAPoco(n, p, z, c);
        if (++van < tarda) return false; paredes(n, p, z, c); if (es(LISTA)) tapar(n, p, z, c + 1); List<BlockPos> l = new ArrayList<>(); for (int i = 0; i < z.modo.ancho(); i++) for (int j = 0; j < z.modo.alto(); j++) l.add(z.bloque(c, i, j)); romper(n, p, z, l, c, true); capa = Integer.MIN_VALUE; van = 0; return true;
    }
    /** Una capa de casi 200 bloques de un saque trabaria el juego: se rompe por partes, de arriba para abajo. */
    private boolean deAPoco(ServerLevel n, ServerPlayer p, Zona z, int c) {
        if (van == 0) { paredes(n, p, z, c); if (es(LISTA)) tapar(n, p, z, c + 1); } int w = z.modo.ancho(), h = z.modo.alto(), a = w * h, desde = (int) Math.min(a, a * van / tarda), hasta = (int) Math.min(a, a * ++van / tarda); if (van >= tarda) hasta = a;
        List<BlockPos> l = new ArrayList<>(); for (int i = desde; i < hasta; i++) l.add(z.bloque(c, i % w, h - 1 - i / w)); romper(n, p, z, l, c, van % 3 == 1); if (van < tarda) return false; capa = Integer.MIN_VALUE; van = 0; return true;
    }
    /** Lo que cae o se mete donde esta la maquina (arena, grava, agua) se saca en el momento, para que no ahogue a quien maneja. */
    private void limpiar(ServerLevel n, ServerPlayer p, Zona z) {
        List<BlockPos> l = null; for (int c = z.desde; c <= z.hasta; c++) for (int i = 0; i < z.modo.ancho(); i++) for (int j = 0; j < z.modo.alto(); j++) { BlockPos b = z.bloque(c, i, j); BlockState e = n.getBlockState(b); if (e.isAir()) continue; int t = Zona.tipo(n, b, e); if (t != Zona.ROMPE && t != Zona.LIQUIDO || vedados.contains(b.asLong())) continue; if (l == null) l = new ArrayList<>(); l.add(b); } if (l != null) romper(n, p, z, l, z.hasta, false);
    }
    private boolean puede(ServerLevel n, ServerPlayer p, BlockPos b, BlockState e) { if (n.mayInteract(p, b) && Taladros.permiso.puede(n, p, b, e)) return true; vedados.add(b.asLong()); return false; }
    private static boolean mojado(ServerLevel n, BlockPos b, BlockState e) { return !e.getFluidState().isEmpty() && (e.getBlock() instanceof LiquidBlock || e.getCollisionShape(n, b).isEmpty()); }
    /** Sella con piedra el agua y la lava que tocan el tunel, y apuntala la arena y la grava del techo. */
    private void paredes(ServerLevel n, ServerPlayer p, Zona z, int c) {
        int w = z.modo.ancho(), h = z.modo.alto();
        for (int i = -1; i <= w; i++) for (int j = -1; j <= h; j++) { boolean li = i < 0 || i == w, lj = j < 0 || j == h; if (li == lj) continue; BlockPos b = z.bloque(c, i, j); BlockState e = n.getBlockState(b); if (e.isAir()) continue;
            if (mojado(n, b, e)) { if (puede(n, p, b, e)) n.setBlock(b, Blocks.COBBLESTONE.defaultBlockState(), 3); } else if (z.horizontal() && j == h) { boolean arena = e.is(Blocks.SAND) || e.is(Blocks.RED_SAND); if ((arena || e.is(Blocks.GRAVEL)) && puede(n, p, b, e)) n.setBlock(b, (e.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE : arena ? Blocks.SANDSTONE : Blocks.COBBLESTONE).defaultBlockState(), 3); } }
    }
    /** Un tapon provisorio en la capa que sigue, para que el liquido no entre de frente. Se rompe solo y no da piedra gratis. */
    private void tapar(ServerLevel n, ServerPlayer p, Zona z, int c) { if (!z.cargada(n, c)) return; for (int i = 0; i < z.modo.ancho(); i++) for (int j = 0; j < z.modo.alto(); j++) { BlockPos b = z.bloque(c, i, j); BlockState e = n.getBlockState(b); if (!mojado(n, b, e) || !puede(n, p, b, e)) continue; n.setBlock(b, Blocks.COBBLESTONE.defaultBlockState(), 3); if (tapones.size() > 4096) tapones.clear(); tapones.add(b.asLong()); } }

    private void romper(ServerLevel n, ServerPlayer p, Zona z, List<BlockPos> l, int c, boolean ruido) {
        boolean caen = !p.hasInfiniteMaterials() && n.getGameRules().get(GameRules.BLOCK_DROPS); ItemStack pico = new ItemStack(Items.DIAMOND_PICKAXE); List<ItemStack> botin = new ArrayList<>(); List<BlockState> vistos = new ArrayList<>(); int m = 0;
        for (BlockPos b : l) {
            BlockState e = n.getBlockState(b); int t = Zona.tipo(n, b, e); if (t == Zona.LIQUIDO) { if (puede(n, p, b, e)) n.setBlock(b, Blocks.AIR.defaultBlockState(), 3); continue; } if (t != Zona.ROMPE || !puede(n, p, b, e)) continue;
            boolean tapon = tapones.remove(b.asLong()) && e.is(Blocks.COBBLESTONE); BlockEntity be = e.hasBlockEntity() ? n.getBlockEntity(b) : null; List<ItemStack> da = caen && !tapon ? Block.getDrops(e, n, b, be, p, pico) : List.of();
            if (!n.setBlock(b, Blocks.AIR.defaultBlockState(), 3)) continue; m++; if (vistos.size() < 3 && !vistos.contains(e)) vistos.add(e); if (tapon) continue; for (ItemStack s : da) sumar(botin, s); if (caen && !(e.getBlock() instanceof InfestedBlock)) e.spawnAfterBreak(n, b, pico, true, p); p.awardStat(Stats.BLOCK_MINED.get(e.getBlock()));
        }
        if (m == 0) return; entityData.set(ROTOS, rotos += m); for (ItemStack s : botin) dar(n, p, s);
        if (ruido) { Vec3 o = z.centroDe(c); double a = z.modo.ancho() / 4.0, h = z.modo.alto() / 4.0; Direction r = z.frente.getClockWise(); double sx = Math.abs(r.getStepX()) * a + (z.horizontal() ? 0 : Math.abs(z.frente.getStepX()) * h), sz = Math.abs(r.getStepZ()) * a + (z.horizontal() ? 0 : Math.abs(z.frente.getStepZ()) * h), sy = z.horizontal() ? h : 0;
            for (BlockState e : vistos) n.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, e), o.x, o.y, o.z, 6 + Math.min(40, z.modo.ancho() * z.modo.alto()), sx, sy, sz, .08); BlockState e = vistos.get(0); e.getSounds(n).breakSound().ifPresent(s -> n.playSound(null, o.x, o.y, o.z, s, SoundSource.BLOCKS, .9F, .75F + random.nextFloat() * .15F)); }
    }

    // ------------------------------------------------------------------------------------------------ lo que junta
    private static void sumar(List<ItemStack> l, ItemStack s) { if (s.isEmpty()) return; for (ItemStack o : l) if (ItemStack.isSameItemSameComponents(o, s)) { int k = Math.min(s.getCount(), o.getMaxStackSize() - o.getCount()); if (k > 0) { o.grow(k); s.shrink(k); if (s.isEmpty()) return; } } l.add(s.copy()); }
    /** En el modo de poner, lo que saca del piso no cae en la mano vacia: si no, al arrancar de nuevo pondria eso en vez del bloque elegido. */
    private void guardar(ServerPlayer p, Runnable r) { if (!modo().coloca() || !p.getMainHandItem().isEmpty()) { r.run(); return; } p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BARRIER)); try { r.run(); } finally { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); } }
    private void dar(ServerLevel n, ServerPlayer p, ItemStack s) {
        ItemStack q = s.copy(); guardar(p, () -> p.getInventory().add(q)); if (q.isEmpty()) { return; } if (!es(LLENO)) { es(LLENO, true); p.sendOverlayMessage(Component.translatable("taladradora.lleno")); }
        sumar(sobra, q); for (int i = sobra.size() - 1; i >= 0; i--) if (sobra.get(i).getCount() >= sobra.get(i).getMaxStackSize() || sobra.size() > 30) tirar(n, sobra.remove(i)); // de a pilas enteras, para no llenar el piso de cositas
    }
    /** Cuando el jugador hace lugar, lo que habia quedado esperando entra al inventario. */
    private void reintentar(ServerPlayer p) { if (sobra.isEmpty()) return; guardar(p, () -> sobra.removeIf(s -> { p.getInventory().add(s); return s.isEmpty(); })); if (sobra.isEmpty()) es(LLENO, false); }
    private void soltar(ServerLevel n) { for (ItemStack s : sobra) tirar(n, s); sobra.clear(); es(LLENO, false); }
    /** Con el inventario lleno, el modo gigante no deja tirada la piedra comun: serian miles de cosas en el piso. */
    private static final TagKey<Item> COMUNES = TagKey.create(Registries.ITEM, Taladros.id("comunes"));
    private void tirar(ServerLevel n, ItemStack s) { if ((modo().gigante() || modo().hondo()) && s.is(COMUNES)) return; Vec3 a = adelante(-2.2 * modo().escala()); ItemEntity i = new ItemEntity(n, a.x, a.y - Math.min(.2, modo().alto() * .2), a.z, s, 0, 0, 0); i.setPickUpDelay(40); n.addFreshEntity(i); }
    /** Junta lo que suelten los cofres y lo que quede suelto alrededor. */
    private void juntar(ServerLevel n, ServerPlayer p) { if (es(LLENO) || tickCount % 3 != 0) return; for (ItemEntity i : n.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.2), ItemEntity::isAlive)) guardar(p, () -> i.playerTouch(p)); }
    /** Lastima solo a los monstruos que toca: ni jugadores, ni mascotas, ni aldeanos, ni animales. */
    private void lastimar(ServerLevel n, ServerPlayer p) { Vec3 v = adelante(1).subtract(adelante(0)); for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(.3))) { if (!(e instanceof Enemy) || e.isPassengerOfSameVehicle(this)) continue; e.hurtServer(n, damageSources().playerAttack(p), 12); e.push(v.x * .5, .15, v.z * .5); } }

    /** Los faros: bloques de luz invisibles que se mueven con la maquina. La luz nueva se pone antes de sacar la vieja, para que nunca quede un instante a oscuras. Se guarda donde quedaron, asi nunca queda una suelta en el mundo. */
    private void iluminar(ServerLevel n, List<BlockPos> donde) {
        apagar(n, donde.isEmpty()); int paso = es(PRENDIDA) ? 1 : 3; boolean cerca = !donde.isEmpty() && pedidas.size() == donde.size(); for (int i = 0; cerca && i < donde.size(); i++) cerca = pedidas.get(i).distManhattan(donde.get(i)) < paso; for (int i = 0; cerca && i < luces.size(); i++) cerca = n.getBlockState(luces.get(i)).is(Blocks.LIGHT);
        if (cerca && (!luces.isEmpty() || tickCount % 10 != 0)) return; List<BlockPos> antes = new ArrayList<>(luces); luces.clear(); pedidas = List.copyOf(donde);
        for (BlockPos b : donde) { if (!n.isLoaded(b) || luces.contains(b)) continue; BlockState e = n.getBlockState(b); if (e.is(Blocks.LIGHT) && (antes.contains(b) || viejas.contains(b))) { luces.add(b); viejas.remove(b); } else if (e.isAir()) { n.setBlock(b, Blocks.LIGHT.defaultBlockState(), 2); luces.add(b.immutable()); } }
        for (BlockPos b : antes) if (!luces.contains(b) && !viejas.contains(b)) viejas.add(b); cambio = tickCount; if (donde.isEmpty()) apagar(n, true);
    }
    /** Hay al menos una luz puesta. */ public boolean alumbra() { for (BlockPos b : luces) if (level().getBlockState(b).is(Blocks.LIGHT)) return true; return false; }
    private List<BlockPos> pedidas = List.of(); private final List<BlockPos> viejas = new ArrayList<>(); private int cambio;
    private void apagar(ServerLevel n, boolean ya) { if (viejas.isEmpty() || !ya && tickCount - cambio < 3 && viejas.size() < 40) return; viejas.removeIf(b -> { if (!n.isLoaded(b)) return false; if (n.getBlockState(b).is(Blocks.LIGHT)) n.setBlock(b, Blocks.AIR.defaultBlockState(), 2); return true; }); }
    @Override public void remove(RemovalReason r) { if (level() instanceof ServerLevel n && r.shouldDestroy()) { iluminar(n, List.of()); soltar(n); } super.remove(r); }

    // ------------------------------------------------------------------------------------------------ geometria y pasajero
    private Vec3 punto(double y, double z) { double c = Math.toRadians(cabeceo), g = Math.toRadians(giro), y2 = y * Math.cos(c) - z * Math.sin(c), z2 = y * Math.sin(c) + z * Math.cos(c); return new Vec3(getX() - Math.sin(g) * z2, getY() + eje + y2, getZ() + Math.cos(g) * z2); }
    /** Los ojos de quien maneja: adelante del faro, para ver bien la pared. En los pozos queda siempre del lado hacia donde mira. */
    private Vec3 asiento() { double c = Math.toRadians(cabeceo), g = Math.toRadians(giro), k = 1 - .62 * Math.abs(Math.sin(2 * c)) /* mientras se inclina se acerca al centro, para no pasar por adentro de la esquina */, h = Math.abs(Math.sin(c)) * ojos * k; return adelante(ASIENTO * escala * k).add(-Math.sin(g) * h, Math.cos(c) * ojos * k, Math.cos(g) * h); }
    /** Quien maneja va tan bajo que tendria la maquina adelante de los ojos (tuneles de un bloque de alto). */ public boolean metido() { return ojos < 1.3 * escala + .12; }
    /** Punto sobre el eje de la broca, en bloques desde el centro. */ public Vec3 adelante(double d) { return punto(0, d); }
    @Override protected AABB makeBoundingBox(Vec3 p) {
        if (!armada) return super.makeBoundingBox(p); double s = escala, c = Math.toRadians(cabeceo), g = Math.toRadians(giro), fx = -Math.sin(g) * Math.cos(c), fy = -Math.sin(c), fz = Math.cos(g) * Math.cos(c), l = 4 * s, w = 1.75 * s, x = p.x + fx * 1.5 * s, y = p.y + eje + fy * 1.5 * s, z = p.z + fz * 1.5 * s, hx = Math.abs(fx) * l + Math.sqrt(1 - fx * fx) * w, hy = Math.abs(fy) * l + Math.sqrt(1 - fy * fy) * w, hz = Math.abs(fz) * l + Math.sqrt(1 - fz * fz) * w; return new AABB(x - hx, y - hy, z - hz, x + hx, y + hy, z + hz);
    }
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().isEmpty() && e instanceof Player; }
    @Override public InteractionResult interact(Player p, InteractionHand mano, Vec3 en) {
        if (p.isSecondaryUseActive() || p.isPassenger() || isVehicle()) return InteractionResult.PASS; if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (!p.startRiding(this)) return InteractionResult.PASS; p.setYRot(giro); p.setXRot(10); return InteractionResult.SUCCESS;
    }
    @Override protected void addPassenger(Entity e) { super.addPassenger(e); if (level().isClientSide()) { e.setYRot(giro); e.setXRot(10); e.setYHeadRot(giro); e.yRotO = giro; e.xRotO = 10; } }
    @Override protected void positionRider(Entity e, MoveFunction mover) {
        if (!hasPassenger(e)) return; Vec3 v = asiento(); mover.accept(e, v.x, v.y - e.getEyeHeight(), v.z);
        if (level().isClientSide()) { float g = Mth.wrapDegrees(giro - giroO); e.setYRot(e.getYRot() + g); e.setYHeadRot(e.getYHeadRot() + g); } e.setYBodyRot(giro);
    }
    /** Baja a un lugar firme y sin quedar adentro de un bloque; si no hay piso cerca, baja planeando. */
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        double s = modo().escala(), mejorY = 0; List<Vec3> l = new ArrayList<>(); Vec3 o = position().add(0, eje, 0); if (!es(PRENDIDA)) for (double x : new double[]{2.2 * s + .6, -2.2 * s - .6}) for (double z : new double[]{0, -1.5 * s, 2 * s}) l.add(o.add(girar(x, z, giro))); for (double d : new double[]{0, -1, -2.5 * s - .7, -2.5 * s - 1.7, 1}) l.add(adelante(d)); Vec3 lejos = null;
        for (double alto : new double[]{1.8, .6}) for (Vec3 v : l) { double w = e.getBbWidth() * .5; BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            for (int k = Mth.floor(v.y); k > Mth.floor(v.y) - 48; k--) { b.set(Mth.floor(v.x), k, Mth.floor(v.z)); if (!level().isLoaded(b)) break; VoxelShape f = level().getBlockState(b).getCollisionShape(level(), b); if (f.isEmpty()) continue; double y = k + f.max(Direction.Axis.Y); if (!level().noCollision(e, new AABB(v.x - w, y + .001, v.z - w, v.x + w, y + alto, v.z + w)) || level().getFluidState(b.set(Mth.floor(v.x), Mth.floor(y + .1), Mth.floor(v.z))).is(net.minecraft.tags.FluidTags.LAVA)) break; if (o.y - y <= modo().eje(es(PRENDIDA)) + 3.2) { if (alto < 1) e.setPose(Pose.SWIMMING); /* en un tunel de un bloque sale gateando */ return new Vec3(v.x, y, v.z); } if (lejos == null || y > mejorY) { lejos = new Vec3(v.x, Math.min(o.y - .9, v.y - .9), v.z); mejorY = y; } break; } }
        if (!level().isClientSide()) e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60 + (int) (lejos == null ? 400 : (o.y - mejorY) * 12), 0, true, false, true)); return lejos != null ? lejos : o.add(0, -.9, 0);
    }

    // ------------------------------------------------------------------------------------------------ resto
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    /** De donde toma la luz para dibujarse: del medio de la maquina y no del piso de atras, que en los tuneles grandes queda a oscuras. */
    @Override public Vec3 getLightProbePosition(float pt) { return modo().gigante() && es(PRENDIDA) ? adelante(2.2 * escala) : super.getLightProbePosition(pt); }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith(Entity otro) { return false; }
    @Override public boolean canUsePortal(boolean pasajeros) { return false; }
    @Override public boolean dismountsUnderwater() { return false; }
    @Override public ItemStack getPickResult() { return new ItemStack(Taladros.item.get()); }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }
    @Override public boolean hurtServer(ServerLevel n, DamageSource f, float cuanto) {
        if (isRemoved() || isVehicle() || !(f.getEntity() instanceof Player p) || f.getDirectEntity() != p || !p.mayBuild()) return false; golpes += Math.max(1, cuanto); sinGolpe = 0; boolean gratis = p.hasInfiniteMaterials();
        if (gratis || golpes >= 6) { ItemStack i = new ItemStack(Taladros.item.get()); discard(); if (!gratis && !p.getInventory().add(i)) spawnAtLocation(n, i); } else n.playSound(null, getX(), getY() + eje, getZ(), Taladros.sonido("traba"), SoundSource.NEUTRAL, .6F, 1.2F); return true;
    }
}
