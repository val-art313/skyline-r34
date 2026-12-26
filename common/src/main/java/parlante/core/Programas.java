package parlante.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Los tres programas libres que hacen falta para abrir cualquier link: yt-dlp (encuentra el video de cada pagina), Deno (lo usa
 * yt-dlp para YouTube) y FFmpeg (decodifica). Se bajan una sola vez de sus paginas oficiales de GitHub, si el jugador acepta,
 * y se comprueba su suma SHA-256 antes de usarlos.
 */
public final class Programas {
    private static final String FF = "https://github.com/eugeneware/ffmpeg-static/releases/download/b6.1.1/", DN = "https://github.com/denoland/deno/releases/download/v2.9.8/", YT = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/";
    private record Equipo(String ff, String ffSuma, String deno, String denoSuma, String yt) { }
    public enum Estado { FALTAN, BAJANDO, LISTO, ERROR }

    static final HttpClient WEB = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15)).build();
    /** Sin seguir redirecciones. */ static final HttpClient SECO = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(10)).build();
    private static final Set<Process> VIVOS = ConcurrentHashMap.newKeySet();
    static { Runtime.getRuntime().addShutdownHook(new Thread(() -> VIVOS.forEach(Programas::matar), "Parlante cierre")); }

    private final Path dir; private final Equipo eq; private final boolean win;
    public volatile Estado estado = Estado.FALTAN; public volatile String paso = "", error = ""; public volatile double avance; private volatile Path yt;
    private Thread hilo;

    public Programas(Path dir) {
        this.dir = dir.toAbsolutePath(); String so = System.getProperty("os.name", "").toLowerCase(Locale.ROOT), cpu = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT); boolean arm = cpu.contains("aarch64") || cpu.contains("arm64"); win = so.contains("win");
        if (win) eq = new Equipo("ffmpeg-win32-x64", "8883a3dffbd0a16cf4ef95206ea05283f78908dbfb118f73c83f4951dcc06d77", "deno-x86_64-pc-windows-msvc", "cba84b26e0df5ae7f74fc66b86a95b866872a86292ebd84fa1e959927edd93bf", "yt-dlp_win.zip");
        else if (so.contains("mac")) eq = arm ? new Equipo("ffmpeg-darwin-arm64", "8923876afa8db5585022d7860ec7e589af192f441c56793971276d450ed3bbfa", "deno-aarch64-apple-darwin", "9f0bf660393da2eaff044cdc7444cb08c73f235849b61d224d825a194ce7c98e", "yt-dlp_macos.zip")
            : new Equipo("ffmpeg-darwin-x64", "929b375c1182d956c51f7ac25e0b2b0411fb01f6f407aa15c9758efeb4242106", "deno-x86_64-apple-darwin", "4b2f5edd2639b7470f034238b321d7002d8dfb4726d8558f52c17afac370eb2c", "yt-dlp_macos.zip");
        else if (so.contains("linux") && arm) eq = new Equipo("ffmpeg-linux-arm64", "754a678672298bc68156adff58aa7385a592c2b30b1d0ae8750c45c915c4bac0", "deno-aarch64-unknown-linux-gnu", "d49596c20b9788cf8f5d8ddf644103d4bde56ed239753f0bdb92ba9361d51905", "yt-dlp_linux_aarch64.zip");
        else if (so.contains("linux") && (cpu.contains("64"))) eq = new Equipo("ffmpeg-linux-x64", "bfe8a8fc511530457b528c48d77b5737527b504a3797a9bc4866aeca69c2dffa", "deno-x86_64-unknown-linux-gnu", "e890975bc2549807bbcc0b584ffafda72cc7c93349dd99c80483dd784f6c4609", "yt-dlp_linux.zip");
        else eq = null;
        if (eq == null) { estado = Estado.ERROR; error = so + " " + cpu; } else revisar();
    }
    /** En Linux, si el sistema ya tiene FFmpeg, se usa ese. */ private Path delSistema() { if (win || !System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux")) return null; for (String d : new String[]{"/usr/bin", "/usr/local/bin", "/bin", "/run/current-system/sw/bin"}) { Path p = Path.of(d, "ffmpeg"); if (Files.isExecutable(p)) return p; } return null; }
    private Path ff;
    public Path ffmpeg() { if (ff == null) ff = delSistema(); return ff != null ? ff : dir.resolve(win ? "ffmpeg.exe" : "ffmpeg"); }
    public Path deno() { return dir.resolve(win ? "deno.exe" : "deno"); }
    public Path ytdlp() { return yt; }
    public Path carpeta() { return dir; }
    public boolean listo() { return estado == Estado.LISTO; }

    /** Busca los programas ya bajados. */
    private void revisar() {
        yt = buscarYt(); if (Files.isRegularFile(ffmpeg()) && Files.isRegularFile(deno()) && yt != null) estado = Estado.LISTO;
    }
    private Path buscarYt() {
        if (!Files.isDirectory(dir)) return null;
        try (Stream<Path> s = Files.list(dir)) {
            return s.filter(p -> p.getFileName().toString().startsWith("yt-dlp-") && Files.isRegularFile(p.resolve("listo"))).max(Comparator.comparingLong(p -> p.resolve("listo").toFile().lastModified())).map(this::exeYt).orElse(null);
        } catch (IOException e) { return null; }
    }
    private Path exeYt(Path d) {
        try (Stream<Path> s = Files.list(d)) { return s.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().startsWith("yt-dlp") && (!win || p.toString().endsWith(".exe"))).findFirst().orElse(null); } catch (IOException e) { return null; }
    }

    /** Baja lo que falte, en otro hilo. */
    public synchronized void bajar() {
        if (eq == null || estado == Estado.LISTO || estado == Estado.BAJANDO) return; estado = Estado.BAJANDO; error = ""; avance = 0;
        hilo = new Thread(() -> {
            try {
                Files.createDirectories(dir);
                if (!Files.isRegularFile(ffmpeg())) { paso = "FFmpeg"; Path t = traer(FF + eq.ff + ".gz", eq.ffSuma, 0, .32); try (InputStream in = new GZIPInputStream(Files.newInputStream(t), 1 << 16)) { poner(in, ffmpeg()); } Files.deleteIfExists(t); }
                if (!Files.isRegularFile(deno())) { paso = "Deno"; Path t = traer(DN + eq.deno + ".zip", eq.denoSuma, .32, .74); try (ZipInputStream z = new ZipInputStream(Files.newInputStream(t))) { boolean ok = false; for (ZipEntry e; (e = z.getNextEntry()) != null; ) if (!e.isDirectory() && e.getName().startsWith("deno")) { poner(z, deno()); ok = true; break; } if (!ok) throw new IOException("Deno"); } Files.deleteIfExists(t); }
                paso = "yt-dlp"; if (yt == null) yt = bajarYt(sumaYt(), .74, 1); avance = 1; estado = Estado.LISTO;
            } catch (IOException | RuntimeException e) { error = e.getMessage() == null ? e.toString() : e.getMessage(); estado = Estado.ERROR; } catch (InterruptedException e) { error = "cancelado"; estado = Estado.ERROR; }
        }, "Parlante descarga"); hilo.setDaemon(true); hilo.start();
    }
    /** yt-dlp cambia seguido porque las paginas cambian: una vez por dia se mira si hay una version nueva. */
    public void actualizar() {
        if (!listo()) return; Path marca = dir.resolve("revisado");
        try { if (Files.exists(marca) && System.currentTimeMillis() - Files.getLastModifiedTime(marca).toMillis() < 24 * 3600_000L) return; Files.writeString(marca, "x"); } catch (IOException e) { return; }
        Thread t = new Thread(() -> {
            try { String suma = sumaYt(); if (!Files.isDirectory(dir.resolve("yt-dlp-" + suma.substring(0, 12)))) { Path viejo = yt; yt = bajarYt(suma, 0, 1); limpiar(viejo); } } catch (IOException | RuntimeException | InterruptedException e) { /* sin internet: queda la que habia */ }
        }, "Parlante yt-dlp"); t.setDaemon(true); t.start();
    }
    private void limpiar(Path viejo) {
        try (Stream<Path> s = Files.list(dir)) { for (Path p : s.filter(p -> p.getFileName().toString().startsWith("yt-dlp-") && !yt.startsWith(p) && !viejo.startsWith(p)).toList()) borrar(p); } catch (IOException e) { /* se borra otro dia */ }
    }
    private static void borrar(Path d) { try (Stream<Path> s = Files.walk(d)) { for (Path p : s.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p); } catch (IOException e) { /* en uso */ } }

    private String sumaYt() throws IOException, InterruptedException {
        HttpResponse<String> r = WEB.send(HttpRequest.newBuilder(URI.create(YT + "SHA2-256SUMS")).timeout(Duration.ofSeconds(30)).build(), HttpResponse.BodyHandlers.ofString()); if (r.statusCode() != 200) throw new IOException("GitHub " + r.statusCode());
        for (String l : r.body().split("\n")) { String[] p = l.trim().split("\\s+\\*?"); if (p.length == 2 && p[1].equals(eq.yt) && p[0].matches("[0-9a-f]{64}")) return p[0]; } throw new IOException("yt-dlp: sin suma");
    }
    private Path bajarYt(String suma, double a, double b) throws IOException, InterruptedException {
        Path zip = traer(YT + eq.yt, suma, a, b), d = dir.resolve("yt-dlp-" + suma.substring(0, 12)); borrar(d); Files.createDirectories(d);
        try (ZipInputStream z = new ZipInputStream(Files.newInputStream(zip))) {
            for (ZipEntry e; (e = z.getNextEntry()) != null; ) { Path p = d.resolve(e.getName()).normalize(); if (!p.startsWith(d)) throw new IOException("zip"); if (e.isDirectory()) Files.createDirectories(p); else { Files.createDirectories(p.getParent()); poner(z, p); } }
        }
        Files.deleteIfExists(zip); Path exe = exeYt(d); if (exe == null) throw new IOException("yt-dlp"); Files.writeString(d.resolve("listo"), suma); return exe;
    }
    private void poner(InputStream in, Path a) throws IOException {
        Path t = a.resolveSibling(a.getFileName() + ".parte"); Files.copy(in, t, StandardCopyOption.REPLACE_EXISTING); if (!win) t.toFile().setExecutable(true, true);
        Files.move(t, a, StandardCopyOption.REPLACE_EXISTING);
    }
    private Path traer(String url, String suma, double a, double b) throws IOException, InterruptedException {
        Path t = Files.createTempFile(dir, "baja", ".tmp");
        try {
            HttpResponse<InputStream> r = WEB.send(HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "parlante-portatil").build(), HttpResponse.BodyHandlers.ofInputStream()); if (r.statusCode() != 200) { r.body().close(); throw new IOException("GitHub " + r.statusCode()); }
            long total = r.headers().firstValueAsLong("Content-Length").orElse(40_000_000), va = 0; MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream in = r.body(); OutputStream out = Files.newOutputStream(t)) { byte[] buf = new byte[1 << 16]; for (int n; (n = in.read(buf)) > 0; ) { md.update(buf, 0, n); out.write(buf, 0, n); va += n; avance = a + (b - a) * Math.min(1, (double) va / total); } }
            if (!HexFormat.of().formatHex(md.digest()).equals(suma)) throw new IOException("la descarga llego mal (SHA-256)"); return t;
        } catch (java.security.NoSuchAlgorithmException e) { throw new IOException(e); } catch (IOException | InterruptedException e) { Files.deleteIfExists(t); throw e; }
    }

    // ------------------------------------------------------------------ procesos
    static Process abrir(List<String> orden, Path en, byte[] entrada, String... sin) throws IOException {
        ProcessBuilder b = new ProcessBuilder(orden); if (en != null) b.directory(en.toFile()); b.environment().put("PYTHONUTF8", "1"); b.environment().put("DENO_NO_UPDATE_CHECK", "1");
        for (String x : sin) b.environment().remove(x); Process p = b.start(); VIVOS.add(p); p.onExit().thenRun(() -> VIVOS.remove(p)); if (entrada == null) p.getOutputStream().close(); else { Thread t = new Thread(() -> { try (OutputStream o = p.getOutputStream()) { o.write(entrada); } catch (IOException e) { /* ya no lee mas */ } }, "Parlante imagen"); t.setDaemon(true); t.start(); } return p;
    }
    static void matar(Process p) { if (p == null) return; p.descendants().forEach(ProcessHandle::destroyForcibly); p.destroyForcibly(); }
    static String texto(InputStream in, int max) throws IOException { byte[] b = in.readNBytes(max); while (in.skip(1 << 16) > 0) { } return new String(b, StandardCharsets.UTF_8); }
}
