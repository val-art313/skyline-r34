package arena.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

public class Estado<T extends Entity> extends EntityRenderState { T e; float pt; }
