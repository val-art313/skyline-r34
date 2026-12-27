package taladro.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import taladro.*;

public final class TaladroFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Taladros.SONIDOS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Taladros.id(n), Taladros.crearSonido(n)); Taladros.sonidos.put(n, () -> s); }
        EntityType<Taladradora> e = Registry.register(BuiltInRegistries.ENTITY_TYPE, Taladros.id("taladradora"), Taladros.crearEntidad()); Taladros.entidad = () -> e; Item i = Registry.register(BuiltInRegistries.ITEM, Taladros.ITEM_KEY, Taladros.crearItem()); Taladros.item = () -> i;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(i));
        PayloadTypeRegistry.serverboundPlay().register(Boton.TYPE, Boton.CODEC); ServerPlayNetworking.registerGlobalReceiver(Boton.TYPE, (m, c) -> Taladros.recibir(m, c.player()));
        Taladros.permiso = (n, j, p, s) -> PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(n, j, p, s, n.getBlockEntity(p));
    }
}
