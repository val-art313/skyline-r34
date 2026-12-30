package cuerpovivo.neoforge;

import cuerpovivo.*;
import cuerpovivo.cliente.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = CuerpoVivo.ID, dist = Dist.CLIENT)
public final class CuerpoVivoNeoForgeClient {
    public CuerpoVivoNeoForgeClient(IEventBus bus) { CuerpoVivoNeoForge.llega = Cliente::recibir; CuerpoVivo.alServidor = m -> { var c = Minecraft.getInstance().getConnection(); if (c != null && c.hasChannel(m.type())) ClientPacketDistributor.sendToServer(m); }; bus.addListener(this::teclas); NeoForge.EVENT_BUS.addListener(this::tick); }
    private void teclas(RegisterKeyMappingsEvent e) { KeyMapping.Category c = new KeyMapping.Category(CuerpoVivo.id("movimiento")); e.registerCategory(c); for (KeyMapping t : Cliente.teclas(c)) e.register(t); }
    private void tick(ClientTickEvent.Post e) { Cliente.tick(Minecraft.getInstance()); }
}
