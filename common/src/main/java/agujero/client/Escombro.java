package agujero.client;

import agujero.nucleo.Fases;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Copias de hojas, pasto y arena que suben hacia el agujero. Solo existen en la pantalla: al mundo no le falta ningun bloque. */
public final class Escombro extends FallingBlockEntity {
    private static final List<Escombro> VUELAN = new ArrayList<>(); private static int numero = -900000; private static final DustColorTransitionOptions POLVO = new DustColorTransitionOptions(0xFF8A30, 0x3A0A04, 1.3F);
    private final BlockState bloque; private Vec3 v = Vec3.ZERO; private final double vuelta;
    private Escombro(ClientLevel n, BlockPos p, BlockState b) { super(EntityTypes.FALLING_BLOCK, n); bloque = b; noPhysics = true; setNoGravity(true); setId(numero--); if (numero < -1900000) numero = -900000; snapTo(p.getX() + .5, p.getY() + .05, p.getZ() + .5, 0, 0); vuelta = n.getRandom().nextDouble() * 6.28; }
    @Override public BlockState getBlockState() { return bloque == null ? super.getBlockState() : bloque; }
    @Override public void tick() {
        setOldPosAndRot(); tickCount++; double a = Math.toRadians(angulo()), k = Math.min(1, tickCount / 50.0); v = v.scale(.96).add(-Math.sin(a) * .012 * k + Math.cos(vuelta + tickCount * .07) * .006, .004 + .014 * k, Math.sin(vuelta + tickCount * .07) * .006); setPos(position().add(v)); if (tickCount > 190 || Cliente.hora() < 0) discard();
    }
    private static float angulo() { var m = Minecraft.getInstance(); return m.gameRenderer.mainCamera().attributeProbe().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE, 1); }
    public static int cuantos() { VUELAN.removeIf(e -> e.isRemoved() || e.level() != Minecraft.getInstance().level); return VUELAN.size(); }
    static void tick(Minecraft m, float f) {
        RandomSource r = m.level.getRandom(); if (r.nextFloat() < .35F * f && cuantos() < 46) soltar(m); Vec3 p = m.player.position();
        for (int i = 0; i < 3; i++) { double x = p.x + (r.nextDouble() - .5) * 44, z = p.z + (r.nextDouble() - .5) * 44; int y = m.level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)); if (Math.abs(y - p.y) < 24 && Math.hypot(x - p.x, z - p.z) > 5) m.level.addParticle(POLVO, x, y + r.nextDouble() * 5, z, (r.nextDouble() - .5) * .1, .25 + r.nextDouble() * .5, (r.nextDouble() - .5) * .1); }
    }
    static void rafaga(Minecraft m, int n) { if (Cliente.ahora(1) >= Fases.ABRE) for (int i = 0; i < n && cuantos() < 80; i++) soltar(m); }
    private static void soltar(Minecraft m) {
        RandomSource r = m.level.getRandom(); double a = r.nextDouble() * Math.PI * 2, d = 7 + r.nextDouble() * 24; int x = (int) Math.floor(m.player.getX() + Math.cos(a) * d), z = (int) Math.floor(m.player.getZ() + Math.sin(a) * d); BlockPos b = new BlockPos(x, m.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z); if (Math.abs(b.getY() - m.player.getY()) > 28) return; BlockState s = m.level.getBlockState(b); if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || !s.isCollisionShapeFullBlock(m.level, b)) return;
        Escombro e = new Escombro(m.level, b.above(), s); m.level.addEntity(e); VUELAN.add(e);
    }
}
