package arena;

import net.minecraft.world.SimpleContainer;

/** Lo que el mod le agrega a cada jugador: el lugar de la calabaza y la arena que lo sigue. */
public interface Portador { SimpleContainer arena$caja(); Manto arena$manto(); void arena$manto(Manto m); }
