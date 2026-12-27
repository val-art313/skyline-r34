package r34.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import r34.DrivePayload;
import r34.R34;
import r34.R34Entity;
import r34.core.CarSpec;

@Mod(R34.ID)
public final class R34NeoForge {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, R34.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, R34.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, R34.ID);
    static final DeferredHolder<EntityType<?>, EntityType<R34Entity>> CAR = ENTITIES.register("skyline", () -> R34.createEntityType(CarSpec.R34)), NSX = ENTITIES.register("nsx", () -> R34.createEntityType(CarSpec.NSX)), TRACTOR = ENTITIES.register("tractor", () -> R34.createEntityType(CarSpec.TRACTOR));
    private static final DeferredHolder<Item, Item> KEY = ITEMS.register("llave_r34", () -> R34.createItem(CarSpec.R34)), NSX_KEY = ITEMS.register("llave_nsx", () -> R34.createItem(CarSpec.NSX)), TRACTOR_KEY = ITEMS.register("llave_tractor", () -> R34.createItem(CarSpec.TRACTOR));

    public R34NeoForge(IEventBus bus) {
        for (String n : R34.SOUND_NAMES) R34.SOUNDS.put(n, SOUNDS.register(n, () -> R34.createSound(n)));
        R34.entity = CAR; R34.item = KEY; R34.nsxEntity = NSX; R34.nsxItem = NSX_KEY; R34.tractorEntity = TRACTOR; R34.tractorItem = TRACTOR_KEY; ENTITIES.register(bus); ITEMS.register(bus); SOUNDS.register(bus);
        bus.addListener(this::tab); bus.addListener(this::payloads);
    }
    private void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) { e.accept(KEY.get()); e.accept(NSX_KEY.get()); e.accept(TRACTOR_KEY.get()); } }
    private void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToServer(DrivePayload.TYPE, DrivePayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer p) R34.handle(payload, p); });
    }
}
