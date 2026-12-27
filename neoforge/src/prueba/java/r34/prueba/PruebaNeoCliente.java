package r34.prueba;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import r34.R34Entity;
import r34.client.R34Client;

/** Juego completo con NeoForge: se sube al NSX, anda, sube un bloque, mira la lluvia y prueba las recetas. */
@Mod(value = "skyline_r34_prueba", dist = Dist.CLIENT)
public final class PruebaNeoCliente {
    private int n; private double z0, top = -99;
    public PruebaNeoCliente() { NeoForge.EVENT_BUS.addListener(this::tick); }
    private static void cmd(Minecraft m, String c) { MinecraftServer s = m.getSingleplayerServer(); s.execute(() -> PruebaNeo.cmd(s, c)); }
    private void tick(ClientTickEvent.Post e) {
        Minecraft m = Minecraft.getInstance(); if (m.player == null || m.getSingleplayerServer() == null) return; n++; boolean sube = m.player.getVehicle() instanceof R34Entity;
        if (n == 40) { cmd(m, "gamemode survival @a"); cmd(m, "time set noon"); cmd(m, "recipe give @a skyline_r34:llave_r34"); cmd(m, "recipe give @a skyline_r34:llave_nsx"); cmd(m, "tp @a 0 -60 9 facing 0 -61.2 0"); }
        if (n == 140) PruebaNeo.log("foto 1");
        if (n == 160) cmd(m, "ride @p mount @e[type=skyline_r34:nsx,limit=1]");
        if (n == 200) { PruebaNeo.log("subido al NSX: " + (sube ? "OK" : "MAL")); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); cmd(m, "fill -14 -60 24 14 -60 40 minecraft:polished_andesite"); }
        if (n == 230) { z0 = m.player.getZ(); m.options.keyUp.setDown(true); }
        if (n > 230 && n < 330) { top = Math.max(top, m.player.getVehicle() == null ? -99 : m.player.getVehicle().getY()); if (m.player.getZ() > 62) m.options.keyUp.setDown(false); }
        if (n == 330) { m.options.keyUp.setDown(false); PruebaNeo.log("anduvo " + (m.player.getZ() - z0) + " bloques, subio a " + top + (m.player.getZ() - z0 > 20 && top > -59.1 ? " OK" : " MAL")); cmd(m, "weather rain"); }
        if (n == 480) { PruebaNeo.log("lluvia callada " + R34Client.rainMuted + ", volumen de cabina " + R34Client.cabinRain); m.options.setCameraType(CameraType.FIRST_PERSON); }
        if (n == 540) PruebaNeo.log("foto 2");
        if (n == 560) { cmd(m, "weather clear"); cmd(m, "gamerule random_tick_speed 0"); cmd(m, "ride @p dismount"); cmd(m, "recipe give @a skyline_r34:llave_tractor"); }
        if (n == 570) cmd(m, "tp @a 105 -60 0.5"); if (n == 640) cmd(m, "ride @p mount @e[type=skyline_r34:tractor,limit=1,sort=nearest]");
        if (n == 670) { m.options.setCameraType(CameraType.THIRD_PERSON_BACK); net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.b")); }
        if (n == 740) { PruebaNeo.log("apero abajo: " + (sube && ((R34Entity) m.player.getVehicle()).working() ? "OK" : "MAL")); m.options.keyUp.setDown(true); }
        if (n == 860) { m.options.keyUp.setDown(false); int z1 = (int) m.player.getZ() - 8, mal = 0, filas = 0; for (int z = -2; z < z1; z++) { int k = 0; for (int x = 85; x < 116; x++) if (m.level.getBlockState(new net.minecraft.core.BlockPos(x, -61, z)).is(net.minecraft.world.level.block.Blocks.FARMLAND)) k++; filas++; if (k != 10) mal++; } PruebaNeo.log("tractor labro " + filas + " filas de 10, incompletas " + mal + (filas > 15 && mal == 0 ? " OK" : " MAL")); }
        if (n == 900) { PruebaNeo.log("terminado"); m.stop(); }
    }
}
