package ajedrez;

import ajedrez.core.*;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El tablero apoyado en el piso, con la partida y Pelusa enfrente del jugador. */
public class TableroEntity extends Entity {
    private static final EntityDataAccessor<String> PARTIDA = SynchedEntityData.defineId(TableroEntity.class, EntityDataSerializers.STRING), JUGADOR = SynchedEntityData.defineId(TableroEntity.class, EntityDataSerializers.STRING), CONSEJO = SynchedEntityData.defineId(TableroEntity.class, EntityDataSerializers.STRING), FRASE = SynchedEntityData.defineId(TableroEntity.class, EntityDataSerializers.STRING);
    /** Bits: 0 jugando, 1-2 nivel, 3 el jugador lleva negras, 4-5 lado, 6 hubo una partida, 7 Pelusa piensa. */ private static final EntityDataAccessor<Integer> MODO = SynchedEntityData.defineId(TableroEntity.class, EntityDataSerializers.INT);
    /** Donde esta Pelusa, a esta distancia del centro. */ public static final double PELUSA = 2.08;
    private static final ExecutorService PIENSA = Executors.newFixedThreadPool(2, r -> { Thread t = new Thread(r, "Pelusa piensa"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); return t; });

    private Partida partida = new Partida(); private Motor motor; private Future<Integer> idea, ayuda; private String ayudaDe = ""; private int espera, sonara, quieto, ofrecio = -99, frases, ultimosPuntos; private String sonido; /** Lo que se ve; solo en el cliente. */ public final Mirada mirada;
    public TableroEntity(EntityType<? extends TableroEntity> t, Level n) { super(t, n); mirada = n.isClientSide() ? new Mirada(this) : null; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(PARTIDA, ""); b.define(JUGADOR, ""); b.define(FRASE, ""); b.define(CONSEJO, ""); b.define(MODO, 0); }
    private int modo() { return entityData.get(MODO); } private void modo(int bit, int ancho, int v) { int m = (1 << ancho) - 1 << bit; entityData.set(MODO, modo() & ~m | v << bit & m); }
    public boolean jugando() { return (modo() & 1) != 0; } public int nivel() { return modo() >> 1 & 3; } public boolean negras() { return (modo() >> 3 & 1) != 0; } public int lado() { return modo() >> 4 & 3; } void lado(int l) { modo(4, 2, l); } public boolean hubo() { return (modo() >> 6 & 1) != 0; } public boolean piensa() { return (modo() >> 7 & 1) != 0; }
    public String texto() { return entityData.get(PARTIDA); } public String frase() { return entityData.get(FRASE); } /** "uuid nombre" de quien juega, o vacio. */ public String jugador() { return entityData.get(JUGADOR); }
    public boolean esDe(Player p) { return jugador().startsWith(p.getUUID().toString()); } public String nombre() { String s = jugador(); return s.length() > 37 ? s.substring(37) : ""; }
    /** La jugada que recomienda Pelusa, como e2e4, o vacio. */ public String consejo() { return entityData.get(CONSEJO); } /** En dificil no se deshace. */ public boolean deshace() { return nivel() != Motor.DIFICIL; }
    /** En el servidor. */ public Partida partida() { return partida; }

    /** De que lado del tablero esta alguien: 0 sur, 1 este, 2 norte, 3 oeste. */
    static int ladoDe(TableroEntity t, Entity p) { double x = p.getX() - t.getX(), z = p.getZ() - t.getZ(); return Math.abs(z) >= Math.abs(x) ? z >= 0 ? 0 : 2 : x > 0 ? 1 : 3; }
    /** Lugar del mundo de un punto visto desde el jugador (z hacia el). */ public Vec3 punto(double x, double y, double z, int lado) { double r = lado * Math.PI / 2, s = Math.sin(r), k = Math.cos(r); return new Vec3(getX() + k * x + s * z, getY() + y, getZ() - s * x + k * z); }
    /** Pelusa entra sentado de ese lado, y tiene piso. */ boolean hayLugar(int lado) { Vec3 v = punto(0, 0, -PELUSA, lado); AABB c = AABB.ofSize(v.add(0, .72, 0), .7, 1.3, .7); return level().noBlockCollision(this, c) && !level().noBlockCollision(this, AABB.ofSize(v.add(0, -.15, 0), .3, .5, .3)); }

