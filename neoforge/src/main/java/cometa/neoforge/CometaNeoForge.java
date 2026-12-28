package cometa.neoforge;

import cometa.*;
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

@Mod(Cometa.ID)
public final class CometaNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Cometa.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Cometa.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Cometa.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Tabla>> ENTIDAD = ENTIDADES.register("tabla", () -> Cometa.crearEntidad()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("tabla", () -> Cometa.crearItem());
    public CometaNeoForge(IEventBus bus) { for (String n : Cometa.SONIDOS) Cometa.sonidos.put(n, SONIDOS.register(n, () -> Cometa.crearSonido(n))); Cometa.entidad = ENTIDAD; Cometa.item = ITEM; SONIDOS.register(bus); ENTIDADES.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Cometa.recibir(m, p); }); }
}
