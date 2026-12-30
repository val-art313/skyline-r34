package cuerpovivo.cliente;

/** Lo que el mod le agrega a cada parte del modelo: cuanto se dobla (radianes), a que altura, y si no se dibuja. */
public interface Doblable { void vivo$doblar(float angulo, float donde); float vivo$angulo(); float vivo$donde(); void vivo$ocultar(boolean si); }
