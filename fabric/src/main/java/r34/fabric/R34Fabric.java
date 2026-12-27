package r34.fabric;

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
import r34.DrivePayload;
import r34.R34;
import r34.R34Entity;
import r34.core.CarSpec;

public final class R34Fabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : R34.SOUND_NAMES) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, R34.id(n), R34.createSound(n)); R34.SOUNDS.put(n, () -> s); }
        EntityType<R34Entity> type = R34.createEntityType(CarSpec.R34), nsx = R34.createEntityType(CarSpec.NSX), tractor = R34.createEntityType(CarSpec.TRACTOR); Registry.register(BuiltInRegistries.ENTITY_TYPE, R34.id("skyline"), type); Registry.register(BuiltInRegistries.ENTITY_TYPE, R34.id("nsx"), nsx); R34.entity = () -> type; R34.nsxEntity = () -> nsx; Registry.register(BuiltInRegistries.ENTITY_TYPE, R34.id("tractor"), tractor); R34.tractorEntity = () -> tractor;
        Item item = R34.createItem(CarSpec.R34), nsxItem = R34.createItem(CarSpec.NSX), tractorItem = R34.createItem(CarSpec.TRACTOR); Registry.register(BuiltInRegistries.ITEM, R34.ITEM_KEY, item); Registry.register(BuiltInRegistries.ITEM, R34.NSX_ITEM_KEY, nsxItem); R34.item = () -> item; R34.nsxItem = () -> nsxItem; Registry.register(BuiltInRegistries.ITEM, R34.TRACTOR_ITEM_KEY, tractorItem); R34.tractorItem = () -> tractorItem;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> { tab.accept(item); tab.accept(nsxItem); tab.accept(tractorItem); });
        PayloadTypeRegistry.serverboundPlay().register(DrivePayload.TYPE, DrivePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DrivePayload.TYPE, (payload, context) -> R34.handle(payload, context.player()));
    }
}
