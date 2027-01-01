package agujero.fabric;

import agujero.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public final class AgujeroFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Agujero.SONIDOS) { var s = Registry.register(BuiltInRegistries.SOUND_EVENT, Agujero.id(n), Agujero.crearSonido(n)); Agujero.sonidos.put(n, () -> s); }
        for (String n : Agujero.BLOQUES) { var b = Registry.register(BuiltInRegistries.BLOCK, Agujero.id(n), Agujero.crearBloque(n)); Agujero.bloques.put(n, () -> b); }
        for (String n : Agujero.ITEMS) item(n); for (String n : Agujero.BLOQUES) item(n);
        var cofre = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Agujero.id("cofre_estelar"), Agujero.crearCofre()); Agujero.cofre = () -> cofre;
        var dev = Registry.register(BuiltInRegistries.ENTITY_TYPE, Agujero.id("devorado"), Agujero.crearDevorado()); Agujero.devorado = () -> dev; FabricDefaultAttributeRegistry.register(dev, Devorado.atributos());
        for (String n : Agujero.MONSTRUOS) { var m = Registry.register(BuiltInRegistries.ENTITY_TYPE, Agujero.id(n), Agujero.crearMonstruo(n)); Agujero.monstruos.put(n, () -> m); FabricDefaultAttributeRegistry.register(m, Agujero.atributos(n)); }
        var cae = Registry.register(BuiltInRegistries.ENTITY_TYPE, Agujero.id("caida"), Agujero.crearCaida()); Agujero.caida = () -> cae;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(o -> { for (String n : Agujero.ITEMS) o.accept(Agujero.item(n)); for (String n : Agujero.BLOQUES) o.accept(Agujero.item(n)); });
        PayloadTypeRegistry.clientboundPlay().register(Aviso.TYPE, Aviso.CODEC); PayloadTypeRegistry.serverboundPlay().register(Tecla.TYPE, Tecla.CODEC); ServerPlayNetworking.registerGlobalReceiver(Tecla.TYPE, (m, x) -> Poder.alternar(x.player())); Agujero.alCliente = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
        ServerTickEvents.END_SERVER_TICK.register(Sueno::tick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> Sueno.cerrar()); CommandRegistrationCallback.EVENT.register((d, c, e) -> Comandos.registrar(d));
    }
    private static void item(String n) { var i = Registry.register(BuiltInRegistries.ITEM, Agujero.id(n), Agujero.crearItem(n)); Agujero.items.put(n, () -> i); }
}
