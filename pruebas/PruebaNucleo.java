import java.io.File;
import java.nio.file.*;
import java.util.*;
import parlante.core.*;

/** Prueba del reproductor sin Minecraft. Uso: PruebaNucleo carpeta archivo-con-links [bajar] */
public class PruebaNucleo {
    /** Hace de placa de sonido y guarda lo que se escucharia. */
    static class Reloj implements Sonido {
        double cola, son; boolean pausa = true; long antes = System.nanoTime(); long suma, n; java.io.ByteArrayOutputStream todo = new java.io.ByteArrayOutputStream();
        void ya() { long a = System.nanoTime(); double d = (a - antes) / 1e9; antes = a; if (!pausa) { double k = Math.min(cola, d); cola -= k; son += k; } }
        public double encolado() { ya(); return cola; }
        public void agregar(byte[] b) { ya(); cola += b.length / (48000 * 4.0); for (int i = 0; i + 1 < b.length; i += 2) { suma += Math.abs((short) (b[i] & 255 | b[i + 1] << 8)); n++; } if (todo.size() < 40_000_000) todo.writeBytes(b); }
        public double sonado() { ya(); return son; }
        public void pausar(boolean si) { ya(); pausa = si; }
        public void vaciar() { cola = son = 0; }
        public void cerrar() { }
        long fuerza() { return n == 0 ? 0 : suma / n; }
    }
    static Flujo.Cuadro ultimo; static int cuadros; static double peor;
    static void correr(Medio m, double seg) throws Exception {
        long fin = System.nanoTime() + (long) (seg * 1e9);
        while (System.nanoTime() < fin) { m.avanzar(); Flujo.Cuadro c = m.cuadro(); if (c != null) { ultimo = c; cuadros++; if (m.estado() == Medio.Estado.SONANDO) peor = Math.max(peor, Math.abs(m.posicion() - c.t())); } Thread.sleep(10); }
    }
    static boolean esperar(Medio m, double seg, Medio.Estado... e) throws Exception { long f = System.nanoTime() + (long) (seg * 1e9); while (System.nanoTime() < f) { correr(m, .05); for (Medio.Estado x : e) if (m.estado() == x) return true; } return false; }
    static void foto(String n) throws Exception {
        if (ultimo == null) return; int w = ultimo.ancho(), h = ultimo.alto(); java.nio.IntBuffer b = java.nio.IntBuffer.allocate(w * h); long a = System.nanoTime(); Yuv.convertir(ultimo.datos(), w, h, b); double ms = (System.nanoTime() - a) / 1e6;
        var im = new java.awt.image.BufferedImage(w, h, 1); for (int i = 0; i < w * h; i++) { int p = b.get(i); im.setRGB(i % w, i / w, (p & 255) << 16 | p & 0xFF00 | p >> 16 & 255); } javax.imageio.ImageIO.write(im, "png", new File(n)); System.out.printf("     foto %s %dx%d (%.1f ms)%n", n, w, h, ms);
    }
    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true"); Programas p = new Programas(Path.of(a[0])); boolean local = false; int malas = 0; new File("fotos").mkdirs();
        if (a.length > 2 && a[2].equals("bajar")) { long t = System.nanoTime(); p.bajar(); while (p.estado == Programas.Estado.BAJANDO) { Thread.sleep(500); } System.out.printf("programas: %s %s (%.0f s)%n", p.estado, p.error, (System.nanoTime() - t) / 1e9); if (!p.listo()) System.exit(2); p.actualizar(); Thread.sleep(3000); System.out.println("yt-dlp en " + p.ytdlp().getParent().getFileName()); }
        int i = 0;
        for (String l : Files.readAllLines(Path.of(a[1]))) {
            if (l.isBlank() || l.startsWith("#")) continue; String[] q = l.trim().split("\\s+"); boolean debe = q[0].equals("debe"); String url = Red.limpiar(q[1]); i++; Reloj r = new Reloj(); Medio m = new Medio(p, r, true); ultimo = null; cuadros = 0; peor = 0; long t = System.nanoTime(); m.poner(url, 0, true);
            boolean ok = esperar(m, 90, Medio.Estado.SONANDO, Medio.Estado.ERROR) && m.estado() == Medio.Estado.SONANDO; double tardo = (System.nanoTime() - t) / 1e9; cuadros = 0; peor = 0; if (ok) correr(m, 4);
            System.out.printf(Locale.ROOT, "%s %s%n     %s \"%s\" tardo %.1f s, t=%.2f de %.1f, vivo %s, imagen %s, video %s (%d cuadros en 4 s, desfase %.3f), volumen %d %s %s%n", ok ? "BIEN" : "MAL ", url, m.estado(), m.titulo(), tardo, m.posicion(), m.duracion(), m.vivo(), m.imagen(), m.conVideo(), cuadros, peor, r.fuerza(), m.clave, m.detalle);
            if (ok) { foto("fotos/" + i + ".png");
                if (!m.vivo() && !m.imagen() && m.duracion() > 12) { double d = Math.min(m.duracion() / 2, 60); m.saltar(d); boolean s = esperar(m, 40, Medio.Estado.SONANDO); correr(m, 1); System.out.printf(Locale.ROOT, "     salto a %.1f: %s, ahora %.2f, cuadro %.2f%n", d, s, m.posicion(), ultimo == null ? -1 : ultimo.t()); ok &= s && Math.abs(m.posicion() - d - 1) < .8; foto("fotos/" + i + "b.png");
                    double x = m.posicion(); m.sonar(false); correr(m, 1); ok &= Math.abs(m.posicion() - x) < .1; m.sonar(true); correr(m, 1); System.out.printf(Locale.ROOT, "     pausa y sigue: %.2f -> %.2f %s%n", x, m.posicion(), m.estado()); ok &= m.posicion() > x + .5; } }
            if ((!ok || m.registro().contains("portada:")) && !m.registro().isEmpty()) System.out.println("     --- FFmpeg: " + m.registro().replaceAll("(?m)^ {4,}.*\\R", "").replace("\n", "\n     | ")); m.cerrar(); if (!ok && debe) malas++; Files.write(Path.of("fotos/" + i + ".pcm"), r.todo.toByteArray());
        }
        System.out.println(malas == 0 ? "TODO BIEN" : "FALLARON " + malas); System.exit(malas == 0 ? 0 : 1);
    }
}
