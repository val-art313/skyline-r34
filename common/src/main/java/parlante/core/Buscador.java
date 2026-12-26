package parlante.core;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Averigua que hay en un link: un archivo, una imagen, un video de una pagina o un directo. */
public final class Buscador {
    static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/142.0.0.0 Safari/537.36";
    private static final Pattern PAGINAS = Pattern.compile("(^|\\.)(youtube\\.com|youtu\\.be|twitch\\.tv|kick\\.com|soundcloud\\.com|tiktok\\.com|instagram\\.com|facebook\\.com|fb\\.watch|twitter\\.com|x\\.com|vimeo\\.com|dailymotion\\.com|bandcamp\\.com)$");
    private static final Map<String, Map<String, Object>> VISTOS = new LinkedHashMap<>(); private static final Map<String, Long> CUANDO = new LinkedHashMap<>();
    private Buscador() { }

    public static Fuente buscar(Programas p, String url, int altura, boolean red) throws Falla, InterruptedException {
        if (!red && Red.privada(url)) throw new Falla("privada", ""); String casa = Red.uri(url).getHost().toLowerCase(Locale.ROOT); String html = null;
        if (!PAGINAS.matcher(casa).find()) { Object r = mirar(url, red); if (r instanceof Fuente f) return f; html = (String) r; }
        Map<String, Object> j; synchronized (VISTOS) { Long t = CUANDO.get(url); j = t != null && System.currentTimeMillis() - t < 3600_000 ? VISTOS.get(url) : null; }
        if (j == null) {
            try { j = preguntar(p, url); } catch (Falla e) { Fuente f = html == null || !e.clave.equals("no_encontrado") ? null : deLaPagina(html, url, red); if (f != null) return f; throw e; }
            if (!vivo(j)) synchronized (VISTOS) { VISTOS.put(url, j); CUANDO.put(url, System.currentTimeMillis()); if (VISTOS.size() > 40) { String k = VISTOS.keySet().iterator().next(); VISTOS.remove(k); CUANDO.remove(k); } }
        }
        return armar(j, altura);
    }
    public static void olvidar(String url) { synchronized (VISTOS) { VISTOS.remove(url); CUANDO.remove(url); } }

    /** Pide algo por internet; las redirecciones se siguen a mano para revisar que ninguna lleve a la red de la casa. */
    private static HttpResponse<InputStream> pedir(String url, boolean red) throws IOException, InterruptedException {
        java.net.URI en = Red.uri(url);
        for (int i = 0; i < 6; i++) {
            if (Red.limpiar(en.toString()) == null || !red && Red.privada(en.toString())) return null;
            HttpResponse<InputStream> r = Programas.SECO.send(HttpRequest.newBuilder(en).timeout(Duration.ofSeconds(12)).header("User-Agent", UA).header("Accept", "*/*").build(), HttpResponse.BodyHandlers.ofInputStream()); String l = r.headers().firstValue("Location").orElse(null); if (r.statusCode() / 100 != 3 || l == null) return r;
            r.body().close(); en = en.resolve(Red.uri(l));
        }
        return null;
    }
    /** Una imagen quieta entera. */
    static byte[] imagen(String url, boolean red) throws IOException, InterruptedException {
        HttpResponse<InputStream> r = pedir(url, red); if (r == null) throw new IOException("HTTP error"); try (InputStream in = r.body()) { if (r.statusCode() / 100 != 2) throw new IOException("HTTP error " + r.statusCode()); return in.readNBytes(20 << 20); }
    }

