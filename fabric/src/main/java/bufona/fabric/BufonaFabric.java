package bufona.fabric;

import bufona.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class BufonaFabric implements ModInitializer {
    @Override public void onInitialize() {
        EntityType<Companera> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, Bufona.id("companera"), Bufona.crearCompanera()); Bufona.companera = () -> t; FabricDefaultAttributeRegistry.register(t, Companera.atributos());
        Item i = Registry.register(BuiltInRegistries.ITEM, Bufona.ITEM_KEY, Bufona.crearItem()); Bufona.item = () -> i; CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(o -> o.accept(i));
        Registry.register(BuiltInRegistries.SOUND_EVENT, Bufona.id("cascabel"), Bufona.CASCABEL); Registry.register(BuiltInRegistries.SOUND_EVENT, Bufona.id("brinco"), Bufona.BRINCO); Registry.register(BuiltInRegistries.SOUND_EVENT, Bufona.id("beso"), Bufona.BESO);
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Bufona.recibir(m, c.player()));
    }
}
