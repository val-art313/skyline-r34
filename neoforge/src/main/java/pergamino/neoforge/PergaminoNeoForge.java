package pergamino.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import pergamino.*;

@Mod(Pergamino.ID)
public final class PergaminoNeoForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Pergamino.ID); private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("pergamino", () -> Pergamino.crearItem());
    public PergaminoNeoForge(IEventBus bus) { Pergamino.item = ITEM; ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(ITEM.get()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Poner.TYPE, Poner.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Poner.recibir(m, p); }); }
}
