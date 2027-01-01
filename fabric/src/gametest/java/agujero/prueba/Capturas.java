package agujero.prueba;

import agujero.*;
import agujero.client.*;
import agujero.nucleo.Fases;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Vive el evento entero en el juego de verdad, controla que el mundo quede igual y saca fotos. */
@SuppressWarnings("UnstableApiUsage")
public final class Capturas implements FabricClientGameTest {
    private ClientGameTestContext c; private TestSingleplayerContext w; private int mal; private static final BlockPos CAMA = new BlockPos(0, -60, 3), COFRE = new BlockPos(3, -60, 3);

    @Override public void runTest(ClientGameTestContext c) {
        this.c = c; c.getInput().resizeWindow(1280, 720);
        try (TestSingleplayerContext w = c.worldBuilder().create()) { this.w = w; empezar(); plano(); }
        try (TestSingleplayerContext w = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(u -> { u.setSeed("2026"); u.setAllowCommands(true); }).create()) { this.w = w; empezar(); normal(); }
        System.err.println("[Agujero] TERMINO con " + mal + " fallas"); if (mal > 0) throw new AssertionError("fallaron " + mal + " controles");
    }
    private void empezar() {
        terreno(); for (String s : new String[]{"/gamerule spawn_mobs false", "/gamerule show_advancement_messages false", "/gamerule send_command_feedback false", "/difficulty normal", "/time set 2500", "/weather clear 1000000", "/gamemode survival @p"}) cmd(s);
        var f = c.computeOnClient(m -> { m.options.renderDistance().set(8); m.options.languageCode = "es_ar"; m.getLanguageManager().setSelected("es_ar"); return m.reloadResourcePacks(); }); hasta(90, f::isDone); espera(40);
    }

    private void plano() {
        // una casita con cama y cofre, una vaca con nombre y algo tirado
        cmd("/fill -4 -61 -2 6 -56 7 stone_bricks hollow"); cmd("/fill -3 -61 -1 5 -61 6 oak_planks"); cmd("/setblock 1 -60 -2 oak_door[half=lower]"); cmd("/setblock 1 -59 -2 oak_door[half=upper]"); cmd("/fill -4 -59 1 -4 -58 4 glass"); cmd("/setblock 0 -60 4 white_bed[part=head,facing=south]"); cmd("/setblock 0 -60 3 white_bed[part=foot,facing=south]"); cmd("/setblock 3 -60 3 chest{Items:[{Slot:0b,id:\"minecraft:diamond\",count:3}]}");
        cmd("/summon cow 14 -60 0 {CustomName:\"Manchita\",NoAI:1b}"); cmd("/summon item 16.5 -60 4.5 {Item:{id:\"minecraft:emerald\",count:2},Age:-32768}"); cmd("/clear @p"); cmd("/give @p diamond_block 5"); cmd("/give @p bread 7"); cmd("/experience set @p 12 levels"); cmd("/tp @p 1.9 -60 4.5 90 50"); espera(20);
        cmd("/time set 14000"); espera(5); tecla(o -> o.keyUse, 1); ok("se acuesta a la noche", hasta(4, () -> s(v -> j(v).isSleeping()))); espera(5); s(v -> { j(v).stopSleepInBed(true, true); return 0; }); ok("la cama es su cama", s(v -> j(v).getRespawnConfig() != null)); cmd("/time set 2500"); espera(20); long dia = s(v -> Math.floorDiv(v.overworld().getOverworldClockTime(), 24000L));
        long prox = s(v -> Estado.de(v).proximo); ok("el primero es entre el dia 3 y el 7: " + (prox + 1), prox >= 2 && prox <= 6); cmd("/damage @p 5"); espera(15); float vida = s(v -> j(v).getHealth()); cmd("/tp @p 10.5 -60 -8.5 -90 -25"); espera(20); var antes = area(0, 0, 44); foto("01-un-dia-comun");

        // ---- la luna y el agujero
        cmd("/agujero empezar"); espera(10); cmd("/effect give @p resistance 1000 9 true"); ok("empieza", s(v -> Estado.de(v).sueno())); ok("el jugador se entera", Cliente.hora() > 0); for (int h : new int[]{620, 900, 1080, 1170}) { salto(h); mirarSol(); espera(4); foto("02-luna-" + h); } ok("se dibuja la luna", Cielo.lunas > 0); ok("el shader anda", !Cielo.roto());
        salto(Fases.LLEGA + 50); mirarSol(); espera(4); foto("03-tapado"); salto(Fases.ABRE - 3); mirarSol(); for (int i = 0; i < 6; i++) { espera(6); foto("04-se-abre-" + i); } salto(Fases.ABRE + 400); mirarSol(); espera(6); foto("05-agujero"); ok("se dibuja el agujero", Cielo.agujeros > 0); mirar(-60, 2); espera(4); foto("05-horizonte"); espera(60); ok("vuelan escombros: " + c.computeOnClient(m -> Escombro.cuantos()), c.computeOnClient(m -> Escombro.cuantos()) > 2); foto("05-escombros");
        ok("se pesa menos", c.computeOnClient(m -> m.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY)) < .06); tecla(o -> o.keyJump, 1); double alto = -60; for (int i = 0; i < 40; i++) { espera(1); alto = Math.max(alto, c.computeOnClient(m -> m.player.getY())); } System.err.println("[Agujero] salto: " + (alto + 60)); ok("se salta mas alto", alto + 60 > 1.5);

