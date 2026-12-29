package arena.mixin;

import arena.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements Portador {
    @Unique private SimpleContainer arena$c; @Unique private Manto arena$m;
    @Override public SimpleContainer arena$caja() { if (arena$c == null) arena$c = new SimpleContainer(1); return arena$c; }
    @Override public Manto arena$manto() { return arena$m; } @Override public void arena$manto(Manto m) { arena$m = m; }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL")) private void arena$guardar(ValueOutput o, CallbackInfo ci) { ItemStack s = arena$caja().getItem(0); if (!s.isEmpty()) o.store("arenas_vivas_calabaza", ItemStack.CODEC, s); }
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL")) private void arena$leer(ValueInput i, CallbackInfo ci) { arena$caja().setItem(0, i.read("arenas_vivas_calabaza", ItemStack.CODEC).orElse(ItemStack.EMPTY)); }
    @Inject(method = "dropEquipment", at = @At("TAIL")) private void arena$soltar(ServerLevel n, CallbackInfo ci) { ItemStack s = arena$caja().getItem(0); if (s.isEmpty() || n.getGameRules().get(GameRules.KEEP_INVENTORY)) return; arena$caja().setItem(0, ItemStack.EMPTY); ((Player) (Object) this).spawnAtLocation(n, s); }
    @Inject(method = "tick", at = @At("TAIL")) private void arena$tick(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer p)) return; if (arena$m != null && (arena$m.isRemoved() || arena$m.level() != p.level())) { if (!arena$m.isRemoved()) arena$m.discard(); arena$m = null; }
        if (arena$m == null && p.isAlive() && !p.isSpectator() && Arena.lleva(p)) { Manto m = new Manto(Arena.manto.get(), p.level()); m.duenio(p); m.snapTo(p.getX(), p.getY(), p.getZ()); if (p.level().addFreshEntity(m)) arena$m = m; }
    }
}
