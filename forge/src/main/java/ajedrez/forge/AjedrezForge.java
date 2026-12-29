package ajedrez.forge;

import ajedrez.*;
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

@Mod(Ajedrez.ID)
public final class AjedrezForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Ajedrez.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Ajedrez.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Ajedrez.ID);
    private static final RegistryObject<EntityType<TableroEntity>> TABLERO = ENTIDADES.register("tablero", () -> Ajedrez.crearTablero()); private static final RegistryObject<Item> ITEM = ITEMS.register("tablero", () -> Ajedrez.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Ajedrez.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Accion.class, Accion.CODEC, (m, c) -> Accion.recibir(m, c.getSender())).build();
    public AjedrezForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); Ajedrez.tablero = TABLERO; Ajedrez.item = ITEM; Ajedrez.SONIDOS.forEach((n, s) -> SONIDOS.register(n, () -> s)); ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) AjedrezForgeClient.init(bus);
    }
}
