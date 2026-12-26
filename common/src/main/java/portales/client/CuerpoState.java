package portales.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** El juego le da el renderizador de jugadores a cualquier AvatarRenderState, por eso el estado del modelo va adentro. */
public class CuerpoState extends EntityRenderState { final CuerpoRenderer.Pose model = new CuerpoRenderer.Pose(); }
