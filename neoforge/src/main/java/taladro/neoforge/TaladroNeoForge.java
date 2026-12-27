package taladro.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import taladro.*;

@Mod(Taladros.ID)
public final class TaladroNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Taladros.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Taladros.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Taladros.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Taladradora>> ENTIDAD = ENTIDADES.register("taladradora", () -> Taladros.crearEntidad()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("taladradora", () -> Taladros.crearItem());

    public TaladroNeoForge(IEventBus bus) {
        for (String n : Taladros.SONIDOS) Taladros.sonidos.put(n, SONIDOS.register(n, () -> Taladros.crearSonido(n))); Taladros.entidad = ENTIDAD; Taladros.item = ITEM; SONIDOS.register(bus); ENTIDADES.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes);
        Taladros.permiso = (n, j, p, s) -> !CommonHooks.fireBlockBreak(n, j.gameMode(), j, p, s).isCanceled();
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Boton.TYPE, Boton.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Taladros.recibir(m, p); }); }
}
