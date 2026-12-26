package parlante;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Lado del servidor: sabe donde esta cada parlante (en el piso, encima de alguien o tirado) y se lo cuenta a los que estan cerca. */
public final class Central {
    /** Un poco mas que el alcance del sonido, para que ya este cargado al entrar. */ private static final double AVISO = Parlantes.RADIO + 14;
    private static final class Ficha { Ajustes a; Entity donde, antes, copia; int lugar; long visto, vistoAntes; int sello, ultimo; final Map<UUID, long[]> avisados = new HashMap<>(); }
    private static final Map<UUID, Ficha> FICHAS = new HashMap<>(); private static long ahora;
    /** Parlantes que se perdieron de vista hace poco (en un cofre, o en el cursor del modo creativo): siguen donde habian quedado. */ private static final Map<UUID, Ajustes> VIEJOS = new java.util.LinkedHashMap<>();

    private Central() { }
    public static long ahora() { return ahora; }
    public static void limpiar() { FICHAS.clear(); VIEJOS.clear(); }
    /** Para la prueba. */ public static int cuantos() { return FICHAS.size(); }

    /** Anota que el parlante sigue ahi. Falso si el mismo parlante esta en dos lados a la vez (una copia del modo creativo). */
    static boolean anotar(Ajustes a, int lugar, Entity e) {
        Ficha f = FICHAS.computeIfAbsent(a.id, k -> new Ficha()); if (f.copia == e) { f.copia = null; return false; }
        if (f.donde != null && f.donde != e) { boolean dos = f.antes == e && ahora - f.vistoAntes < 25 && !f.donde.isRemoved(); if (dos) f.copia = f.donde; /* el que estaba primero es el verdadero */ f.antes = f.donde; f.vistoAntes = dos ? -100 : f.visto; f.sello++; }
        if (f.lugar != lugar) f.sello++; f.a = a; f.donde = e; f.lugar = lugar; f.visto = ahora; return true;
    }
    /** El parlante cambia de lugar a proposito. */
    static void soltar(UUID id) { Ficha f = FICHAS.get(id); if (f != null) { f.donde = f.antes = f.copia = null; f.sello++; } }
    /** Los ajustes vivos de un objeto; si es nuevo le pone numero. */
    static Ajustes de(ItemStack s) {
        UUID id = Ajustes.idDe(s); if (id != null) { Ficha f = FICHAS.get(id); if (f != null) return f.a; Ajustes v = VIEJOS.remove(id); if (v != null) { v.posicion(v.quieto, ahora); v.medido = false; v.version++; return v; } }
        var t = Ajustes.datos(s); Ajustes a = t == null ? new Ajustes() : Ajustes.leer(t, ahora); if (id == null) a.escribir(s, ahora); return a;
    }
    private static void copia(ItemStack s) { Ajustes a = Ajustes.leer(Ajustes.datos(s), ahora); a.id = UUID.randomUUID(); a.sonando = false; a.escribir(s, ahora); }
    private static void objeto(ItemStack s, int lugar, Entity e) { Ajustes a = de(s); if (!anotar(a, lugar, e)) { copia(s); return; } if (a.sucio && ahora - a.cambio > 15) a.escribir(s, ahora); }

