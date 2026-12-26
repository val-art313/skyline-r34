package parlante.core;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Lo que esta pasando un parlante: busca el link, lo decodifica y lleva la cuenta del tiempo. Se usa desde un solo hilo. */
public final class Medio {
    public enum Estado { NADA, BUSCANDO, CARGANDO, SONANDO, PAUSA, FIN, ERROR }
    private static final ExecutorService HILOS = Executors.newCachedThreadPool(r -> { Thread t = new Thread(r, "Parlante busca"); t.setDaemon(true); return t; });

    private final Programas programas; private final Sonido sonido; private boolean red;
    private volatile Estado estado = Estado.NADA; public String url = ""; private int altura = 720; private boolean sonar; public String clave = "", detalle = "";
    private volatile Fuente fuente; private Flujo flujo, tapa; private double inicio, desfase, t, pendiente = -1; private long antes, desdePausa, carga; private int turno, intentos; private boolean arranco, repetir; private boolean visto;
    /** Se cumple una vez por cada comienzo de verdad: sirve para que el servidor sepa cuanto tardo. */ private boolean empezo;

    public Medio(Programas p, Sonido s, boolean red) { programas = p; sonido = s; this.red = red; }

    public Estado estado() { return estado; }
    public double posicion() { return t; }
    public double duracion() { Fuente f = fuente; if (f == null || f.vivo || f.imagen) return 0; if (f.duracion <= 0 && flujo != null && flujo.duracion > 0) f.duracion = flujo.duracion; return f.duracion; }
    public String titulo() { Fuente f = fuente; return f == null ? "" : f.titulo; }
    public boolean vivo() { Fuente f = fuente; return f != null && f.vivo; }
    public boolean imagen() { Fuente f = fuente; return f != null && f.imagen; }
    public boolean conVideo() { return flujo != null && flujo.conVideo() || tapa != null && tapa.conVideo(); }
    public boolean empezo() { boolean e = empezo; empezo = false; return e; }
    public void repetir(boolean si) { repetir = si; }
    public void red(boolean si) { red = si; }

    public void poner(String link, double pos, boolean sonar) {
        parar(); url = link; this.sonar = sonar; t = pos; fuente = null; intentos = 0; if (url.isEmpty()) return; buscar(pos, false);
    }
    public void parar() { turno++; cortar(); if (tapa != null) { tapa.cerrar(); tapa = null; } fuente = null; estado = Estado.NADA; t = 0; clave = detalle = ""; url = ""; }
    private void cortar() { if (flujo != null) { registro = flujo.errores(); flujo.cerrar(); flujo = null; } sonido.vaciar(); arranco = visto = false; }

    private void buscar(double pos, boolean denuevo) {
        int yo = ++turno; estado = Estado.BUSCANDO; pendiente = pos; clave = detalle = ""; String u = url; int h = altura; boolean r = red; if (denuevo) Buscador.olvidar(u);
        HILOS.execute(() -> {
            Fuente f = null; Falla e = null; try { f = Buscador.buscar(programas, u, h, r); } catch (Falla x) { e = x; } catch (InterruptedException x) { return; } catch (RuntimeException x) { e = new Falla("otro", x.toString()); }
            Fuente ff = f; Falla ee = e; pasar(() -> { if (yo != turno) return; if (ee != null) { fallar(ee.clave, ee.detalle); return; } fuente = ff; abrir(pendiente); });
        });
    }
    private final java.util.concurrent.ConcurrentLinkedQueue<Runnable> avisos = new java.util.concurrent.ConcurrentLinkedQueue<>(); private void pasar(Runnable r) { avisos.add(r); }
    private void fallar(String c, String d) { cortar(); estado = Estado.ERROR; clave = c; detalle = d == null ? "" : d; }

    private void abrir(double pos) {
        cortar(); Fuente f = fuente; if (f.vivo || f.imagen) pos = 0; double d = duracion(); if (d > 0 && pos >= d - .3) pos = Math.max(0, d - .3); flujo = new Flujo(programas, f, pos, altura, red); if (f.portada != null && tapa == null) { Fuente p = new Fuente(); p.imagen = true; p.video = f.portada; tapa = new Flujo(programas, p, 0, altura, red); }
        inicio = t = pos; desfase = 0; pendiente = -1; estado = Estado.CARGANDO; carga = System.nanoTime(); arranco = false; sonido.pausar(true);
    }
    public void sonar(boolean si) {
        if (sonar == si) return; sonar = si; if (!si) { desdePausa = System.nanoTime(); if (estado == Estado.SONANDO) { estado = Estado.PAUSA; sonido.pausar(true); } return; }
        double seg = (System.nanoTime() - desdePausa) / 1e9; if (estado == Estado.FIN) saltar(0); else if (estado == Estado.ERROR) buscar(t, true); else if (estado == Estado.PAUSA) { if (vivo() && seg > 5 || seg > 45 && !imagen() || flujo == null) { if (fuente.vencida() || vivo()) buscar(t, true); else abrir(t); } else { estado = Estado.SONANDO; antes = System.nanoTime(); sonido.pausar(false); } }
    }
    public void saltar(double pos) {
        pos = Math.max(0, pos); intentos = 0; if (estado == Estado.NADA || vivo() || imagen()) return; t = pos; if (estado == Estado.BUSCANDO) { pendiente = pos; return; } if (fuente == null || fuente.vencida()) { buscar(pos, true); return; } abrir(pos);
    }
    public void altura(int h) { if (altura == h) return; altura = h; if (estado == Estado.NADA || fuente == null || imagen()) return; buscar(t, false); }

