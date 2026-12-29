package clown;

import net.minecraft.world.SimpleContainer;

/** Lo que el mod le agrega a cada jugador: el lugar del stand y el nucleo que lo sigue. */
public interface Portador { SimpleContainer clown$lugar(); Nucleo clown$nucleo(); void clown$nucleo(Nucleo n); }
