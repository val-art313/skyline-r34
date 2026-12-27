package r34.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import r34.core.CarFrame;
import r34.core.HeadlightMap;

public class R34State extends EntityRenderState { public final CarFrame frame = new CarFrame(); public final CarFrame rear = new CarFrame(); public HeadlightMap map, work; }
