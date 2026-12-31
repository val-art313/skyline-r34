package arsenal.prueba;

import arsenal.*;
import arsenal.cliente.*;
import arsenal.nucleo.Arma;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

/** Usa las dos armas en el juego de verdad, controla que todo ande y saca fotos. Con Cuerpo Vivo y los otros mods puestos prueba tambien eso. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private boolean cuerpo; private static final String[] IDS = {"ak12", "escopeta"};

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1280, 720); cuerpo = FabricLoader.getInstance().isModLoaded("cuerpo_vivo");
        try (TestSingleplayerContext w = c.worldBuilder().create()) {
            this.w = w; w.getConnection().waitForChunksRender();
            for (String s : new String[]{"/gamerule spawn_mobs false", "/gamerule show_advancement_messages false", "/gamerule send_command_feedback false", "/difficulty normal", "/time set 2500", "/weather clear 1000000", "/gamemode survival @p"}) cmd(s);
            var f = c.computeOnClient(m -> { m.options.renderDistance().set(8); m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(40);
            System.err.println("[Arsenal] Cuerpo Vivo: " + cuerpo + ", el mod lo encuentra: " + Convive.hayCuerpo()); ok("encuentra a Cuerpo Vivo si esta", Convive.hayCuerpo() == cuerpo);
            receta(); pantalla(); cadencia(); danio(); clicDerecho(); abajo(); posar(); afuera(); varios();
            System.err.println("[Arsenal] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
        }
    }

    private void receta() {
        for (String i : IDS) ok("la receta existe: " + i, s(v -> v.getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Arsenal.id(i)))));
        cmd("/give @p arsenal_vivo:ak12"); cmd("/give @p arsenal_vivo:escopeta"); espera(10); c.getInput().pressKey(o -> o.keyInventory); espera(8); foto("00-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(4);
        ir(20, 0); cmd("/setblock 20 -60 2 crafting_table"); mirar(0, 40); espera(10); tecla(o -> o.keyUse, 1); espera(8); ok("con el arma en la mano se abre la mesa", c.computeOnClient(m -> m.gui.screen() != null)); foto("00-mesa"); c.runOnClient(m -> m.player.closeContainer()); espera(5); cmd("/clear @p"); espera(5); String h = "iron_ingot", p = "gunpowder", t = "oak_planks"; fabricar("ak12", new String[]{h, h, "iron_block", "redstone", p, h, "", "", h}, 16); fabricar("escopeta", new String[]{h, h, "", t, p, h, "", t, t}, 24);
    }
    private void fabricar(String que, String[] cosas, int x) {
        StringBuilder b = new StringBuilder(); for (int i = 0; i < 9; i++) if (!cosas[i].isEmpty()) b.append(b.isEmpty() ? "" : ",").append("{Slot:").append(i).append("b,id:\"minecraft:").append(cosas[i]).append("\",count:1}");
        cmd("/setblock " + x + " -60 20 crafter[orientation=north_up]{Items:[" + b + "]}"); espera(4); cmd("/setblock " + (x + 1) + " -60 20 redstone_block"); espera(12);
        ok("se fabrica de verdad: " + que, s(v -> { for (Entity e : v.overworld().getAllEntities()) if (e instanceof net.minecraft.world.entity.item.ItemEntity i && Arsenal.de(i.getItem()) != null && Arsenal.de(i.getItem()).id.equals(que)) return true; return false; })); cmd("/kill @e[type=item]"); espera(3);
    }
    // ---- la pantalla
    private void pantalla() {
        vista(CameraType.FIRST_PERSON);
        for (String i : IDS) {
            boolean ak = i.equals("ak12"); ir(0, 0); mirar(0, 2); cmd("/clear @p"); espera(6); mano(i); for (int k = 0; k < 6; k++) { espera(4); foto("01-" + i + "-saca-" + k); } espera(20); foto("02-" + i + "-quieto"); int n = Dibujo.enPantalla; espera(3); ok("se dibuja en la pantalla: " + i, Dibujo.enPantalla > n);
            tecla(o -> o.keyAttack, 0); for (int k = 0; k < (ak ? 4 : 14); k++) { espera(1); foto("03-" + i + "-tira-" + k); } espera(25);
            mantener(o -> o.keyUse); espera(3); foto("04-" + i + "-apunta-a"); espera(12); ok("apunta: " + i, c.computeOnClient(m -> Cliente.vista.apuntando() > .98F)); foto("04-" + i + "-apunta-b"); tecla(o -> o.keyAttack, 0); espera(1); foto("04-" + i + "-apunta-tira-a"); espera(1); foto("04-" + i + "-apunta-tira-b"); espera(30); soltar(o -> o.keyUse); espera(14); ok("deja de apuntar: " + i, c.computeOnClient(m -> Cliente.vista.apuntando() < .02F));
            mirar(0, 2); mantener(o -> o.keyUp); espera(12); for (int k = 0; k < 3; k++) { foto("05-" + i + "-camina-" + k); espera(3); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 4; k++) { foto("06-" + i + "-corre-" + k); espera(2); } soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(20);
            c.getInput().pressKey(Cliente.recargar); for (int k = 0; k < 10; k++) { espera(ak ? 6 : 10); foto("07-" + i + "-carga-" + k); } ok("termina de cargar: " + i, hasta(5, () -> c.computeOnClient(m -> !Cliente.vista.cargando()))); espera(12); c.getInput().pressKey(Cliente.mirar); for (int k = 0; k < 6; k++) { espera(14); foto("08-" + i + "-mira-" + k); } espera(70);
        }
        // rafaga, de noche y en movimiento
        mano("ak12"); espera(40); cmd("/time set 18000"); espera(10); mantener(o -> o.keyAttack); espera(4); for (int k = 0; k < 6; k++) { espera(1); foto("09-noche-" + k); } soltar(o -> o.keyAttack); espera(10); mano("escopeta"); espera(40); tecla(o -> o.keyAttack, 0); espera(1); foto("09-noche-escopeta"); cmd("/time set 2500"); espera(20);
        c.runOnClient(m -> { m.options.mainHand().set(HumanoidArm.LEFT); m.options.broadcastOptions(); }); mano("ak12"); espera(40); ok("es zurdo", c.computeOnClient(m -> m.player.getMainArm() == HumanoidArm.LEFT)); foto("10-zurdo"); tecla(o -> o.keyAttack, 0); espera(1); foto("10-zurdo-tira"); mantener(o -> o.keyUse); espera(14); foto("10-zurdo-apunta"); soltar(o -> o.keyUse); vista(CameraType.THIRD_PERSON_BACK); espera(30); orbita(-40, 8, "10-zurdo-afuera"); c.runOnClient(m -> { m.options.mainHand().set(HumanoidArm.RIGHT); m.options.broadcastOptions(); }); vista(CameraType.FIRST_PERSON); espera(20);
    }
    // ---- no gasta municion y tira parejo; no pica bloques
    private void cadencia() {
        ir(60, 0); cmd("/fill 58 -60 2 62 -57 2 glass"); mano("ak12"); mirar(0, 5); espera(40); int a = Cliente.tiros, b = Disparo.tiros; float g0 = c.computeOnClient(m -> m.player.getXRot()); mantener(o -> o.keyAttack); espera(100); float g1 = c.computeOnClient(m -> m.player.getXRot()); foto("11-rafaga"); soltar(o -> o.keyAttack); espera(30); int n = Cliente.tiros - a, k = Disparo.tiros - b; float g2 = c.computeOnClient(m -> m.player.getXRot());
        System.err.printf("[Arsenal] AK en 100 ticks: %d tiros, el servidor hizo %d; la vista subio %.1f grados y volvio a %.1f%n", n, k, g0 - g1, g0 - g2); ok("la AK tira 10 por segundo", n >= 48 && n <= 53); ok("el servidor hace los mismos tiros", Math.abs(n - k) <= 1); ok("sin municion en el inventario", s(v -> { int q = 0; for (int i = 0; i < 36; i++) if (!j(v).getInventory().getItem(i).isEmpty()) q++; return q; }) == 1);
        ok("el arma sigue entera", c.computeOnClient(m -> Arsenal.de(m.player.getMainHandItem()) == Arma.AK12)); ok("no rompe el bloque de adelante", s(v -> !v.overworld().getBlockState(new net.minecraft.core.BlockPos(60, -59, 2)).isAir())); ok("el retroceso no se va al cielo", g0 - g1 < 40);
        mano("escopeta"); mirar(0, 5); espera(40); int e = Cliente.tiros, d = Disparo.tiros; mantener(o -> o.keyAttack); espera(100); soltar(o -> o.keyAttack); espera(20); ok("la escopeta tira una vez cada 18 ticks: " + (Cliente.tiros - e), Cliente.tiros - e >= 5 && Cliente.tiros - e <= 7); ok("y el servidor tambien", Disparo.tiros - d == Cliente.tiros - e);
        cmd("/gamemode creative @p"); espera(5); mano("ak12"); espera(40); mantener(o -> o.keyAttack); espera(20); soltar(o -> o.keyAttack); ok("en creativo tampoco rompe", s(v -> !v.overworld().getBlockState(new net.minecraft.core.BlockPos(60, -59, 2)).isAir())); cmd("/gamemode survival @p"); espera(5);
    }
    // ---- dano
    private float vida(String t) { return s(v -> { for (Entity e : v.overworld().getAllEntities()) if (e instanceof LivingEntity l && e.getType().toString().contains(t)) return l.isAlive() ? l.getHealth() : 0F; return 0F; }); }
    private void danio() {
        ir(100, 0); mano("ak12"); cmd("/summon husk 100.5 -60 12.5 {NoAI:1b,Rotation:[180f,0f]}"); espera(40); apuntarA(100.5, -59.2, 12.5); mantener(o -> o.keyUse); espera(14); float v0 = vida("husk"); tecla(o -> o.keyAttack, 0); espera(1); foto("12-le-pega"); espera(3); float v1 = vida("husk"); System.err.println("[Arsenal] husk: " + v0 + " -> " + v1); ok("la bala lastima", v0 - v1 > 4 && v0 - v1 < 7); espera(12);
        apuntarA(100.5, -58.28, 12.5); espera(2); tecla(o -> o.keyAttack, 0); espera(4); float v2 = vida("husk"); System.err.println("[Arsenal] a la cabeza: " + v1 + " -> " + v2); ok("a la cabeza duele mas", v1 - v2 > 8); ok("avisa que le dio", Cliente.golpes >= 2);
        apuntarA(100.5, -59.2, 12.5); mantener(o -> o.keyAttack); ok("lo mata", hasta(4, () -> vida("husk") <= 0)); soltar(o -> o.keyAttack); soltar(o -> o.keyUse); espera(25); cmd("/kill @e[type=!player]");
        cmd("/summon husk 100.5 -60 4.5 {NoAI:1b,Rotation:[180f,0f]}"); mano("escopeta"); espera(40); apuntarA(100.5, -59, 4.5); espera(2); v0 = vida("husk"); tecla(o -> o.keyAttack, 0); espera(1); foto("12-escopetazo"); espera(4); v1 = vida("husk"); System.err.println("[Arsenal] escopeta de cerca: " + v0 + " -> " + v1); ok("la escopeta de cerca mata de un tiro", v1 <= 0); espera(25); cmd("/kill @e[type=!player]");
        cmd("/summon husk 100.5 -60 26.5 {NoAI:1b,Rotation:[180f,0f]}"); espera(10); apuntarA(100.5, -59, 26.5); espera(2); tecla(o -> o.keyAttack, 0); espera(5); v1 = vida("husk"); System.err.println("[Arsenal] escopeta de lejos: 20 -> " + v1); ok("de lejos no", v1 > 10); cmd("/kill @e[type=!player]"); espera(20);
        cmd("/summon wolf 100.5 -60 4.5 {NoAI:1b}"); espera(5); s(v -> { for (Entity e : v.overworld().getAllEntities()) if (e instanceof TamableAnimal t) t.tame(j(v)); return 0; }); espera(5); v0 = vida("wolf"); apuntarA(100.5, -59.6, 4.5); espera(2); tecla(o -> o.keyAttack, 0); espera(5); ok("al perro propio no lo lastima", v0 > 0 && vida("wolf") == v0); cmd("/kill @e[type=!player]"); espera(5);
        cmd("/fill 98 -60 6 102 -57 6 stone"); cmd("/summon husk 100.5 -60 9.5 {NoAI:1b}"); mano("ak12"); espera(40); apuntarA(100.5, -59.2, 9.5); mantener(o -> o.keyAttack); espera(12); foto("12-contra-la-pared"); soltar(o -> o.keyAttack); espera(3); ok("no atraviesa las paredes", vida("husk") >= 20); cmd("/kill @e[type=!player]"); espera(5);
        cmd("/summon creeper 100.5 -60 4.5"); cmd("/fill 98 -60 6 102 -57 6 air"); espera(3); cmd("/kill @e[type=creeper]"); espera(5);
    }
    // ---- clic derecho: cofres y puertas andan; en lo demas apunta
    private void clicDerecho() {
        ir(140, 0); cmd("/setblock 140 -60 2 chest"); mano("ak12"); mirar(0, 45); espera(40); tecla(o -> o.keyUse, 1); espera(8); ok("abre el cofre", c.computeOnClient(m -> m.gui.screen() != null)); c.runOnClient(m -> m.player.closeContainer()); espera(6);
        cmd("/setblock 140 -60 2 air"); cmd("/setblock 140 -60 2 oak_door[half=lower]"); cmd("/setblock 140 -59 2 oak_door[half=upper]"); mirar(0, 25); espera(5); tecla(o -> o.keyUse, 1); espera(5); ok("abre la puerta", s(v -> v.overworld().getBlockState(new net.minecraft.core.BlockPos(140, -60, 2)).toString().contains("open=true"))); cmd("/fill 140 -59 2 140 -60 2 air");
        cmd("/item replace entity @p weapon.offhand with stone 5"); mirar(0, 60); espera(5); mantener(o -> o.keyUse); espera(14); ok("apuntando no pone bloques con la otra mano", s(v -> j(v).getOffhandItem().getCount()) == 5); soltar(o -> o.keyUse); cmd("/item replace entity @p weapon.offhand with air"); espera(12);
        mano("stone 5"); espera(10); tecla(o -> o.keyUse, 1); espera(5); ok("con otra cosa en la mano el clic es el de siempre", s(v -> j(v).getMainHandItem().getCount()) == 4); foto("13-piedra"); mano("air"); espera(5);
    }
    // ---- mirando para abajo
    private void abajo() {
        String t = cuerpo ? "20-abajo-" : "20-abajo-sin-cuerpo-"; vista(CameraType.FIRST_PERSON);
        for (String i : IDS) {
            ir(180, 0); mano(i); mirar(0, 0); espera(40); for (int a : new int[]{30, 50, 60, 70, 80, 90}) { mirar(0, a); espera(12); foto(t + i + "-" + a); } if (cuerpo) { ok("al mirar para abajo el arma va en las manos del cuerpo: " + i, Convive.brazosEnCuerpo()); int n = Dibujo.enCuerpo, k = Dibujo.enPantalla; espera(4); ok("y no queda otra en la pantalla: " + i, Dibujo.enCuerpo > n && Dibujo.enPantalla == k); }
            mirar(0, 65); espera(10); tecla(o -> o.keyAttack, 0); for (int k = 0; k < 4; k++) { espera(1); foto(t + i + "-tira-" + k); } espera(25); mirar(0, 65); mantener(o -> o.keyUse); espera(14); ok("apuntando al piso se ve la mira: " + i, !Convive.brazosEnCuerpo()); foto(t + i + "-apunta"); soltar(o -> o.keyUse); espera(16); if (cuerpo) ok("al soltar vuelve al cuerpo: " + i, Convive.brazosEnCuerpo());
            mantener(o -> o.keyUp); espera(12); for (int k = 0; k < 3; k++) { foto(t + i + "-camina-" + k); espera(3); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 3; k++) { foto(t + i + "-corre-" + k); espera(2); } soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(12); mantener(o -> o.keyShift); espera(12); foto(t + i + "-agachado"); soltar(o -> o.keyShift); espera(8);
        }
        equipo(true); espera(10); mirar(0, 65); espera(10); foto(t + "armadura"); equipo(false); mirar(0, 0); espera(12); ok("al levantar la vista vuelve a la pantalla", !Convive.brazosEnCuerpo());
    }
    // ---- otro jugador, quieto: la camara le da la vuelta
    private void posar() {
        vista(CameraType.FIRST_PERSON); cmd("/clear @p"); cmd("/gamemode spectator @p"); c.runOnClient(m -> m.gui.hud.toggle());
        for (String i : IDS) for (int k = 0; k < 3; k++) {
            int x = 200 + k * 10; cmd("/summon mannequin " + x + ".5 -60 40.5 {Rotation:[0f," + (k == 2 ? "-30f" : "0f") + "]}"); espera(4); cmd("/item replace entity @e[type=mannequin] weapon.mainhand with arsenal_vivo:" + i); espera(8); int id = s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("mannequin")) return e.getId(); return -1; }); String n = "25-" + i + (k == 0 ? "-listo-" : k == 1 ? "-apunta-" : "-arriba-");
            for (int a : new int[]{35, 90, 180, 270, 325}) { if (k > 0) { c.runOnClient(m -> { Cliente.recibir(new Eco(id, Pide.APUNTA, 1)); }); } double r = Math.toRadians(a); cmd(String.format(java.util.Locale.ROOT, "/tp @p %.2f -60.6 %.2f facing %d.5 -60.6 40.5", x + .5 - Math.sin(r) * 2.5, 40.5 + Math.cos(r) * 2.5, x)); espera(14); foto(n + a); }
            if (k == 1) { int g = i.equals("ak12") ? 0 : 1; c.runOnClient(m -> Cliente.recibir(new Eco(id, Pide.TIRO, g, new float[]{0, -.5F, 20}, new byte[]{0}))); foto(n + "tira"); espera(12); foto(n + "bomba"); c.runOnClient(m -> Cliente.recibir(new Eco(id, Pide.RECARGA, 0))); espera(22); foto(n + "carga"); }
            cmd("/kill @e[type=mannequin]"); espera(25);
        }
        c.runOnClient(m -> m.gui.hud.toggle()); cmd("/gamemode survival @p"); espera(5);
    }
    // ---- de afuera
    private void afuera() {
        for (String i : IDS) {
            ir(220, 0); mano(i); mirar(0, 0); vista(CameraType.THIRD_PERSON_BACK); espera(50); orbita(-35, 8, "30-" + i + "-quieto-frente"); orbita(80, 5, "30-" + i + "-quieto-izq"); orbita(-90, 5, "30-" + i + "-quieto-der"); orbita(160, 12, "30-" + i + "-quieto-atras");
            mantener(o -> o.keyUse); espera(14); orbita(-35, 8, "31-" + i + "-apunta-frente"); orbita(80, 5, "31-" + i + "-apunta-izq"); orbita(-90, 5, "31-" + i + "-apunta-der"); mirar(0, -40); espera(4); orbita(-80, 5, "31-" + i + "-apunta-arriba"); mirar(0, 40); espera(4); orbita(-80, 5, "31-" + i + "-apunta-abajo"); mirar(0, 0); espera(3); tecla(o -> o.keyAttack, 0); espera(1); orbita(-60, 8, "31-" + i + "-tira"); espera(1); orbita(-60, 8, "31-" + i + "-tira-b"); soltar(o -> o.keyUse); espera(12); orbita(60, 8, "31-" + i + "-bomba"); espera(40);
            mantener(o -> o.keyUp); espera(14); for (int k = 0; k < 3; k++) { orbita(-60, 8, "32-" + i + "-camina-" + k); espera(3); } mantener(o -> o.keySprint); espera(14); for (int k = 0; k < 4; k++) { orbita(-60, 8, "33-" + i + "-corre-" + k); espera(2); } soltar(o -> o.keySprint); soltar(o -> o.keyUp); espera(12);
            mantener(o -> o.keyShift); espera(14); orbita(-50, 8, "34-" + i + "-agachado"); mantener(o -> o.keyUse); espera(12); orbita(-50, 8, "34-" + i + "-agachado-apunta"); soltar(o -> o.keyUse); soltar(o -> o.keyShift); espera(10); tecla(o -> o.keyJump, 1); espera(4); orbita(-50, 5, "35-" + i + "-salta"); espera(15); c.getInput().pressKey(Cliente.recargar); espera(20); orbita(40, 8, "36-" + i + "-carga"); espera(100);
        }
        equipo(true); espera(5); orbita(-35, 8, "37-armadura"); equipo(false); cmd("/item replace entity @p armor.chest with elytra"); espera(6); orbita(150, 10, "37-elytra"); orbita(110, 8, "37-elytra-b"); cmd("/item replace entity @p armor.chest with air");
        cmd("/clear @p"); cmd("/item replace entity @p weapon.offhand with arsenal_vivo:ak12"); espera(15); orbita(30, 5, "38-en-la-otra-mano"); cmd("/clear @p");
        cmd("/fill 256 -60 -4 264 -50 30 glass hollow"); cmd("/fill 257 -59 -3 263 -51 29 water"); mano("ak12"); cmd("/tp @p 260.5 -56 0.5 0 0"); espera(4); mantener(o -> o.keyUp); mantener(o -> o.keySprint); espera(14); orbita(90, 5, "39-nada"); soltar(o -> o.keyUp); soltar(o -> o.keySprint);
        ir(300, 0); cmd("/fill 300 -60 2 300 -52 2 stone"); cmd("/fill 300 -60 1 300 -53 1 ladder[facing=north]"); espera(5); mirar(0, 0); mantener(o -> o.keyUp); espera(16); orbita(150, 5, "39-escalera"); soltar(o -> o.keyUp); espera(15);
        if (cuerpo) { ir(320, 0); KeyMapping cu = c.computeOnClient(m -> { for (KeyMapping k : m.options.keyMappings) if (k.getName().equals("key.cuerpo_vivo.cubrirse")) return k; return null; }); c.getInput().holdKey(cu); espera(14); orbita(-20, 8, "40-se-cubre"); int n = Cliente.tiros; tecla(o -> o.keyAttack, 5); ok("cubriendose no tira", Cliente.tiros == n); vista(CameraType.FIRST_PERSON); espera(4); foto("40-se-cubre-1p"); c.getInput().releaseKey(cu); espera(12); vista(CameraType.THIRD_PERSON_BACK);
            ir(340, 0); cmd("/fill 338 -60 2 342 -58 6 stone_bricks"); espera(5); mirar(0, 0); mantener(o -> o.keyUp); espera(8); mantener(o -> o.keyJump); espera(26); orbita(120, 8, "41-colgado"); vista(CameraType.FIRST_PERSON); espera(3); foto("41-colgado-1p"); vista(CameraType.THIRD_PERSON_BACK); soltar(o -> o.keyUp); soltar(o -> o.keyJump); espera(3); tecla(o -> o.keyShift, 3); espera(20); }
    }
    private void varios() {
        ir(400, 0); vista(CameraType.FIRST_PERSON); cmd("/clear @p"); cmd("/summon mannequin 400.5 -60 3.5 {Rotation:[150f,0f]}"); espera(10); cmd("/item replace entity @e[type=mannequin] weapon.mainhand with arsenal_vivo:ak12"); espera(15); foto("50-otro"); int id = s(v -> { for (var e : v.overworld().getAllEntities()) if (e.getType().toString().contains("mannequin")) return e.getId(); return -1; });
        c.runOnClient(m -> { Cliente.recibir(new Eco(id, Pide.APUNTA, 1)); Cliente.recibir(new Eco(id, Pide.TIRO, 0, new float[]{4, -1.6F, -8}, new byte[]{Eco.marca(Eco.BLOQUE, 1)})); }); espera(1); foto("50-otro-tira"); espera(6); foto("50-otro-apunta"); cmd("/kill @e[type=!player]"); espera(3);
        cmd("/summon item 401.0 -60 2.6 {Item:{id:\"arsenal_vivo:ak12\",count:1},PickupDelay:32767}"); cmd("/summon item 400.0 -60 2.6 {Item:{id:\"arsenal_vivo:escopeta\",count:1},PickupDelay:32767}"); cmd("/setblock 400 -58 4 stone"); cmd("/setblock 401 -58 4 stone"); cmd("/summon item_frame 400 -58 3 {Facing:2b,Item:{id:\"arsenal_vivo:ak12\",count:1}}"); cmd("/summon item_frame 401 -58 3 {Facing:2b,Item:{id:\"arsenal_vivo:escopeta\",count:1}}"); mirar(0, 12); espera(15); foto("51-en-el-piso-y-en-marcos"); cmd("/kill @e[type=!player]");
        mano("ak12"); espera(40); cmd("/time set 14000"); cmd("/kill @p"); espera(8); foto("52-muere"); c.runOnClient(m -> m.player.respawn()); espera(30); ok("revive bien", c.computeOnClient(m -> m.player.isAlive())); cmd("/time set 2500"); mano("escopeta"); espera(40); int n = Cliente.tiros; tecla(o -> o.keyAttack, 0); espera(3); ok("despues de revivir tira", Cliente.tiros == n + 1); foto("52-revive"); espera(20);
        c.getInput().pressKey(o -> o.keySwapOffhand); espera(10); foto("53-en-la-otra-mano"); c.getInput().pressKey(o -> o.keySwapOffhand); espera(30); cmd("/clear @p"); espera(10); foto("54-sin-nada"); ok("sin arma no queda nada", c.computeOnClient(m -> Cliente.vista.arma == null));
    }

    // ---- ayudantes
    private void ir(int x, int z) { cmd("/tp @p " + x + ".5 -60 " + z + ".5 0 5"); espera(25); }
    private void mirar(float g, float x) { c.runOnClient(m -> { m.player.setYRot(g); m.player.setXRot(x); m.player.yRotO = g; m.player.xRotO = x; }); }
    private void apuntarA(double x, double y, double z) { c.runOnClient(m -> { var o = m.player.getEyePosition(); double a = x - o.x, b = y - o.y, d = z - o.z; float g = (float) Math.toDegrees(Math.atan2(-a, d)), h = (float) Math.toDegrees(-Math.atan2(b, Math.sqrt(a * a + d * d))); m.player.setYRot(g); m.player.setXRot(h); m.player.yRotO = g; m.player.xRotO = h; }); }
    private void mano(String i) { cmd("/item replace entity @p weapon.mainhand with " + (i.equals("ak12") || i.equals("escopeta") ? "arsenal_vivo:" + i : i)); }
    private void equipo(boolean si) { String[] a = {"head", "helmet", "chest", "chestplate", "legs", "leggings", "feet", "boots"}; for (int k = 0; k < 8; k += 2) cmd("/item replace entity @p armor." + a[k] + " with " + (si ? "diamond_" + a[k + 1] : "air")); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); }
    private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void tecla(Function<Options, KeyMapping> f, int t) { if (t == 0) { c.getInput().pressKey(f::apply); return; } mantener(f); espera(t); soltar(f); }
    private void vista(CameraType t) { c.runOnClient(m -> m.options.setCameraType(t)); }
    /** Foto alrededor del jugador (0 de frente, 180 de atras): mueve solo la camara, sin que pase el tiempo. El cuerpo y la cabeza quedan como estaban. */
    private void orbita(float desde, float alto, String n) {
        float[] v = new float[6]; double[] lejos = new double[1];
        c.runOnClient(m -> { var p = m.player; v[0] = p.getYRot(); v[1] = p.getXRot(); v[2] = p.yRotO; v[3] = p.xRotO; float g = p.yBodyRot + desde + 180; p.setYRot(g); p.yRotO = g; p.setXRot(alto); p.xRotO = alto; m.options.setCameraType(CameraType.THIRD_PERSON_BACK); m.gui.hud.toggle(); var a = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.CAMERA_DISTANCE); lejos[0] = a.getBaseValue(); a.setBaseValue(2.4); });
        foto(n); c.runOnClient(m -> { var p = m.player; p.setYRot(v[0]); p.setXRot(v[1]); p.yRotO = v[2]; p.xRotO = v[3]; m.gui.hud.toggle(); p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.CAMERA_DISTANCE).setBaseValue(lejos[0]); });
    }
    private void espera(int t) { c.waitTicks(t); }
    private ServerPlayer j(MinecraftServer v) { return v.getPlayerList().getPlayers().get(0); }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Arsenal] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Arsenal] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
