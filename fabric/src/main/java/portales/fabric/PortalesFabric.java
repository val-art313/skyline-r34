package portales.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import portales.*;

public final class PortalesFabric implements ModInitializer {
    @Override public void onInitialize() {
        for (String n : Portales.SOUNDS) { SoundEvent s = Registry.register(BuiltInRegistries.SOUND_EVENT, Portales.id(n), Portales.createSound(n)); Portales.SOUND.put(n, () -> s); }
        EntityType<PortalEntity> portal = Registry.register(BuiltInRegistries.ENTITY_TYPE, Portales.id("portal"), Portales.createPortalType()); Portales.portal = () -> portal;
        EntityType<Cuerpo> body = Registry.register(BuiltInRegistries.ENTITY_TYPE, Portales.id("cuerpo"), Portales.createBodyType()); Portales.body = () -> body; FabricDefaultAttributeRegistry.register(body, LivingEntity.createLivingAttributes());
        Item ring = Registry.register(BuiltInRegistries.ITEM, Portales.ITEM_KEY, Portales.createItem()); Portales.ring = () -> ring;
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(ring));
        PayloadTypeRegistry.serverboundPlay().register(Mensajes.Accion.TYPE, Mensajes.Accion.CODEC); var down = PayloadTypeRegistry.clientboundPlay();
        down.register(Mensajes.Estado.TYPE, Mensajes.Estado.CODEC); down.register(Mensajes.Cruce.TYPE, Mensajes.Cruce.CODEC); down.registerLarge(Mensajes.Vista.TYPE, Mensajes.Vista.CODEC, 4 << 20); down.register(Mensajes.Seres.TYPE, Mensajes.Seres.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Mensajes.Accion.TYPE, (m, c) -> Astral.action(c.player(), m.what())); Portales.toClient = (p, m) -> { if (ServerPlayNetworking.canSend(p, m.type())) ServerPlayNetworking.send(p, m); };
        ServerTickEvents.END_SERVER_TICK.register(Astral::serverTick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> Astral.clear());
    }
}
