package portales.prueba;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import portales.Portales;

@Mod.EventBusSubscriber(modid = Portales.ID, value = Dist.CLIENT)
public final class PruebaForge { @SubscribeEvent public static void tick(TickEvent.ClientTickEvent.Post e) { Autoprueba.tick(Minecraft.getInstance()); } }
