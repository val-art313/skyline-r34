package movi;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import movi.core.Animo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/** La parte del servidor: avisa a los demas y hace que cubrirse frene los golpes. */
public final class Movi {
    public static final String ID = "cuerpo_vivo";
    /** Cuanto dano pasa igual, y cuanto empuje, al cubrirse con los brazos. */
    public static final float PASA = .5F, EMPUJE = .5F;
    public static Consumer<Orden> alServidor = m -> { };
    public static BiConsumer<ServerPlayer, Aviso> alCliente = (p, m) -> { };
    private Movi() { }
    public static Identifier id(String n) { return Identifier.fromNamespaceAndPath(ID, n); }

    private static final class Ficha { int cubreHasta = -1, cuerpoHasta = -1, salto = -99; }
    private static final Map<ServerPlayer, Ficha> FICHAS = new WeakHashMap<>();
    private static Ficha de(ServerPlayer p) { return FICHAS.computeIfAbsent(p, k -> new Ficha()); }

    public static void recibir(Orden m, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator()) return; Ficha f = de(p); int t = p.tickCount;
        switch (m.que()) {
            case Orden.CUBRE -> f.cubreHasta = m.valor() == 1 ? t + 30 : -1;
            case Orden.CUERPO -> { if (m.valor() != Animo.LIBRE) { if (!pared(p)) return; f.cuerpoHasta = t + 12; p.connection.resetFlyingTicks(); if (m.valor() == Animo.PARED) p.fallDistance = Math.min(p.fallDistance, 2); else p.resetFallDistance(); } else f.cuerpoHasta = -1; }
            case Orden.SALTO -> { if (!pared(p) || t - f.salto < 4) return; f.salto = t; p.resetFallDistance(); p.connection.resetFlyingTicks(); p.causeFoodExhaustion(.15F); }
            case Orden.GOLPE -> { if ((m.valor() & 63) > Animo.CORTAR) return; }
            default -> { return; }
        }
        avisar(p, m);
    }
    /** Hay algo solido al lado: nadie se cuelga del aire. */
    private static boolean pared(ServerPlayer p) { return !p.level().noCollision(p, p.getBoundingBox().inflate(.75, .35, .75)); }
    private static void avisar(ServerPlayer p, Orden m) { Aviso a = new Aviso(p.getId(), m); for (ServerPlayer o : p.level().players()) if (o != p && o.distanceToSqr(p) < 96 * 96) alCliente.accept(o, a); }
    public static boolean cubierto(ServerPlayer p) { Ficha f = FICHAS.get(p); return f != null && f.cubreHasta >= p.tickCount && !p.isUsingItem(); }

    /** El golpe viene de adelante y se puede parar con los brazos. */
    private static boolean frena(ServerPlayer p, DamageSource s) {
        if (!cubierto(p) || s.is(DamageTypeTags.BYPASSES_SHIELD) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || p.getAbilities().invulnerable) return false; Vec3 v = s.getSourcePosition(); if (v == null) return false;
        double x = v.x - p.getX(), z = v.z - p.getZ(), l = Math.sqrt(x * x + z * z), a = Math.toRadians(p.getYHeadRot()); return l < 1e-3 || (-Math.sin(a) * x + Math.cos(a) * z) / l > .17;
    }
    public static float golpe(ServerPlayer p, DamageSource s, float d) {
        if (d <= 0 || !frena(p, s)) return d; p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, .8F, .7F); p.causeFoodExhaustion(.1F);
        Orden m = new Orden(Orden.AGUANTO, 0, 0, 0); alCliente.accept(p, new Aviso(p.getId(), m)); avisar(p, m); return d * PASA;
    }
    public static double empuje(ServerPlayer p, double f) { return cubierto(p) ? f * EMPUJE : f; }
}
