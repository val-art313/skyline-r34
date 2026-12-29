package arena.fabric;

import arena.*;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ArenaFabric implements ModInitializer {
    private static <T extends Entity> Supplier<EntityType<T>> e(String n, EntityType<T> t) { Registry.register(BuiltInRegistries.ENTITY_TYPE, Arena.id(n), t); return () -> t; }
    @Override public void onInitialize() {
        Arena.manto = e("manto", Arena.crearManto()); Arena.reloj = e("reloj", Arena.crearReloj()); Arena.doble = e("doble", Arena.crearDoble()); Arena.golem = e("golem", Arena.crearGolem()); Arena.ojo = e("ojo", Arena.crearOjo()); FabricDefaultAttributeRegistry.register(Arena.doble.get(), Arena.atributos());
        Item i = Registry.register(BuiltInRegistries.ITEM, Arena.ITEM_KEY, Arena.crearItem()); Arena.item = () -> i; CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Orden.TYPE, Orden.CODEC); ServerPlayNetworking.registerGlobalReceiver(Orden.TYPE, (m, c) -> Arena.recibir(m, c.player()));
    }
}
