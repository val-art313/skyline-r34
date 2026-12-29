package apagon.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** La luz de cada bloque del cuarto, para que la linterna ilumine la malla. */
public class EstadoCuarto extends EntityRenderState { public final int[] luz = new int[15 * 5 * 8]; public int puestos; }
