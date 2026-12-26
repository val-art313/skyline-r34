package garras;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Lo que hace el servidor: comprueba que de verdad haya de donde colgarse, evita el dano de caida y que eche al jugador "por volar".
 * Mientras trepa, la gravedad vale cero; como el juego avisa de eso a todos, los demas jugadores ven los brazos agarrados.
 * Al soltarse, el servidor le devuelve el peso recien cuando ve que cae o que piso algo: el juego sigue contando el rato que estuvo
 * "flotando", y si recuperara el peso antes lo echaria por volar.
 */
public final class Servidor {
    public static final Identifier TREPANDO = Garras.id("trepando"), SIN_PESO = Garras.id("sin_peso"), GUARDADAS = Garras.id("guardadas");
    private static final class Uno { Estado e; double y; int firme; }
    private static final Map<UUID, Uno> ESTADOS = new ConcurrentHashMap<>();
    private Servidor() { }

    public static void recibir(ServerPlayer p, Estado e) { Uno u = ESTADOS.computeIfAbsent(p.getUUID(), k -> new Uno()); u.e = e; if (e.trepa() && Garras.puestas(p)) p.resetFallDistance(); aplicar(p, u); }
    public static void tick(MinecraftServer s) {
        for (ServerPlayer p : s.getPlayerList().getPlayers()) { Uno u = ESTADOS.get(p.getUUID()); if (u == null) continue; boolean cae = u.y - p.getY() > .06; u.y = p.getY(); u.firme = cae || p.onGround() || p.isPassenger() || p.isFallFlying() || p.isInWater() || p.getAbilities().mayfly ? u.firme + 1 : 0; aplicar(p, u); }
        if (s.getTickCount() % 1200 == 0) ESTADOS.keySet().removeIf(u -> s.getPlayerList().getPlayer(u) == null);
    }
    public static void vaciar() { ESTADOS.clear(); }

    private static void aplicar(ServerPlayer p, Uno u) { Estado e = u.e;
        AttributeInstance g = p.getAttribute(Attributes.GRAVITY); if (g == null) return; boolean tiene = Garras.puestas(p);
        boolean trepa = tiene && e.trepa() && !e.guardadas() && p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying && !p.isFallFlying() && cerca(p);
        if (trepa) { u.firme = 0; poner(g, SIN_PESO, true, -1); } else if (u.firme >= 3) poner(g, SIN_PESO, false, 0);
        poner(g, TREPANDO, trepa, 0); poner(g, GUARDADAS, tiene && e.guardadas(), 0); if (trepa) p.resetFallDistance();
    }
    private static void poner(AttributeInstance g, Identifier id, boolean si, double v) { if (si == g.hasModifier(id)) return; if (si) g.addTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); else g.removeModifier(id); }
    /** Hay algun bloque solido al alcance de los brazos. */
    private static boolean cerca(ServerPlayer p) { for (var s : p.level().getBlockCollisions(p, p.getBoundingBox().inflate(5.5))) if (!s.isEmpty()) return true; return false; }

    public static boolean trepando(LivingEntity e) { AttributeInstance g = e.getAttribute(Attributes.GRAVITY); return g != null && g.hasModifier(TREPANDO); }
    public static boolean guardadas(LivingEntity e) { AttributeInstance g = e.getAttribute(Attributes.GRAVITY); return g != null && g.hasModifier(GUARDADAS); }
}
