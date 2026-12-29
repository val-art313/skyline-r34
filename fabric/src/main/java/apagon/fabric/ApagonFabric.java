package apagon.fabric;

import apagon.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public final class ApagonFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Apagon.SONIDOS) { var s = Registry.register(BuiltInRegistries.SOUND_EVENT, Apagon.id(n), Apagon.crearSonido(n)); Apagon.sonidos.put(n, () -> s); }
        for (String n : Apagon.BLOQUES) { var b = Registry.register(BuiltInRegistries.BLOCK, Apagon.id(n), Apagon.crearBloque(n)); Apagon.bloques.put(n, () -> b); }
        for (String n : Apagon.BLOQUES) item(n); for (String n : Apagon.ITEMS) item(n);
        var nodo = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Apagon.id("nodo"), Apagon.crearNodo()); Apagon.nodo = () -> nodo; var hel = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Apagon.id("heladera"), Apagon.crearHeladera()); Apagon.heladera = () -> hel;
        var inq = Registry.register(BuiltInRegistries.ENTITY_TYPE, Apagon.id("inquilino"), Apagon.crearInquilino()); Apagon.inquilino = () -> inq; FabricDefaultAttributeRegistry.register(inq, Inquilino.atributos()); var esc = Registry.register(BuiltInRegistries.ENTITY_TYPE, Apagon.id("escondite"), Apagon.crearEscondite()); Apagon.escondite = () -> esc; var cua = Registry.register(BuiltInRegistries.ENTITY_TYPE, Apagon.id("cuarto"), Apagon.crearCuarto()); Apagon.cuarto = () -> cua;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(o -> { for (String n : Apagon.BLOQUES) if (!n.equals("fusiblera")) o.accept(Apagon.item(n)); for (String n : Apagon.ITEMS) o.accept(Apagon.item(n)); });
        PayloadTypeRegistry.clientboundPlay().register(Aviso.TYPE, Aviso.CODEC); Apagon.alCliente = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
        ServerTickEvents.END_SERVER_TICK.register(Director::tick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> Director.limpiar());
    }
    private static void item(String n) { var i = Registry.register(BuiltInRegistries.ITEM, Apagon.id(n), Apagon.crearItem(n)); Apagon.items.put(n, () -> i); }
}
