package movi.neoforge;

import movi.*;
import movi.client.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Movi.ID, dist = Dist.CLIENT)
public final class MoviNeoForgeClient {
    public MoviNeoForgeClient(IEventBus bus) { MoviNeoForge.llega = Cliente::recibir; Movi.alServidor = m -> { var c = Minecraft.getInstance().getConnection(); if (c != null && c.hasChannel(m.type())) ClientPacketDistributor.sendToServer(m); }; bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(Movi.id("movimiento")); e.registerCategory(c); for (KeyMapping t : Cliente.teclas(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { Cliente.tick(Minecraft.getInstance()); }
}
