package parlante.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import parlante.*;

public final class ParlanteFabric implements ModInitializer {
    @Override public void onInitialize() {
        EntityType<ParlanteEntity> e = Registry.register(BuiltInRegistries.ENTITY_TYPE, Parlantes.id("parlante"), Parlantes.crearEntidad()); Parlantes.entidad = () -> e; Item i = Registry.register(BuiltInRegistries.ITEM, Parlantes.ITEM_KEY, Parlantes.crearItem()); Parlantes.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Mensajes.Accion.TYPE, Mensajes.Accion.CODEC); var baja = PayloadTypeRegistry.clientboundPlay(); baja.register(Mensajes.Estado.TYPE, Mensajes.Estado.CODEC); baja.register(Mensajes.Fuera.TYPE, Mensajes.Fuera.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Mensajes.Accion.TYPE, (m, c) -> Central.accion(m, c.player())); Parlantes.alCliente = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
        ServerTickEvents.END_SERVER_TICK.register(Central::tick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> Central.limpiar());
    }
}
