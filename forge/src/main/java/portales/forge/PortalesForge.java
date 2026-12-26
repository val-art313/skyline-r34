package portales.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import portales.*;

@Mod(Portales.ID)
public final class PortalesForge {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Portales.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Portales.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Portales.ID);
    static final RegistryObject<EntityType<PortalEntity>> PORTAL = ENTITIES.register("portal", () -> Portales.createPortalType());
    static final RegistryObject<EntityType<Cuerpo>> BODY = ENTITIES.register("cuerpo", () -> Portales.createBodyType());
    private static final RegistryObject<Item> RING = ITEMS.register("anillo_arcano", () -> Portales.createItem());
    static final SimpleChannel NET = ChannelBuilder.named(Portales.id("red")).clientAcceptedVersions(Channel.VersionTest.exact(1)).serverAcceptedVersions(Channel.VersionTest.exact(1)).networkProtocolVersion(1).simpleChannel()
        .play().serverbound().addMain(Mensajes.Accion.class, Mensajes.Accion.CODEC, PortalesForge::action)
        .clientbound().addMain(Mensajes.Estado.class, Mensajes.Estado.CODEC, (m, c) -> PortalesForgeClient.on(m)).addMain(Mensajes.Cruce.class, Mensajes.Cruce.CODEC, (m, c) -> PortalesForgeClient.on(m)).addMain(Mensajes.Vista.class, Mensajes.Vista.CODEC, (m, c) -> PortalesForgeClient.on(m)).addMain(Mensajes.Seres.class, Mensajes.Seres.CODEC, (m, c) -> PortalesForgeClient.on(m)).build();

    public PortalesForge(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup(); for (String n : Portales.SOUNDS) Portales.SOUND.put(n, SOUNDS.register(n, () -> Portales.createSound(n)));
        Portales.portal = PORTAL; Portales.body = BODY; Portales.ring = RING; ENTITIES.register(bus); ITEMS.register(bus); SOUNDS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(RING); }); EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(BODY.get(), LivingEntity.createLivingAttributes().build()); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { Astral.serverTick(e.server()); }); net.minecraftforge.event.entity.living.MobSpawnEvent.AllowDespawn.BUS.addListener(e -> { if (Astral.near(e.getEntity())) e.setResult(net.minecraftforge.common.util.Result.DENY); }); ServerStoppedEvent.BUS.addListener(e -> { Astral.clear(); });
        Portales.toClient = (p, m) -> NET.send(m, PacketDistributor.PLAYER.with(p)); if (FMLEnvironment.dist == Dist.CLIENT) PortalesForgeClient.init(bus);
    }
    private static void action(Mensajes.Accion m, CustomPayloadEvent.Context c) { if (c.getSender() != null) Astral.action(c.getSender(), m.what()); }
}
