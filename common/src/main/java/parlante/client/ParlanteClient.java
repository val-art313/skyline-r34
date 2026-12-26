package parlante.client;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import parlante.Mensajes;
import parlante.ParlanteEntity;
import parlante.Parlantes;
import parlante.core.Medio;
import parlante.core.Programas;

/** Lado del jugador: reproduce lo que pasan los parlantes que hay cerca. */
public final class ParlanteClient {
    private static final Map<UUID, Uno> CERCA = new HashMap<>(); public static Programas programas; private static int ticks; private static final java.util.concurrent.atomic.AtomicInteger NUMERO = new java.util.concurrent.atomic.AtomicInteger(-770000);
    private ParlanteClient() { }

    /** Un parlante cercano y su reproductor. */
    public static final class Uno {
        public Mensajes.Estado estado; final SonidoAL sonido = new SonidoAL(); public final Medio medio; final Pantalla pantalla = new Pantalla(); public final Vuelo vuelo = new Vuelo(); private ParlanteEntity cartel; private int version = -1; private String url = ""; private double espera; private boolean esperando, avisado; int callado; float ancho, alto; public float volumen;
        private Uno() { medio = new Medio(programas, sonido, false); }

        private void recibir(Mensajes.Estado e) {
            boolean nuevo = estado == null; estado = e; callado = 0; medio.red(e.mio()); medio.repetir(e.repetir());
            if (nuevo || !e.url().equals(url) || e.version() != version && medio.estado() == Medio.Estado.ERROR) { url = e.url(); version = e.version(); espera = e.pos(); esperando = !url.isEmpty(); avisado = false; medio.parar(); pantalla.apagar(); } else if (e.version() != version) { version = e.version(); avisado = false; if (esperando) espera = e.pos(); else medio.saltar(e.pos()); }
        }
        private void tick(Minecraft mc) {
            boolean sonar = estado.sonando() && !mc.isPaused(); if (esperando && programas.listo()) { esperando = false; double d = espera; medio.altura(Opciones.calidad); medio.poner(url, d, sonar); }
            medio.altura(Opciones.calidad); medio.sonar(sonar); medio.avanzar(); if (medio.estado() == Medio.Estado.ERROR) pantalla.apagar(); else dibujar(); Vec3 en = lugar(mc); boolean mio = estado.lugar() == Mensajes.JUGADOR && mc.player != null && estado.entidad() == mc.player.getId();
            double d = mio ? 0 : mc.player.getEyePosition().distanceTo(en); volumen = (float) (estado.volumen() * Math.max(0, 1 - d / Parlantes.RADIO)); sonido.poner(volumen * mc.options.getSoundSourceVolume(SoundSource.RECORDS) * mc.options.getSoundSourceVolume(SoundSource.MASTER)); cartel(mc);
            if (medio.empezo()) Parlantes.alServidor.accept(new Mensajes.Accion(0, estado.id(), Mensajes.EMPEZO, version, medio.posicion(), "")); if (medio.estado() == Medio.Estado.FIN && estado.sonando() && !avisado) { avisado = true; Parlantes.alServidor.accept(new Mensajes.Accion(0, estado.id(), Mensajes.TERMINO, version, 0, "")); }
        }
        /** El centro del parlante, o la mano de quien lo lleva. */
        Vec3 lugar(Minecraft mc) { Entity e = mc.level == null ? null : mc.level.getEntity(estado.entidad()); if (e == null) return new Vec3(estado.x(), estado.y() + .3, estado.z()); return e.position().add(0, estado.lugar() == Mensajes.JUGADOR ? 1.1 : .3, 0); }
        void dibujar() { if (medio.estado() == Medio.Estado.ERROR) return; if (estado.lugar() == Mensajes.PISO) pantalla.avanzar(medio); else pantalla.guardar(medio); }
        private void cerrar() { medio.cerrar(); pantalla.cerrar(); if (cartel != null) { cartel.discard(); cartel = null; } }
        /** Una entidad que solo existe en esta computadora y va siempre con el jugador: el juego no dibuja las que quedan en zonas que no se ven, y la pantalla tiene que verse igual. */
        private void cartel(Minecraft mc) {
            if (estado.lugar() != Mensajes.PISO || pantalla.id() == null || !(mc.level.getEntity(estado.entidad()) instanceof ParlanteEntity)) { if (cartel != null) { cartel.discard(); cartel = null; vuelo.reiniciar(); } return; }
            Vec3 p = mc.gameRenderer.mainCamera().position(); if (cartel == null || cartel.isRemoved() || cartel.level() != mc.level) { cartel = new ParlanteEntity(Parlantes.entidad.get(), mc.level); cartel.pantallaDe = estado.id(); cartel.setId(NUMERO.decrementAndGet()); cartel.snapTo(p.x, p.y, p.z); mc.level.addEntity(cartel); }
            cartel.setPos(p.x, p.y, p.z); cartel.setOldPosAndRot();
        }
        boolean oye() { return estado.sonando() && medio.estado() == Medio.Estado.SONANDO && !medio.imagen() && volumen > .01F; }
        /** Para la prueba. */ public static void modo(int m) { Opciones.modo = m; } public int subidos() { return pantalla.subidos; } public float real() { return sonido.real(); } public boolean conImagen() { return pantalla.id() != null; } public long mandados() { return SonidoAL.mandados; } public long fuerza() { return SonidoAL.fuerza; }
    }

