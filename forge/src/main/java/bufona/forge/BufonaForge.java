package bufona.forge;

import bufona.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(Bufona.ID)
public final class BufonaForge {
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Bufona.ID); private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Bufona.ID); private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Bufona.ID);
    private static final RegistryObject<EntityType<Companera>> COMPANERA = ENTIDADES.register("companera", () -> Bufona.crearCompanera()); private static final RegistryObject<Item> ITEM = ITEMS.register("cascabel", () -> Bufona.crearItem());
    public BufonaForge(FMLJavaModLoadingContext contexto) {
        var bus = contexto.getModBusGroup(); SONIDOS.register("cascabel", () -> Bufona.CASCABEL); SONIDOS.register("brinco", () -> Bufona.BRINCO); Bufona.companera = COMPANERA; Bufona.item = ITEM; ENTIDADES.register(bus); ITEMS.register(bus); SONIDOS.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(e -> { e.put(COMPANERA.get(), Companera.atributos().build()); }); BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(ITEM); }); if (FMLEnvironment.dist == Dist.CLIENT) BufonaForgeClient.init(bus);
    }
}
