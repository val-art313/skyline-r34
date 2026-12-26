package garras.fabric;

import garras.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class GarrasFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Garras.SONIDOS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Garras.id(n), Garras.crearSonido(n)); Garras.SONIDO.put(n, () -> s); }
        EntityType<BrazosEntity> b = Registry.register(BuiltInRegistries.ENTITY_TYPE, Garras.id("brazos"), Garras.crearBrazos()); Garras.brazos = () -> b;
        Item i = Registry.register(BuiltInRegistries.ITEM, Garras.ITEM_KEY, Garras.crearItem()); Garras.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Estado.TYPE, Estado.CODEC); ServerPlayNetworking.registerGlobalReceiver(Estado.TYPE, (m, c) -> Servidor.recibir(c.player(), m));
        ServerTickEvents.END_SERVER_TICK.register(Servidor::tick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> Servidor.vaciar());
    }
}
