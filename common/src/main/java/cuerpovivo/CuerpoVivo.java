package cuerpovivo;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import cuerpovivo.nucleo.Acciones;
import cuerpovivo.nucleo.Datos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/** Lado del servidor: le cuenta a los demas que hace cada uno, y hace que cubrirse sirva de verdad. */
public final class CuerpoVivo {
    public static final String ID = "cuerpo_vivo";
    /** Parte del dano y del empuje que pasa igual al cubrirse con los brazos. */
    public static final float DANIO = .5F, EMPUJE = .5F;
    /** Lo completa cada cargador: como mandar mensajes. */
    public static Consumer<Hace> alServidor = m -> { };
    public static BiConsumer<ServerPlayer, HaceOtro> alJugador = (p, m) -> { };

    private static final class Estado { int cubierto = -1; boolean cubre; }
    private static final Map<ServerPlayer, Estado> ESTADOS = new WeakHashMap<>();
    private CuerpoVivo() { }

    public static Identifier id(String n) { return Identifier.fromNamespaceAndPath(ID, n); }

    public static void recibir(Hace m, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator() || !m.vale()) return;
        switch (m.que()) {
            case Hace.CUBRE -> { Estado e = ESTADOS.computeIfAbsent(p, k -> new Estado()); e.cubre = m.valor() == 1; e.cubierto = p.tickCount + 30; }
            case Hace.BORDE -> {
                if (m.valor() != Datos.LIBRE) { if (!hayPared(p)) return; p.connection.resetFlyingTicks(); p.resetFallDistance(); }
            }
            case Hace.GESTO -> { if (m.valor() < 1 || m.valor() >= Acciones.CUANTAS) return; }
            case Hace.TRABAJO -> { if (m.valor() < 1 || m.valor() > Acciones.FILO) return; }
            default -> { return; }
        }
        contar(p, m);
    }
    /** Nadie se cuelga del aire. */
    private static boolean hayPared(ServerPlayer p) { return !p.level().noCollision(p, p.getBoundingBox().inflate(.75, .4, .75)); }
    private static void contar(ServerPlayer p, Hace m) {
        HaceOtro a = new HaceOtro(p.getId(), m);
        for (ServerPlayer o : p.level().players()) if (o != p && o.distanceToSqr(p) < 96 * 96) alJugador.accept(o, a);
    }

    public static boolean cubierto(ServerPlayer p) { Estado e = ESTADOS.get(p); return e != null && e.cubre && e.cubierto >= p.tickCount && !p.isUsingItem(); }

    private static boolean deFrente(ServerPlayer p, DamageSource s) {
        Vec3 v = s.getSourcePosition(); if (v == null) return false;
        double x = v.x - p.getX(), z = v.z - p.getZ(), l = Math.sqrt(x * x + z * z), a = Math.toRadians(p.getYHeadRot());
        return l < 1e-3 || (-Math.sin(a) * x + Math.cos(a) * z) / l > .17;
    }
    /** El dano que queda despues de pararlo con los brazos. */
    public static float golpe(ServerPlayer p, DamageSource s, float d) {
        if (d <= 0 || !cubierto(p) || p.getAbilities().invulnerable || s.is(DamageTypeTags.BYPASSES_SHIELD) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !deFrente(p, s)) return d;
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, .8F, .7F);
        p.causeFoodExhaustion(.1F);
        Hace m = new Hace(Hace.AGUANTA, 0, 0, 0, 0); alJugador.accept(p, new HaceOtro(p.getId(), m)); contar(p, m);
        return d * DANIO;
    }
    public static double empuje(ServerPlayer p, double f) { return cubierto(p) ? f * EMPUJE : f; }
}
