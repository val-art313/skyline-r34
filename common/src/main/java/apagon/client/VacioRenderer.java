package apagon.client;

import apagon.Escondite;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** El escondite no se ve. */
public class VacioRenderer extends EntityRenderer<Escondite, EntityRenderState> { public VacioRenderer(EntityRendererProvider.Context c) { super(c); } @Override public EntityRenderState createRenderState() { return new EntityRenderState(); } }