    /** Pide el principio del archivo. Devuelve una Fuente si es un archivo, el HTML si es una pagina, o null. */
    private static Object mirar(String url, boolean red) throws InterruptedException {
        try {
            HttpResponse<InputStream> r = pedir(url, red); if (r == null) return null;
            try (InputStream in = r.body()) {
                if (r.statusCode() / 100 != 2) return null; String tipo = r.headers().firstValue("Content-Type").orElse("").toLowerCase(Locale.ROOT); byte[] b = new byte[64]; int n = in.readNBytes(b, 0, 64); String m = new String(b, 0, n, StandardCharsets.ISO_8859_1), ruta = Red.uri(url).getPath(), ext = ruta == null ? "" : ruta.substring(ruta.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
                Fuente f = new Fuente(); f.titulo = nombre(ruta, r.uri().getHost()); f.video = f.audio = new Fuente.Entrada(url, Map.of("User-Agent", UA));
                boolean gif = m.startsWith("GIF8"), foto = gif || m.startsWith("\u0089PNG") || m.startsWith("\u00FF\u00D8\u00FF") || m.startsWith("BM") && tipo.startsWith("image") || m.startsWith("RIFF") && m.startsWith("WEBP", 8) || m.startsWith("ftypavif", 4) || tipo.startsWith("image/") && !tipo.contains("svg");
                if (foto) { f.imagen = true; f.animada = gif; f.audio = null; return f; }
                if (tipo.startsWith("audio/") || tipo.startsWith("video/") || tipo.contains("mpegurl") || tipo.contains("application/ogg") || m.startsWith("#EXTM3U") || m.startsWith("ID3") || m.startsWith("OggS") || m.startsWith("fLaC") || m.startsWith("ftyp", 4) || m.startsWith("\u001AE\u00DF\u00A3") || !tipo.contains("html") && ext.matches("mp3|m4a|aac|wav|flac|ogg|oga|opus|mp4|m4v|webm|mkv|mov|avi|ts|m3u8|flv")) {
                    String icy = r.headers().firstValue("icy-name").orElse(null); if (icy != null) { f.titulo = icy; f.vivo = true; }
                    if (tipo.startsWith("audio/") && !tipo.contains("mpegurl") || m.startsWith("ID3") || m.startsWith("fLaC") || ext.matches("mp3|m4a|aac|wav|flac|oga|opus")) { if (!f.vivo) f.portada = f.video; f.video = null; } return f; }
                if (tipo.contains("html") || m.stripLeading().startsWith("<")) return new String(b, 0, n, StandardCharsets.UTF_8) + new String(in.readNBytes(600_000), StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException e) { /* que lo intente yt-dlp */ }
        return null;
    }
    private static String nombre(String ruta, String casa) {
        String n = ruta == null ? "" : ruta.replaceAll("/+$", ""); n = n.substring(n.lastIndexOf('/') + 1).replaceAll("\\.\\w{2,4}$", "").replace('_', ' ').replace("%20", " "); return n.isBlank() ? casa : n;
    }
    private static final Pattern META = Pattern.compile("<meta\\s[^>]*>", Pattern.CASE_INSENSITIVE), CLAVE = Pattern.compile("(?:property|name)\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE), VALOR = Pattern.compile("content\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')", Pattern.CASE_INSENSITIVE);
    /** Paginas que yt-dlp no conoce: se muestra la imagen o el video que la pagina ofrece para compartir. */
    static Fuente deLaPagina(String html, String url, boolean red) throws InterruptedException {
        Map<String, String> m = new LinkedHashMap<>(); Matcher t = META.matcher(html);
        while (t.find()) { Matcher k = CLAVE.matcher(t.group()), v = VALOR.matcher(t.group()); if (k.find() && v.find()) m.putIfAbsent(k.group(1).toLowerCase(Locale.ROOT), (v.group(1) != null ? v.group(1) : v.group(2)).replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")); }
        for (String k : new String[]{"og:video:secure_url", "og:video:url", "og:video", "og:audio", "og:image:secure_url", "og:image", "twitter:image"}) {
            String v = m.get(k); if (v == null || v.isBlank()) continue;
            try { v = Red.limpiar(Red.uri(url).resolve(Red.uri(v)).toString()); } catch (RuntimeException e) { continue; }
            if (v == null || !red && Red.privada(v)) continue; if (mirar(v, red) instanceof Fuente f) { String n = m.get("og:title"); if (n != null && !n.isBlank()) f.titulo = n; return f; }
        }
        return null;
    }

    // ------------------------------------------------------------------ yt-dlp
    private static Map<String, Object> preguntar(Programas p, String url) throws Falla, InterruptedException {
        List<String> o = new ArrayList<>(List.of(p.ytdlp().toString(), "--ignore-config", "--no-warnings", "--no-progress", "--no-playlist", "--playlist-items", "1", "--socket-timeout", "15", "--retries", "3", "--js-runtimes", "deno:" + p.deno(), "--ffmpeg-location", p.ffmpeg().toString(), "--cache-dir", p.carpeta().resolve("cache").toString(), "-J", "--", url)); Process pr = null;
        try {
            Process q = pr = Programas.abrir(o, p.carpeta(), null); String[] err = {""}; Thread e = new Thread(() -> { try { err[0] = Programas.texto(q.getErrorStream(), 20_000); } catch (IOException x) { /* cerrado */ } }, "Parlante yt-dlp errores"); e.setDaemon(true); e.start();
            Thread corte = new Thread(() -> { try { if (!q.waitFor(75, TimeUnit.SECONDS)) Programas.matar(q); } catch (InterruptedException x) { /* nada */ } }, "Parlante yt-dlp limite"); corte.setDaemon(true); corte.start();
            String s = Programas.texto(q.getInputStream(), 40 << 20); q.waitFor(); e.join(2000); int a = s.indexOf('{'); Map<String, Object> j = null;
            if (a >= 0) try { j = Json.mapa(Json.leer(s.substring(a))); } catch (IllegalArgumentException x) { /* incompleto */ }
            if (j != null && "playlist".equals(j.get("_type"))) { List<Object> l = Json.lista(j.get("entries")); j = l.isEmpty() ? null : Json.mapa(l.get(0)); }
            if (j == null || j.isEmpty() || Json.lista(j.get("formats")).isEmpty() && j.get("url") == null) throw traducir(err[0], j); return j;
        } catch (IOException e) { throw new Falla("programa", e.getMessage()); } finally { if (pr != null && pr.isAlive()) Programas.matar(pr); }
    }
    static Falla traducir(String err, Map<String, Object> j) {
        String l = ""; for (String x : err.split("\\R")) if (x.startsWith("ERROR:")) { l = x.substring(6).trim(); break; } String m = l.toLowerCase(Locale.ROOT); String corto = l.replaceAll("^\\[[^\\]]*\\]\\s*", "").replaceAll("\\s*[;.] (please report|confirm you are).*$", ""); if (corto.length() > 160) corto = corto.substring(0, 160) + "...";
        if (m.contains("not a bot") || m.contains("429")) return new Falla("robot", corto); if (m.contains("drm")) return new Falla("drm", corto);
        if (m.contains("offline") || m.contains("not currently live") || m.contains("is not live") || m.contains("begin in") || m.contains("premieres in") || j != null && "is_upcoming".equals(j.get("live_status"))) return new Falla("apagado", corto);
        if (m.contains("private") || m.contains("log in") || m.contains("login") || m.contains("sign in") || m.contains("members") || m.contains("cookies") || m.contains("subscri")) return new Falla("cuenta", corto);
        if (m.contains("unsupported url") || m.contains("no video") || m.contains("no media") || m.contains("no formats") || m.contains("unable to extract") && m.contains("generic")) return new Falla("no_encontrado", corto);
        if (m.contains("unable to download") || m.contains("timed out") || m.contains("getaddrinfo") || m.contains("resolve host") || m.contains("connection")) return new Falla("conexion", corto);
        return new Falla(l.isEmpty() ? "no_encontrado" : "otro", corto);
    }
    static boolean vivo(Map<String, Object> j) { return Boolean.TRUE.equals(j.get("is_live")) || "is_live".equals(j.get("live_status")); }

    /** Elige el video y el audio que convienen de todo lo que ofrece la pagina. */
    static Fuente armar(Map<String, Object> j, int altura) throws Falla {
        Fuente f = new Fuente(); f.titulo = java.util.Objects.requireNonNullElse(Json.texto(j.get("title")), ""); f.vivo = vivo(j); f.duracion = f.vivo ? 0 : Json.numero(j.get("duration"), 0);
        if (f.vivo) { String s = f.titulo.replaceAll(" \\d{4}-\\d\\d-\\d\\d \\d\\d:\\d\\d$", ""); f.titulo = s; }
        List<Object> l = Json.lista(j.get("formats")); if (l.isEmpty()) l = List.of(j); Map<String, Object> bv = null, bc = null, ba = null; double pv = -1e18, pc = -1e18, pa = -1e18; boolean drm = false;
        for (Object o : l) {
            Map<String, Object> m = Json.mapa(o); String u = Json.texto(m.get("url")), pr = java.util.Objects.requireNonNullElse(Json.texto(m.get("protocol")), "https"), vc = Json.texto(m.get("vcodec")), ac = Json.texto(m.get("acodec"));
            if (Boolean.TRUE.equals(m.get("has_drm"))) { drm = true; continue; } if (u == null || !(pr.equals("http") || pr.equals("https") || pr.startsWith("m3u8")) || !u.startsWith("http")) continue;
            boolean v = !"none".equals(vc) && !"audio only".equals(Json.texto(m.get("resolution"))), a = !"none".equals(ac); if (!v && !a) continue; double tbr = Json.numero(m.get("tbr"), Json.numero(m.get("abr"), 0)), pref = Json.numero(m.get("preference"), 0), lang = Json.numero(m.get("language_preference"), 0);
            if (!v) { double k = Math.min(Json.numero(m.get("abr"), tbr), 170) + lang * 1000 + Json.numero(m.get("quality"), 0) + (pr.startsWith("m3u8") && !f.vivo ? -60 : 0); if (String.valueOf(m.get("format_id")).contains("drc")) k -= 50; if (k > pa) { pa = k; ba = m; } continue; }
            double h = Json.numero(m.get("height"), 0), w = Json.numero(m.get("width"), 0); if (w > 0 && h > w) h = w; double k = h <= 0 ? -3000 : h <= altura ? h - altura : -(h - altura) * 1.5 - 400; // el mas alto que no se pase
            String c = vc == null ? "" : vc.toLowerCase(Locale.ROOT); k += c.startsWith("avc") || c.startsWith("h264") ? 30 : c.startsWith("vp") ? 15 : 0; k += Math.min(tbr, 6000) / 1000 + pref + lang * 50; if (c.startsWith("theora") || c.startsWith("images")) k -= 5000;
            if (a && k > pc) { pc = k; bc = m; } if (k > pv) { pv = k; bv = m; }
        }
        if (bc != null && (bv == bc || ba == null && bv == null || f.vivo && pc > pv - 400 || pc >= pv - 60)) f.video = f.audio = entrada(bc, j); else if (bv != null) { f.video = entrada(bv, j); f.audio = ba == null ? f.video : entrada(ba, j); } else if (ba != null) f.audio = entrada(ba, j);
        if (f.video == null && f.audio == null) throw new Falla(drm ? "drm" : "no_encontrado", "");
        String t = Json.texto(j.get("thumbnail")); if (t == null) for (Object o : Json.lista(j.get("thumbnails"))) { String u = Json.texto(Json.mapa(o).get("url")); if (u != null) t = u; } if (f.video == null && t != null && t.startsWith("http")) f.portada = new Fuente.Entrada(t, Map.of("User-Agent", UA)); return f;
    }
    private static Fuente.Entrada entrada(Map<String, Object> m, Map<String, Object> j) {
        Map<String, String> h = new LinkedHashMap<>(); Map<String, Object> c = Json.mapa(m.get("http_headers") != null ? m.get("http_headers") : j.get("http_headers")); for (var e : c.entrySet()) if (e.getValue() instanceof String s && !e.getKey().equalsIgnoreCase("Accept-Encoding")) h.put(e.getKey(), s); h.putIfAbsent("User-Agent", UA);
        String k = Json.texto(m.get("cookies") != null ? m.get("cookies") : j.get("cookies")); if (k != null) { StringBuilder b = new StringBuilder(); for (String x : k.split(";\\s*")) if (x.contains("=") && !x.matches("(?i)(domain|path|expires|max-age|samesite|version)=.*")) b.append(b.isEmpty() ? "" : "; ").append(x); if (!b.isEmpty()) h.put("Cookie", b.toString()); }
        return new Fuente.Entrada(Json.texto(m.get("url")), h);
    }
}
