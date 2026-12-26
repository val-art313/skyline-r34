package garras.forge;

import garras.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(Garras.ID)
public final class GarrasForge {
    private static final DeferredRegister<EntityType<?>> SERES = DeferredRegister.create(Registries.ENTITY_TYPE, Garras.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Garras.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Garras.ID);
    private static final RegistryObject<EntityType<BrazosEntity>> BRAZOS = SERES.register("brazos", () -> Garras.crearBrazos());
    private static final RegistryObject<Item> ITEM = ITEMS.register("garras", () -> Garras.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Garras.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel()
        .play().serverbound().addMain(Estado.class, Estado.CODEC, GarrasForge::recibir).build();

    public GarrasForge(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup(); for (String n : Garras.SONIDOS) Garras.SONIDO.put(n, SONIDOS.register(n, () -> Garras.crearSonido(n)));
        Garras.brazos = BRAZOS; Garras.item = ITEM; SERES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { Servidor.tick(e.server()); }); ServerStoppedEvent.BUS.addListener(e -> { Servidor.vaciar(); }); if (FMLEnvironment.dist == Dist.CLIENT) GarrasForgeClient.init(bus);
    }
    private static void recibir(Estado m, CustomPayloadEvent.Context c) { if (c.getSender() != null) Servidor.recibir(c.getSender(), m); }
}
