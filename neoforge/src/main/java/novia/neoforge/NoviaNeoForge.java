package novia.neoforge;

import novia.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Amor.ID)
public final class NoviaNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Amor.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Amor.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Amor.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Novia>> NOVIA = ENTIDADES.register("agostina", () -> Amor.crearNovia()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("timbre", () -> Amor.crearItem());
    public NoviaNeoForge(IEventBus bus) { for (SoundEvent s : Amor.SONIDOS) SONIDOS.register(s.location().getPath(), () -> s); Amor.novia = NOVIA; Amor.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus); bus.addListener(this::pestana); bus.addListener(this::atributos); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Amor.recibir(m, p); }); }
    private void atributos(EntityAttributeCreationEvent e) { e.put(NOVIA.get(), Novia.atributos().build()); }
}
