package parlante.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import parlante.*;

@Mod(Parlantes.ID)
public final class ParlanteNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Parlantes.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Parlantes.ID);
    static final DeferredHolder<EntityType<?>, EntityType<ParlanteEntity>> ENTIDAD = ENTIDADES.register("parlante", () -> Parlantes.crearEntidad()); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("parlante", () -> Parlantes.crearItem());

    public ParlanteNeoForge(IEventBus bus) {
        Parlantes.entidad = ENTIDAD; Parlantes.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); NeoForge.EVENT_BUS.addListener(this::tick); NeoForge.EVENT_BUS.addListener(this::fin); Parlantes.alCliente = (p, m) -> PacketDistributor.sendToPlayer(p, m);
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Mensajes.Accion.TYPE, Mensajes.Accion.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Central.accion(m, p); }).playToClient(Mensajes.Estado.TYPE, Mensajes.Estado.CODEC).playToClient(Mensajes.Fuera.TYPE, Mensajes.Fuera.CODEC); }
    private void tick(ServerTickEvent.Post e) { Central.tick(e.getServer()); }
    private void fin(ServerStoppedEvent e) { Central.limpiar(); }
}
