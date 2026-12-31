package arsenal.forge;

import arsenal.*;
import arsenal.nucleo.Arma;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

@Mod(Arsenal.ID)
public final class ArsenalForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Arsenal.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Arsenal.ID);
    static final SimpleChannel RED = ChannelBuilder.named(Arsenal.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Pide.class, Pide.CODEC, (m, c) -> Disparo.recibir(m, c.getSender())).build();
    static final SimpleChannel VUELTA = ChannelBuilder.named(Arsenal.id("vuelta")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel().play().clientbound().addMain(Eco.class, Eco.CODEC, (m, c) -> ArsenalForgeClient.recibir(m)).build();
    public ArsenalForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); for (String n : Arsenal.SONIDOS) Arsenal.sonidos.put(n, SONIDOS.register(n, () -> Arsenal.crearSonido(n))); for (Arma a : Arma.values()) Arsenal.items.put(a, ITEMS.register(a.id, () -> Arsenal.crear(a))); SONIDOS.register(bus); ITEMS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.COMBAT) for (Arma a : Arma.values()) e.accept(Arsenal.items.get(a).get()); });
        Arsenal.alJugador = (p, m) -> { if (VUELTA.isRemotePresent(p.connection.getConnection())) VUELTA.send(m, PacketDistributor.PLAYER.with(p)); }; if (FMLEnvironment.dist == Dist.CLIENT) ArsenalForgeClient.init();
    }
}
