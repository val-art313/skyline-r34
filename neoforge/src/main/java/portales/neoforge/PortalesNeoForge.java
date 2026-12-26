package portales.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import portales.*;

@Mod(Portales.ID)
public final class PortalesNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Portales.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Portales.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Portales.ID);
    static final DeferredHolder<EntityType<?>, EntityType<PortalEntity>> PORTAL = ENTITIES.register("portal", () -> Portales.createPortalType());
    static final DeferredHolder<EntityType<?>, EntityType<Cuerpo>> BODY = ENTITIES.register("cuerpo", () -> Portales.createBodyType());
    private static final DeferredHolder<Item, Item> RING = ITEMS.register("anillo_arcano", () -> Portales.createItem());

    public PortalesNeoForge(IEventBus bus) {
        for (String n : Portales.SOUNDS) Portales.SOUND.put(n, SOUNDS.register(n, () -> Portales.createSound(n)));
        Portales.portal = PORTAL; Portales.body = BODY; Portales.ring = RING; ENTITIES.register(bus); ITEMS.register(bus); SOUNDS.register(bus);
        bus.addListener(this::tab); bus.addListener(this::payloads); bus.addListener(this::attributes); NeoForge.EVENT_BUS.addListener(this::tick); NeoForge.EVENT_BUS.addListener(this::stopped);
        Portales.toClient = (p, m) -> PacketDistributor.sendToPlayer(p, m);
    }
    private void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(RING.get()); }
    private void attributes(EntityAttributeCreationEvent e) { e.put(BODY.get(), LivingEntity.createLivingAttributes().build()); }
    private void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToServer(Mensajes.Accion.TYPE, Mensajes.Accion.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Astral.action(p, m.what()); })
            .playToClient(Mensajes.Estado.TYPE, Mensajes.Estado.CODEC).playToClient(Mensajes.Cruce.TYPE, Mensajes.Cruce.CODEC).playToClient(Mensajes.Vista.TYPE, Mensajes.Vista.CODEC).playToClient(Mensajes.Seres.TYPE, Mensajes.Seres.CODEC);
    }
    private void tick(ServerTickEvent.Post e) { Astral.serverTick(e.getServer()); }
    private void stopped(ServerStoppedEvent e) { Astral.clear(); }
}
