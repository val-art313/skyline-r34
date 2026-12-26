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
 */
public final class Servidor {
    public static final Identifier TREPANDO = Garras.id("trepando"), GUARDADAS = Garras.id("guardadas");
    private static final Map<UUID, Estado> ESTADOS = new ConcurrentHashMap<>();
    private Servidor() { }

    public static void recibir(ServerPlayer p, Estado e) { ESTADOS.put(p.getUUID(), e); if (e.trepa() && Garras.puestas(p)) p.resetFallDistance(); aplicar(p, e); }
    public static void tick(MinecraftServer s) {
        for (ServerPlayer p : s.getPlayerList().getPlayers()) { Estado e = ESTADOS.get(p.getUUID()); if (e != null) aplicar(p, e); }
        if (s.getTickCount() % 1200 == 0) ESTADOS.keySet().removeIf(u -> s.getPlayerList().getPlayer(u) == null);
    }
    public static void vaciar() { ESTADOS.clear(); }

    private static void aplicar(ServerPlayer p, Estado e) {
        AttributeInstance g = p.getAttribute(Attributes.GRAVITY); if (g == null) return; boolean tiene = Garras.puestas(p);
        boolean trepa = tiene && e.trepa() && !e.guardadas() && p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying && !p.isFallFlying() && cerca(p);
        poner(g, TREPANDO, trepa, -1); poner(g, GUARDADAS, tiene && e.guardadas(), 0); if (trepa) p.resetFallDistance();
    }
    private static void poner(AttributeInstance g, Identifier id, boolean si, double v) { if (si == g.hasModifier(id)) return; if (si) g.addTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); else g.removeModifier(id); }
    /** Hay algun bloque solido al alcance de los brazos. */
    private static boolean cerca(ServerPlayer p) { for (var s : p.level().getBlockCollisions(p, p.getBoundingBox().inflate(5.5))) if (!s.isEmpty()) return true; return false; }

    public static boolean trepando(LivingEntity e) { AttributeInstance g = e.getAttribute(Attributes.GRAVITY); return g != null && g.hasModifier(TREPANDO); }
    public static boolean guardadas(LivingEntity e) { AttributeInstance g = e.getAttribute(Attributes.GRAVITY); return g != null && g.hasModifier(GUARDADAS); }
}
