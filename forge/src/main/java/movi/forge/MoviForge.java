package movi.forge;

import movi.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

@Mod(Movi.ID)
public final class MoviForge {
    // Opcional: el que tiene el mod puede entrar a un servidor que no lo tiene, y al reves
    static final SimpleChannel RED = ChannelBuilder.named(Movi.id("red")).optional().networkProtocolVersion(1).simpleChannel().play().serverbound().addMain(Orden.class, Orden.CODEC, (m, c) -> Movi.recibir(m, c.getSender())).build();
    static final SimpleChannel VUELTA = ChannelBuilder.named(Movi.id("vuelta")).optional().networkProtocolVersion(1).simpleChannel().play().clientbound().addMain(Aviso.class, Aviso.CODEC, (m, c) -> MoviForgeClient.recibir(m)).build();
    public MoviForge(FMLJavaModLoadingContext contexto) { Movi.alCliente = (p, m) -> { if (VUELTA.isRemotePresent(p.connection.getConnection())) VUELTA.send(m, PacketDistributor.PLAYER.with(p)); }; if (FMLEnvironment.dist == Dist.CLIENT) MoviForgeClient.init(); }
}
