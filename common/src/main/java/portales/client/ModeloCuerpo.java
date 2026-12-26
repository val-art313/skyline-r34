package portales.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** El modelo del jugador con el gesto del conjuro: brazo izquierdo firme al frente, el derecho dibuja el circulo. */
final class ModeloCuerpo extends PlayerModel {
    ModeloCuerpo(ModelPart root, boolean slim) { super(root, slim); }
    @Override public void setupAnim(AvatarRenderState s) {
        super.setupAnim(s); if (!(s instanceof CuerpoRenderer.Pose c)) return; float t = s.ageInTicks, k = c.done, a = t * .34F;
        // conjurando
        float rx = -1.52F + (float) Math.sin(a) * .40F, ry = -.22F + (float) Math.cos(a) * .46F, lx = -1.50F + (float) Math.sin(t * .09F) * .03F, ly = .20F;
        // portales conectados: abre los brazos
        rx += (-1.25F - rx) * k; ry += (.85F - ry) * k; lx += (-1.25F - lx) * k; ly += (-.85F - ly) * k;
        rightArm.xRot = rx; rightArm.yRot = ry; rightArm.zRot = 0; leftArm.xRot = lx; leftArm.yRot = ly; leftArm.zRot = 0;
        rightLeg.xRot = .24F; rightLeg.yRot = .16F; rightLeg.zRot = .06F; leftLeg.xRot = -.26F; leftLeg.yRot = -.12F; leftLeg.zRot = -.06F; body.yRot = 0; head.xRot = .06F; head.yRot = (float) Math.sin(a) * .04F;
    }
}
