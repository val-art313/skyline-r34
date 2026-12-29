package apagon.client;

import apagon.Aparato;
import apagon.Apagon;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;

/** Mirar por las camaras desde el monitor. */
public final class Vigilancia {
    private static final List<BlockPos> CAMARAS = new ArrayList<>(); private static BlockPos monitor; private static int cual, tiempo; private static ArmorStand ojo; private static CameraType antes; private static float vida; public static int corte; private static boolean habia;
    private Vigilancia() { }
    public static boolean mirando() { return ojo != null; } static int cual() { return cual; } static int cuantas() { return CAMARAS.size(); } static int tiempo() { return tiempo; }
    /** Hay imagen: la camara tiene corriente y esta en una zona cargada. */
    public static boolean senal() { Minecraft m = Minecraft.getInstance(); if (CAMARAS.isEmpty() || m.level == null || !m.level.isLoaded(CAMARAS.get(cual))) return false; BlockState s = m.level.getBlockState(CAMARAS.get(cual)); return s.getBlock() instanceof Aparato a && a.tipo == Aparato.Tipo.CAMARA && s.getValue(Aparato.ACTIVO); }
    static void abrir(long[] l) { Minecraft m = Minecraft.getInstance(); if (l.length < 2 || m.player == null || m.level == null) return; cerrar(m); monitor = BlockPos.of(l[0]); for (int i = 1; i < l.length; i++) CAMARAS.add(BlockPos.of(l[i])); cual = 0; tiempo = 0; vida = m.player.getHealth(); antes = m.options.getCameraType(); ojo = new ArmorStand(m.level, 0, 0, 0); habia = true; poner(m); sonar(m); }
    private static void sonar(Minecraft m) { corte = 7; m.player.playSound(Apagon.sonido("estatica"), .25F, 1.4F); }
    public static void cambiar(int d) { if (ojo == null) return; cual = Math.floorMod(cual + d, CAMARAS.size()); habia = true; Minecraft m = Minecraft.getInstance(); poner(m); sonar(m); }
    /** La camara mira para adelante y un poco para abajo, y barre despacio de lado a lado. */
    private static void poner(Minecraft m) {
        BlockPos p = CAMARAS.get(cual); BlockState s = m.level.getBlockState(p); Direction d = s.hasProperty(Aparato.MIRA) ? s.getValue(Aparato.MIRA) : Direction.NORTH; float g = d.toYRot() + 26 * (float) Math.sin(tiempo * .022), x = 24; double ey = ojo.getEyeHeight(); ojo.setOldPosAndRot(); boolean nueva = ojo.distanceToSqr(p.getX() + .5, p.getY(), p.getZ() + .5) > 9; ojo.snapTo(p.getX() + .5 + d.getStepX() * .38, p.getY() + .45 - ey, p.getZ() + .5 + d.getStepZ() * .38, g, x); ojo.setYHeadRot(g); if (nueva) { ojo.setOldPosAndRot(); ojo.yHeadRotO = g; }
        if (m.getCameraEntity() != ojo) { m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(ojo); }
    }
    public static void cerrar(Minecraft m) { if (ojo != null) { ojo = null; if (m.player != null) m.setCameraEntity(m.player); if (antes != null) m.options.setCameraType(antes); } CAMARAS.clear(); antes = null; }
    static void tick(Minecraft m) {
        if (ojo == null) return; if (m.player == null || m.level == null || ojo.level() != m.level || !m.player.isAlive()) { cerrar(m); return; } tiempo++; if (corte > 0) corte--; BlockState s = m.level.getBlockState(monitor); boolean luz = s.getBlock() instanceof Aparato a && a.tipo == Aparato.Tipo.MONITOR && s.getValue(Aparato.ACTIVO); boolean hay = senal(); if (habia && !hay) sonar(m); habia = hay; if (!luz) { if (sinLuz++ > 16) { cerrar(m); return; } } else sinLuz = 0;
        if (m.gui.screen() == null) { while (m.options.keyUse.consumeClick()) cambiar(1); while (m.options.keyAttack.consumeClick()) cambiar(-1); } if (ojo == null) return; if (m.options.keyShift.isDown() && tiempo > 6 || m.player.getHealth() < vida - .01F || m.player.distanceToSqr(monitor.getX() + .5, monitor.getY() + .5, monitor.getZ() + .5) > 64) { cerrar(m); return; } vida = m.player.getHealth(); poner(m);
    }
    private static int sinLuz;
}
