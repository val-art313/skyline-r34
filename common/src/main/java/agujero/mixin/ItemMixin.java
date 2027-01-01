package agujero.mixin;

import agujero.Diario;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lo que ya estaba tirado antes del suenio no se puede levantar: al despertar sigue ahi. */
@Mixin(ItemEntity.class)
abstract class ItemMixin {
    private static boolean agujero$deAntes(ItemEntity e) { return Diario.anota(e.level()) && !e.entityTags().contains(Diario.MARCA); }
    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void agujero$junta(Player p, CallbackInfo ci) { if (agujero$deAntes((ItemEntity) (Object) this)) ci.cancel(); }
    @Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
    private void agujero$mezcla(ItemEntity o, CallbackInfo ci) { if (agujero$deAntes((ItemEntity) (Object) this) || agujero$deAntes(o)) ci.cancel(); }
}
