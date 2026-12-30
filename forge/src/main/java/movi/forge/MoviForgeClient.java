package movi.forge;

import movi.*;
import movi.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.PacketDistributor;

final class MoviForgeClient {
    static void recibir(Aviso m) { Cliente.recibir(m); }
    static void init() {
        Movi.alServidor = m -> { var c = Minecraft.getInstance().getConnection(); if (c != null && MoviForge.RED.isRemotePresent(c.getConnection())) MoviForge.RED.send(m, PacketDistributor.SERVER.noArg()); };
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(Movi.id("movimiento")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); });
    }
}
