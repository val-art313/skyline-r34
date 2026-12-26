package r34;

import net.minecraft.server.level.ServerLevel;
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
            car.place(at.x - Math.sin(rad) * ahead, at.y + .05, at.z + Math.cos(rad) * ahead, yaw);
            level.addFreshEntity(car);
            if (player == null || !player.hasInfiniteMaterials()) c.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
