package clown.forge;

import clown.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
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

@Mod(Stand.ID)
public final class StandForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Stand.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Stand.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Stand.ID);
    static final RegistryObject<EntityType<Nucleo>> NUCLEO = ENTIDADES.register("nucleo", () -> Stand.crearNucleo());
    static final RegistryObject<EntityType<ClownRat>> RATA = ENTIDADES.register("clown_rat", () -> Stand.crearRata());
    static final RegistryObject<EntityType<Trampa>> TRAMPA = ENTIDADES.register("trampa", () -> Stand.crearTrampa());
    static final RegistryObject<EntityType<Sombrero>> SOMBRERO = ENTIDADES.register("sombrero", () -> Stand.crearSombrero());
    private static final RegistryObject<Item> ITEM = ITEMS.register("stand", () -> Stand.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Stand.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Stand.recibir(m, c.getSender())).build();
    public StandForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Stand.SONIDOS) Stand.sonidos.put(n, SONIDOS.register(n, () -> Stand.crearSonido(n))); Stand.nucleo = NUCLEO; Stand.rata = RATA; Stand.trampa = TRAMPA; Stand.sombrero = SOMBRERO; SONIDOS.register(bus); Stand.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.COMBAT) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) StandForgeClient.init(bus);
    }
}
