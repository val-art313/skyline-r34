package r34;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Llave: se usa sobre el piso y aparece el auto mirando hacia donde mira el jugador. */
public class R34KeyItem extends Item {
    public R34KeyItem(Item.Properties p) { super(p); }

    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getLevel() instanceof ServerLevel level) {
            Player player = c.getPlayer(); Vec3 at = c.getClickLocation(); float yaw = player == null ? 0 : player.getYRot();
            R34Entity car = new R34Entity(R34.entity.get(), level);
            double rad = Math.toRadians(yaw), ahead = player == null ? 0 : 1.6; // que no aparezca encima de quien la usa
            car.place(at.x - Math.sin(rad) * ahead, at.y + .05, at.z + Math.cos(rad) * ahead, yaw);
            level.addFreshEntity(car);
            if (player == null || !player.hasInfiniteMaterials()) c.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
