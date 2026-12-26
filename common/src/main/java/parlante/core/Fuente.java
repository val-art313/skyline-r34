package parlante.core;

import java.util.Map;

/** Lo que hay detras de un link, listo para FFmpeg. */
public final class Fuente {
    public record Entrada(String url, Map<String, String> cabeceras) { }
    public String titulo = ""; public volatile double duracion; public volatile boolean vivo; public boolean imagen, animada; /** Este formato no sabe saltar: hay que leer desde el principio y descartar. */ public boolean lento; public Entrada video, audio;
    /** Portada para cuando solo hay audio. */ public Entrada portada; public final long cuando = System.currentTimeMillis();
    public boolean vencida() { return System.currentTimeMillis() - cuando > 3 * 3600_000L; }
}
