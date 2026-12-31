package pergamino.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import pergamino.*;

public final class PergaminoFabric implements ModInitializer {
    @Override public void onInitialize() {
        Item i = Registry.register(BuiltInRegistries.ITEM, Pergamino.ITEM_KEY, Pergamino.crearItem()); Pergamino.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(o -> o.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Poner.TYPE, Poner.CODEC); ServerPlayNetworking.registerGlobalReceiver(Poner.TYPE, (m, c) -> Poner.recibir(m, c.player()));
    }
}
