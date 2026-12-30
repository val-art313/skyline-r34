package bufona.forge;

import bufona.*;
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

@Mod(Bufona.ID)
public final class BufonaForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Bufona.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Bufona.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Bufona.ID);
    private static final RegistryObject<EntityType<Companera>> COMPANERA = ENTIDADES.register("companera", () -> Bufona.crearCompanera()); private static final RegistryObject<Item> ITEM = ITEMS.register("cascabel", () -> Bufona.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Bufona.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Bufona.recibir(m, c.getSender())).build();
    public BufonaForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); SONIDOS.register("cascabel", () -> Bufona.CASCABEL); SONIDOS.register("brinco", () -> Bufona.BRINCO); SONIDOS.register("beso", () -> Bufona.BESO); SONIDOS.register("no_pares", () -> Bufona.NO_PARES); SONIDOS.register("correte", () -> Bufona.CORRETE); SONIDOS.register("go", () -> Bufona.GO); SONIDOS.register("esperame", () -> Bufona.ESPERAME); SONIDOS.register("con_vos", () -> Bufona.CON_VOS); SONIDOS.register("atras_mio", () -> Bufona.ATRAS_MIO); SONIDOS.register("aguanta", () -> Bufona.AGUANTA); Bufona.OTRA.values().forEach(s -> SONIDOS.register(s.location().getPath(), () -> s)); Bufona.TERCERA.values().forEach(s -> SONIDOS.register(s.location().getPath(), () -> s)); Bufona.companera = COMPANERA; Bufona.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(COMPANERA.get(), Companera.atributos().build()); }); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) BufonaForgeClient.init(bus);
    }
}
