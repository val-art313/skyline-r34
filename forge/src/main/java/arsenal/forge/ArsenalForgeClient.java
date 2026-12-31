package arsenal.forge;

import arsenal.*;
import arsenal.cliente.Cliente;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.PacketDistributor;

/** Todo lo que solo existe en el juego (y no en un servidor). */
final class ArsenalForgeClient {
    static void recibir(Eco m) { Cliente.recibir(m); }
    static void init() {
        Arsenal.alServidor = m -> ArsenalForge.RED.send(m, PacketDistributor.SERVER.noArg());
        RegisterKeyMappingsEvent.BUS.addListener(e -> { for (KeyMapping t : Cliente.teclas(KeyMapping.Category.register(Arsenal.id("armas")))) e.register(t); }); TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { Cliente.tick(Minecraft.getInstance()); });
    }
}