    public static void init(Path juego) {
        Path d = juego.resolve("parlante_portatil"); Opciones.leer(d.resolve("opciones.properties")); String otra = System.getProperty("parlante.programas"); programas = new Programas(otra != null ? Path.of(otra) : d);
        Parlantes.abrir = n -> Minecraft.getInstance().gui.setScreen(new ParlanteScreen(n));
    }
    public static void on(Mensajes.Estado e) { if (Minecraft.getInstance().level != null) CERCA.computeIfAbsent(e.id(), k -> new Uno()).recibir(e); }
    public static void on(Mensajes.Fuera f) { Uno u = CERCA.remove(f.id()); if (u != null) u.cerrar(); }

    public static void tick(Minecraft mc) {
        if (mc.level == null) { if (!CERCA.isEmpty()) { CERCA.values().forEach(Uno::cerrar); CERCA.clear(); } return; } boolean musica = false;
        for (Iterator<Uno> it = CERCA.values().iterator(); it.hasNext(); ) { Uno u = it.next(); if (!mc.isPaused() && ++u.callado > 200) { u.cerrar(); it.remove(); continue; } u.tick(mc); musica |= u.oye(); }
        if (++ticks % 20 == 0) { if (musica) mc.getMusicManager().stopPlaying(); if (!CERCA.isEmpty()) programas.actualizar(); }
    }
    public static Uno de(UUID id) { return id == null ? null : CERCA.get(id); }
    public static Uno de(int entidad) { for (Uno u : CERCA.values()) if (u.estado.entidad() == entidad && u.estado.lugar() == Mensajes.PISO) return u; return null; }
    /** Que numero de pantalla es esta entre las que se ven, para que dos parlantes no se tapen. */ static int turno(Uno u) { int n = 0; for (Uno o : CERCA.values()) if (o != u && o.cartel != null && o.estado.id().compareTo(u.estado.id()) < 0) n++; return n; }

    /** El cartelito que aparece arriba del parlante mientras no hay nada para ver. */
    static Component aviso(int entidad) {
        Uno u = de(entidad); if (u == null || u.estado.url().isEmpty() || !programas.listo() && programas.estado != Programas.Estado.BAJANDO && !u.estado.sonando()) return null; if (!programas.listo()) return texto(programas.estado == Programas.Estado.BAJANDO ? "bajando" : "activar"); Medio.Estado e = u.medio.estado();
        return switch (e) { case BUSCANDO, CARGANDO -> u.pantalla.id() != null && e == Medio.Estado.CARGANDO ? null : texto("cargando"); case ERROR -> texto("falla." + u.medio.clave).copy().withStyle(ChatFormatting.RED); default -> null; };
    }
    static Component texto(String c, Object... a) { return Component.translatable("parlante_portatil." + c, a); }
}
