package ajedrez.neoforge;

import ajedrez.*;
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

@Mod(Ajedrez.ID)
public final class AjedrezNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Ajedrez.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Ajedrez.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Ajedrez.ID);
    static final DeferredHolder<EntityType<?>, EntityType<TableroEntity>> TABLERO = ENTIDADES.register("tablero", () -> Ajedrez.crearTablero()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("tablero", () -> Ajedrez.crearItem());
    public AjedrezNeoForge(IEventBus bus) { Ajedrez.tablero = TABLERO; Ajedrez.item = ITEM; Ajedrez.SONIDOS.forEach((n, s) -> SONIDOS.register(n, () -> s)); ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Accion.TYPE, Accion.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Accion.recibir(m, p); }); }
}
