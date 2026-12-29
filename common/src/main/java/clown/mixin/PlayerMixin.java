package clown.mixin;

import clown.*;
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
    @Unique private SimpleContainer clown$c; @Unique private Nucleo clown$n;
    @Override public SimpleContainer clown$lugar() { if (clown$c == null) clown$c = new SimpleContainer(1); return clown$c; }
    @Override public Nucleo clown$nucleo() { return clown$n; } @Override public void clown$nucleo(Nucleo m) { clown$n = m; }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL")) private void clown$guardar(ValueOutput o, CallbackInfo ci) { ItemStack s = clown$lugar().getItem(0); if (!s.isEmpty()) o.store("clown_stand_item", ItemStack.CODEC, s); }
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL")) private void clown$leer(ValueInput i, CallbackInfo ci) { clown$lugar().setItem(0, i.read("clown_stand_item", ItemStack.CODEC).orElse(ItemStack.EMPTY)); }
    @Inject(method = "dropEquipment", at = @At("TAIL")) private void clown$soltar(ServerLevel n, CallbackInfo ci) { ItemStack s = clown$lugar().getItem(0); if (s.isEmpty() || n.getGameRules().get(GameRules.KEEP_INVENTORY)) return; clown$lugar().setItem(0, ItemStack.EMPTY); ((Player) (Object) this).spawnAtLocation(n, s); }
    @Inject(method = "tick", at = @At("TAIL")) private void clown$tick(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer p)) return; if (clown$n != null && (clown$n.isRemoved() || clown$n.level() != p.level())) { if (!clown$n.isRemoved()) clown$n.discard(); clown$n = null; }
        if (clown$n == null && p.isAlive() && !p.isSpectator() && Stand.lleva(p)) { Nucleo m = new Nucleo(Stand.nucleo.get(), p.level()); m.duenio(p); m.snapTo(p.getX(), p.getY(), p.getZ()); if (p.level().addFreshEntity(m)) clown$n = m; }
    }
}
