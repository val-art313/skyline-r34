package novia.forge;

import novia.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(Amor.ID)
public final class NoviaForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Amor.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Amor.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Amor.ID);
    private static final RegistryObject<EntityType<Novia>> NOVIA = ENTIDADES.register("agostina", () -> Amor.crearNovia()); private static final RegistryObject<Item> ITEM = ITEMS.register("timbre", () -> Amor.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Amor.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Amor.recibir(m, c.getSender())).build();
    public NoviaForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (SoundEvent s : Amor.SONIDOS) SONIDOS.register(s.location().getPath(), () -> s); Amor.novia = NOVIA; Amor.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(NOVIA.get(), Novia.atributos().build()); }); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) NoviaForgeClient.init(bus);
    }
}
