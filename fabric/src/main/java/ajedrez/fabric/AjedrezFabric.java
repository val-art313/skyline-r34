package ajedrez.fabric;

import ajedrez.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class AjedrezFabric implements ModInitializer {
    @Override public void onInitialize() {
        EntityType<TableroEntity> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, Ajedrez.id("tablero"), Ajedrez.crearTablero()); Ajedrez.tablero = () -> t; Item i = Registry.register(BuiltInRegistries.ITEM, Ajedrez.ITEM_KEY, Ajedrez.crearItem()); Ajedrez.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(o -> o.accept(i)); Ajedrez.SONIDOS.forEach((n, s) -> Registry.register(BuiltInRegistries.SOUND_EVENT, Ajedrez.id(n), s));
        PayloadTypeRegistry.serverboundPlay().register(Accion.TYPE, Accion.CODEC); ServerPlayNetworking.registerGlobalReceiver(Accion.TYPE, (m, c) -> Accion.recibir(m, c.player()));
    }
}
