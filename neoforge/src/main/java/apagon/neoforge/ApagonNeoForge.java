package apagon.neoforge;

import apagon.*;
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
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Apagon.ID)
public final class ApagonNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Apagon.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Apagon.ID); private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(Registries.BLOCK, Apagon.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Apagon.ID); private static final DeferredRegister<BlockEntityType<?>> MEMORIAS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Apagon.ID);
    /** Lo completa la parte del jugador; en un servidor no hace nada. */ static java.util.function.Consumer<Aviso> llega = m -> { };
    public ApagonNeoForge(IEventBus bus) {
        for (String n : Apagon.SONIDOS) Apagon.sonidos.put(n, SONIDOS.register(n, () -> Apagon.crearSonido(n))); for (String n : Apagon.BLOQUES) Apagon.bloques.put(n, BLOQUES.register(n, () -> Apagon.crearBloque(n))); for (String n : Apagon.BLOQUES) Apagon.items.put(n, ITEMS.register(n, () -> Apagon.crearItem(n))); for (String n : Apagon.ITEMS) Apagon.items.put(n, ITEMS.register(n, () -> Apagon.crearItem(n)));
        Apagon.nodo = MEMORIAS.register("nodo", () -> Apagon.crearNodo()); Apagon.heladera = MEMORIAS.register("heladera", () -> Apagon.crearHeladera()); Apagon.inquilino = ENTIDADES.register("inquilino", () -> Apagon.crearInquilino()); Apagon.escondite = ENTIDADES.register("escondite", () -> Apagon.crearEscondite()); Apagon.cuarto = ENTIDADES.register("cuarto", () -> Apagon.crearCuarto());
        SONIDOS.register(bus); BLOQUES.register(bus); ITEMS.register(bus); MEMORIAS.register(bus); ENTIDADES.register(bus); bus.addListener(this::pestana); bus.addListener(this::atributos); bus.addListener(this::mensajes);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> Director.tick(e.getServer())); NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Director.limpiar()); Apagon.alCliente = PacketDistributor::sendToPlayer;
    }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (!e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) return; for (String n : Apagon.BLOQUES) if (!n.equals("fusiblera")) e.accept(Apagon.item(n)); for (String n : Apagon.ITEMS) e.accept(Apagon.item(n)); }
    private void atributos(EntityAttributeCreationEvent e) { e.put(Apagon.inquilino.get(), Inquilino.atributos().build()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToClient(Aviso.TYPE, Aviso.CODEC, (m, c) -> llega.accept(m)); }
}
