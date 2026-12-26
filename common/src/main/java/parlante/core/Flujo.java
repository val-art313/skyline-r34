package parlante.core;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Un FFmpeg andando: deja en dos colas los cuadros y el sonido, y se frena solo cuando estan llenas. */
public final class Flujo implements Avi.Destino {
    public static final int HZ = 48000, CUADROS = 30;
    /** datos: I420. */ public record Cuadro(double t, byte[] datos, int ancho, int alto) { }

    private final Object llave = new Object(); private final ArrayDeque<byte[]> audio = new ArrayDeque<>(), libres = new ArrayDeque<>(); private final ArrayDeque<Cuadro> video = new ArrayDeque<>();
    private Process proceso; private volatile boolean cerrado; private boolean terminado, roto; private long bytesAudio, bytesVideo, cuadros; private final StringBuilder errores = new StringBuilder();
    private int ancho, alto; private double fps = CUADROS; private boolean formato, hayVideo, hayAudio; public volatile double duracion; public volatile boolean sinFinal; private int recibidos;
    private final Fuente fuente; public final double desde;

    /** solo: 0 todo, 1 una imagen quieta. */
    public Flujo(Programas p, Fuente f, double desde, int altura, boolean red) {
        this.fuente = f; this.desde = f.vivo || f.imagen ? 0 : desde; List<String> o = orden(p, f, this.desde, altura, red);
        Thread t = new Thread(() -> correr(o, p), "Parlante FFmpeg"); t.setDaemon(true); t.start();
    }

    /** Si FFmpeg se rompe (pasa con el de Linux en algunas computadoras), los intentos siguientes van con menos optimizaciones. */ private static volatile int cuidado;
    private static List<String> orden(Programas p, Fuente f, double desde, int altura, boolean red) {
        List<String> o = new ArrayList<>(List.of(p.ffmpeg().toString(), "-hide_banner", "-nostdin", "-nostats", "-loglevel", "info")); if (cuidado > 1) o.addAll(List.of("-cpuflags", "0")); o.addAll(List.of("-threads", cuidado > 0 ? "1" : "2")); boolean dos = f.video != null && f.audio != null && !f.video.url().equals(f.audio.url());
        Fuente.Entrada a = f.video != null ? f.video : f.audio; entrada(o, a, f, desde, red); if (dos) entrada(o, f.audio, f, desde, red); int w = altura * 16 / 9; w += w & 1;
        String esc = "scale=iw*sar:ih,scale='min(" + w + ",iw)':'min(" + altura + ",ih)':force_original_aspect_ratio=decrease:force_divisible_by=2:out_color_matrix=bt709:out_range=tv,setsar=1,format=yuv420p";
        if (f.video != null) { o.addAll(List.of("-map", "0:v:0?", "-c:v", "rawvideo")); if (f.imagen && !f.animada) o.addAll(List.of("-vf", esc, "-frames:v", "1")); else o.addAll(List.of("-vf", "fps=" + CUADROS + ":start_time=0," + esc)); }
        if (f.audio != null) o.addAll(List.of("-map", (dos ? "1" : "0") + ":a:0?", "-af", "aresample=" + HZ + ":async=1000:first_pts=0", "-ac", "2", "-c:a", "pcm_s16le"));
        if (desde > .05 && f.lento) o.addAll(List.of("-ss", segundos(desde))); o.addAll(List.of("-sn", "-dn", "-map_metadata", "-1", "-flush_packets", "1", "-f", "avi", "pipe:1")); return o;
    }
    private static void entrada(List<String> o, Fuente.Entrada e, Fuente f, double desde, boolean red) {
        StringBuilder h = new StringBuilder(); for (Map.Entry<String, String> c : e.cabeceras().entrySet()) { String v = c.getValue().replaceAll("[\\r\\n]", " "); if (c.getKey().equalsIgnoreCase("User-Agent")) o.addAll(List.of("-user_agent", v)); else h.append(c.getKey()).append(": ").append(v).append("\r\n"); }
        if (!h.isEmpty()) o.addAll(List.of("-headers", h.toString()));
        o.addAll(List.of("-rw_timeout", "20000000", "-reconnect", "1", "-reconnect_on_network_error", "1", "-reconnect_delay_max", "4")); if (!f.imagen) o.addAll(List.of("-reconnect_streamed", "1"));
        if (f.animada) o.addAll(List.of("-ignore_loop", "0")); if (cuidado > 0 && e.url().contains(".m3u8")) o.addAll(List.of("-http_multiple", "0", "-http_persistent", "0")); if (desde > .05 && !f.lento) o.addAll(List.of("-ss", segundos(desde)));
        try { o.addAll(List.of("-http_proxy", Puente.direccion(red))); } catch (IOException x) { /* directo */ }
        // sin "file": un link nunca puede leer archivos de la computadora
        o.addAll(List.of("-protocol_whitelist", "http,https,tcp,tls,crypto,httpproxy,data", "-i", Red.uri(e.url()).toString()));
    }
    private static String segundos(double s) { return String.format(java.util.Locale.ROOT, "%.3f", s); }
    private static final Pattern DURA = Pattern.compile("Duration: (\\d+):(\\d\\d):(\\d\\d(?:\\.\\d+)?)");

