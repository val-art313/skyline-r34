package agujero.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public class EstadoMonstruo extends EntityRenderState { public float cuerpo, cabeza, mira, paso, anda, edad, muerte, golpea, lleva; public int estado, antes; public boolean golpe, ataca; public Vec3 presa; }
