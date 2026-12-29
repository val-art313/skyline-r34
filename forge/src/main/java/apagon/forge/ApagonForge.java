package apagon.forge;

import apagon.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

@Mod(Apagon.ID)
public final class ApagonForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Apagon.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Apagon.ID); private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(Registries.BLOCK, Apagon.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Apagon.ID); private static final DeferredRegister<BlockEntityType<?>> MEMORIAS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Apagon.ID);
    static final SimpleChannel RED = ChannelBuilder.named(Apagon.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().clientbound().addMain(Aviso.class, Aviso.CODEC, (m, c) -> ApagonForgeClient.recibir(m)).build();
    public ApagonForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Apagon.SONIDOS) Apagon.sonidos.put(n, SONIDOS.register(n, () -> Apagon.crearSonido(n))); for (String n : Apagon.BLOQUES) Apagon.bloques.put(n, BLOQUES.register(n, () -> Apagon.crearBloque(n))); for (String n : Apagon.BLOQUES) Apagon.items.put(n, ITEMS.register(n, () -> Apagon.crearItem(n))); for (String n : Apagon.ITEMS) Apagon.items.put(n, ITEMS.register(n, () -> Apagon.crearItem(n)));
        Apagon.nodo = MEMORIAS.register("nodo", () -> Apagon.crearNodo()); Apagon.heladera = MEMORIAS.register("heladera", () -> Apagon.crearHeladera()); Apagon.inquilino = ENTIDADES.register("inquilino", () -> Apagon.crearInquilino()); Apagon.escondite = ENTIDADES.register("escondite", () -> Apagon.crearEscondite()); Apagon.cuarto = ENTIDADES.register("cuarto", () -> Apagon.crearCuarto());
        SONIDOS.register(bus); BLOQUES.register(bus); ITEMS.register(bus); MEMORIAS.register(bus); ENTIDADES.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(Apagon.inquilino.get(), Inquilino.atributos().build()); }); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) return; for (String n : Apagon.BLOQUES) if (!n.equals("fusiblera")) e.accept(Apagon.item(n)); for (String n : Apagon.ITEMS) e.accept(Apagon.item(n)); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { Director.tick(e.server()); }); ServerStoppedEvent.BUS.addListener(e -> { Director.limpiar(); }); Apagon.alCliente = (p, m) -> RED.send(m, PacketDistributor.PLAYER.with(p)); if (FMLEnvironment.dist == Dist.CLIENT) ApagonForgeClient.init(bus);
    }
}
