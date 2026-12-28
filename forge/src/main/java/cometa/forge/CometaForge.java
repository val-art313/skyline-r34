package cometa.forge;

import cometa.*;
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

@Mod(Cometa.ID)
public final class CometaForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Cometa.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Cometa.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Cometa.ID);
    static final RegistryObject<EntityType<Tabla>> ENTIDAD = ENTIDADES.register("tabla", () -> Cometa.crearEntidad()); private static final RegistryObject<Item> ITEM = ITEMS.register("tabla", () -> Cometa.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Cometa.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Cometa.recibir(m, c.getSender())).build();
    public CometaForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Cometa.SONIDOS) Cometa.sonidos.put(n, SONIDOS.register(n, () -> Cometa.crearSonido(n))); Cometa.entidad = ENTIDAD; Cometa.item = ITEM; SONIDOS.register(bus); ENTIDADES.register(bus); ITEMS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) CometaForgeClient.init(bus);
    }
}
