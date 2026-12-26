package parlante.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import parlante.*;

@Mod(Parlantes.ID)
public final class ParlanteForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Parlantes.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Parlantes.ID);
    static final RegistryObject<EntityType<ParlanteEntity>> ENTIDAD = ENTIDADES.register("parlante", () -> Parlantes.crearEntidad()); private static final RegistryObject<Item> ITEM = ITEMS.register("parlante", () -> Parlantes.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Parlantes.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel()
        .play().serverbound().addMain(Mensajes.Accion.class, Mensajes.Accion.CODEC, ParlanteForge::accion).clientbound().addMain(Mensajes.Estado.class, Mensajes.Estado.CODEC, (m, c) -> ParlanteForgeClient.on(m)).addMain(Mensajes.Fuera.class, Mensajes.Fuera.CODEC, (m, c) -> ParlanteForgeClient.on(m)).build();

    public ParlanteForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); Parlantes.entidad = ENTIDAD; Parlantes.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { Central.tick(e.server()); }); ServerStoppedEvent.BUS.addListener(e -> { Central.limpiar(); }); Parlantes.alCliente = (p, m) -> RED.send(m, PacketDistributor.PLAYER.with(p)); if (FMLEnvironment.dist == Dist.CLIENT) ParlanteForgeClient.init(bus);
    }
    private static void accion(Mensajes.Accion m, CustomPayloadEvent.Context c) { if (c.getSender() != null) Central.accion(m, c.getSender()); }
}
