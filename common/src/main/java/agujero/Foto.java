package agujero;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Como estaba un jugador: lo que lleva, vida, hambre, experiencia, efectos, cama y lugar. */
final class Foto {
    private Foto() { }
    private static void cosas(ValueOutput o, String k, Container c) { for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) o.store(k + i, ItemStack.CODEC, c.getItem(i)); }
    private static void cosas(ValueInput o, String k, Container c) { for (int i = 0; i < c.getContainerSize(); i++) c.setItem(i, o.read(k + i, ItemStack.CODEC).orElse(ItemStack.EMPTY)); }
    static CompoundTag sacar(ServerPlayer p) {
        p.closeContainer(); TagValueOutput o = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, p.registryAccess()); cosas(o, "i", p.getInventory()); cosas(o, "e", p.getEnderChestInventory()); o.putInt("mano", p.getInventory().getSelectedSlot()); o.putFloat("vida", p.getHealth()); o.putFloat("extra", p.getAbsorptionAmount()); p.getFoodData().addAdditionalSaveData(o.child("comida"));
        o.putInt("nivel", p.experienceLevel); o.putInt("total", p.totalExperience); o.putFloat("barra", p.experienceProgress); o.putInt("fuego", p.getRemainingFireTicks()); o.putInt("aire", p.getAirSupply()); int n = 0; for (MobEffectInstance m : p.getActiveEffects()) o.store("f" + n++, MobEffectInstance.CODEC, m); o.putInt("efectos", n); o.putDouble("x", p.getX()); o.putDouble("y", p.getY()); o.putDouble("z", p.getZ()); o.putFloat("g", p.getYRot()); o.storeNullable("cama", ServerPlayer.RespawnConfig.CODEC, p.getRespawnConfig()); return o.buildResult();
    }
    static void poner(ServerPlayer p, CompoundTag t) {
        p.closeContainer(); ValueInput o = TagValueInput.create(ProblemReporter.DISCARDING, p.registryAccess(), t); p.removeAllEffects(); cosas(o, "i", p.getInventory()); cosas(o, "e", p.getEnderChestInventory()); p.getInventory().setSelectedSlot(o.getIntOr("mano", 0)); p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(o.getIntOr("mano", 0)));
        p.getFoodData().readAdditionalSaveData(o.childOrEmpty("comida")); p.experienceLevel = o.getIntOr("nivel", 0); p.totalExperience = o.getIntOr("total", 0); p.experienceProgress = o.getFloatOr("barra", 0); p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetExperiencePacket(p.experienceProgress, p.totalExperience, p.experienceLevel)); p.setRemainingFireTicks(Math.max(0, o.getIntOr("fuego", 0))); p.setAirSupply(o.getIntOr("aire", p.getMaxAirSupply()));
        List<MobEffectInstance> f = new ArrayList<>(); for (int i = 0; i < o.getIntOr("efectos", 0); i++) o.read("f" + i, MobEffectInstance.CODEC).ifPresent(f::add); f.forEach(p::addEffect); p.setHealth(Math.max(1, o.getFloatOr("vida", 20))); p.setAbsorptionAmount(o.getFloatOr("extra", 0)); p.setRespawnPosition(o.read("cama", ServerPlayer.RespawnConfig.CODEC).orElse(null), false); p.resetFallDistance(); p.inventoryMenu.broadcastFullState();
    }
    /** La cabecera de su cama, si tiene y sigue ahi. */
    static BlockPos cama(ServerPlayer p) {
        var c = p.getRespawnConfig(); if (c == null || c.respawnData().globalPos().dimension() != Level.OVERWORLD) return null; BlockPos b = c.respawnData().globalPos().pos(); var s = p.level().getServer().overworld().getBlockState(b); if (!s.is(net.minecraft.tags.BlockTags.BEDS)) return null;
        var parte = s.getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART); return parte.isPresent() && parte.get() == net.minecraft.world.level.block.state.properties.BedPart.FOOT ? b.relative(s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)) : b;
    }
}
