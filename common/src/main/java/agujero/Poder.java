package agujero;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/** Las habilidades de la armadura. Una tecla las prende y las apaga todas juntas. */
public final class Poder {
    private static final EquipmentSlot[] RANURA = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; public static final String[] PIEZA = {"casco_singularita", "pechera_singularita", "grebas_singularita", "botas_horizonte"}; private static final Identifier ID = Agujero.id("poder");
    private Poder() { }
    public static boolean puesta(LivingEntity p, int i) { return p.getItemBySlot(RANURA[i]).is(Agujero.item(PIEZA[i])); }
    public static int cuantas(LivingEntity p) { int n = 0; for (int i = 0; i < 4; i++) if (puesta(p, i)) n++; return n; }
    public static boolean prendida(ServerPlayer p) { return !Estado.de(p.level().getServer()).apagadas.contains(p.getUUID()); }
    /** Con las cuatro piezas prendidas el agujero no te levanta. */ public static boolean anclado(Entity e) { return e instanceof ServerPlayer p && cuantas(p) == 4 && prendida(p); }

    public static void alternar(ServerPlayer p) {
        if (cuantas(p) == 0 || p.isSpectator()) return; Estado e = Estado.de(p.level().getServer()); boolean prende = e.apagadas.remove(p.getUUID()); if (!prende) e.apagadas.add(p.getUUID()); e.setDirty(); aplicar(p); avisar(p);
        p.sendOverlayMessage(Component.translatable("agujero_negro.armadura." + (prende ? "prende" : "apaga")).withStyle(prende ? ChatFormatting.GOLD : ChatFormatting.GRAY)); p.level().playSound(null, p.getX(), p.getY(), p.getZ(), Agujero.sonido(prende ? "armadura_prende" : "armadura_apaga"), SoundSource.PLAYERS, .8F, 1); p.level().sendParticles(prende ? ParticleTypes.FLAME : ParticleTypes.SMOKE, p.getX(), p.getY() + 1, p.getZ(), 24, .35, .6, .35, .03);
    }
    private static void avisar(ServerPlayer p) { Aviso a = new Aviso(Aviso.ARMADURA, p.getId() * 2 + (prendida(p) ? 1 : 0)); for (ServerPlayer o : p.level().players()) Agujero.alCliente.accept(o, a); }
    private static void pone(ServerPlayer p, Holder<Attribute> a, boolean si, double v, AttributeModifier.Operation o) { var i = p.getAttribute(a); if (i == null) return; if (si) { if (!i.hasModifier(ID)) i.addTransientModifier(new AttributeModifier(ID, v, o)); } else i.removeModifier(ID); }
    private static void aplicar(ServerPlayer p) {
        boolean si = prendida(p); pone(p, Attributes.MOVEMENT_SPEED, si && puesta(p, 2), .3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); pone(p, Attributes.STEP_HEIGHT, si && puesta(p, 2), .5, AttributeModifier.Operation.ADD_VALUE); pone(p, Attributes.JUMP_STRENGTH, si && puesta(p, 3), .26, AttributeModifier.Operation.ADD_VALUE); pone(p, Attributes.FALL_DAMAGE_MULTIPLIER, si && puesta(p, 3), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        MobEffectInstance v = p.getEffect(MobEffects.NIGHT_VISION); boolean mia = v != null && v.isAmbient() && !v.isVisible(); if (si && puesta(p, 0)) { if (v == null || mia && v.getDuration() < 260) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, false)); } else if (mia) p.removeEffect(MobEffects.NIGHT_VISION);
    }
    public static void tick(MinecraftServer s) {
        for (ServerPlayer p : s.getPlayerList().getPlayers()) { if (p.tickCount % 5 == 0) aplicar(p); if (p.tickCount % 40 == 0 && cuantas(p) > 0) avisar(p); if (p.isSpectator() || !p.isAlive() || !puesta(p, 1) || !prendida(p)) continue; iman((ServerLevel) p.level(), p); }
    }
    /** La pechera atrae lo que esta tirado y le da vuelta a lo que te disparan. */
    private static void iman(ServerLevel n, ServerPlayer p) {
        Vec3 c = p.position().add(0, .8, 0); boolean suenia = Diario.anota(n); if (!p.isShiftKeyDown()) for (Entity e : n.getEntities(p, p.getBoundingBox().inflate(7), e -> e instanceof ItemEntity i && !i.hasPickUpDelay() || e instanceof ExperienceOrb)) { if (suenia && !e.entityTags().contains(Diario.MARCA)) continue; Vec3 d = c.subtract(e.position()); double l = d.length(); if (l < .6) continue; e.setDeltaMovement(e.getDeltaMovement().scale(.75).add(d.scale((.04 + .12 * (1 - l / 12)) / l))); e.syncVelocity = true; }
        for (Entity e : n.getEntities(p, p.getBoundingBox().inflate(3.2), e -> e instanceof Projectile q && q.getOwner() != p)) { Vec3 v = e.getDeltaMovement(); if (v.lengthSqr() < .04 || v.dot(c.subtract(e.position())) <= 0 || e.entityTags().contains("agujero_negro.vuelto")) continue; e.addTag("agujero_negro.vuelto"); e.setDeltaMovement(v.scale(-.8)); e.syncVelocity = true; n.sendParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getY(), e.getZ(), 14, .1, .1, .1, .15); n.playSound(null, e.blockPosition(), Agujero.sonido("armadura_prende"), SoundSource.PLAYERS, .5F, 1.6F); }
    }
}
