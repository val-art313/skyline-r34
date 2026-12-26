package portales.prueba;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import portales.Portales;

@Mod(value = Portales.ID, dist = Dist.CLIENT)
public final class PruebaNeo { public PruebaNeo() { NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> Autoprueba.tick(Minecraft.getInstance())); } }
