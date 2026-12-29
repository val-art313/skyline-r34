package arena;

import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** La arena que sigue a quien lleva la calabaza: decide en el servidor cuando se cierra la cupula, cuando sale el vigia y a quien atrapa. */
public class Manto extends Suelta {
    public static final int CUPULA = 1, VIGIA = 2, OJO = 4; public static final float POCA = 8, SANO = 16;
    private static final EntityDataAccessor<Integer> PODER = SynchedEntityData.defineId(Manto.class, EntityDataSerializers.INT);
    /** Solo la prueba automatica: no cuenta girar la vista como moverse. */ public static boolean sinGiro;
    /** En el cliente: cuanto hay de cada poder. */ public float cupula, cupulaO, vigia, vigiaO, tapon, taponO; public int ultimoUso = 999;
    /** El jugador la cerro con la tecla: queda hasta que la abra. */ private boolean aMano;
    private int quieto, desdeGolpe = 999, ticks; private float giro, mira; private Doble doble; private Golem golem; private Ojo ojo;
    public Manto(EntityType<? extends Manto> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PODER, 0); }
    public boolean tiene(int f) { return (entityData.get(PODER) & f) != 0; } private void pon(int f, boolean si) { int a = entityData.get(PODER); entityData.set(PODER, si ? a | f : a & ~f); }
    public int quieto() { return quieto; } public Doble doble() { return doble; } public Golem golem() { return golem; } public Ojo ojo() { return ojo; }
    @Override public int tarda() { return 8; }

    @Override public void tick() {
        super.tick(); Player p = duenio(); if (p == null || isRemoved()) return; setPos(p.getX(), p.getY(), p.getZ()); ticks++;
        if (level() instanceof ServerLevel n) { if (p instanceof ServerPlayer s) servidor(n, s); return; }
        ((Portador) p).arena$manto(this); cupulaO = cupula; vigiaO = vigia; taponO = tapon; cupula = va(cupula, tiene(CUPULA) && !tiene(VIGIA), 24); vigia = va(vigia, tiene(VIGIA), 28);
        boolean usa = tiene(CUPULA | VIGIA | OJO) || cupula > 0 || vigia > 0; ultimoUso = usa ? 0 : ultimoUso + 1; tapon = va(tapon, ultimoUso < 6, 6);
    }
    private static float va(float a, boolean si, int t) { return Math.clamp(a + (si ? 1F : -1F) / t, 0, 1); }

    private void servidor(ServerLevel n, ServerPlayer p) {
        Input i = p.getLastClientInput(); boolean toca = i.forward() || i.backward() || i.left() || i.right() || i.jump() || i.shift() || i.sprint() || p.isUsingItem() || p.getSwingAnimation(1) > 0 || !sinGiro && (Math.abs(Mth.wrapDegrees(p.getYRot() - giro)) > .5F || Math.abs(p.getXRot() - mira) > .5F); giro = p.getYRot(); mira = p.getXRot();
        quieto = toca ? 0 : Math.min(quieto + 1, 100000); desdeGolpe++; if (sale()) { entityData.set(PODER, 0); firme(p, Attributes.KNOCKBACK_RESISTANCE); firme(p, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE); if (ojo != null) ojo.salir(); return; }
        if (doble != null && doble.isRemoved()) { doble = null; } boolean maneja = p.getVehicle() instanceof Golem; if (maneja && tiene(CUPULA)) abrir(p);
        if (golem != null && golem.isRemoved()) { golem = null; }
        if (ojo != null && (ojo.isRemoved() || ojo.sale())) { ojo = null; pon(OJO, false); quieto = 0; }
        if (tiene(OJO) && !tiene(CUPULA)) cerrar(n, p); firme(p, Attributes.KNOCKBACK_RESISTANCE); firme(p, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
        // en la piramide no se puede meter nadie
        if (tiene(VIGIA)) for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(2.6, .5, 2.6), o -> !(o instanceof Doble))) { double dx = o.getX() - p.getX(), dz = o.getZ() - p.getZ(), l = Math.max(.05, Math.hypot(dx, dz)); if (Math.max(Math.abs(dx), Math.abs(dz)) < 2.9) o.setDeltaMovement(dx / l * .35, .1, dz / l * .35); }
        if (!tiene(CUPULA)) return; p.resetFallDistance();
        if (tiene(VIGIA)) { if (p.getHealth() >= Math.min(SANO, p.getMaxHealth())) { pon(VIGIA, false); suena(p, SoundEvents.WARDEN_DIG, .5F, 1.5F); } }
        if (!tiene(VIGIA) && desdeGolpe < 60 && p.getHealth() <= POCA) vigilar(n, p);
        if (ticks % (tiene(VIGIA) ? 10 : 20) == 0 && p.getHealth() < p.getMaxHealth()) p.heal(1);
        boolean cuida = quieto >= QUIETO_MIN(); if (!tiene(OJO) && !aMano && (!cuida || desdeGolpe > 200 && p.getHealth() >= p.getMaxHealth())) { abrir(p); return; }
        if (ticks % 8 == 0 && (!aMano || quieto >= Arena.QUIETO)) atrapar(n, p);
    }
    /** Con la cupula cerrada alcanza con que siga quieto: un movimiento la abre. */ private static int QUIETO_MIN() { return 1; }
    /** Mientras esta cerrada, ni golpes ni explosiones corren al jugador. */
    private void firme(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a) { var i = p.getAttribute(a); if (i == null) return; var id = Arena.id("firme"); boolean si = tiene(CUPULA | VIGIA); if (si == i.hasModifier(id)) return; if (si) i.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, 1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE)); else i.removeModifier(id); }
    private void abrir(ServerPlayer p) { aMano = false; pon(CUPULA | VIGIA, false); suena(p, SoundEvents.WARDEN_DIG, .5F, 1.6F); }
    private void cerrar(ServerLevel n, ServerPlayer p) { pon(CUPULA, true); suena(p, SoundEvents.WARDEN_EMERGE, .6F, 1.7F); polvo(n, p.getX(), p.getY() + .2, p.getZ(), 40, 1); }

    /** Cuanto danio pasa de verdad; 0 es nada. */
    public float golpe(ServerPlayer p, DamageSource s, float a) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || sale() || !(level() instanceof ServerLevel n)) return a; if (p.getVehicle() instanceof Golem) return 0; boolean ataque = s.getEntity() != null && s.getEntity() != p || s.getDirectEntity() != null && s.getDirectEntity() != p;
        if (!tiene(CUPULA)) { if (!ataque || quieto < Arena.QUIETO) return a; desdeGolpe = 0; cerrar(n, p); if (p.getHealth() <= POCA) vigilar(n, p); return 0; }
        if (ataque) desdeGolpe = 0; if (tiene(VIGIA)) return 0; if (!ataque) return a;
        float queda = a * .3F; if (p.getHealth() <= POCA || p.getHealth() - queda <= POCA) { vigilar(n, p); return 0; } polvo(n, p.getX(), p.getY() + 1.2, p.getZ(), 14, 1.2); suena(p, SoundEvents.BRUSH_SAND_COMPLETED, .9F, .6F); return queda;
    }
    private void vigilar(ServerLevel n, ServerPlayer p) { pon(VIGIA, true); suena(p, SoundEvents.WARDEN_EMERGE, 1, 1.1F); polvo(n, p.getX(), p.getY() + .3, p.getZ(), 90, 1.8); }

    /** Los que mueren con tres golpes de espada de diamante (7 de danio cada uno, contando su armadura). */
    public static boolean tresGolpes(LivingEntity e, DamageSource s) { float g = CombatRules.getDamageAfterAbsorb(e, 7, s, e.getArmorValue(), (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS)); return e.getHealth() <= g * 3 + .001F; }
    private void atrapar(ServerLevel n, ServerPlayer p) {
        List<Reloj> ya = n.getEntitiesOfClass(Reloj.class, p.getBoundingBox().inflate(14), r -> r.duenio() == p); if (ya.stream().filter(r -> !r.termino()).count() >= 3) return; Mob m = null; DamageSource s = damageSources().playerAttack(p);
        for (Mob o : n.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(7, 4, 7), o -> o.isAlive() && (o instanceof Enemy || o.getTarget() == p) && !(o instanceof Doble))) if (tresGolpes(o, s) && ya.stream().noneMatch(r -> r.presa() == o) && (m == null || o.distanceToSqr(p) < m.distanceToSqr(p))) m = o;
        if (m == null) return; Reloj r = new Reloj(Arena.reloj.get(), n); r.duenio(p); r.presa(m); r.snapTo(m.getX(), m.getY(), m.getZ()); n.addFreshEntity(r); suena(m, SoundEvents.WARDEN_DIG, .5F, 1.4F);
    }

    void orden(Orden o, ServerPlayer p) {
        if (!(level() instanceof ServerLevel n) || sale() || !o.sano()) return;
        if (p.getVehicle() instanceof Golem && o.que() != Orden.GOLEM && o.que() != Orden.GOLPE) return;
        switch (o.que()) {
            case Orden.ESCUDO -> { if (tiene(OJO)) return; if (tiene(CUPULA)) abrir(p); else { aMano = true; desdeGolpe = 999; cerrar(n, p); } }
            case Orden.DOBLE -> { if (doble != null) { doble.salir(); return; } Doble d = new Doble(Arena.doble.get(), n); double g = Math.toRadians(p.getYRot()); var q = p.position().add(-Math.sin(g) * 1.6, 0, Math.cos(g) * 1.6); d.snapTo(q.x, q.y, q.z, p.getYRot(), 0); if (!n.noCollision(d)) d.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0); d.yBodyRot = d.yHeadRot = p.getYRot(); d.duenio(p); n.addFreshEntity(d); doble = d; suena(p, SoundEvents.WARDEN_EMERGE, .5F, 1.8F); }
            case Orden.GOLEM -> { if (golem != null) { golem.salir(); return; } if (p.isPassenger() || ojo != null) return; Golem d = new Golem(Arena.golem.get(), n); d.duenio(p); d.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0); if (tiene(CUPULA)) abrir(p); n.addFreshEntity(d); if (!p.startRiding(d, true, true)) { d.discard(); return; } golem = d; suena(p, SoundEvents.WARDEN_ROAR, 1, .7F); }
            case Orden.OJO -> { if (ojo != null) { ojo.salir(); return; } if (tiene(OJO)) return; Ojo d = new Ojo(Arena.ojo.get(), n); d.duenio(p); var e = p.getEyePosition(); d.snapTo(e.x, e.y + .6, e.z); n.addFreshEntity(d); ojo = d; pon(OJO, true); suena(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1, .7F); }
            case Orden.GOLPE -> { if (golem != null) golem.pedir(); }
            case Orden.LUGAR -> { if (ojo != null) ojo.lugar(o, p); }
            default -> { }
        }
    }
    static void suena(LivingEntity e, SoundEvent s, float v, float t) { e.level().playSound(null, e.getX(), e.getY(), e.getZ(), s, SoundSource.PLAYERS, v, t); }
    static void polvo(ServerLevel n, double x, double y, double z, int c, double r) { n.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), x, y, z, c, r * .5, .35, r * .5, .1); }
}
