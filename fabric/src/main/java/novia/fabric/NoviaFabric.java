package novia.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import novia.*;

public final class NoviaFabric implements ModInitializer {
    @Override public void onInitialize() {
        EntityType<Novia> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, Amor.id("agostina"), Amor.crearNovia()); Amor.novia = () -> t; FabricDefaultAttributeRegistry.register(t, Novia.atributos());
        Item i = Registry.register(BuiltInRegistries.ITEM, Amor.ITEM_KEY, Amor.crearItem()); Amor.item = () -> i; CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(o -> o.accept(i));
        for (SoundEvent s : Amor.SONIDOS) Registry.register(BuiltInRegistries.SOUND_EVENT, s.location(), s);
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Amor.recibir(m, c.player()));
    }
}
