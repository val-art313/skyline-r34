package arsenal.prueba;

import arsenal.*;
import arsenal.cliente.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.entity.LivingEntity;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal, tiros, server, dibujo; private static boolean acepto; private static float vida = -1;
    private static void ok(String que, boolean v) { System.out.println("[Arsenal] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static void medir(Minecraft m) { IntegratedServer v = m.getSingleplayerServer(); v.execute(() -> { vida = 0; for (var e : v.overworld().getAllEntities()) if (e instanceof LivingEntity l && e.getType().toString().contains("husk")) vida = l.getHealth(); }); }
    public static void tick(Minecraft m) {
        if (!acepto && m.level == null && m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof net.minecraft.client.gui.components.AbstractButton q && q.getMessage().getString().startsWith("I Know")) { acepto = true; q.onPress(null); return; }
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { for (String s : new String[]{"difficulty normal", "gamemode survival @a", "tp @p 0.5 -60 0.5 0 5", "time set 2500", "item replace entity @p weapon.mainhand with arsenal_vivo:ak12", "summon husk 0.5 -60 8.5 {NoAI:1b}"}) cmd(m, s); }
            case 120 -> { ok("llega el arma", Arsenal.de(m.player.getMainHandItem()) != null); ok("se dibuja en la pantalla", Dibujo.enPantalla > 0); tiros = Cliente.tiros; server = Disparo.tiros; medir(m); m.player.setYRot(0); m.player.setXRot(3); m.options.keyAttack.setDown(true); }
            case 126 -> System.out.println("[Arsenal] FOTO");
            case 160 -> { m.options.keyAttack.setDown(false); medir(m); }
            case 170 -> { int n = Cliente.tiros - tiros, k = Disparo.tiros - server; ok("tira: " + n, n > 15); ok("el servidor tira igual: " + k, Math.abs(n - k) < 2); ok("le pego: queda " + vida, vida < 20); ok("vuelve el aviso", Cliente.golpes > 0); cmd(m, "item replace entity @p weapon.mainhand with arsenal_vivo:escopeta"); m.options.setCameraType(CameraType.THIRD_PERSON_FRONT); dibujo = Dibujo.enCuerpo; tiros = Cliente.tiros; }
            case 215 -> m.options.keyAttack.setDown(true);
            case 218 -> m.options.keyAttack.setDown(false);
            case 230 -> { ok("la escopeta tira una vez", Cliente.tiros - tiros == 1); ok("se dibuja en el cuerpo", Dibujo.enCuerpo > dibujo); System.out.println("[Arsenal] Cuerpo Vivo: " + Convive.hayCuerpo()); System.out.println("[Arsenal] FOTO2"); }
            case 280 -> { m.options.setCameraType(CameraType.FIRST_PERSON); m.player.setXRot(70); }
            case 310 -> { ok("mirando para abajo el arma va en el cuerpo si esta Cuerpo Vivo", Convive.brazosEnCuerpo() == Convive.hayCuerpo()); System.out.println("[Arsenal] FOTO3"); }
            case 350 -> { ok("sigue vivo", m.player.isAlive()); System.out.println("[Arsenal] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
