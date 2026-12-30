package apagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class Efectos {
    private Efectos() { }
    static void sonar(ServerLevel l, BlockPos p, String n, float v, float t) { l.playSound(null, p.getX() + .5, p.getY() + .5, p.getZ() + .5, Apagon.sonido(n), SoundSource.BLOCKS, v, t); }
    static void sonar(ServerLevel l, Vec3 p, String n, float v, float t) { l.playSound(null, p.x, p.y, p.z, Apagon.sonido(n), SoundSource.HOSTILE, v, t); }
    static void chispas(ServerLevel l, BlockPos p, int n) { l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + .5, p.getY() + .6, p.getZ() + .5, n, .3, .3, .3, .15); }
    static void humo(ServerLevel l, BlockPos p, int n) { l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + .5, p.getY() + .7, p.getZ() + .5, n, .2, .2, .2, .01); }
    /** A la mochila; si no entra, al piso. */ static void dar(net.minecraft.server.level.ServerPlayer j, net.minecraft.world.item.ItemStack i) { if (!j.getInventory().add(i) && !i.isEmpty()) net.minecraft.world.level.block.Block.popResource(j.level(), j.blockPosition(), i); }
}
