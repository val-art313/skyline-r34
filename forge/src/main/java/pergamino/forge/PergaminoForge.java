package pergamino.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import pergamino.*;

@Mod(Pergamino.ID)
public final class PergaminoForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Pergamino.ID); private static final RegistryObject<Item> ITEM = ITEMS.register("pergamino", () -> Pergamino.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Pergamino.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Poner.class, Poner.CODEC, (m, c) -> Poner.recibir(m, c.getSender())).build();
    public PergaminoForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); Pergamino.item = ITEM; ITEMS.register(bus); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) PergaminoForgeClient.init(bus);
    }
}
