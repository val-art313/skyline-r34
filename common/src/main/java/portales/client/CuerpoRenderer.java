package portales.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix4f;
import portales.Cuerpo;

/** Dibuja el cuerpo con la piel y la armadura del jugador, y el circulo de chispas que esta trazando con la mano. */
public class CuerpoRenderer extends LivingEntityRenderer<Cuerpo, AvatarRenderState, net.minecraft.client.model.player.PlayerModel> {
    private final ModeloCuerpo wide, slim; private final WeakHashMap<Cuerpo, float[]> pose = new WeakHashMap<>(); 

    public CuerpoRenderer(EntityRendererProvider.Context c) {
        super(c, new ModeloCuerpo(c.bakeLayer(ModelLayers.PLAYER), false), .5F); wide = (ModeloCuerpo) model; slim = new ModeloCuerpo(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        ArmorModelSet<net.minecraft.client.model.player.PlayerModel> armor = ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, c.getModelSet(), p -> new ModeloCuerpo(p, false)); addLayer(new HumanoidArmorLayer<>(this, armor, c.getEquipmentRenderer()));
    }
    @Override public AvatarRenderState createRenderState() { return new CuerpoState(); }
    @Override public Identifier getTextureLocation(AvatarRenderState s) { return s.skin.body().texturePath(); }
    @Override protected boolean shouldShowName(Cuerpo e, double d) { return false; }

    @Override public void extractRenderState(Cuerpo e, AvatarRenderState r, float pt) {
        super.extractRenderState(e, r, pt); CuerpoState s = (CuerpoState) r; UUID id = e.owner(); PlayerSkin skin = null; Minecraft mc = Minecraft.getInstance(); if (id != null && mc.getConnection() != null) { PlayerInfo i = mc.getConnection().getPlayerInfo(id); skin = i != null ? i.getSkin() : DefaultPlayerSkin.get(id); }
        s.skin = skin == null ? DefaultPlayerSkin.getDefaultSkin() : skin; s.slim = s.skin.model() == PlayerModelType.SLIM; s.isSpectator = false; s.showHat = s.showJacket = s.showLeftPants = s.showRightPants = s.showLeftSleeve = s.showRightSleeve = true; s.showCape = false;
        s.headEquipment = e.getItemBySlot(EquipmentSlot.HEAD); s.chestEquipment = e.getItemBySlot(EquipmentSlot.CHEST); s.legsEquipment = e.getItemBySlot(EquipmentSlot.LEGS); s.feetEquipment = e.getItemBySlot(EquipmentSlot.FEET);
        float[] p = pose.computeIfAbsent(e, k -> new float[2]); float now = e.tickCount + pt, goal = e.gesture() == 1 ? 1 : 0; p[0] += (goal - p[0]) * Math.min(1, Math.max(0, now - p[1]) * .22F); p[1] = now; s.done = p[0];
    }
    @Override protected void scale(AvatarRenderState s, PoseStack p) { p.scale(.9375F, .9375F, .9375F); }

    @Override public void submit(AvatarRenderState r, PoseStack p, SubmitNodeCollector out, CameraRenderState camera) {
        CuerpoState s = (CuerpoState) r; model = s.slim ? slim : wide; super.submit(r, p, out, camera); Lote spark = new Lote(); float t = s.ageInTicks, grow = Math.min(1, t / 14F), k = s.done; Chispas.ring(spark, (.36F + .06F * (float) Math.sin(t * .12F) + k * .30F) * grow, t, grow * (1 - k * .15F), .15F, 46, .42F);
        // la punta de la mano que dibuja
        double a = t * .34; if (k < .5F) Chispas.glow(spark, Math.cos(a) * -.36, Math.sin(a) * -.36, .01, .16F, 0xD0E9C8FF); p.pushPose(); p.mulPose(new Matrix4f().rotationY((float) -Math.toRadians(s.bodyRot))); p.translate(0F, 1.36F, .92F); if (spark.n >= 4) out.order(3).submitCustomGeometry(p, RenderTypes.entityTranslucentEmissive(PortalRenderer.SPARK), spark::draw); p.popPose();
    }
}
