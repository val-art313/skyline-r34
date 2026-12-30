package apagon.prueba;

import apagon.*;
import apagon.client.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Prueba corta para NeoForge y Forge. No va en el mod. */
public final class Autoprueba {
    private static int t, mal; private static Casa casa; private static volatile Inquilino i;
    private static void ok(String q, boolean v) { System.out.println("[Apagon] " + (v ? "BIEN  " : "MAL   ") + q); if (!v) mal++; }
    private static void cmd(Minecraft m, String s) { MinecraftServer v = m.getSingleplayerServer(); v.execute(() -> v.getCommands().performPrefixedCommand(v.createCommandSourceStack(), s)); }
    private static ServerPlayer j(Minecraft m) { return m.getSingleplayerServer().getPlayerList().getPlayers().get(0); }
    private static void en(Minecraft m, Consumer<ServerPlayer> f) { m.getSingleplayerServer().execute(() -> { try { f.accept(j(m)); } catch (RuntimeException e) { e.printStackTrace(); mal++; } }); }
    private static void usar(Minecraft m, BlockPos p, ItemStack x) { en(m, j -> { j.getInventory().setSelectedSlot(0); j.getInventory().setItem(0, x); j.gameMode.useItemOn(j, j.level(), j.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false)); }); }
    public static void tick(Minecraft m) {
        // un mundo con una dimension nueva pregunta una vez si se quiere abrir
        if (m.level == null && m.gui.screen() != null) for (var k : java.util.List.copyOf(m.gui.screen().children())) if (k instanceof net.minecraft.client.gui.components.AbstractButton q && q.getMessage().getString().startsWith("I Know")) { q.onPress(null); return; }
        if (m.player == null || m.level == null || m.getSingleplayerServer() == null) return; t++;
        switch (t) {
            case 60 -> { for (String x : new String[]{"difficulty normal", "gamemode survival @a", "time set 18000", "gamerule advance_time false", "gamerule spawn_mobs false", "tp @p 4.5 -59 6.5 150 5"}) cmd(m, x); en(m, j -> casa = new Casa(j.level(), new BlockPos(0, -60, 0))); }
            case 75 -> cmd(m, "tp @p 7.0 -59 8.8 142 8");
            case 100, 108, 116, 124, 132 -> { if (!casa.on(casa.generador)) usar(m, casa.generador, ItemStack.EMPTY); }
            case 170 -> { ok("arranca y hay luz", casa.on(casa.generador) && casa.on(casa.lampara) && casa.on(casa.tele) && casa.on(casa.heladera)); ok("el jugador ve la luz", m.level.getBlockState(casa.lampara).getValue(Aparato.ACTIVO)); System.out.println("[Apagon] FOTO"); }
            case 230 -> { cmd(m, "tp @p 12.5 -59 6.3 0 25"); }
            case 240 -> usar(m, casa.monitor, ItemStack.EMPTY);
            case 255 -> { ok("abre las camaras", Vigilancia.mirando() && Vigilancia.senal()); Vigilancia.cerrar(m); usar(m, casa.tablero, ItemStack.EMPTY); }
            case 290 -> { ok("la termica corta", !casa.on(casa.lampara)); ItemStack l = new ItemStack(Apagon.item("linterna")); en(m, j -> { j.getInventory().setSelectedSlot(0); j.getInventory().setItem(0, l); }); m.player.getInventory().setSelectedSlot(0); cmd(m, "tp @p 7.0 -59 5.8 90 6"); }
            case 300 -> m.gameMode.useItem(m.player, InteractionHand.MAIN_HAND);
            case 306 -> en(m, j -> i = Inquilino.traer(j, new Vec3(2.2, -59, 5.8), -90, 1, casa.generador));
            case 325 -> { ok("la linterna ilumina", Haz.puestas() > 0); ok("esta El Inquilino", i != null && !m.level.getEntitiesOfClass(Inquilino.class, m.player.getBoundingBox().inflate(20)).isEmpty()); System.out.println("[Apagon] FOTO2"); }
            case 390 -> { ok("la receta existe", m.getSingleplayerServer().getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().identifier().equals(Apagon.id("generador")))); en(m, j -> { i.discard(); Cuarto.llevar(j); }); }
            case 480 -> { ok("va al cuarto escondido", j(m).level().dimension().equals(Apagon.CUARTO) && m.level.dimension().equals(Apagon.CUARTO)); ok("se dibuja el cuarto", !m.level.getEntitiesOfClass(CuartoEntity.class, m.player.getBoundingBox().inflate(40)).isEmpty()); System.out.println("[Apagon] FOTO3"); }
            case 540 -> en(m, Cuarto::volver);
            case 620 -> { ok("vuelve", m.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD) && j(m).position().distanceTo(new Vec3(7, -59, 5.8)) < 3); System.out.println("[Apagon] TERMINO con " + mal + " fallas"); m.stop(); }
            default -> { }
        }
    }
}
