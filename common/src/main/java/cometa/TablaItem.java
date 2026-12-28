package cometa;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Con clic derecho se la tira abajo de los pies y sale andando (tambien en plena caida); agachado, la deja flotando adelante. */
public class TablaItem extends Item {
    public TablaItem(Item.Properties p) { super(p); }
    @Override public InteractionResult use(Level l, Player p, InteractionHand mano) {
        if (p.isPassenger() || p.isSpectator()) return InteractionResult.PASS; if (!(l instanceof ServerLevel n) || !(p instanceof ServerPlayer s)) return InteractionResult.SUCCESS;
        ItemStack i = p.getItemInHand(mano); return (p.isSecondaryUseActive() ? dejar(n, s, i) : montar(n, s, i)) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }
    private static Tabla nueva(ServerLevel n, ServerPlayer p, Vec3 en) { Tabla t = new Tabla(Cometa.entidad.get(), n); t.snapTo(en.x, en.y, en.z, p.getYRot(), 0); t.duenio(p); return t; }
    static boolean montar(ServerLevel n, ServerPlayer p, ItemStack i) {
        Tabla t = nueva(n, p, p.position().add(0, p.onGround() ? .3 : -.2, 0)); if (!n.noCollision(t)) t.setPos(p.getX(), p.getY() + .02, p.getZ()); if (!n.addFreshEntity(t)) return false; if (!t.subir(p)) { t.discard(); return false; }
        p.resetFallDistance(); if (!p.hasInfiniteMaterials()) i.shrink(1); return true;
    }
    private static boolean dejar(ServerLevel n, ServerPlayer p, ItemStack i) {
        double g = Math.toRadians(p.getYRot()); for (double d : new double[]{1.7, 1, 0}) { Tabla t = nueva(n, p, p.position().add(-Math.sin(g) * d, .35, Math.cos(g) * d)); if (!n.noCollision(t)) continue; if (!n.addFreshEntity(t)) return false; if (!p.hasInfiniteMaterials()) i.shrink(1); n.playSound(null, t.getX(), t.getY(), t.getZ(), Cometa.sonido("guardar"), SoundSource.PLAYERS, .8F, .85F); return true; }
        p.sendOverlayMessage(Component.translatable("tabla_cometa.sin_lugar")); return false;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { for (int k = 1; k < 4; k++) out.accept(Component.translatable("tabla_cometa.ayuda" + k, Component.keybind("key.tabla_cometa.llamar")).withStyle(k == 1 ? ChatFormatting.GOLD : ChatFormatting.GRAY)); }
}