    public static void tick(MinecraftServer s) {
        ahora++;
        if (ahora % 4 == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            Inventory v = p.getInventory(); Set<UUID> aca = new HashSet<>(); for (int i = 0; i < v.getContainerSize(); i++) revisar(v.getItem(i), p, aca); revisar(p.containerMenu.getCarried(), p, aca);
        }
        if (ahora % 10 == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) for (ItemEntity e : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(AVISO), x -> x.getItem().is(Parlantes.item.get()))) if (Ajustes.idDe(e.getItem()) != null) objeto(e.getItem(), Mensajes.TIRADO, e);
        for (Iterator<Map.Entry<UUID, Ficha>> it = FICHAS.entrySet().iterator(); it.hasNext(); ) {
            var x = it.next(); Ficha f = x.getValue(); boolean fuera = ahora - f.visto > 30 || f.donde != null && f.donde.isRemoved() && ahora - f.visto > 12; if (fuera) { for (UUID u : f.avisados.keySet()) avisarFuera(s, u, x.getKey()); it.remove(); if (f.donde == null || !(f.donde instanceof ParlanteEntity)) { f.a.quieto = f.a.posicion(f.visto); VIEJOS.put(x.getKey(), f.a); if (VIEJOS.size() > 200) VIEJOS.remove(VIEJOS.keySet().iterator().next()); } continue; } if (f.donde != null) avisar(s, f);
        }
    }
    private static void revisar(ItemStack i, ServerPlayer p, Set<UUID> aca) { if (i.isEmpty() || !i.is(Parlantes.item.get())) return; UUID id = Ajustes.idDe(i); if (id != null && !aca.add(id)) { copia(i); return; } objeto(i, Mensajes.JUGADOR, p); }
    private static void avisarFuera(MinecraftServer s, UUID jugador, UUID id) { ServerPlayer p = s.getPlayerList().getPlayer(jugador); if (p != null) Parlantes.alCliente.accept(p, new Mensajes.Fuera(id)); }

    private static void avisar(MinecraftServer s, Ficha f) {
        Entity e = f.donde; Ajustes a = f.a; ServerLevel l = (ServerLevel) e.level(); Set<UUID> cerca = null;
        for (ServerPlayer p : l.players()) {
            double d = p.distanceToSqr(e); long[] v = f.avisados.get(p.getUUID()); if (p != e && d > (v == null ? AVISO * AVISO : (AVISO + 6) * (AVISO + 6))) continue; if (cerca == null) cerca = new HashSet<>(); cerca.add(p.getUUID());
            if (v == null) f.avisados.put(p.getUUID(), v = new long[]{-1, 0}); if (v[0] == f.sello && ahora - v[1] < 40) continue; v[0] = f.sello; v[1] = ahora;
            Parlantes.alCliente.accept(p, new Mensajes.Estado(a.id, a.url, a.sonando, a.repetir, p.getUUID().equals(a.quien), a.posicion(ahora), a.volumen, a.pantalla, a.version, f.lugar, e.getId(), e.getX(), e.getY(), e.getZ()));
        }
        if (cerca == null || cerca.size() < f.avisados.size()) for (Iterator<UUID> it = f.avisados.keySet().iterator(); it.hasNext(); ) { UUID u = it.next(); if (cerca == null || !cerca.contains(u)) { avisarFuera(s, u, a.id); it.remove(); } }
    }

    /** Un jugador toco algo en la interfaz, o su computadora avisa que el video empezo o termino. */
    public static void accion(Mensajes.Accion m, ServerPlayer p) {
        Ajustes a; Ficha f;
        if (m.que() >= Mensajes.EMPEZO) {
            f = FICHAS.get(m.id()); if (f == null || f.donde == null || !f.avisados.containsKey(p.getUUID()) || f.a.version != m.version() || !Double.isFinite(m.valor())) return; a = f.a;
            if (m.que() == Mensajes.EMPEZO) { if (a.medido && !(a.repetir && m.valor() < 1 && a.posicion(ahora) > 3)) return; /* con repetir, cada vuelta empieza la cuenta de nuevo */ a.medido = true; if (m.valor() <= a.posicion(ahora) + 1) a.posicion(m.valor(), ahora); } // tardo en cargar: la cuenta arranca recien ahora
            else if (a.sonando && !a.repetir) { a.sonando = false; a.posicion(0, ahora); f.sello++; a.sucio = true; a.cambio = ahora; }
            return;
        }
        if (m.donde() >= 0) { if (!(p.level().getEntity(m.donde()) instanceof ParlanteEntity e) || e.isRemoved() || p.distanceToSqr(e) > 100 || p.isSpectator()) return; a = e.ajustes(); }
        else { int i = -1 - m.donde(); Inventory v = p.getInventory(); if (i >= v.getContainerSize() || !v.getItem(i).is(Parlantes.item.get())) return; a = de(v.getItem(i)); }
        if (!a.id.equals(m.id())) return; f = FICHAS.get(a.id); double v = Double.isFinite(m.valor()) ? m.valor() : 0;
        switch (m.que()) {
            case Mensajes.PONER -> { String u = parlante.core.Red.limpiar(m.url()); if (u == null) return; a.url = u; a.quien = p.getUUID(); a.posicion(0, ahora); a.sonando = true; a.version++; a.medido = false; }
            case Mensajes.SONAR -> { if (a.url.isEmpty() || a.sonando) return; double x = a.posicion(ahora); a.sonando = true; a.posicion(x, ahora); }
            case Mensajes.PAUSAR -> { double x = m.version() == a.version && v > 0 ? v : a.posicion(ahora); a.sonando = false; a.posicion(x, ahora); }
            case Mensajes.SALTAR -> { a.posicion(v, ahora); a.version++; a.medido = false; }
            case Mensajes.VOLUMEN -> a.volumen = Ajustes.entre((float) v, 0, 1);
            case Mensajes.REPETIR -> a.repetir = v > 0;
            case Mensajes.PANTALLA -> a.pantalla = Ajustes.entre((float) v, Ajustes.MINIMA, Ajustes.MAXIMA);
            case Mensajes.QUITAR -> { a.url = ""; a.sonando = false; a.posicion(0, ahora); a.version++; }
            default -> { return; }
        }
        a.sucio = true; a.cambio = ahora; if (f != null) f.sello++;
    }
}
