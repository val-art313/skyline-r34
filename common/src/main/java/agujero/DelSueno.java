package agujero;

import agujero.nucleo.Fases;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

/** Lo que solo existe mientras dura el evento. */
public interface DelSueno {
    /** Devuelve true (y lo saca) si el evento ya termino. */
    default boolean termino(ServerLevel n, Mob m) { if (Fases.abierto(Estado.de(n.getServer()).hora)) return false; m.discard(); return true; }
}
