package taladro.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import taladro.*;

@Mod(Taladros.ID)
public final class TaladroForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Taladros.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Taladros.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Taladros.ID);
    static final RegistryObject<EntityType<Taladradora>> ENTIDAD = ENTIDADES.register("taladradora", () -> Taladros.crearEntidad()); private static final RegistryObject<Item> ITEM = ITEMS.register("taladradora", () -> Taladros.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Taladros.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Boton.class, Boton.CODEC, (m, c) -> Taladros.recibir(m, c.getSender())).build();

    public TaladroForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Taladros.SONIDOS) Taladros.sonidos.put(n, SONIDOS.register(n, () -> Taladros.crearSonido(n))); Taladros.entidad = ENTIDAD; Taladros.item = ITEM; SONIDOS.register(bus); ENTIDADES.register(bus); ITEMS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); Taladros.permiso = (n, j, p, s) -> ForgeHooks.onBlockBreakEvent(n, j.gameMode(), j, p) >= 0; if (FMLEnvironment.dist == Dist.CLIENT) TaladroForgeClient.init(bus);
    }
}
