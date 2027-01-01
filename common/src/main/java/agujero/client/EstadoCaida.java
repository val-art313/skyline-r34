package agujero.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public class EstadoCaida extends EntityRenderState { public int tipo; public Vec3 falta = Vec3.ZERO, rumbo = Vec3.ZERO; public float edad, parte; }
