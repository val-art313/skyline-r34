package arena.neoforge;

import arena.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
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

@Mod(Arena.ID)
public final class ArenaNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Arena.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Arena.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Manto>> MANTO = ENTIDADES.register("manto", () -> Arena.crearManto()); static final DeferredHolder<EntityType<?>, EntityType<Reloj>> RELOJ = ENTIDADES.register("reloj", () -> Arena.crearReloj()); static final DeferredHolder<EntityType<?>, EntityType<Doble>> DOBLE = ENTIDADES.register("doble", () -> Arena.crearDoble()); static final DeferredHolder<EntityType<?>, EntityType<Golem>> GOLEM = ENTIDADES.register("golem", () -> Arena.crearGolem()); static final DeferredHolder<EntityType<?>, EntityType<Ojo>> OJO = ENTIDADES.register("ojo", () -> Arena.crearOjo());
    private static final DeferredHolder<Item, Item> ITEM = ITEMS.register("calabaza", () -> Arena.crearItem());
    public ArenaNeoForge(IEventBus bus) { Arena.manto = MANTO; Arena.reloj = RELOJ; Arena.doble = DOBLE; Arena.golem = GOLEM; Arena.ojo = OJO; Arena.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); bus.addListener(this::pestana); bus.addListener(this::mensajes); bus.addListener(this::atributos); }
    private void pestana(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().equals(CreativeModeTabs.COMBAT)) e.accept(ITEM.get()); }
    private void atributos(EntityAttributeCreationEvent e) { e.put(DOBLE.get(), Arena.atributos().build()); }
    private void mensajes(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Orden.TYPE, Orden.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Arena.recibir(m, p); }); }
}
