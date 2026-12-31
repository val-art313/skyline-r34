package arsenal.fabric;

import arsenal.*;
import arsenal.nucleo.Arma;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ArsenalFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Arsenal.SONIDOS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Arsenal.id(n), Arsenal.crearSonido(n)); Arsenal.sonidos.put(n, () -> s); }
        for (Arma a : Arma.values()) { Item i = Registry.register(BuiltInRegistries.ITEM, Arsenal.clave(a), Arsenal.crear(a)); Arsenal.items.put(a, () -> i); CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(t -> t.accept(i)); }
        PayloadTypeRegistry.serverboundPlay().register(Pide.TYPE, Pide.CODEC); PayloadTypeRegistry.clientboundPlay().register(Eco.TYPE, Eco.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Pide.TYPE, (m, c) -> Disparo.recibir(m, c.player())); Arsenal.alJugador = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
    }
}