    // ---- la partida, en el servidor
    void accion(ServerPlayer p, int que, int a, int b) {
        switch (que) {
            case Accion.EMPEZAR -> {
                if (jugando() && !esDe(p) && dueno() != null) { aviso(p, "ocupado"); return; } int l = ladoDe(this, p); if (!hayLugar(l)) { aviso(p, "pelusa"); return; }
                cortar(); entityData.set(CONSEJO, ""); partida = new Partida(); boolean n = b == 1 || b == 2 && random.nextBoolean(); entityData.set(JUGADOR, p.getUUID() + " " + p.getName().getString()); entityData.set(MODO, 1 | Math.clamp(a, 0, 2) << 1 | (n ? 8 : 0) | l << 4 | 64); entityData.set(PARTIDA, ""); ofrecio = -99; quieto = 0; ultimosPuntos = 0; espera = 45; decir("inicio", 4); suena("maullido", 0);
            }
            case Accion.MOVER -> { if (!mia(p) || partida.pos.turnoNegro != negras() || !partida.permitida(a)) return; jugar(a); }
            case Accion.TABLAS -> {
                if (!mia(p) || partida.pos.turnoNegro != negras()) return; int n = partida.jugadas.size(); if (n - ofrecio < 8) { decir("insiste", 2); return; } ofrecio = n;
                if (ultimosPuntos < (nivel() == Motor.FACIL ? -60 : -130) || n >= 60 && Math.abs(ultimosPuntos) <= 40) { partida.acuerdo(); termino(); } else decir("rechaza", 3);
            }
            case Accion.RECLAMAR -> { if (mia(p) && partida.reclamar()) termino(); }
            case Accion.ABANDONAR -> { if (mia(p)) { partida.abandona(negras()); termino(); } }
            case Accion.CONSEJO -> { if (!mia(p) || partida.pos.turnoNegro != negras() || ayuda != null) return; Partida c = Partida.leer(partida.texto()); ayudaDe = partida.texto(); ayuda = PIENSA.submit(() -> new Motor(1).consejo(c)); }
            case Accion.DESHACER -> { if (!mia(p) || partida.pos.turnoNegro != negras() || !deshace()) return; if (partida.jugadas.size() < (negras() ? 3 : 2)) { aviso(p, "deshacer"); return; } partida = partida.sin(2); entityData.set(PARTIDA, partida.texto()); entityData.set(CONSEJO, ""); quieto = 0; ofrecio = Math.min(ofrecio, partida.jugadas.size()); toca("mover"); decir("deshace", 3); }
            case Accion.GUARDAR -> guardar(p);
            case Accion.ACARICIAR -> { suena("ronroneo", 0); decir("mimo", 4); Vec3 v = punto(0, 1.6, -PELUSA, lado()); ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, v.x, v.y, v.z, 3, .25, .15, .25, 0); }
            default -> { }
        }
    }
    private boolean mia(ServerPlayer p) { if (!jugando() || partida.termino()) return false; if (!esDe(p)) { aviso(p, "ajena"); return false; } return true; }
    private static void aviso(ServerPlayer p, String q) { p.sendOverlayMessage(Component.translatable("ajedrez_pelusa.no." + q)); }
    /** Quien juega, si sigue cerca. */ private Player dueno() { String s = jugador(); if (s.length() < 36) return null; Player p = level().getPlayerByUUID(UUID.fromString(s.substring(0, 36))); return p != null && p.distanceToSqr(this) < 32 * 32 ? p : null; }
    /** Pelusa dice una de las n frases de un tema. */ private void decir(String tema, int n) { entityData.set(FRASE, ++frases + "|" + tema + "." + (1 + random.nextInt(n))); }
    private void suena(String s, int en) { if (en <= 0) toca(s); else { sonido = s; sonara = en; } }
    private void toca(String s) { boolean gato = s.equals("maullido") || s.equals("ronroneo") || s.equals("triste"); Vec3 v = gato ? punto(0, 1, -PELUSA, lado()) : position().add(0, .4, 0); level().playSound(null, v.x, v.y, v.z, Ajedrez.SONIDOS.get(s), gato ? SoundSource.NEUTRAL : SoundSource.BLOCKS, gato ? .8F : 1, gato ? .97F + random.nextFloat() * .08F : .94F + random.nextFloat() * .12F); }

    private boolean jugar(int j) {
        boolean pelusa = partida.pos.turnoNegro != negras(); int come = partida.pos.comida(j); if (!partida.jugar(j)) return false; entityData.set(PARTIDA, partida.texto()); entityData.set(CONSEJO, ""); quieto = 0; boolean jaque = partida.pos.jaque(); int tarda = (int) Escena.VUELO + (pelusa ? 5 : 0);
        if (partida.termino()) { suena(come != 0 ? "comer" : "mover", tarda); termino(); return true; } suena(jaque ? "jaque" : come != 0 ? "comer" : "mover", tarda);
        int v = come == 0 ? 0 : new int[]{0, 1, 3, 3, 5, 9, 0}[come & 7]; String q = null; int n = 3;
        if (pelusa) { if (Posicion.corona(j) != 0) q = "corona"; else if (jaque) q = "jaque"; else if (v >= 3) q = "come"; else if (Posicion.marca(j) == Posicion.ENROQUE) { q = "enroca"; n = 2; } } else if (Posicion.corona(j) != 0) q = "coronaste"; else if (jaque) q = "jaqueado"; else if (v >= 5) q = "comido";
        if (q != null && (n != 3 || v != 3 || random.nextInt(3) > 0)) decir(q, n); espera = tarda + 8 + random.nextInt(14); return true;
    }
    private void termino() {
        cortar(); entityData.set(PARTIDA, partida.texto()); entityData.set(CONSEJO, ""); modo(0, 1, 0); int g = partida.gano(); boolean gana = g >= 0 && g == 1 == negras();
        if (g < 0) { decir("tablas", 3); suena("maullido", 18); } else if (gana) { decir("pierde", 4); suena("final", 16); triste = 34; } else { decir(partida.fin() == Partida.Fin.ABANDONO ? "abandono" : "gana", partida.fin() == Partida.Fin.ABANDONO ? 2 : 4); suena("ronroneo", 18); }
        if (gana && level() instanceof ServerLevel n) { Player p = dueno(); if (p != null) { n.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.1, getZ(), 30, .8, .35, .8, 0); p.giveExperiencePoints(nivel() == 0 ? 5 : nivel() == 1 ? 20 : 60); } }
    }
    private int triste;
    private void cortar() { if (motor != null) motor.cortar(); if (idea != null) idea.cancel(true); idea = null; motor = null; if (piensa()) modo(7, 1, 0); }

    @Override public void tick() {
        super.tick(); if (level().isClientSide()) { mirada.tick(); return; } if (sonara > 0 && --sonara == 0) toca(sonido); if (triste > 0 && --triste == 0) toca("triste");
        if (ayuda != null && ayuda.isDone()) { int j = 0; try { j = ayuda.get(); } catch (Exception e) { } ayuda = null; if (j != 0 && jugando() && ayudaDe.equals(partida.texto())) { entityData.set(CONSEJO, Partida.codigo(j)); decir("consejo", 3); if (dueno() instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("ajedrez_pelusa.consejo_es", Component.translatable("ajedrez_pelusa.pieza." + (partida.pos.t[Posicion.desde(j)] & 7)), Posicion.nombre(Posicion.hasta(j)))); } }
        if (!jugando()) return; if (partida.pos.turnoNegro == negras()) { if (++quieto % 1500 == 0 && dueno() != null) { decir("espera", 4); toca("maullido"); } return; }
        if (idea == null) { Partida copia = Partida.leer(partida.texto()); Motor m = motor = new Motor(random.nextLong()); int n = nivel(); idea = PIENSA.submit(() -> m.pensar(copia, n)); modo(7, 1, 1); }
        if (espera > 0) { espera--; return; } if (!idea.isDone()) return; int j = 0; try { j = idea.get(); ultimosPuntos = motor.puntos; } catch (Exception e) { }
        idea = null; motor = null; modo(7, 1, 0); if (partida.reclamo() != null && ultimosPuntos < -50) { partida.reclamar(); termino(); return; }
        if (!jugar(j)) { int[] l = partida.legales(); if (l.length > 0) jugar(l[random.nextInt(l.length)]); }
    }
    private void guardar(ServerPlayer p) {
        if (isRemoved() || !p.mayBuild()) return; if (jugando() && !partida.jugadas.isEmpty()) { if (!esDe(p) && dueno() != null) { aviso(p, "ajena"); return; } if (!p.isShiftKeyDown()) { aviso(p, "guardar"); return; } }
        ItemStack i = new ItemStack(Ajedrez.item.get()); if (hasCustomName()) i.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, getCustomName()); if (!p.hasInfiniteMaterials()) spawnAtLocation((ServerLevel) level(), i, new Vec3(0, .3, 0)); level().playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.BLOCKS, .8F, .9F); discard();
    }
    @Override public void remove(Entity.RemovalReason r) { if (!level().isClientSide()) cortar(); super.remove(r); }

    /** Pone una partida ya empezada (jugadas como e2e4 e7e5...). */ public void cargar(String s) { cortar(); entityData.set(CONSEJO, ""); partida = Partida.leer(s); entityData.set(PARTIDA, partida.texto()); modo(0, 1, partida.termino() ? 0 : 1); ofrecio = -99; quieto = 0; espera = 20; }

    @Override protected void addAdditionalSaveData(ValueOutput o) { o.putString("partida", texto()); o.putString("jugador", jugador()); o.putInt("modo", modo() & 127); o.putInt("ofrecio", ofrecio); }
    @Override protected void readAdditionalSaveData(ValueInput i) {
        cortar(); partida = Partida.leer(i.getStringOr("partida", "")); entityData.set(PARTIDA, partida.texto()); entityData.set(JUGADOR, i.getStringOr("jugador", "")); int m = i.getIntOr("modo", 0) & 127; if (partida.termino() || jugador().length() < 36) m &= ~1; entityData.set(MODO, m); ofrecio = i.getIntOr("ofrecio", -99); espera = 30;
    }

    // ---- como cosa del mundo
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith(Entity otro) { return !isRemoved(); }
    @Override public boolean isPushable() { return false; } @Override public void push(double x, double y, double z) { } @Override public boolean isPushedByFluid() { return false; }
    @Override protected Vec3 limitPistonMovement(Vec3 v) { return Vec3.ZERO; }
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    @Override public boolean ignoreExplosion(net.minecraft.world.level.Explosion e) { return true; }
    @Override public boolean displayFireAnimation() { return false; }
    @Override public ItemStack getPickResult() { return new ItemStack(Ajedrez.item.get()); }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
    /** Los clics los maneja el cliente, que sabe que casilla se mira; esto solo evita usar lo que se tiene en la mano. */
    @Override public InteractionResult interact(Player p, InteractionHand m, Vec3 en) { return InteractionResult.SUCCESS; }
    @Override public boolean hurtServer(ServerLevel n, DamageSource s, float c) { return false; }
}
