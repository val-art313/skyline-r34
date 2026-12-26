package parlante.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Por aca sale a internet FFmpeg. Sirve para dos cosas: en Linux evita un error del FFmpeg estatico al buscar direcciones, y en
 * todos los sistemas impide que el link de otro jugador (o una redireccion) llegue a la red de la casa.
 * Solo escucha en esta computadora.
 */
final class Puente {
    private static final ExecutorService HILOS = Executors.newCachedThreadPool(r -> { Thread t = new Thread(r, "Parlante red"); t.setDaemon(true); return t; }); private static final Puente[] UNO = new Puente[2];
    private final ServerSocket puerta; private final boolean red;
    private Puente(boolean red) throws IOException { this.red = red; puerta = new ServerSocket(0, 64, InetAddress.getByAddress(new byte[]{127, 0, 0, 1})); HILOS.execute(() -> { while (true) try { Socket s = puerta.accept(); HILOS.execute(() -> atender(s)); } catch (IOException e) { if (puerta.isClosed()) return; } }); }
    static synchronized String direccion(boolean red) throws IOException { int i = red ? 1 : 0; if (UNO[i] == null) UNO[i] = new Puente(red); return "http://127.0.0.1:" + UNO[i].puerta.getLocalPort(); }

    private static String cabecera(InputStream in) throws IOException {
        StringBuilder b = new StringBuilder(); for (int c; (c = in.read()) >= 0; ) { b.append((char) c); int n = b.length(); if (c == '\n' && (n >= 4 && b.charAt(n - 3) == '\n' || n >= 2 && b.charAt(n - 2) == '\n')) return b.toString(); if (n > 65536) throw new IOException("cabecera"); } return null;
    }
    private Socket salir(String casa, int puerto) throws IOException {
        IOException mal = null; if (casa.startsWith("[")) casa = casa.substring(1, casa.length() - 1);
        for (InetAddress a : InetAddress.getAllByName(casa)) { if (!red && Red.privada(a)) { mal = new IOException("red privada"); continue; } Socket s = new Socket(); try { s.connect(new InetSocketAddress(a, puerto), 10_000); s.setTcpNoDelay(true); return s; } catch (IOException e) { s.close(); mal = e; } }
        throw mal == null ? new IOException("sin direccion") : mal;
    }
    private void atender(Socket yo) {
        Socket otro = null;
        try (yo) {
            yo.setTcpNoDelay(true); InputStream in = new java.io.BufferedInputStream(yo.getInputStream(), 8192); OutputStream out = yo.getOutputStream(); String antes = null;
            for (String h; (h = cabecera(in)) != null; ) {
                String[] l = h.substring(0, h.indexOf('\n')).trim().split(" "); if (l.length < 3) return;
                if (l[0].equals("CONNECT")) { int d = l[1].lastIndexOf(':'); try { otro = salir(l[1].substring(0, d), Integer.parseInt(l[1].substring(d + 1))); } catch (IOException e) { decir(out, "502 Bad Gateway"); return; } decir(out, "200 Connection established"); Socket o = otro; HILOS.execute(() -> pasar(o, yo)); in.transferTo(o.getOutputStream()); return; }
                if (!l[1].startsWith("http://")) { decir(out, "400 Bad Request"); return; } String r = l[1].substring(7); int b = r.indexOf('/'); String casa = b < 0 ? r : r.substring(0, b), ruta = b < 0 ? "/" : r.substring(b); casa = casa.substring(casa.lastIndexOf('@') + 1); int d = casa.lastIndexOf(':'), p = d > casa.lastIndexOf(']') ? Integer.parseInt(casa.substring(d + 1)) : 80;
                if (otro == null) { try { otro = salir(d > casa.lastIndexOf(']') ? casa.substring(0, d) : casa, p); } catch (IOException e) { decir(out, "502 Bad Gateway"); return; } antes = casa; Socket o = otro; HILOS.execute(() -> pasar(o, yo)); } else if (!casa.equals(antes)) return;
                otro.getOutputStream().write((l[0] + " " + ruta + " " + l[2] + "\r\n" + h.substring(h.indexOf('\n') + 1).replaceAll("(?im)^Proxy-[^\\n]*\\n", "")).getBytes(StandardCharsets.ISO_8859_1)); otro.getOutputStream().flush();
            }
        } catch (IOException | RuntimeException e) { /* se corto */ } finally { if (otro != null) try { otro.close(); } catch (IOException e) { /* nada */ } }
    }
    private static void decir(OutputStream o, String s) throws IOException { o.write(("HTTP/1.1 " + s + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1)); o.flush(); }
    private static void pasar(Socket de, Socket a) { try { de.getInputStream().transferTo(a.getOutputStream()); } catch (IOException e) { /* se corto */ } try { a.close(); } catch (IOException e) { /* nada */ } try { de.close(); } catch (IOException e) { /* nada */ } }
}
