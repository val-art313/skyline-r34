package agujero.forge;

import agujero.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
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

@Mod(Agujero.ID)
public final class AgujeroForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Agujero.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Agujero.ID); private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(Registries.BLOCK, Agujero.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Agujero.ID); private static final DeferredRegister<BlockEntityType<?>> MEMORIAS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Agujero.ID);
    static final SimpleChannel RED = ChannelBuilder.named(Agujero.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().clientbound().addMain(Aviso.class, Aviso.CODEC, (m, c) -> AgujeroForgeClient.recibir(m)).build();
    static final SimpleChannel IDA = ChannelBuilder.named(Agujero.id("ida")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Tecla.class, Tecla.CODEC, (m, c) -> { if (c.getSender() != null) Poder.alternar(c.getSender()); }).build();
    public AgujeroForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Agujero.SONIDOS) Agujero.sonidos.put(n, SONIDOS.register(n, () -> Agujero.crearSonido(n))); for (String n : Agujero.BLOQUES) Agujero.bloques.put(n, BLOQUES.register(n, () -> Agujero.crearBloque(n))); for (String n : Agujero.ITEMS) Agujero.items.put(n, ITEMS.register(n, () -> Agujero.crearItem(n))); for (String n : Agujero.BLOQUES) Agujero.items.put(n, ITEMS.register(n, () -> Agujero.crearItem(n)));
        Agujero.cofre = MEMORIAS.register("cofre_estelar", () -> Agujero.crearCofre()); Agujero.devorado = ENTIDADES.register("devorado", () -> Agujero.crearDevorado()); for (String n : Agujero.MONSTRUOS) Agujero.monstruos.put(n, ENTIDADES.register(n, () -> Agujero.crearMonstruo(n))); Agujero.caida = ENTIDADES.register("caida", () -> Agujero.crearCaida()); SONIDOS.register(bus); BLOQUES.register(bus); ITEMS.register(bus); MEMORIAS.register(bus); ENTIDADES.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(Agujero.devorado.get(), Devorado.atributos().build()); for (String n : Agujero.MONSTRUOS) e.put(Agujero.monstruos.get(n).get(), Agujero.atributos(n).build()); }); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() != CreativeModeTabs.COMBAT) return; for (String n : Agujero.ITEMS) e.accept(Agujero.item(n)); for (String n : Agujero.BLOQUES) e.accept(Agujero.item(n)); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { Sueno.tick(e.server()); }); ServerStoppedEvent.BUS.addListener(e -> { Sueno.cerrar(); }); RegisterCommandsEvent.BUS.addListener(e -> { Comandos.registrar(e.getDispatcher()); }); Agujero.alCliente = (p, m) -> { if (RED.isRemotePresent(p.connection.getConnection())) RED.send(m, PacketDistributor.PLAYER.with(p)); }; if (FMLEnvironment.dist == Dist.CLIENT) AgujeroForgeClient.init(bus);
    }
}
