package cuerpovivo.forge;

import cuerpovivo.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

@Mod(CuerpoVivo.ID)
public final class CuerpoVivoForge {
    // Opcional: el que tiene el mod puede entrar a un servidor que no lo tiene, y al reves
    static final SimpleChannel RED = ChannelBuilder.named(CuerpoVivo.id("red")).networkProtocolVersion(1).optional().simpleChannel().play().serverbound().addMain(Hace.class, Hace.CODEC, (m, c) -> CuerpoVivo.recibir(m, c.getSender())).build();
    static final SimpleChannel VUELTA = ChannelBuilder.named(CuerpoVivo.id("vuelta")).networkProtocolVersion(1).optional().simpleChannel().play().clientbound().addMain(HaceOtro.class, HaceOtro.CODEC, (m, c) -> CuerpoVivoForgeClient.recibir(m)).build();
    public CuerpoVivoForge(FMLJavaModLoadingContext contexto) { CuerpoVivo.alJugador = (p, m) -> { if (VUELTA.isRemotePresent(p.connection.getConnection())) VUELTA.send(m, PacketDistributor.PLAYER.with(p)); }; if (FMLEnvironment.dist == Dist.CLIENT) CuerpoVivoForgeClient.init(); }
}
