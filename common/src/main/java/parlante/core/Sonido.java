package parlante.core;

/** La salida de audio. En el juego es OpenAL; en las pruebas, un reloj. */
public interface Sonido {
    /** Segundos que ya estan en la cola de la placa. */ double encolado();
    void agregar(byte[] pcm);
    /** Segundos que ya sonaron desde el ultimo vaciar(). */ double sonado();
    void pausar(boolean si);
    void vaciar();
    void cerrar();
}