        // ---- pulsos
        pulso(); espera(25); foto("06-aviso"); alto = -60; for (int i = 0; i < 110; i++) { espera(1); if (i == 62) foto("06-pulso"); alto = Math.max(alto, c.computeOnClient(m -> m.player.getY())); } System.err.println("[Agujero] pulso: sube " + (alto + 60)); ok("el pulso lo levanta", alto + 60 > 4); hasta(8, () -> c.computeOnClient(m -> m.player.onGround())); ok("no se mata al caer", s(v -> j(v).getHealth()) > 1);
        mata(); espera(25); mantener(o -> o.keyShift); espera(4); pulso(); alto = -60; for (int i = 0; i < 90; i++) { if (i % 3 == 0) sin(); espera(1); alto = Math.max(alto, c.computeOnClient(m -> m.player.getY())); } soltar(o -> o.keyShift); ok("agachado no lo levanta: " + (alto + 60), alto + 60 < .6);

        // ---- hacer lio
        ok("aparecen los monstruos", hasta(30, () -> monstruos() > 0)); mata(); espera(30); cmd("/tp @p 20.5 -60 20.5 0 5"); cmd("/summon agujero_negro:devorado 20.5 -60 24.5 {NoAI:1b,Rotation:[180f,0f]}"); espera(12); foto("07-devorado"); cmd("/summon agujero_negro:devorado 23.5 -60 25 {NoAI:1b,Rotation:[130f,0f]}"); espera(8); mirar(-20, 8); espera(3); foto("07-devorados"); mata(); espera(25);
        criaturas();
        cmd("/tp @p 3.5 -60 1.5 0 35"); espera(15); tecla(o -> o.keyUse, 1); espera(8); ok("abre el cofre", c.computeOnClient(m -> m.gui.screen() != null)); s(v -> { var b = (ChestBlockEntity) v.overworld().getBlockEntity(COFRE); j(v).getInventory().add(b.removeItemNoUpdate(0)); return 0; }); c.runOnClient(m -> m.player.closeContainer()); espera(5); s(v -> { j(v).gameMode.destroyBlock(COFRE); return 0; }); cmd("/fill -4 -56 -2 6 -56 7 air"); cmd("/setblock 12 -60 12 diamond_block"); cmd("/setblock 13 -60 12 tnt"); cmd("/setblock 13 -59 12 redstone_block"); cmd("/kill @e[type=cow]"); cmd("/clear @p bread"); cmd("/experience set @p 40 levels"); cmd("/summon item 10 -60 10 {Item:{id:\"minecraft:netherite_ingot\",count:9}}"); espera(110);
        ok("quedo todo roto", !area(0, 0, 44).equals(antes)); ok("anota lo que cambia", s(v -> Estado.de(v).bloques.size()) > 20); salto(Fases.TRAGA - 30); cmd("/tp @p 10.5 -60 -8.5 -90 -25"); mirarSol(); espera(10); foto("08-grande"); salto(Fases.TRAGA + 60); mirarSol(); espera(4); foto("08-se-traga-todo");

