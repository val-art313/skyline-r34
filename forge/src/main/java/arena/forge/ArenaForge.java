package arena.forge;

import arena.*;
import net.minecraft.core.registries.Registries;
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

@Mod(Arena.ID)
public final class ArenaForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Arena.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Arena.ID);
    static final RegistryObject<EntityType<Manto>> MANTO = ENTIDADES.register("manto", () -> Arena.crearManto()); static final RegistryObject<EntityType<Reloj>> RELOJ = ENTIDADES.register("reloj", () -> Arena.crearReloj()); static final RegistryObject<EntityType<Doble>> DOBLE = ENTIDADES.register("doble", () -> Arena.crearDoble()); static final RegistryObject<EntityType<Golem>> GOLEM = ENTIDADES.register("golem", () -> Arena.crearGolem()); static final RegistryObject<EntityType<Ojo>> OJO = ENTIDADES.register("ojo", () -> Arena.crearOjo());
    private static final RegistryObject<Item> ITEM = ITEMS.register("calabaza", () -> Arena.crearItem());
    static final SimpleChannel RED = ChannelBuilder.named(Arena.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Arena.recibir(m, c.getSender())).build();
    public ArenaForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); Arena.manto = MANTO; Arena.reloj = RELOJ; Arena.doble = DOBLE; Arena.golem = GOLEM; Arena.ojo = OJO; Arena.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(DOBLE.get(), Arena.atributos().build()); });
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.COMBAT) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) ArenaForgeClient.init(bus);
    }
}
