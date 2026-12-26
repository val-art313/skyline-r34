package r34;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import r34.core.CarSpec;

/** Llave: se usa sobre el piso y aparece el auto mirando hacia donde mira el jugador. */
public class R34KeyItem extends Item {
    private final CarSpec spec;
    public R34KeyItem(Item.Properties p, CarSpec spec) { super(p); this.spec = spec; }

    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getLevel() instanceof ServerLevel level) {
            Player player = c.getPlayer(); Vec3 at = c.getClickLocation(); float yaw = player == null ? 0 : player.getYRot();
            R34Entity car = new R34Entity(R34.typeOf(spec).get(), level, spec);
            double rad = Math.toRadians(yaw), ahead = player == null ? 0 : 3; // que no aparezca encima de quien la usa
            boolean fits = false; // adelante; si no entra, un poco mas aca o mas lejos
            for (double d : new double[]{ahead, ahead + 2, ahead + 4, 1, 0}) { car.place(at.x - Math.sin(rad) * d, at.y + .05, at.z + Math.cos(rad) * d, yaw); if (car.hasRoom()) { fits = true; break; } }
            if (!fits) { if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.skyline_r34.sin_lugar")); return InteractionResult.FAIL; }
            level.addFreshEntity(car);
            if (player == null || !player.hasInfiniteMaterials()) c.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
