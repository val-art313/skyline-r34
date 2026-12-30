package cuerpovivo.forge;

import cuerpovivo.*;
import cuerpovivo.cliente.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.PacketDistributor;

final class CuerpoVivoForgeClient {
    static void recibir(HaceOtro m) { Cliente.recibir(m); }
    static void init() {
        CuerpoVivo.alServidor = m -> { var c = Minecraft.getInstance().getConnection(); if (c != null && CuerpoVivoForge.RED.isRemotePresent(c.getConnection())) CuerpoVivoForge.RED.send(m, PacketDistributor.SERVER.noArg()); };
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(CuerpoVivo.id("movimiento")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); });
    }
}
