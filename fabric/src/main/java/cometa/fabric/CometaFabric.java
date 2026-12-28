package cometa.fabric;

import cometa.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class CometaFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Cometa.SONIDOS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Cometa.id(n), Cometa.crearSonido(n)); Cometa.sonidos.put(n, () -> s); }
        EntityType<Tabla> e = Registry.register(BuiltInRegistries.ENTITY_TYPE, Cometa.id("tabla"), Cometa.crearEntidad()); Cometa.entidad = () -> e; Item i = Registry.register(BuiltInRegistries.ITEM, Cometa.ITEM_KEY, Cometa.crearItem()); Cometa.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Cometa.recibir(m, c.player()));
    }
}