    /** Hay que llamarlo seguido (cada tick del juego y cada cuadro). */
    public void avanzar() {
        for (Runnable r; (r = avisos.poll()) != null; ) r.run(); if (flujo == null) return; Flujo f = flujo;
        if (f.nada() || f.vacio() && !arranco) { double d = duracion(); if (f.desde > .5 && !fuente.lento && !f.roto() && (d <= 0 || f.desde < d - 2)) { fuente.lento = true; abrir(f.desde); return; } if (f.desde > .5 && f.errores().contains("Output file is empty")) { terminar(f); return; } if (!programas.listo()) return; if (intentos++ < 1 && !fuente.imagen) { double p = t; buscar(p, true); return; } fallar(f.roto() && System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("linux") ? "linux" : "no_abre", resumen(f.errores())); return; }
        while (sonido.encolado() < 1) { byte[] b = f.sonido(); if (b == null) break; sonido.agregar(b); } if (f.terminado() && f.audioListo() <= 0) sonido.fin();
        long n = System.nanoTime(); double dt = Math.min(.25, (n - antes) / 1e9); antes = n;
        if (!arranco) {
            if (!f.hayFormato()) return; boolean v = !f.conVideo() || visto || f.videoListo() > 0 || f.terminado() || n - carga > 6e9 && sonido.encolado() > .5, a = !f.conAudio() || sonido.encolado() > .3 || f.terminado() || f.trabado();
            if (!v || !a) return; arranco = true; if (f.sinFinal && !fuente.imagen && fuente.duracion <= 0 && f.duracion <= 0) fuente.vivo = true; estado = sonar ? Estado.SONANDO : Estado.PAUSA; if (!sonar) desdePausa = n; empezo = true; sonido.pausar(!sonar); return;
        }
        if (estado != Estado.SONANDO || fuente.imagen) return; boolean oye = f.conAudio() && !(f.terminado() && sonido.encolado() <= 0 && f.audioListo() <= 0);
        if (!oye || sonido.encolado() <= 0 && f.trabado()) desfase += dt; double r = f.conAudio() ? inicio + sonido.sonado() + desfase : inicio + desfase; if (r > t || t - r > .5) t = r;
        if (intentos > 0 && t - inicio > 20) intentos = 0;
        if (f.vacio() && sonido.encolado() <= .02) terminar(f);
    }
    private void terminar(Flujo f) {
        double d = duracion(); if (vivo()) { if (intentos++ < 5 && (fuente.video != null || t > 60)) buscar(0, true); else { estado = Estado.FIN; cortar(); } return; } if (d > 0 && t < d - 6 && !f.nada() && intentos++ < 3) { buscar(t, true); return; }
        if (repetir) { saltar(0); return; } if (d > 0) t = d; estado = Estado.FIN; cortar();
    }
    private static String resumen(String e) { String u = ""; for (String l : e.split("\n")) { String s = l.trim(); if (s.contains("HTTP error") || s.contains("Server returned") || s.contains("Invalid data") || s.contains("rror opening") || s.contains("Failed") || s.contains("timed out")) u = s; } u = u.replaceAll("^\\[[^\\]]*\\]\\s*", "").replaceAll("https?://\\S+", "").trim(); return u.length() > 140 ? u.substring(0, 140) : u; }

    /** El cuadro nuevo que hay que mostrar, o null si sigue el de antes. Despues de usarlo va devolver(). */
    public Flujo.Cuadro cuadro() {
        if (tapa != null) { Flujo.Cuadro c = tapa.cuadro(1e9); if (c != null) return c; } if (flujo == null) return null; Flujo.Cuadro c = flujo.cuadro(!arranco || fuente != null && fuente.imagen && !fuente.animada ? inicio + .001 : fuente != null && fuente.imagen ? (System.nanoTime() - carga) / 1e9 : t); if (c != null) visto = true; return c;
    }
    public void devolver(Flujo.Cuadro c) { if (flujo != null) flujo.devolver(c.datos()); }
    /** Lo ultimo que dijo FFmpeg (para buscar errores). */ public String registro() { return (flujo != null ? flujo.errores() : registro) + (tapa != null && tapa.nada() ? "\nportada: " + tapa.errores() : ""); }
    private String registro = "";
    public void cerrar() { parar(); sonido.cerrar(); }
}
