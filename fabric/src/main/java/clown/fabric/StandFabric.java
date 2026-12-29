package clown.fabric;

import clown.*;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class StandFabric implements ModInitializer {
    private static <T extends Entity> Supplier<EntityType<T>> e(String n, EntityType<T> t) { Registry.register(BuiltInRegistries.ENTITY_TYPE, Stand.id(n), t); return () -> t; }
    @Override public void onInitialize() {
        for (String n : Stand.SONIDOS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Stand.id(n), Stand.crearSonido(n)); Stand.sonidos.put(n, () -> s); }
        Stand.nucleo = e("nucleo", Stand.crearNucleo());
        Stand.rata = e("clown_rat", Stand.crearRata());
        Stand.trampa = e("trampa", Stand.crearTrampa());
        Stand.sombrero = e("sombrero", Stand.crearSombrero());
        Item i = Registry.register(BuiltInRegistries.ITEM, Stand.ITEM_KEY, Stand.crearItem()); Stand.item = () -> i; CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Stand.recibir(m, c.player()));
    }
}
