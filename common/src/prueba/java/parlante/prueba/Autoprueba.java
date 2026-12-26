package parlante.prueba;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.InteractionHand;
import parlante.*;
import parlante.client.*;
import parlante.core.Medio;
import parlante.core.Programas;

/** Prueba corta para NeoForge y Forge: baja los programas, pone un video en la mano, lo apoya y lo agarra. No va en el mod. */
public final class Autoprueba {
    private static int t, mal, quieto; private static ParlanteClient.Uno u;
    private static void ok(String que, boolean v) { System.out.println("[Parlante] " + (v ? "BIEN  " : "MAL   ") + que + (v || u == null ? "" : " [" + u.medio.estado() + " " + u.medio.clave + " " + u.medio.detalle + "]")); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ParlanteEntity en(Minecraft m) { for (var e : m.level.entitiesForRendering()) if (e instanceof ParlanteEntity p && p.pantallaDe == null) return p; return null; }
    public static void tick(Minecraft m) {
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; if (t > 60 && t < 100 && !ParlanteClient.programas.listo()) { if (ParlanteClient.programas.estado == Programas.Estado.FALTAN) ParlanteClient.programas.bajar(); if (++quieto < 6000 && ParlanteClient.programas.estado != Programas.Estado.ERROR) return; }
        t++; int s = m.player.getInventory().getSelectedSlot();
        switch (t) {
            case 60 -> { cmd(m, "tp @p 0.5 -60 0.5 0 0"); cmd(m, "gamemode survival @a"); cmd(m, "time set 2500"); cmd(m, "give @p parlante_portatil:parlante"); cmd(m, "fill -4 -61 2 4 -61 7 spruce_planks"); }
            case 110 -> { ok("bajo los programas " + ParlanteClient.programas.error, ParlanteClient.programas.listo()); ok("tiene el parlante", m.player.getMainHandItem().is(Parlantes.item.get())); m.player.setXRot(-40); m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND); }
            case 115 -> { ok("abre la interfaz", m.gui.screen() instanceof ParlanteScreen); m.gui.setScreen(null); var id = Ajustes.idDe(m.player.getMainHandItem()); ok("el servidor le puso numero", id != null); if (id != null) Parlantes.alServidor.accept(new Mensajes.Accion(-1 - s, id, Mensajes.PONER, 0, 0, "http://127.0.0.1:8099/v.mp4")); }
            case 300 -> { u = ParlanteClient.de(Ajustes.idDe(m.player.getMainHandItem())); ok("suena en la mano", u != null && u.medio.estado() == Medio.Estado.SONANDO); ok("sin pantalla en la mano", ParlanteRenderer.pantallas == 0); System.out.println("[Parlante] FOTO"); }
            case 360 -> { m.player.setXRot(28); }
            case 365 -> { if (m.hitResult instanceof net.minecraft.world.phys.BlockHitResult h) m.gameMode.useItemOn(m.player, InteractionHand.MAIN_HAND, h); }
            case 385 -> { ok("quedo en el piso", en(m) != null); m.player.setXRot(-5); }
            case 460 -> { u = en(m) == null ? null : ParlanteClient.de(en(m).getId()); ok("sigue sonando", u != null && u.medio.estado() == Medio.Estado.SONANDO && u.medio.posicion() > 5); ok("se ve la pantalla", u != null && u.conImagen() && ParlanteRenderer.pantallas > 5); if (u != null) Parlantes.alServidor.accept(new Mensajes.Accion(en(m).getId(), u.estado.id(), Mensajes.SALTAR, u.estado.version(), 60, "")); System.out.println("[Parlante] FOTO2"); }
            case 480 -> m.player.setYRot(180);
            case 530 -> { ok("la pantalla lo sigue", u != null && u.vuelo.siguiendo); ParlanteRenderer.pantallas = 0; }
            case 550 -> { ok("se ve de espaldas al parlante", ParlanteRenderer.pantallas > 0); m.player.setYRot(0); }
            case 560 -> { ok("adelanta", u != null && u.medio.posicion() > 60 && u.medio.posicion() < 68); if (en(m) != null) m.gameMode.attack(m.player, en(m)); }
            case 590 -> { ok("se agarra con un golpe", en(m) == null && m.player.getInventory().contains(x -> x.is(Parlantes.item.get()))); ok("en la mano sigue", u != null && u.medio.estado() == Medio.Estado.SONANDO && u.estado.lugar() == Mensajes.JUGADOR); System.out.println("[Parlante] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