        // ---- morir es despertar
        cmd("/kill @p"); espera(6); ok("no se muere", s(v -> j(v).isAlive() && !Estado.de(v).sueno())); ok("esta acostado", s(v -> j(v).isSleeping())); foto("09-negro"); espera(36); foto("09-abre-los-ojos"); espera(24); foto("09-abre-los-ojos-b"); espera(50); ok("se levanto", s(v -> !j(v).isSleeping())); foto("09-despierto");
        long hora = s(v -> Math.floorMod(v.overworld().getOverworldClockTime(), 24000L)); ok("es la manana: " + hora, hora < 400); ok("del mismo dia", s(v -> Math.floorDiv(v.overworld().getOverworldClockTime(), 24000L)) <= dia + 1); var ahora = area(0, 0, 44); int dif = distintos(antes, ahora); ok("el mundo quedo igual, distintos: " + dif, dif == 0);
        ok("el cofre tiene los diamantes", s(v -> v.overworld().getBlockEntity(COFRE) instanceof ChestBlockEntity b && b.getItem(0).is(Items.DIAMOND) && b.getItem(0).getCount() == 3)); ok("el pan y los bloques de diamante", s(v -> j(v).getInventory().countItem(Items.BREAD) == 7 && j(v).getInventory().countItem(Items.DIAMOND_BLOCK) == 5 && j(v).getInventory().countItem(Items.DIAMOND) == 0)); ok("la experiencia", s(v -> j(v).experienceLevel) == 12); ok("y se ve en la pantalla", c.computeOnClient(m -> m.player.experienceLevel) == 12); ok("la vida: " + vida, s(v -> j(v).getHealth()) >= vida);
        ok("la vaca volvio", s(v -> { for (Entity e : v.overworld().getAllEntities()) if (e.getType().toString().contains("cow") && e.hasCustomName() && e instanceof LivingEntity l && l.getHealth() > 5) return true; return false; })); ok("la esmeralda sigue tirada y la netherita no", s(v -> { int a = 0, b = 0; for (Entity e : v.overworld().getAllEntities()) if (e instanceof ItemEntity i) { if (i.getItem().is(Items.EMERALD)) a += i.getItem().getCount(); else b++; } return a == 2 && b == 0; })); ok("la gravedad volvio", s(v -> j(v).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY)) > .079);
        long p2 = s(v -> Estado.de(v).proximo) - dia; ok("el siguiente es 67 dias despues y unos mas: " + p2, p2 >= 68 && p2 <= 72); ok("el cielo es el de siempre", Cliente.ahora(1) < 0);

        // ---- el cofre
        cmd("/tp @p 1.5 -60 -7.5 0 -10"); ok("viene un cofre", hasta(12, () -> cuantos("caida") > 0)); BlockPos b = s(v -> Estado.de(v).cofres.isEmpty() ? BlockPos.ZERO : Estado.de(v).cofres.get(0).pos); System.err.println("[Agujero] el cofre cae en " + b); ok("afuera de la casa", b.getY() == -60); cmd("/tp @p " + (b.getX() + .5) + " -60 " + (b.getZ() - 8.5) + " 0 -25"); for (int i = 0; i < 6; i++) { espera(15); mirarA(b.getX() + .5, -58 + Math.max(0, 40 - i * 9), b.getZ() + .5); foto("10-cofre-" + i); } ok("se apoyo", hasta(6, () -> s(v -> v.overworld().getBlockEntity(b) instanceof CofreBE))); mirarA(b.getX() + .5, -59, b.getZ() + .5); espera(10); foto("10-cofre-llego"); dif = distintos(antes, area(0, 0, 44)); ok("el cofre no rompio nada, distintos: " + dif, dif == 1);
        ItemStack mapa = s(v -> ((CofreBE) v.overworld().getBlockEntity(b)).getItem(13)); ok("hay un mapa adentro", mapa.is(Items.FILLED_MAP)); String lugar = mapa.get(DataComponents.LORE).lines().get(0).getString(); System.err.println("[Agujero] mapa: " + mapa.getHoverName().getString() + " / " + lugar); cmd("/tp @p " + (b.getX() + .5) + " -60 " + (b.getZ() - 1.5) + " 0 45"); espera(10); tecla(o -> o.keyUse, 1); espera(10); foto("11-cofre-abierto"); c.runOnClient(m -> m.player.closeContainer()); s(v -> { j(v).getInventory().setItem(j(v).getInventory().getSelectedSlot(), ((CofreBE) v.overworld().getBlockEntity(b)).getItem(13).copy()); return 0; }); mirar(0, 60); espera(40); foto("11-mapa");

        // ---- los meteoritos
        int[] l = s(v -> { var q = Estado.de(v).lugares.get(0); return new int[]{q.x, q.z}; }); double lejos = Math.hypot(l[0] - b.getX(), l[1] - b.getZ()); ok("a unos cientos de bloques: " + (int) lejos, lejos > 180 && lejos < 780); ok("dice la coordenada", lugar.contains("" + l[0]) && lugar.contains("" + l[1])); cmd("/gamemode creative @p"); cmd("/clear @p"); cmd("/tp @p " + l[0] + " -60 " + (l[1] - 44) + " 0 -28"); espera(12); var piso = area(l[0], l[1], 30);
        ok("empiezan a caer", hasta(25, () -> cuantos("caida") > 0)); for (int i = 0; i < 9; i++) { espera(8); foto("12-meteorito-" + i); } ok("caen todos", hasta(60, () -> s(v -> Estado.de(v).lugares.isEmpty()))); espera(30); mirar(0, 5); foto("12-cayeron"); var q = area(l[0], l[1], 30); int nucleos = cuenta(q, "nucleo"), menas = cuenta(q, "mena"); System.err.println("[Agujero] nucleos " + nucleos + ", menas " + menas); ok("cinco meteoritos", nucleos == 5); ok("con mineral", menas >= 20); int rotos = 0; for (var x : piso.entrySet()) if (!x.getValue().isAir() && q.get(x.getKey()) != x.getValue() && !x.getValue().toString().contains("grass_block")) { rotos++; System.err.println("[Agujero]   roto " + x.getKey() + ": " + x.getValue() + " -> " + q.get(x.getKey())); } ok("no rompieron nada: " + rotos, rotos == 0);
        BlockPos n = q.entrySet().stream().filter(x -> x.getValue().toString().contains("nucleo")).findFirst().get().getKey(); cmd("/tp @p " + (n.getX() + .5) + " -60 " + (n.getZ() - 4.5) + " 0 15"); espera(20); foto("13-meteorito-de-cerca"); cmd("/gamemode survival @p"); cmd("/clear @p"); cmd("/item replace entity @p weapon.mainhand with diamond_pickaxe"); cmd("/kill @e[type=item]"); espera(3); s(v -> { j(v).gameMode.destroyBlock(n); return 0; }); espera(3); ok("el nucleo da dos plantillas", s(v -> { int k = 0; for (Entity e : v.overworld().getAllEntities()) if (e instanceof ItemEntity i && i.getItem().is(Agujero.item("plantilla_singularita"))) k += i.getItem().getCount(); return k + j(v).getInventory().countItem(Agujero.item("plantilla_singularita")); }) == 2);
        equipo();
    }
    private void lente(int g) { c.runOnClient(m -> m.options.fov().set(g)); espera(4); }
    private void criaturas() {
        lente(42);
        salto(Fases.ABRE + 900); mata(); String[][] e = {{"aullador", "0", "1", "2"}, {"cuchillas", "0", "1", "2", "3"}, {"tejedora", "0", "1"}};
        for (String[] x : e) for (int i = 1; i < x.length; i++) { int k = Integer.parseInt(x[i]); cmd("/tp @p 20.5 -60 20.5 0 " + (x[0].equals("aullador") ? -8 : 8)); mata(); double y = x[0].equals("aullador") ? -58.3 : -60; s(v -> { var m = Agujero.nuevo(x[0], v.overworld()); m.setNoAi(true); m.snapTo(20.5, y, 24.3, k == 0 ? 145 : 180, 0); m.yBodyRot = m.yHeadRot = m.getYRot(); v.overworld().addFreshEntity(m); return 0; }); espera(12); if (k > 0) s(v -> { for (Entity m : v.overworld().getAllEntities()) if (m instanceof Monstruo q) q.pasar(k, j(v)); return 0; }); for (int f = 0; f < (k == 0 ? 2 : 3); f++) { espera(k == 0 ? 7 : 6); foto("40-" + x[0] + "-" + k + "-" + f); } }
        ok("se dibujan", MonstruoRenderer.dibujos > 0); lente(70); var pasa = Map.of("aullador", "levanta o aturde", "cuchillas", "hace sangrar", "tejedora", "engancha y frena");
        for (String n : Agujero.MONSTRUOS) { mata(); salto(Fases.ABRE + 900); cmd("/effect clear @p"); cmd("/effect give @p resistance 1000 3 true"); cmd("/effect give @p regeneration 1000 3 true"); cmd("/tp @p 20.5 -60 20.5 0 0"); espera(5); s(v -> { var m = Agujero.nuevo(n, v.overworld()); m.snapTo(20.5, n.equals("aullador") ? -52 : -60, 30.5, 180, 0); v.overworld().addFreshEntity(m); return 0; });
            var vio = new java.util.concurrent.atomic.AtomicBoolean(); boolean b = hasta(25, () -> { boolean q = s(v -> { var p = j(v); return n.equals("cuchillas") ? p.hasEffect(net.minecraft.world.effect.MobEffects.WITHER) : n.equals("tejedora") ? p.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) : p.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS) || p.getY() > -58; }); return q; }); ok(n + " " + pasa.get(n), b); foto("41-pelea-" + n); }
        mata(); salto(Fases.ABRE + 900); cmd("/effect clear @p"); cmd("/effect give @p resistance 1000 9 true"); espera(700); int q = monstruos(); ok("aparecen seguido, en 35 segundos: " + q, q >= 5); foto("42-rodeado"); mata();
        // con las cuatro piezas el agujero no te levanta; con la X apagada, si
        String[] d = {"head", "chest", "legs", "feet"}; for (int i = 0; i < 4; i++) cmd("/item replace entity @p armor." + d[i] + " with agujero_negro:" + Poder.PIEZA[i]); espera(15); for (int vez = 0; vez < 2; vez++) { mata(); pulso(); double alto = -60; for (int i = 0; i < 95; i++) { if (i % 3 == 0) sin(); espera(1); alto = Math.max(alto, c.computeOnClient(m -> m.player.getY())); } if (vez == 0) { ok("anclado, el pulso no lo levanta: " + (alto + 60), alto + 60 < .6); equis(); } else ok("apagada, lo levanta: " + (alto + 60), alto + 60 > 3); } hasta(8, () -> c.computeOnClient(m -> m.player.onGround())); equis(); mata();
    }
    /** Los objetos flotando en fila, los bloques y la mano, de dia y de noche. */
    private void objetos() {
        c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); cmd("/gamemode spectator @p"); cmd("/tp @p 60.5 -50 60.5 0 0"); espera(30); String[] o = {"espada_singularita", "pico_singularita", "singularita", "plantilla_singularita", "casco_singularita", "pechera_singularita", "grebas_singularita", "botas_horizonte"}, b = {"piedra_meteorito", "mena_singularita", "nucleo_meteorito", "cofre_estelar"};
        cmd("/fill 52 -52 70 69 -44 70 minecraft:smooth_stone"); cmd("/fill 52 -52 61 69 -52 70 minecraft:smooth_stone"); for (int i = 0; i < 8; i++) for (int k = 0; k < 2; k++) cmd("/summon item_display " + (63.6 - i % 4 * 2.05) + " " + (-46.6 - i / 4 * 2) + " " + (k == 0 ? 67.5 : 67.5) + " {Tags:[\"expo" + k + "\"],Rotation:[" + (k == 0 ? 180 : 140) + "f,0f],item:{id:\"agujero_negro:" + o[i] + "\",count:1},item_display:\"none\",view_range:" + (k == 0 ? 1 : 0) + "f,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1.8f,1.8f,1.8f]}}");
        lente(60); cmd("/tp @p 60.5 -49.3 61.2 0 0"); espera(20); foto("50-objetos-frente"); cmd("/kill @e[tag=expo0]"); cmd("/execute as @e[tag=expo1] run data merge entity @s {view_range:1f}"); espera(15); foto("51-objetos-costado"); cmd("/time set midnight"); espera(25); foto("52-objetos-noche"); cmd("/kill @e[tag=expo1]"); cmd("/time set noon");
        for (int i = 0; i < 4; i++) cmd("/setblock " + (63 - i * 2) + " -51 66 agujero_negro:" + b[i] + (i == 3 ? "[facing=north]" : "")); cmd("/tp @p 60.5 -50.6 61.8 0 24"); espera(25); foto("53-bloques"); cmd("/time set midnight"); espera(25); foto("54-bloques-noche"); cmd("/time set noon"); cmd("/tp @p 55.6 -51 63.4 -25 22"); espera(20); foto("55-cofre");
        lente(70); cmd("/gamemode survival @p"); cmd("/tp @p 60.5 -51 62.5 0 0"); for (int i = 0; i < 4; i++) { cmd("/item replace entity @p weapon.mainhand with agujero_negro:" + o[i]); espera(18); foto("56-mano-" + i); } cmd("/fill 52 -52 61 69 -44 70 minecraft:air"); cmd("/tp @p 0.5 -60 0.5 0 0"); espera(30); cmd("/item replace entity @p weapon.mainhand with agujero_negro:espada_singularita"); espera(5);
    }
    private void equis() { c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_X); espera(10); }
    private double atributo(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a) { return s(v -> j(v).getAttributeValue(a)); }
    private void mata() { sin(); espera(2); }
    private void sin() { s(v -> { var l = new java.util.ArrayList<Entity>(); for (Entity e : v.overworld().getAllEntities()) if (e instanceof DelSueno) l.add(e); l.forEach(Entity::discard); return 0; }); }
    private int monstruos() { return s(v -> { int n = 0; for (Entity e : v.overworld().getAllEntities()) if (e instanceof DelSueno) n++; return n; }); }
    private void equipo() {
        String[][] r = {{"netherite_helmet", "casco_singularita"}, {"netherite_chestplate", "pechera_singularita"}, {"netherite_leggings", "grebas_singularita"}, {"netherite_boots", "botas_horizonte"}, {"netherite_sword", "espada_singularita"}, {"netherite_pickaxe", "pico_singularita"}}; cmd("/clear @p"); cmd("/kill @e[type=item]");
        for (String[] x : r) ok("se mejora en la mesa de herreria: " + x[1], s(v -> { var m = new net.minecraft.world.inventory.SmithingMenu(99, j(v).getInventory(), net.minecraft.world.inventory.ContainerLevelAccess.create(v.overworld(), j(v).blockPosition())); m.getSlot(0).set(new ItemStack(Agujero.item("plantilla_singularita"))); m.getSlot(1).set(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(x[0])))); m.getSlot(2).set(new ItemStack(Agujero.item("singularita"))); m.createResult(); return m.getSlot(3).getItem().is(Agujero.item(x[1])); }));
        cmd("/execute at @p run setblock ~ ~ ~2 smithing_table"); cmd("/give @p agujero_negro:plantilla_singularita"); cmd("/give @p netherite_chestplate"); cmd("/give @p agujero_negro:singularita 3"); mirar(0, 45); espera(8); tecla(o -> o.keyUse, 1); espera(8); foto("14-mesa-de-herreria"); c.runOnClient(m -> m.player.closeContainer()); cmd("/execute at @p run setblock ~ ~ ~2 air"); espera(4);
        cmd("/clear @p"); String[] d = {"head", "chest", "legs", "feet"}; for (int i = 0; i < 4; i++) cmd("/item replace entity @p armor." + d[i] + " with agujero_negro:" + r[i][1]); cmd("/item replace entity @p weapon.mainhand with agujero_negro:espada_singularita"); for (String i : Agujero.ITEMS) cmd("/give @p agujero_negro:" + i); for (String i : Agujero.BLOQUES) cmd("/give @p agujero_negro:" + i); espera(20); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); mirar(150, 5); espera(20); foto("15-armadura"); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); espera(5); foto("15-armadura-atras"); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); espera(5); foto("15-espada"); c.getInput().pressKey(o -> o.keyInventory); espera(8); foto("16-inventario"); c.getInput().pressKey(o -> o.keyInventory); espera(5);
        ok("se dibujan las placas", Placas.dibujos > 0); lente(34); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); for (int i = 0; i < 4; i++) { s(v -> { j(v).setYRot(0); return 0; }); mirar(i % 2 == 0 ? 150 : 110, 10 - i * 4); espera(10); foto("17-prendida-" + i); } var V = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED; double rapido = atributo(V); ok("ve en la oscuridad", s(v -> j(v).hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION))); equis(); foto("18-apagada"); c.runOnClient(m -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK)); espera(6); foto("18-atras"); lente(70); objetos(); ok("la X apaga", s(v -> !Poder.prendida(j(v)))); ok("corre menos", atributo(V) < rapido * .85); ok("sin vision", s(v -> !j(v).hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION))); c.runOnClient(m -> m.options.setCameraType(CameraType.FIRST_PERSON)); double y1 = c.computeOnClient(m -> m.player.getY()), a1 = y1; tecla(o -> o.keyJump, 1); for (int i = 0; i < 25; i++) { espera(1); a1 = Math.max(a1, c.computeOnClient(m -> m.player.getY())); } ok("salta comun: " + (a1 - y1), a1 - y1 < 1.4); equis(); ok("la X prende", s(v -> Poder.prendida(j(v)))); ok("corre mas", atributo(V) > rapido * .99);
        cmd("/execute at @p run summon item ~5 ~ ~ {Item:{id:\"minecraft:gold_ingot\",count:1},PickupDelay:0}"); ok("la pechera atrae", hasta(6, () -> s(v -> j(v).getInventory().countItem(Items.GOLD_INGOT) == 1))); ok("defensa 24", s(v -> j(v).getArmorValue()) == 24); double y0 = c.computeOnClient(m -> m.player.getY()), alto = y0; tecla(o -> o.keyJump, 1); for (int i = 0; i < 30; i++) { espera(1); alto = Math.max(alto, c.computeOnClient(m -> m.player.getY())); } System.err.println("[Agujero] botas: " + (alto - y0)); ok("las botas saltan mas", alto - y0 > 2.2); float h = s(v -> j(v).getHealth()); cmd("/execute at @p run tp @p ~ ~30 ~"); espera(70); ok("y no duele caer", s(v -> j(v).getHealth()) >= h);
        cmd("/agujero cofre"); espera(20); ok("el comando manda otro cofre", cuantos("caida") > 0);
    }
    /** En un mundo comun: solo fotos y que no se rompa nada. */
    private void normal() {
        cmd("/gamemode creative @p"); espera(60); int[] p = s(v -> { var b = j(v).blockPosition(); return new int[]{b.getX(), b.getY(), b.getZ()}; }); cmd("/time set 3000"); terreno(); espera(20); mirar(-90, -10); foto("30-antes"); cmd("/agujero empezar"); espera(5);
        salto(Fases.LLEGA - 60); mirarSol(); espera(4); foto("31-eclipse"); salto(Fases.ABRE + 500); mirarSol(); espera(6); foto("32-agujero"); for (int i = 0; i < 4; i++) { mirar(-90 + i * 90, 4); espera(6); foto("33-vuelta-" + i); } espera(80); foto("33-escombros"); salto(Fases.TRAGA - 20); mirarSol(); espera(5); foto("34-grande"); salto(Fases.FIN - 2); ok("despierta solo", hasta(5, () -> s(v -> !Estado.de(v).sueno()))); espera(110); foto("35-despierto"); ok("cae el cofre", hasta(25, () -> s(v -> { for (var x : Estado.de(v).cofres) return false; return !Estado.de(v).lugares.isEmpty(); })));
        int[] l = s(v -> { var q = Estado.de(v).lugares.get(0); return new int[]{q.x, q.z}; }); System.err.println("[Agujero] lugar normal " + l[0] + " " + l[1]); cmd("/tp @p " + l[0] + " 180 " + (l[1] - 30)); espera(40); int y = s(v -> v.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, l[0], l[1] - 34)); cmd("/tp @p " + l[0] + " " + (y + 6) + " " + (l[1] - 34) + " 0 -12"); ok("caen", hasta(25, () -> cuantos("caida") > 0)); for (int i = 0; i < 6; i++) { espera(11); foto("36-lluvia-" + i); } ok("caen todos", hasta(60, () -> s(v -> Estado.de(v).lugares.isEmpty()))); espera(20); mirar(0, 14); espera(4); foto("37-cayeron");
    }

    // ---- ayudantes
    private void terreno() { try { w.getConnection().waitForChunksRender(); } catch (AssertionError e) { System.err.println("[Agujero] el terreno tarda en dibujarse"); } espera(20); }
    private void salto(int h) { s(v -> { Sueno.saltar(v, h); return 0; }); espera(3); }
    private void pulso() { s(v -> { Estado e = Estado.de(v); e.pulso = e.hora + 62; return 0; }); }
    private void mirarSol() { c.runOnClient(m -> { float a = m.gameRenderer.mainCamera().attributeProbe().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE, 1); double r = Math.toRadians(a), x = -Math.sin(r), y = Math.cos(r); m.player.setYRot(x > 0 ? -90 : 90); m.player.setXRot((float) -Math.toDegrees(Math.atan2(y, Math.abs(x))) + 12); m.player.yRotO = m.player.getYRot(); m.player.xRotO = m.player.getXRot(); }); }
    private Map<BlockPos, BlockState> area(int x, int z, int r) { return s(v -> { Map<BlockPos, BlockState> q = new HashMap<>(); for (BlockPos b : BlockPos.betweenClosed(x - r, -64, z - r, x + r, -48, z + r)) q.put(b.immutable(), v.overworld().getBlockState(b)); return q; }); }
    private int distintos(Map<BlockPos, BlockState> a, Map<BlockPos, BlockState> b) { int n = 0; for (var x : a.entrySet()) if (b.get(x.getKey()) != x.getValue()) { if (n++ < 6) System.err.println("[Agujero]   distinto " + x.getKey() + ": " + x.getValue() + " -> " + b.get(x.getKey())); } return n; }
    private int cuenta(Map<BlockPos, BlockState> a, String q) { int n = 0; for (var x : a.values()) if (x.toString().contains(q)) n++; return n; }
    private int cuantos(String t) { return s(v -> { int n = 0; for (Entity e : v.overworld().getAllEntities()) if (e.getType().toString().contains(t) && e.isAlive()) n++; return n; }); }
    private void mirar(float g, float x) { c.runOnClient(m -> { m.player.setYRot(g); m.player.setXRot(x); m.player.yRotO = g; m.player.xRotO = x; }); }
    private void mirarA(double x, double y, double z) { c.runOnClient(m -> { var o = m.player.getEyePosition(); double a = x - o.x, b = y - o.y, d = z - o.z; float g = (float) Math.toDegrees(Math.atan2(-a, d)), h = (float) Math.toDegrees(-Math.atan2(b, Math.sqrt(a * a + d * d))); m.player.setYRot(g); m.player.setXRot(h); m.player.yRotO = g; m.player.xRotO = h; }); }
    private void mantener(Function<Options, KeyMapping> f) { c.getInput().holdKey(f::apply); }
    private void soltar(Function<Options, KeyMapping> f) { c.getInput().releaseKey(f::apply); }
    private void tecla(Function<Options, KeyMapping> f, int t) { mantener(f); espera(t); soltar(f); }
    private void espera(int t) { c.waitTicks(t); }
    private ServerPlayer j(MinecraftServer v) { return v.getPlayerList().getPlayers().get(0); }
    private <T> T s(Function<MinecraftServer, T> f) { return w.getServer().computeOnServer(f::apply); }
    private boolean hasta(double seg, BooleanSupplier b) { for (int n = 0; n < seg * 20; n++) { if (b.getAsBoolean()) return true; c.waitTicks(1); } return b.getAsBoolean(); }
    private void ok(String que, boolean v) { System.err.println("[Agujero] " + (v ? "BIEN  " : "MAL   ") + que); if (!v) { mal++; if (mal < 20) foto("mal-" + mal); } }
    private void foto(String n) { c.takeScreenshot(n); }
    private void cmd(String s) { try { w.getServer().runCommand(s); } catch (RuntimeException | AssertionError e) { System.err.println("[Agujero] comando rechazado: " + s + " -> " + e.getMessage()); } }
}