    private void correr(List<String> orden, Programas p) {
        try {
            Process q = Programas.abrir(orden, p.carpeta(), "no_proxy", "NO_PROXY", "http_proxy", "HTTP_PROXY"); synchronized (llave) { proceso = q; } if (cerrado) { Programas.matar(q); return; }
            Thread e = new Thread(() -> {
                try (var r = q.errorReader(java.nio.charset.StandardCharsets.UTF_8)) {
                    for (String l; (l = r.readLine()) != null; ) { if (l.contains("Duration: N/A")) sinFinal = true; Matcher m = DURA.matcher(l); if (m.find()) duracion = Math.max(duracion, Integer.parseInt(m.group(1)) * 3600 + Integer.parseInt(m.group(2)) * 60 + Double.parseDouble(m.group(3))); synchronized (errores) { errores.append(l).append('\n'); if (errores.length() > 8000) errores.delete(0, 4000); } }
                } catch (IOException x) { /* cerrado */ }
            }, "Parlante FFmpeg avisos"); e.setDaemon(true); e.start();
            new Avi(new java.io.BufferedInputStream(q.getInputStream(), 1 << 18), this).leer(); int fin = cerrado ? 0 : q.waitFor(); if (fin >= 128 || fin < 0) { synchronized (llave) { roto = true; } cuidado = Math.min(2, cuidado + 1); } if (fin != 0) synchronized (errores) { errores.append("FFmpeg termino con ").append(fin).append('\n'); }
        } catch (IOException e) { synchronized (errores) { errores.append(e.getMessage()).append('\n'); } } catch (InterruptedException e) { /* cerrado */ }
        finally { synchronized (llave) { terminado = true; llave.notifyAll(); } Programas.matar(proceso); }
    }

    // ------------------------------------------------------------------ del lado de FFmpeg
    @Override public void formato(int w, int h, double f, int hz, int canales) { synchronized (llave) { ancho = w; alto = h; hayVideo = w > 0; hayAudio = hz > 0; if (f > 0) fps = f; formato = true; } }
    @Override public byte[] lugar(int n) { synchronized (llave) { while (!libres.isEmpty()) { byte[] b = libres.poll(); if (b.length == n) return b; } } return new byte[n]; }
    @Override public void video(byte[] d) throws InterruptedException {
        synchronized (llave) { double t = desde + cuadros++ / fps; if (d == null) return; if (d.length < ancho * alto * 3 / 2) return; video.add(new Cuadro(t, d, ancho, alto)); bytesVideo += d.length; recibidos++; esperar(); }
    }
    @Override public void audio(byte[] d) throws InterruptedException { synchronized (llave) { audio.add(d); bytesAudio += d.length; recibidos++; esperar(); } }
    private boolean llenoV() { return bytesVideo > 28 << 20 && video.size() > 4 || video.size() > 45; }
    private boolean llenoA() { return bytesAudio > 4L * HZ * 4; }
    private void esperar() throws InterruptedException {
        while (!cerrado && (llenoV() && (!hayAudio || !audio.isEmpty() || bytesVideo > 90 << 20) || llenoA() && (!hayVideo || !video.isEmpty() || fuente.imagen || bytesAudio > 12L * HZ * 4))) llave.wait(); if (cerrado) throw new InterruptedException();
    }

    // ------------------------------------------------------------------ del lado del juego
    /** El cuadro que toca en ese momento, o null si sigue el mismo. */
    public Cuadro cuadro(double t) {
        synchronized (llave) { Cuadro c = null; while (!video.isEmpty() && video.peek().t <= t) { if (c != null) devolver(c.datos); c = video.poll(); bytesVideo -= c.datos.length; } if (c != null) llave.notifyAll(); return c; }
    }
    public void devolver(byte[] b) { synchronized (llave) { if (libres.size() < 4) libres.add(b); } }
    public byte[] sonido() { synchronized (llave) { byte[] b = audio.poll(); if (b != null) { bytesAudio -= b.length; llave.notifyAll(); } return b; } }
    public boolean hayFormato() { synchronized (llave) { return formato; } }
    public boolean conVideo() { synchronized (llave) { return hayVideo; } }
    public boolean conAudio() { synchronized (llave) { return hayAudio; } }
    public double audioListo() { synchronized (llave) { return bytesAudio / (HZ * 4.0); } }
    public int videoListo() { synchronized (llave) { return video.size(); } }
    public boolean trabado() { synchronized (llave) { return llenoV(); } }
    public boolean terminado() { synchronized (llave) { return terminado; } }
    public boolean vacio() { synchronized (llave) { return terminado && audio.isEmpty() && video.isEmpty(); } }
    public boolean nada() { synchronized (llave) { return terminado && recibidos == 0; } }
    /** FFmpeg se cerro solo, sin terminar. */ public boolean roto() { synchronized (llave) { return roto; } }
    public double ultimo() { synchronized (llave) { return desde + cuadros / fps; } }
    public String errores() { synchronized (errores) { return errores.toString(); } }
    public void cerrar() { synchronized (llave) { cerrado = true; video.clear(); audio.clear(); libres.clear(); bytesAudio = bytesVideo = 0; llave.notifyAll(); } Process p; synchronized (llave) { p = proceso; } if (p != null) { Thread t = new Thread(() -> Programas.matar(p), "Parlante cierra FFmpeg"); t.setDaemon(true); t.start(); } }
}
