package agujero.neoforge;

import agujero.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Agujero.ID)
public final class AgujeroNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Agujero.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Agujero.ID); private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(Registries.BLOCK, Agujero.ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Agujero.ID); private static final DeferredRegister<BlockEntityType<?>> MEMORIAS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Agujero.ID);
    /** Lo completa la parte del jugador; en un servidor no hace nada. */ static java.util.function.Consumer<Aviso> llega = m -> { };
    public AgujeroNeoForge(IEventBus bus) {
        for (String n : Agujero.SONIDOS) Agujero.sonidos.put(n, SONIDOS.register(n, () -> Agujero.crearSonido(n))); for (String n : Agujero.BLOQUES) Agujero.bloques.put(n, BLOQUES.register(n, () -> Agujero.crearBloque(n))); for (String n : Agujero.ITEMS) Agujero.items.put(n, ITEMS.register(n, () -> Agujero.crearItem(n))); for (String n : Agujero.BLOQUES) Agujero.items.put(n, ITEMS.register(n, () -> Agujero.crearItem(n)));
        Agujero.cofre = MEMORIAS.register("cofre_estelar", () -> Agujero.crearCofre()); Agujero.devorado = ENTIDADES.register("devorado", () -> Agujero.crearDevorado()); for (String n : Agujero.MONSTRUOS) Agujero.monstruos.put(n, ENTIDADES.register(n, () -> Agujero.crearMonstruo(n))); Agujero.caida = ENTIDADES.register("caida", () -> Agujero.crearCaida());
        SONIDOS.register(bus); BLOQUES.register(bus); ITEMS.register(bus); MEMORIAS.register(bus); ENTIDADES.register(bus); bus.addListener(this::pestana); bus.addListener(this::atributos); bus.addListener(this::mensajes);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> Sueno.tick(e.getServer())); NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Sueno.cerrar()); NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> Comandos.registrar(e.getDispatcher())); Agujero.alCliente = (p, m) -> { if (p.connection.hasChannel(m.type())) PacketDistributor.sendToPlayer(p, m); };
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (!e.getTabKey().equals(CreativeModeTabs.COMBAT)) return; for (String n : Agujero.ITEMS) e.accept(Agujero.item(n)); for (String n : Agujero.BLOQUES) e.accept(Agujero.item(n)); }
    private void atributos(EntityAttributeCreationEvent e) { e.put(Agujero.devorado.get(), Devorado.atributos().build()); for (String n : Agujero.MONSTRUOS) e.put(Agujero.monstruos.get(n).get(), Agujero.atributos(n).build()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").optional().playToClient(Aviso.TYPE, Aviso.CODEC, (m, c) -> llega.accept(m)).playToServer(Tecla.TYPE, Tecla.CODEC, (m, c) -> { if (c.player() instanceof net.minecraft.server.level.ServerPlayer p) Poder.alternar(p); }); }
}
