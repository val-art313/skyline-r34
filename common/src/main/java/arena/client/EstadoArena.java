package arena.client;

/** Lo que el mod le agrega a los datos de dibujo de cada jugador: cuanto esta meditando (0 a 1) y cuanto flota, en pixeles. */
public interface EstadoArena { float arena$medita(); float arena$baja(); void arena$medita(float t, float baja); }
